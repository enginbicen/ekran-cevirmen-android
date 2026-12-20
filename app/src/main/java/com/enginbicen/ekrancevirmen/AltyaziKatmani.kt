package com.enginbicen.ekrancevirmen

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView

/** Ekranda bulunan bir yazı bloğu ve çevirisi. */
data class Ceviri(val kutu: Rect, val satirYuksekligi: Int, val metin: String)

/**
 * Diğer uygulamaların üstünde duran, dokunmaları geçiren çeviri katmanı.
 * Çeviri, orijinal yazıyı kapatmamak için onun hemen üstünde gösterilir.
 */
class AltyaziKatmani(private val context: Context, private val wm: WindowManager) {

    private val kok = FrameLayout(context)
    private var eklendi = false

    private val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            fitInsetsTypes = 0
        }
        // Android 12+: dokunmaların alttaki oyuna geçmesi için katman en fazla %80 opak olabilir.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alpha = 0.8f
        }
        title = "EkranCevirmen"
    }

    fun ekle() {
        if (!eklendi) {
            wm.addView(kok, params)
            eklendi = true
        }
    }

    fun kaldir() {
        if (eklendi) {
            try {
                wm.removeView(kok)
            } catch (_: Exception) {
            }
            eklendi = false
        }
    }

    fun temizle() {
        kok.removeAllViews()
    }

    private fun px(dp: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.resources.displayMetrics).toInt()

    /** Çevirileri ekran koordinatlarına göre yerleştirir. */
    fun goster(ceviriler: List<Ceviri>, ekranGenisligi: Int) {
        kok.removeAllViews()
        if (ceviriler.isEmpty()) return

        val konum = IntArray(2)
        kok.getLocationOnScreen(konum)
        val enFazlaGenislik = (ekranGenisligi * 0.92f).toInt()
        val bosluk = px(4f)

        for (c in ceviriler) {
            if (c.metin.isBlank()) continue
            val boyut = (c.satirYuksekligi * 0.8f).coerceIn(px(13f).toFloat(), px(30f).toFloat())
            val tv = TextView(context).apply {
                text = c.metin
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, boyut)
                setTypeface(typeface, Typeface.BOLD)
                gravity = Gravity.CENTER
                maxWidth = enFazlaGenislik
                setPadding(px(12f), px(5f), px(12f), px(6f))
                background = GradientDrawable().apply {
                    setColor(Color.BLACK)
                    cornerRadius = px(6f).toFloat()
                }
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            tv.measure(
                View.MeasureSpec.makeMeasureSpec(enFazlaGenislik, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            val g = tv.measuredWidth
            val y = tv.measuredHeight

            var x = c.kutu.centerX() - g / 2
            x = x.coerceIn(0, (ekranGenisligi - g).coerceAtLeast(0))
            // Orijinali kapatmamak için hemen üstüne; yer yoksa altına
            var ust = c.kutu.top - y - bosluk
            if (ust < 0) ust = c.kutu.bottom + bosluk

            val lp = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                leftMargin = x - konum[0]
                topMargin = ust - konum[1]
            }
            kok.addView(tv, lp)
        }
    }
}
