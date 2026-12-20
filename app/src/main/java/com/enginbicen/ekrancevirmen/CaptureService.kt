package com.enginbicen.ekrancevirmen

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.Display
import android.view.WindowManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executor
import kotlin.math.abs
import kotlin.math.max

/**
 * Kullanıcının izniyle ekranı okur, altyazıları cihazın içinde tanır ve çevirir.
 * Ekran görüntüleri hiçbir yere gönderilmez ve kaydedilmez: her kare işlenip hemen atılır.
 */
class CaptureService : Service() {

    companion object {
        const val ACTION_STOP = "com.enginbicen.ekrancevirmen.STOP"
        const val EXTRA_CODE = "code"
        const val EXTRA_DATA = "data"
        private const val KANAL = "ceviri"
        private const val BILDIRIM_ID = 7
        private const val ARALIK_MS = 350L
        private const val TAG = "EkranCevirmen"
        private const val KALICI_MS = 15_000L

        @Volatile
        var calisiyor = false
            private set
    }

    private val anaHandler = Handler(Looper.getMainLooper())
    private lateinit var isParcacigi: HandlerThread
    private lateinit var isHandler: Handler
    private lateinit var isYurutucu: Executor

    private var projeksiyon: MediaProjection? = null
    private var sanalEkran: VirtualDisplay? = null
    private var okuyucu: ImageReader? = null
    private var katman: AltyaziKatmani? = null
    private var tanima: TextRecognizer? = null
    private var cevirmen: Translator? = null
    private lateinit var pencereYoneticisi: WindowManager
    private lateinit var ayarlar: Ayarlar

    private var genislik = 0
    private var yukseklik = 0
    private var yogunluk = 0

    @Volatile
    private var mesgul = false
    private var oncekiKare: IntArray? = null
    private var bosKareSayaci = 0
    private var sonImza = ""
    private var gosterilenler: List<String> = emptyList()
    private val onbellek = object : LinkedHashMap<String, String>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 400
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (calisiyor) return START_NOT_STICKY

        // Android kuralı: ekran okumadan önce ön plan servisi başlatılmalı
        onPlanaGec()

