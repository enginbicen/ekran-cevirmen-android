# Google Play yayın rehberi

Bu belge, Ekran Çevirmen'i Google Play'e yüklerken Play Console'a girilecek her şeyi içerir.

## 1. Mağaza kaydı

### Türkçe (varsayılan dil: tr-TR)

**Uygulama adı** (en fazla 30 karakter):
```
Ekran Çevirmen: Oyun Altyazı
```

**Kısa açıklama** (en fazla 80 karakter):
```
Oyun ve videolardaki yabancı altyazıları cihazında, internetsiz Türkçeye çevir.
```

**Tam açıklama** (en fazla 4000 karakter):
```
Oynadığın oyunun ya da izlediğin videonun Türkçesi yok mu? Ekran Çevirmen, ekranının altında beliren yabancı dildeki altyazıları okur, telefonunun içinde Türkçeye çevirir ve çeviriyi orijinal altyazının hemen üstünde gösterir.

🎯 ALTYAZILARI KENDİSİ BULUR
Alan seçmen ya da ayar yapman gerekmez. Başlat'a bas, oyununu aç, o kadar.

📴 İNTERNETSİZ ÇALIŞIR
Yazı tanıma da çeviri de telefonunun içinde yapılır. İnternet yalnızca dil paketini ilk seferde indirmek için gerekir.

🈶 JAPONCA, KORECE VE ÇİNCE OYUNLARI DA OKUR
İngilizce, İspanyolca, Fransızca, Almanca, İtalyanca, Portekizce gibi Latin alfabeli dillerin yanında.

🌍 15 DİLE ÇEVİRİ
Türkçe, İngilizce, Almanca, Fransızca, İspanyolca, İtalyanca, Portekizce, Rusça, Felemenkçe, Lehçe, Ukraynaca, Japonca, Korece, Çince ve Arapça.

📋 İKİ MOD
Sadece altyazıları ya da menüler dahil ekrandaki bütün yazıları çevir.

👆 OYUNU ENGELLEMEZ
Çeviri katmanı dokunmalarını alttaki oyuna geçirir. Ekran değişmediğinde okuma yapmaz, pilini korur.

🔒 GİZLİLİĞİN ÖNCELİĞİMİZ
• Ekran görüntüleri hiçbir yere gönderilmez, kaydedilmez, saklanmaz. Her kare okunur ve hemen silinir.
• Uygulama galerine, kamerana, mikrofonuna, dosyalarına, kişilerine ya da mesajlarına erişmez.
• Ekran okuma yalnızca sen başlattığında çalışır ve tek dokunuşla durur.
• Android 14 ve sonrasında "Tek bir uygulama" seçeneğiyle sadece oyununu paylaşabilirsin.
• Kodun tamamı açık kaynak: github.com/enginbicen/ekran-cevirmen-android

🆓 Tamamen ücretsiz. Reklam yok, hesap yok, abonelik yok.

Not: Netflix gibi korumalı uygulamalar ve ekran görüntüsünü engelleyen bazı oyunlar okunamaz. Makine çevirisi bazen hatalı olabilir.

Geliştirici: Engin BİÇEN
```

### English (en-US)

**App name:**
```
Ekran Çevirmen: Game Subtitles
```

**Short description:**
```
Translate foreign subtitles in games and videos on-device, offline, instantly.
```

**Full description:**
```
Playing a game or watching a video that isn't available in your language? Ekran Çevirmen reads the foreign-language subtitles at the bottom of your screen, translates them on your phone and shows the translation right above the original subtitle.

🎯 FINDS SUBTITLES BY ITSELF
No regions to select, no setup. Press start, open your game, done.

📴 WORKS OFFLINE
Text recognition and translation run on your phone. The internet is only needed to download the language pack once.

🈶 READS JAPANESE, KOREAN AND CHINESE GAMES TOO
In addition to Latin-script languages such as English, Spanish, French, German, Italian and Portuguese.

🌍 TRANSLATES INTO 15 LANGUAGES
Turkish, English, German, French, Spanish, Italian, Portuguese, Russian, Dutch, Polish, Ukrainian, Japanese, Korean, Chinese and Arabic.

📋 TWO MODES
Translate subtitles only, or all text on screen including menus.

👆 DOESN'T GET IN YOUR WAY
The translation layer passes your touches through to the game. When the screen doesn't change, it doesn't re-read it, saving battery.

🔒 PRIVACY FIRST
• Screen images are never sent, saved or stored. Each frame is read and deleted immediately.
• The app has no access to your gallery, camera, microphone, files, contacts or messages.
• Screen reading only runs when you start it and stops with a single tap.
• On Android 14 and later, choose "A single app" to share only your game.
• Fully open source: github.com/enginbicen/ekran-cevirmen-android

🆓 Completely free. No ads, no account, no subscription.

Note: protected apps such as Netflix and some games that block screenshots cannot be read. Machine translation can sometimes be wrong.

Developer: Engin BİÇEN
```

