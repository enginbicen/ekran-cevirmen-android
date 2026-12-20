package com.enginbicen.ekrancevirmen

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class MainActivity : Activity() {

    companion object {
        private const val REQ_YAKALAMA = 41
        private const val REQ_BILDIRIM = 42
        private const val ARKA = 0xFF0F1222.toInt()
        private const val KART = 0xFF1A1F35.toInt()
        private const val YAZI = 0xFFE8EAED.toInt()
        private const val SOLUK = 0xFF9AA3B8.toInt()
        private const val VURGU = 0xFF4F8CFF.toInt()
        private const val KIRMIZI = 0xFFE5484D.toInt()
        const val GIZLILIK_URL = "https://github.com/enginbicen/ekran-cevirmen-android/blob/main/PRIVACY.md"
        const val KAYNAK_KOD_URL = "https://github.com/enginbicen/ekran-cevirmen-android"
    }

    private lateinit var ayarlar: Ayarlar
    private lateinit var durum: TextView
    private lateinit var dugme: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ayarlar = Ayarlar(this)
        setContentView(arayuzKur())
    }

    override fun onResume() {
        super.onResume()
        dugmeyiGuncelle()
    }

    // ------------------------------------------------------------------ arayüz

    private fun dp(v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun yazi(metin: CharSequence, boyut: Float = 15f, renk: Int = YAZI, kalin: Boolean = false) =
        TextView(this).apply {
            text = metin
            setTextColor(renk)
            textSize = boyut
            if (kalin) setTypeface(typeface, Typeface.BOLD)
            setLineSpacing(0f, 1.15f)
        }

    private fun kart(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = GradientDrawable().apply {
            setColor(KART)
            cornerRadius = dp(14).toFloat()
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(12) }
    }

    private fun bolumBasligi(metin: String) =
        yazi(metin, 12f, SOLUK, true).apply { setPadding(0, dp(10), 0, dp(4)) }

    private fun secici(kodlar: List<String>, secili: String, secilince: (String) -> Unit): Spinner =
        Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                kodlar.map { Ayarlar.dilAdi(it) }
            )
            setSelection(kodlar.indexOf(secili).coerceAtLeast(0))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, konum: Int, id: Long) {
                    secilince(kodlar[konum])
                }

                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        }

    private fun arayuzKur(): View {
        val sutun = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(28))
        }

        sutun.addView(yazi(getString(R.string.app_name), 28f, Color.WHITE, true))
        sutun.addView(yazi(getString(R.string.tagline), 15f, SOLUK).apply { setPadding(0, dp(4), 0, 0) })

        // Ayarlar
        val ayarKarti = kart()
        ayarKarti.addView(bolumBasligi(getString(R.string.source_lang)))
        ayarKarti.addView(secici(Ayarlar.KAYNAKLAR, ayarlar.kaynak) { ayarlar.kaynak = it })
        ayarKarti.addView(bolumBasligi(getString(R.string.target_lang)))
        ayarKarti.addView(secici(Ayarlar.HEDEFLER, ayarlar.hedef) { ayarlar.hedef = it })
        ayarKarti.addView(bolumBasligi(getString(R.string.mode_title)))
        val grup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val r1 = RadioButton(this).apply {
            id = View.generateViewId(); text = getString(R.string.mode_subtitles); setTextColor(YAZI)
        }
        val r2 = RadioButton(this).apply {
            id = View.generateViewId(); text = getString(R.string.mode_all); setTextColor(YAZI)
        }
        grup.addView(r1); grup.addView(r2)
        grup.check(if (ayarlar.mod == Ayarlar.MOD_HEPSI) r2.id else r1.id)
        grup.setOnCheckedChangeListener { _, secili ->
            ayarlar.mod = if (secili == r2.id) Ayarlar.MOD_HEPSI else Ayarlar.MOD_ALTYAZI
        }
        ayarKarti.addView(grup)
        sutun.addView(ayarKarti)

        // Başlat / Durdur
        dugme = Button(this).apply {
            setTextColor(Color.WHITE)
            textSize = 17f
            isAllCaps = false
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)
            ).apply { topMargin = dp(18) }
            setOnClickListener { baslatVeyaDurdur() }
        }
        sutun.addView(dugme)
        durum = yazi(getString(R.string.status_ready), 14f, SOLUK).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, 0)
        }
        sutun.addView(durum)

        // Gizlilik
        val gizlilik = kart()
        gizlilik.addView(yazi("🔒 " + getString(R.string.privacy_title), 16f, Color.WHITE, true))
        gizlilik.addView(yazi(getString(R.string.privacy_body), 14f, YAZI).apply { setPadding(0, dp(6), 0, 0) })
        gizlilik.addView(baglanti(getString(R.string.privacy_link), GIZLILIK_URL))
        sutun.addView(gizlilik)

        // Nasıl kullanılır
        val nasil = kart()
        nasil.addView(yazi(getString(R.string.howto_title), 16f, Color.WHITE, true))
        nasil.addView(yazi(getString(R.string.howto_body), 14f, YAZI).apply { setPadding(0, dp(6), 0, 0) })
        sutun.addView(nasil)

        // İmza
        sutun.addView(yazi(getString(R.string.developer), 13f, SOLUK).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, 0)
        })
        sutun.addView(baglanti(getString(R.string.source_code), KAYNAK_KOD_URL).apply { gravity = Gravity.CENTER })

        return ScrollView(this).apply {
            setBackgroundColor(ARKA)
            addView(sutun)
            // Android 15+ kenardan kenara düzen: sistem çubuklarının altında kalmasın
            setOnApplyWindowInsetsListener { v, insets ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val b = insets.getInsets(WindowInsets.Type.systemBars())
                    v.setPadding(b.left, b.top, b.right, b.bottom)
                } else {
                    @Suppress("DEPRECATION")
                    v.setPadding(
                        insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
                        insets.systemWindowInsetRight, insets.systemWindowInsetBottom
                    )
                }
                insets
            }
        }
    }

    private fun baglanti(metin: String, url: String) = yazi(metin, 14f, VURGU).apply {
        setPadding(0, dp(8), 0, 0)
        setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    private fun dugmeyiGuncelle() {
        val acik = CaptureService.calisiyor
        dugme.text = getString(if (acik) R.string.stop else R.string.start)
        dugme.background = GradientDrawable().apply {
            setColor(if (acik) KIRMIZI else VURGU)
            cornerRadius = dp(14).toFloat()
        }
        if (acik) durum.text = getString(R.string.status_running)
    }

    // ------------------------------------------------------------------ akış

    private fun baslatVeyaDurdur() {
        if (CaptureService.calisiyor) {
            startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_STOP))
            durum.text = getString(R.string.status_ready)
            dugme.postDelayed({ dugmeyiGuncelle() }, 400)
            return
        }
        if (ayarlar.kaynak == ayarlar.hedef) {
            Toast.makeText(this, R.string.same_lang_warning, Toast.LENGTH_LONG).show()
            return
        }
        // 1) Diğer uygulamaların üstünde gösterme izni
        if (!Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle(R.string.overlay_perm_title)
                .setMessage(R.string.overlay_perm_body)
                .setPositiveButton(R.string.open_settings) { _, _ ->
                    startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    )
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
            return
        }
        // 2) Bildirim izni (Android 13+), sonucu ne olursa olsun devam edilir
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            !getSharedPreferences("ayarlar", MODE_PRIVATE).getBoolean("bildirim_soruldu", false)
        ) {
            getSharedPreferences("ayarlar", MODE_PRIVATE).edit().putBoolean("bildirim_soruldu", true).apply()
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_BILDIRIM)
            return
        }
        // 3) Dil paketi (yalnızca ilk seferde indirilir), 4) ekran okuma izni
        dilPaketiniHazirla { ekranIzniIste() }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_BILDIRIM) baslatVeyaDurdur()
    }

    private fun dilPaketiniHazirla(sonra: () -> Unit) {
        val kaynak = TranslateLanguage.fromLanguageTag(ayarlar.kaynak) ?: TranslateLanguage.ENGLISH
        val hedef = TranslateLanguage.fromLanguageTag(ayarlar.hedef) ?: TranslateLanguage.TURKISH
        val cevirmen = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(kaynak).setTargetLanguage(hedef).build()
        )
        durum.text = getString(R.string.status_downloading)
        dugme.isEnabled = false
        cevirmen.downloadModelIfNeeded(DownloadConditions.Builder().build())
            .addOnSuccessListener {
                cevirmen.close()
                dugme.isEnabled = true
                durum.text = getString(R.string.status_ready)
                sonra()
            }
            .addOnFailureListener { e ->
                cevirmen.close()
                dugme.isEnabled = true
                durum.text = getString(R.string.status_download_failed, e.localizedMessage ?: "")
            }
    }

    private fun ekranIzniIste() {
        AlertDialog.Builder(this)
            .setTitle(R.string.capture_explain_title)
            .setMessage(R.string.capture_explain_body)
            .setPositiveButton(R.string.continue_) { _, _ ->
                val mpm = getSystemService(MediaProjectionManager::class.java)
                @Suppress("DEPRECATION")
                startActivityForResult(mpm.createScreenCaptureIntent(), REQ_YAKALAMA)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQ_YAKALAMA) return
        if (resultCode == RESULT_OK && data != null) {
            val servis = Intent(this, CaptureService::class.java)
                .putExtra(CaptureService.EXTRA_CODE, resultCode)
                .putExtra(CaptureService.EXTRA_DATA, data)
            startForegroundService(servis)
            durum.text = getString(R.string.status_running)
            dugme.postDelayed({ dugmeyiGuncelle() }, 500)
            // Kullanıcı oyununa dönsün
            moveTaskToBack(true)
        } else {
            durum.text = getString(R.string.capture_denied)
        }
    }
}