        val kod = intent?.getIntExtra(EXTRA_CODE, 0) ?: 0
        val veri: Intent? = if (Build.VERSION.SDK_INT >= 33) {
            intent?.getParcelableExtra(EXTRA_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_DATA)
        }
        if (veri == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        try {
            baslat(kod, veri)
        } catch (e: Exception) {
            Log.e(TAG, "Başlatılamadı", e)
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun onPlanaGec() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(KANAL, getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
        )
        val durdur = PendingIntent.getService(
            this, 1,
            Intent(this, CaptureService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val ac = PendingIntent.getActivity(
            this, 2,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val bildirim = Notification.Builder(this, KANAL)
            .setSmallIcon(R.drawable.ic_bildirim)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setContentIntent(ac)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, getString(R.string.notif_stop), durdur).build())
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(BILDIRIM_ID, bildirim, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(BILDIRIM_ID, bildirim)
        }
    }

    private fun baslat(kod: Int, veri: Intent) {
        ayarlar = Ayarlar(this)
        isParcacigi = HandlerThread("ekran-okuyucu").also { it.start() }
        isHandler = Handler(isParcacigi.looper)
        isYurutucu = Executor { isHandler.post(it) }

        // Android 11+ için doğru pencere bağlamı
        val ekranYoneticisi = getSystemService(DisplayManager::class.java)
        val ekran = ekranYoneticisi.getDisplay(Display.DEFAULT_DISPLAY)
        val pencereBaglami: Context = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            createDisplayContext(ekran).createWindowContext(
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null
            )
        } else {
            this
        }
        pencereYoneticisi = pencereBaglami.getSystemService(WindowManager::class.java)

        tanima = when (ayarlar.kaynak) {
            "zh" -> TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
            "ja" -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
            "ko" -> TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
            else -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        }
        val kaynak = TranslateLanguage.fromLanguageTag(ayarlar.kaynak) ?: TranslateLanguage.ENGLISH
        val hedef = TranslateLanguage.fromLanguageTag(ayarlar.hedef) ?: TranslateLanguage.TURKISH
        cevirmen = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(kaynak).setTargetLanguage(hedef).build()
        )

        katman = AltyaziKatmani(pencereBaglami, pencereYoneticisi).also { it.ekle() }

        val mpm = getSystemService(MediaProjectionManager::class.java)
        val p = mpm.getMediaProjection(kod, veri) ?: run {
            Log.w(TAG, "Ekran paylaşım izni alınamadı")
            stopSelf()
            return
        }
        projeksiyon = p
        // Android 14+: sanal ekran oluşturmadan önce geri çağrı kaydı zorunlu
        p.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() {
                anaHandler.post { stopSelf() }
            }
        }, anaHandler)

        val (g, y, d) = ekranBoyutu()
        genislik = g; yukseklik = y; yogunluk = d
        val ir = ImageReader.newInstance(g, y, PixelFormat.RGBA_8888, 2)
        okuyucu = ir
        sanalEkran = p.createVirtualDisplay(
            "EkranCevirmen", g, y, d,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            ir.surface, null, isHandler
        )

        calisiyor = true
        isHandler.postDelayed(dongu, 500)
    }

    private fun ekranBoyutu(): Triple<Int, Int, Int> {
        val dpi = resources.displayMetrics.densityDpi
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val b = pencereYoneticisi.maximumWindowMetrics.bounds
            Triple(b.width(), b.height(), dpi)
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            pencereYoneticisi.defaultDisplay.getRealMetrics(dm)
            Triple(dm.widthPixels, dm.heightPixels, dpi)
        }
    }

    /** Ekran döndürülünce (dikey/yatay) yakalama boyutunu yeniler. */
    private fun boyutuYenile(g: Int, y: Int, d: Int) {
        genislik = g; yukseklik = y; yogunluk = d
        val yeni = ImageReader.newInstance(g, y, PixelFormat.RGBA_8888, 2)
        sanalEkran?.resize(g, y, d)
        sanalEkran?.surface = yeni.surface
        okuyucu?.close()
        okuyucu = yeni
        oncekiKare = null
        sonImza = ""
    }

    private val dongu: Runnable = object : Runnable {
        override fun run() {
            if (!calisiyor) return
            try {
                if (!mesgul) kareIsle()
            } catch (e: Exception) {
                Log.w(TAG, "Kare işlenemedi", e)
                mesgul = false
            }
            isHandler.postDelayed(this, ARALIK_MS)
        }
    }

    private fun kareIsle() {
        val (g, y, d) = ekranBoyutu()
        if (g != genislik || y != yukseklik) {
            boyutuYenile(g, y, d)
            return
        }
        val ir = okuyucu ?: return
        val resim = ir.acquireLatestImage() ?: return
        val kesit: Bitmap
        val ox: Int
        val oy: Int
        try {
            val duzlem = resim.planes[0]
            val pikselAdimi = duzlem.pixelStride
            val satirDolgusu = duzlem.rowStride - pikselAdimi * genislik
            val tam = Bitmap.createBitmap(
                genislik + satirDolgusu / pikselAdimi, yukseklik, Bitmap.Config.ARGB_8888
            )
            tam.copyPixelsFromBuffer(duzlem.buffer)

            val altyazi = ayarlar.mod == Ayarlar.MOD_ALTYAZI
            val yatay = genislik > yukseklik
            // Yatay (oyun, tam ekran video): alt bant. Dikey (ör. YouTube): video üstte
            // olabileceği için bütün ekran taranır, altyazı filtresi ayıklar.
            ox = if (altyazi && yatay) (genislik * 0.04f).toInt() else 0
            oy = when {
                altyazi && yatay -> (yukseklik * 0.55f).toInt()
                altyazi -> (yukseklik * 0.05f).toInt()
                else -> 0
            }
            val sag = if (altyazi && yatay) (genislik * 0.96f).toInt() else genislik
            val alt = when {
                altyazi && yatay -> (yukseklik * 0.98f).toInt()
                altyazi -> (yukseklik * 0.95f).toInt()
                else -> yukseklik
            }
            kesit = Bitmap.createBitmap(tam, ox, oy, sag - ox, alt - oy)
            if (kesit !== tam) tam.recycle()
        } finally {
            resim.close()
        }

        // Görüntü neredeyse aynıysa tekrar okuma: pil ve işlemci tasarrufu
        if (!degistiMi(kesit)) {
            kesit.recycle()
            return
        }

        mesgul = true
        val t = tanima ?: run { mesgul = false; kesit.recycle(); return }
        t.process(InputImage.fromBitmap(kesit, 0))
            .addOnSuccessListener(isYurutucu) { metin -> metniIsle(metin, ox, oy, kesit) }
            .addOnFailureListener(isYurutucu) { mesgul = false }
            .addOnCompleteListener(isYurutucu) { kesit.recycle() }
    }

    private fun degistiMi(bmp: Bitmap): Boolean {
        val kucuk = Bitmap.createScaledBitmap(bmp, 64, 24, false)
        val p = IntArray(64 * 24)
        kucuk.getPixels(p, 0, 64, 0, 0, 64, 24)
        if (kucuk !== bmp) kucuk.recycle()
        val onceki = oncekiKare
        oncekiKare = p
        if (onceki == null || onceki.size != p.size) return true
        var fark = 0L
        for (i in p.indices) {
            val a = p[i]
            val b = onceki[i]
            fark += abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) +
                abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) +
                abs((a and 0xFF) - (b and 0xFF))
        }
        return fark.toDouble() / (p.size * 3) > 1.5
    }

    private class Blok(val metin: String, val kutu: Rect, val satirYuksekligi: Int)

    /** Bir yazının ekranda ilk görüldüğü an (altyazılar kısa sürer, arayüz yazıları kalıcıdır). */
    private val ilkGorulme = HashMap<String, Long>()

    /**
     * Yazı bloğu altyazıya benziyor mu?
     * 1) Yatayda ortalı, 2) en fazla 3 satır,
     * 3) açık renkli (beyaz/sarı) yazı, koyu ya da karışık zemin. Gazete, kitap ve tabela gibi
     *    açık zemin üstündeki koyu yazılar elenir.
     */
    private fun altyaziGibiMi(b: Text.TextBlock, r: Rect, bmp: Bitmap): Boolean {
        val g = bmp.width
        if (b.lines.size > 3) return false
        if (abs(r.exactCenterX() - g / 2f) > g * 0.12f) return false

        val x0 = r.left.coerceIn(0, bmp.width - 1)
        val x1 = r.right.coerceIn(x0 + 1, bmp.width)
        val y0 = r.top.coerceIn(0, bmp.height - 1)
        val y1 = r.bottom.coerceIn(y0 + 1, bmp.height)
        val adimX = max(1, (x1 - x0) / 60)
        val adimY = max(1, (y1 - y0) / 12)
        val parlakliklar = ArrayList<Int>(800)
        var y = y0
        while (y < y1) {
            var x = x0
            while (x < x1) {
                val c = bmp.getPixel(x, y)
                parlakliklar.add(
                    (((c shr 16) and 0xFF) * 299 + ((c shr 8) and 0xFF) * 587 + (c and 0xFF) * 114) / 1000
                )
                x += adimX
            }
            y += adimY
        }
        if (parlakliklar.size < 20) return false
        parlakliklar.sort()
        val orta = parlakliklar[parlakliklar.size / 2]
        val ust = parlakliklar[(parlakliklar.size * 95) / 100]
        return ust >= 195 && orta <= 175
    }

    private fun metniIsle(sonuc: Text, ox: Int, oy: Int, kesit: Bitmap) {
        val altyazi = ayarlar.mod == Ayarlar.MOD_ALTYAZI
        val simdi = System.currentTimeMillis()
        val buKaredekiler = HashSet<String>()
        val bloklar = sonuc.textBlocks.mapNotNull { b ->
            val r = b.boundingBox ?: return@mapNotNull null
            if (altyazi) {
                val anahtar = normal(b.text)
                buKaredekiler.add(anahtar)
                val ilk = ilkGorulme.getOrPut(anahtar) { simdi }
                // Kendi çevirimiz filtreye takılmasın; diğerleri altyazıya benzemeli
                if (!kendiCevirimizMi(b.text)) {
                    if (!altyaziGibiMi(b, r, kesit)) return@mapNotNull null
                    // Ekranda çok uzun süre kalan yazı altyazı değildir (başlık, arayüz, tabela)
                    if (simdi - ilk > KALICI_MS) return@mapNotNull null
                }
            }
            val metin = b.lines.joinToString(" ") { it.text }.trim()
            if (metin.isEmpty()) return@mapNotNull null
            Blok(
                metin,
                Rect(r.left + ox, r.top + oy, r.right + ox, r.bottom + oy),
                r.height() / max(1, b.lines.size)
            )
        }

        if (altyazi) ilkGorulme.keys.retainAll(buKaredekiler)

        // Kendi gösterdiğimiz çeviriler de ekranda görünür: onları ayır
        val yabanci = bloklar.filterNot { kendiCevirimizMi(it.metin) }
        val uygun = yabanci.filter { cevrilmeliMi(it.metin, altyazi) }

        if (uygun.isEmpty()) {
            // Android'de çeviri orijinalin üstünde durur, orijinal görünür kalır.
            // Orijinal kaybolduysa (ya da artık altyazı sayılmıyorsa) çeviriyi de kaldır.
            bosKareSayaci++
            if (bosKareSayaci >= 2 && gosterilenler.isNotEmpty()) {
                gosterilenler = emptyList()
                sonImza = ""
                anaHandler.post { katman?.temizle() }
            }
            mesgul = false
            return
        }
        bosKareSayaci = 0

        val imza = uygun.joinToString("|") { normal(it.metin) }
        if (imza == sonImza) {
            mesgul = false
            return
        }
        sonImza = imza
        cevir(uygun)
    }

    private fun cevir(bloklar: List<Blok>) {
        val ceviriler = arrayOfNulls<String>(bloklar.size)
        var kalan = bloklar.size
        val c = cevirmen ?: run { mesgul = false; return }

        fun bitti() {
            val liste = bloklar.indices.mapNotNull { i ->
                val m = ceviriler[i]
                if (m.isNullOrBlank() || normal(m) == normal(bloklar[i].metin)) null
                else Ceviri(bloklar[i].kutu, bloklar[i].satirYuksekligi, m)
            }
            gosterilenler = liste.map { it.metin }
            val g = genislik
            anaHandler.post { katman?.goster(liste, g) }
            mesgul = false
        }

        bloklar.forEachIndexed { i, b ->
            val hazir = onbellek[b.metin]
            if (hazir != null) {
                ceviriler[i] = hazir
                kalan--
            } else {
                c.translate(b.metin)
                    .addOnSuccessListener(isYurutucu) { t ->
                        onbellek[b.metin] = t
                        ceviriler[i] = t
                        if (--kalan == 0) bitti()
                    }
                    .addOnFailureListener(isYurutucu) {
                        ceviriler[i] = ""
                        if (--kalan == 0) bitti()
                    }
            }
        }
        if (kalan == 0) bitti()
    }

    private fun cevrilmeliMi(metin: String, altyazi: Boolean): Boolean {
        val harf = metin.count { it.isLetter() }
        if (harf < 3) return false
        if (altyazi && ayarlar.kaynak !in listOf("zh", "ja", "ko") &&
            metin.split(Regex("\\s+")).count { it.isNotBlank() } < 2
        ) return false
        return true
    }

    private fun normal(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    /** OCR'ın okuduğu metin bizim ekrana yazdığımız çevirilerden biri mi? */
    private fun kendiCevirimizMi(metin: String): Boolean {
        val a = normal(metin)
        if (a.isEmpty()) return false
        return gosterilenler.any { benzerlik(a, normal(it)) >= 0.7 }
    }

    /** İki metnin ikili harf grupları üzerinden benzerliği (0-1). */
    private fun benzerlik(a: String, b: String): Double {
        if (a == b) return 1.0
        if (a.length < 2 || b.length < 2) return 0.0
        val ikililer = HashMap<String, Int>()
        for (i in 0 until a.length - 1) {
            val k = a.substring(i, i + 2)
            ikililer[k] = (ikililer[k] ?: 0) + 1
        }
        var ortak = 0
        for (i in 0 until b.length - 1) {
            val k = b.substring(i, i + 2)
            val n = ikililer[k] ?: 0
            if (n > 0) {
                ortak++
                ikililer[k] = n - 1
            }
        }
        return 2.0 * ortak / (a.length - 1 + b.length - 1)
    }

    override fun onDestroy() {
        calisiyor = false
        if (::isHandler.isInitialized) isHandler.removeCallbacksAndMessages(null)
        try { sanalEkran?.release() } catch (_: Exception) {}
        try { okuyucu?.close() } catch (_: Exception) {}
        try { projeksiyon?.stop() } catch (_: Exception) {}
        katman?.kaldir()
        try { tanima?.close() } catch (_: Exception) {}
        try { cevirmen?.close() } catch (_: Exception) {}
        if (::isParcacigi.isInitialized) isParcacigi.quitSafely()
        sanalEkran = null; okuyucu = null; projeksiyon = null; katman = null
        super.onDestroy()
    }
}