### Görseller
| Öğe | Dosya |
|-----|-------|
| Uygulama simgesi (512×512) | `store/icon-512.png` |
| Öne çıkan görsel (1024×500), Türkçe | `store/feature-graphic-tr.png` |
| Öne çıkan görsel (1024×500), İngilizce | `store/feature-graphic-en.png` |
| Telefon ekran görüntüleri (en az 2) | Uygulamayı telefonda çalıştırıp alınmalı |

**Kategori:** Araçlar (Tools) · **Etiketler:** Çeviri, Oyun yardımcısı
**İletişim e-postası:** Play Console hesabındaki e-posta
**Gizlilik politikası URL'si:** `https://github.com/enginbicen/ekran-cevirmen-android/blob/main/PRIVACY.md`

## 2. Uygulama içeriği (App content) beyanları

### Ön plan servisi beyanı (Foreground service)
- **Tür:** Media projection
- **Açıklama (İngilizce girilmeli):**
```
The app translates foreign-language subtitles shown in other apps (games, videos). When the user taps "Start translating" and grants the system screen capture consent, a foreground service of type mediaProjection captures the screen, recognizes the subtitle text on-device with ML Kit and shows the translation in an overlay. The service runs only while the user keeps translation on, shows an ongoing notification with a Stop action, and stops immediately when the user stops it or revokes capture. Frames are processed in memory and never saved or transmitted.
```
- **Video bağlantısı:** Özelliği gösteren kısa bir ekran kaydı (YouTube, liste dışı) istenebilir.

### Veri güvenliği (Data safety)
Uygulamanın kendisi veri toplamaz. Google ML Kit'in gönderdiği tanılama verileri için ([kaynak](https://developers.google.com/ml-kit/android-data-disclosure)):
- **Veri toplanıyor mu?** Evet (ML Kit nedeniyle)
  - **Uygulama bilgileri ve performansı → Tanılama:** Toplanır, paylaşılmaz. Amaç: Analiz (uygulamanın işleyişi).
  - **Cihaz veya diğer kimlikler:** Toplanır, paylaşılmaz. Amaç: Analiz.
- **Aktarım sırasında şifreleniyor mu?** Evet (HTTPS)
- **Kullanıcı verilerin silinmesini isteyebilir mi?** Uygulama kullanıcı verisi saklamadığı için gerekmez.
- **Ekran içeriği / kişisel veri / fotoğraf:** Toplanmaz (cihazda işlenir, gönderilmez).

### Diğer
- **Reklam içeriyor mu?** Hayır
- **Hedef kitle:** 13 yaş ve üstü önerilir (oyuncular)
- **İçerik derecelendirmesi:** Anketi "Yardımcı program / araç" olarak doldur, şiddet vb. içerik yok.
- **Uygulamaya erişim:** Giriş gerekmez, tüm özellikler erişilebilir.

## 3. Yayın adımları

1. **Geliştirici hesabı:** play.google.com/console adresinde kişisel hesap aç (tek seferlik kayıt ücreti, kimlik doğrulaması).
2. **İmzalama:** Play App Signing'i kullan. AAB'yi bir *yükleme anahtarıyla* imzala. Anahtarı (`.jks`) ve şifresini güvenli bir yerde sakla, asla GitHub'a koyma. İmzalı AAB'yi GitHub Actions'ta üretmek için anahtar ve şifreler **depo gizli değişkenleri (Secrets)** olarak eklenmeli; bunu sen yapmalısın.
3. **Kapalı test:** 13 Kasım 2023'ten sonra açılan kişisel hesaplar, üretime çıkmadan önce **en az 12 test kullanıcısıyla, 14 gün kesintisiz** kapalı test yapmak zorunda. Arkadaşlarından, LinkedIn ağından ya da oyun topluluklarından test kullanıcısı topla.
4. **Üretim erişimi:** 14 gün dolunca Play Console'daki soruları yanıtlayıp üretim erişimi iste, sonra yayınla.
