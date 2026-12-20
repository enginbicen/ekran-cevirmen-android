<div align="center">

**🌍 Dil / Language:** 🇹🇷 Türkçe · [🇬🇧 English](#-english)

<img src="store/feature-graphic-tr.png" alt="Ekran Çevirmen Android" width="100%">

# Ekran Çevirmen · Android

### Mobil oyunlardaki ve videolardaki yabancı altyazıları cihazının içinde, internetsiz ve anında Türkçeye çevir.

[![Platform](https://img.shields.io/badge/platform-Android%208%2B-3DDC84?logo=android&logoColor=white)](#kurulum)
[![Lisans](https://img.shields.io/badge/lisans-MIT-green)](LICENSE)
[![Gizlilik](https://img.shields.io/badge/gizlilik-cihaz%20i%C3%A7i-4F8CFF)](PRIVACY.md)
[![Derleme](https://github.com/enginbicen/ekran-cevirmen-android/actions/workflows/android.yml/badge.svg)](https://github.com/enginbicen/ekran-cevirmen-android/actions)

PC sürümü: [enginbicen/ekran-cevirmen](https://github.com/enginbicen/ekran-cevirmen)

</div>

---

## Ne yapar?

Telefonunda oynadığın oyunun ya da izlediğin videonun Türkçesi yok mu? Ekran Çevirmen ekranın altında beliren yabancı altyazıları okur, **telefonun içinde** Türkçeye çevirir ve çeviriyi orijinal altyazının hemen üstünde gösterir.

- 🎯 **Altyazıları kendisi bulur:** Alan seçmen gerekmez.
- 📴 **İnternetsiz çalışır:** Yazı tanıma da çeviri de cihazın içinde yapılır. İnternet yalnızca dil paketini ilk seferde indirmek için gerekir.
- 🈶 **Japonca, Korece ve Çince oyunları da okur:** Latin alfabeli dillerin (İngilizce, İspanyolca, Fransızca, Almanca…) yanında.
- 🌍 **15 dile çeviri:** Türkçe, İngilizce, Almanca, Fransızca, İspanyolca, İtalyanca, Portekizce, Rusça, Felemenkçe, Lehçe, Ukraynaca, Japonca, Korece, Çince, Arapça.
- 📋 **İki mod:** Sadece altyazılar ya da menüler dahil ekrandaki bütün yazılar.
- 🎬 **Akıllı altyazı filtresi:** Ortalı, açık renkli ve kısa süre ekranda kalan yazıları altyazı sayar. Videodaki gazete, tabela, menü ya da kanal adı gibi yazıları çevirmez. Yatay ve dikey (Shorts, Reels, TikTok) videolarda çalışır.
- 👆 **Oyunu engellemez:** Çeviri katmanı dokunmaları alttaki oyuna geçirir.
- 🔋 **Pil dostu:** Ekran değişmediğinde okuma yapmaz.
- 🆓 **Ücretsiz, reklamsız, açık kaynak.**

## 🔒 Gizlilik

Telefonlar çok kişisel bilgiler barındırır. Bu yüzden Ekran Çevirmen gizliliği temel alarak tasarlandı:

- Ekran görüntüleri **hiçbir yere gönderilmez, kaydedilmez, saklanmaz.** Her kare okunur, çevrilir ve hemen silinir.
- Uygulama **galerine, kamerana, mikrofonuna, dosyalarına, kişilerine ya da mesajlarına erişmez.** Bu izinleri istemez.
- Ekran okuma yalnızca sen başlattığında çalışır. Açıkken Android bunu bildirimde gösterir, tek dokunuşla durdurulur.
- **Android 14 ve sonrasında** "Tek bir uygulama" seçeneğiyle sadece oyununu paylaşabilirsin. Bildirimlerin ve diğer uygulamaların uygulamaya hiç görünmez.
- Kodun tamamı açık: istediğin herkes inceleyebilir.

Ayrıntılar: [Gizlilik Politikası](PRIVACY.md)

## Neden çeviri orijinalin üstünde değil de hemen üstünde?

PC sürümünde çeviri orijinal altyazının üstüne oturup onu kapatır, çünkü Windows kendi penceremizi ekran görüntüsünden gizlememize izin verir. Android buna izin vermez: kutu orijinali kapatırsa, sonra gelen altyazı da kutunun altında kalır ve okunamaz. Bu yüzden Android'de çeviri, orijinal altyazının **hemen üstünde** gösterilir. Böylece ikisini birlikte görürsün.

## Kurulum

**Google Play:** Yakında.

**Test sürümü (APK):** [Releases](https://github.com/enginbicen/ekran-cevirmen-android/releases) sayfasından en son `.apk` dosyasını telefonuna indirip aç. "Bilinmeyen kaynaklardan yükleme" izni istenirse ver.

<details><summary>Alternatif: Actions üzerinden</summary>

1. [Actions](https://github.com/enginbicen/ekran-cevirmen-android/actions) sayfasında en son başarılı derlemeyi aç.
2. **Artifacts** bölümünden `ekran-cevirmen-test-apk` dosyasını indir ve zip'ten çıkar.
3. Telefonunda APK'yı aç.
</details>

## Kullanım

1. Oyunun dilini ve çevirmek istediğin dili seç.
2. **Çeviriyi başlat**'a bas ve istenen izinleri ver:
   - **Diğer uygulamaların üzerinde göster:** Çeviriyi oyunun üstünde göstermek için.
   - **Ekran paylaşımı:** Altyazıları okumak için. Mümkünse "Tek bir uygulama"yı seçip oyununu işaretle.
3. Oyununu ya da videonu aç. Çeviriler altyazıların hemen üstünde belirir.
4. Durdurmak için bildirimdeki **Durdur**'a bas.

## Bilinen sınırlamalar

- Android, güvenlik gereği ekran paylaşma iznini her oturumda yeniden ister.
- Netflix gibi korumalı uygulamalar ve ekran görüntüsünü engelleyen bazı oyunlar siyah görünür, okunamaz.
- Kiril alfabesi (Rusça vb.) ile yazılmış oyunlar henüz okunamaz. Rusçaya çeviri ise yapılabilir.
- "Sadece altyazılar" modu beyaz kutu üstüne siyah yazı biçimindeki altyazıları (bazı TikTok tarzları) ve tek kelimelik altyazıları çevirmez. Bunlar için "Bütün yazılar" modunu kullan.
- Makine çevirisi bazen isimleri ya da deyimleri yanlış çevirebilir.

## Geliştirme

Uygulama Kotlin ile yazıldı, Android 16'yı (API 36) hedefler ve Android 8.0'dan (API 26) itibaren çalışır. Yazı tanıma ve çeviri için Google [ML Kit](https://developers.google.com/ml-kit) kullanılır. Her push'ta [GitHub Actions](.github/workflows/android.yml) test APK'sını ve Play Store paketini (AAB) derler.

```
app/src/main/java/com/enginbicen/ekrancevirmen/
├── MainActivity.kt      Ayarlar, izin akışı, gizlilik açıklaması
├── CaptureService.kt    Ekran okuma, yazı tanıma, cihaz içi çeviri
├── AltyaziKatmani.kt    Çevirileri ekranda gösteren katman
└── Ayarlar.kt           Ayarlar ve desteklenen diller
```

## Özel Teşekkürler

- [Google ML Kit](https://developers.google.com/ml-kit): cihaz içi yazı tanıma ve çeviri
- [Android](https://developer.android.com) ve [Kotlin](https://kotlinlang.org)

## Lisans

[MIT Lisansı](LICENSE) · Copyright © 2026 **Engin BİÇEN** · [GitHub](https://github.com/enginbicen) · [LinkedIn](https://www.linkedin.com/in/enginbicen/)

---

## 🇬🇧 English

**Ekran Çevirmen for Android** reads foreign-language subtitles in mobile games and videos and translates them **on your device, offline**, showing the translation right above the original subtitle.

- Detects subtitles automatically, no region selection
- Text recognition and translation run on-device (internet only to download the language pack once)
- Reads Latin-script languages plus Japanese, Korean and Chinese; translates into 15 languages
- Subtitles-only or all-text mode; touch-through overlay; battery-friendly
- Free, no ads, open source

**Privacy first:** screen images are never sent, saved or stored. The app has no access to your gallery, camera, microphone, files, contacts or messages. On Android 14+ you can share a single app only. See the [Privacy Policy](PRIVACY.md).

**Why above, not on top of, the original?** Android does not let an app hide its own overlay from screen capture, so covering the original subtitle would also hide the next one from the app. The translation is therefore shown just above it.

**Install:** coming soon to Google Play. Test APKs: download the latest `.apk` from [Releases](https://github.com/enginbicen/ekran-cevirmen-android/releases).

Developed by **Engin BİÇEN** · [GitHub](https://github.com/enginbicen) · [LinkedIn](https://www.linkedin.com/in/enginbicen/) · [MIT License](LICENSE)
