package com.enginbicen.ekrancevirmen

import android.content.Context
import java.util.Locale

/** Kullanıcı ayarları ve desteklenen diller. */
class Ayarlar(context: Context) {

    private val prefs = context.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    var kaynak: String
        get() = prefs.getString("kaynak", null) ?: varsayilanKaynak()
        set(v) = prefs.edit().putString("kaynak", v).apply()

    var hedef: String
        get() = prefs.getString("hedef", null) ?: varsayilanHedef()
        set(v) = prefs.edit().putString("hedef", v).apply()

    /** "altyazi" = sadece alttaki altyazı bandı, "hepsi" = ekrandaki bütün yazılar */
    var mod: String
        get() = prefs.getString("mod", MOD_ALTYAZI) ?: MOD_ALTYAZI
        set(v) = prefs.edit().putString("mod", v).apply()

    private fun varsayilanHedef(): String {
        val sistem = Locale.getDefault().language
        return if (sistem in HEDEFLER) sistem else "en"
    }

    private fun varsayilanKaynak(): String = if (varsayilanHedef() == "en") "ja" else "en"

    companion object {
        const val MOD_ALTYAZI = "altyazi"
        const val MOD_HEPSI = "hepsi"

        /** Yazı tanımanın okuyabildiği diller (Latin alfabesi + Çince, Japonca, Korece). */
        val KAYNAKLAR = listOf("en", "es", "fr", "de", "it", "pt", "nl", "pl", "tr", "zh", "ja", "ko")

        /** Cihaz içi çevirinin desteklediği hedef diller. */
        val HEDEFLER = listOf("tr", "en", "de", "fr", "es", "it", "pt", "ru", "nl", "pl", "uk", "ja", "ko", "zh", "ar")

        /** Dil kodunu cihazın dilinde okunabilir ada çevirir: "de" -> "Almanca" / "German". */
        fun dilAdi(kod: String): String {
            val yerel = Locale.getDefault()
            return Locale.forLanguageTag(kod).getDisplayLanguage(yerel)
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(yerel) else it.toString() }
        }
    }
}
