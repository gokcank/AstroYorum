# Changelog

All notable changes, patches, and new features in the AstroYorum project will be documented in this file.

*(AstroYorum projesindeki tüm önemli değişiklikler, yamalar ve yeni özellikler bu dosyada belgelenmektedir.)*

## [v1.1.4] - 2026-12-06

### 🇬🇧 English
#### ✨ Experience, Privacy & Stability
- **Ad-Free Transition:** Removed Google AdMob SDK and stripped all Advertising ID (`AD_ID` / `ACCESS_ADSERVICES_AD_ID`) permissions from the merged manifest; updated Privacy Policy and docs.
- **UI, Theme & Navigation Polish:** Added edge-to-edge system bar handling, removed portrait orientation lock for Android 16 / large-screen support while preserving tab/splash state across rotation, fixed light theme text, border, and accent contrast across screens, fixed Birth Chart back navigation and rendered zodiac symbols, planetary placements, and aspect lines on the chart wheel, synced Profile daily lucky values with live horoscope data, standardized Turkish Tarot spread wording, removed stale cards, wired remote maintenance/welcome config, and integrated Google Play In-App Review.
- **Reliable Morning Reminders:** Replaced `SCHEDULE_EXACT_ALARM` dependency with a 30-minute morning window (`09:00–09:30`) and automatic rescheduling across notifications, device reboots, and app updates.
- **Backend & Cron Resilience:** Added the missing remote config SQL migration, upgraded the horoscope generator Edge Function (retry logic, 16K completion token ceiling, 12-sign validation, duplicate-day skip), fixed client Edge Function headers/timeouts, and increased Supabase cron HTTP timeouts to 60s with a `00:15` retry backup.
- **Test & Build Hygiene:** Expanded unit and instrumented test coverage, added a debug-signing fallback for release builds, and fixed ProGuard rules.
- **Version Bump:** Promoted application version to `v1.1.4` (`versionCode 9`).

### 🇹🇷 Türkçe
#### ✨ Deneyim, Gizlilik ve Kararlılık
- **Reklamsız Dönem:** Google AdMob SDK'sı ve reklam kimliği (`AD_ID`) izinleri uygulamadan tamamen kaldırıldı; gizlilik politikası ve dokümanlar güncellendi.
- **Arayüz ve Tema İyileştirmeleri:** Uçtan uca (edge-to-edge) sistem çubuğu uyumu sağlandı, büyük ekran ve Android 16 uyumu için dikey ekran kilidi kaldırılıp döndürmede sekme/açılış durumu korundu, aydınlık tema metin/çerçeve kontrastı tüm ekranlarda güçlendirildi, Doğum Haritası geri dönüşü düzeltildi ve harita çemberine burç sembolleri, gezegen konumları ile açı çizgileri eklendi, Profil şans bilgileri günlük verilerle eşitlendi, Tarot mod adı Türkçeleştirildi, uzaktan bakım/karşılama mesajı ile Google Play uygulama içi puanlama entegre edildi.
- **Güvenilir Sabah Bildirimleri:** Hassas alarm izni gerektirmeden `09:00–09:30` penceresinde çalışan, tetiklendikten sonra ve cihaz yeniden başlatıldığında otomatik yenilenen bildirim akışı eklendi.
- **Sunucu ve Zamanlayıcı Dayanıklılığı:** Eksik yapılandırma veritabanı şema dosyası eklendi; burç üretim fonksiyonu tekrar deneme, geniş yanıt limiti, 12 burç kontrolü ve aynı gün tekrarını atlama özellikleriyle güncellendi; gece cron zaman aşımı 60 saniyeye çıkarılıp `00:15` yedek kontrol görevi eklendi.
- **Test ve Derleme Temizliği:** Birim ve emülatör testleri genişletildi, imza anahtarı olmadığında release derlemesi için debug imza yedeği eklendi ve ProGuard paket kuralları düzeltildi.
- **Sürüm Güncellemesi:** Uygulama sürümü `v1.1.4` (`versionCode 9`) seviyesine yükseltildi.

---

## [v1.1.3] - 2026-09-26

### 🇬🇧 English
#### 🌟 AI & Horoscope Experience
- **Structured 3-Paragraph Horoscopes:** Enforced 3 distinct astrological dimensions (`general`, `love`, `career`) generated via Groq Edge Function for rich, detailed, and comprehensive daily readings.
- **On-Demand Auto-Generation:** Integrated an automatic on-demand trigger to invoke the horoscope generation pipeline if the daily forecast is not yet present in the database.
- **Offline & Error Resilience:** Introduced transparent offline error feedback with an instant retry action button (`Tekrar Dene 🔄`), ensuring smooth recovery when connection is restored.
- **Version Bump:** Promoted application version to `v1.1.3` (`versionCode 8`).

### 🇹🇷 Türkçe
#### 🌟 Yapay Zeka ve Burç Deneyimi
- **3 Paragraflı Detaylı Burç Yorumları:** Günlük yorumlar Groq Edge Function üzerinden `genel`, `aşk` ve `kariyer` olmak üzere 3 zengin boyutta yapılandırılarak kapsamlı bir astroloji deneyimine dönüştürüldü.
- **İhtiyaç Anında Otomatik Üretim:** Günün yorumları henüz veritabanında oluşmamışsa arka planda üretim sürecini tetikleyen akıllı mekanizma entegre edildi.
- **Çevrimdışı ve Hata Dayanıklılığı:** İnternet kesintilerinde veya veri gecikmelerinde kullanıcıyı bilgilendiren şeffaf hata mesajı ve tek tıkla yenileme (`Tekrar Dene 🔄`) butonu eklendi.
- **Sürüm Güncellemesi:** Uygulama sürümü `v1.1.3` (`versionCode 8`) seviyesine yükseltildi.

---

## [v1.1.2] - 2026-08-25

### 🇬🇧 English
#### 🛠️ Infrastructure & Monetization
- **AdMob Monetization Activated:** Re-enabled AdMob Banner, Interstitial, and Rewarded ads with balanced frequency capping.
- **NDK Debug Symbols:** Added full NDK debug symbol mapping (`ndk.debugSymbolLevel = "FULL"`) for Play Console ANR and crash analysis.
- **Version Bump:** Promoted application version to `v1.1.2` (`versionCode 7`).

### 🇹🇷 Türkçe
#### 🛠️ Altyapı ve Gelir Modeli
- **AdMob Reklamları Aktif:** Banner, Geçiş ve Ödüllü video reklam akışı kullanıcı dostu sıklık oranlarıyla aktif edildi.
- **NDK Hata Ayıklama Sembolleri:** Play Console çökme ve ANR analizleri için tam NDK sembol yapılandırması (`ndk.debugSymbolLevel = "FULL"`) eklendi.
- **Sürüm Güncellemesi:** Uygulama sürümü `v1.1.2` (`versionCode 7`) seviyesine yükseltildi.

---

## [v1.1.1] - 2026-07-24

### 🇬🇧 English
#### 🛠️ Infrastructure & AI
- **AI Model Upgrade:** Migrated daily horoscope generation engine to **GPT OSS 120B** on Groq, significantly enhancing Turkish astrological vocabulary and literary depth.
- **Ad Management:** Integrated a master toggle to temporarily disable AdMob ad requests and ensure a smooth, uninterrupted user experience.
- **Version Bump:** Promoted application version to `v1.1.1` (`versionCode 6`).

### 🇹🇷 Türkçe
#### 🛠️ Altyapı ve Yapay Zeka
- **Yapay Zeka Modeli Yükseltmesi:** Günlük burç yorumu üretim motoru Groq üzerindeki **GPT OSS 120B** modeline taşındı; Türkçe astrolojik anlatım ve edebi zenginlik önemli ölçüde artırıldı.
- **Reklam Yönetimi:** Kesintisiz kullanıcı deneyimi için AdMob reklam isteklerini geçici olarak pasife alan merkezi şalter yapısı entegre edildi.
- **Sürüm Güncellemesi:** Uygulama sürümü `v1.1.1` (`versionCode 6`) seviyesine yükseltildi.

---

## [v1.1.0] - 2026-07-21

### 🇬🇧 English
#### ✨ Features
- **Daily Reminder Notifications:** Added daily horoscope reminder notifications scheduled for 09:00 AM (Android 13+ compliant).
- **In-App Update:** Integrated Play In-App Update API for seamless background updates.
- **In-App Review:** Integrated native Google Play review dialogs to let users easily rate the app.
- **Firebase Analytics:** Integrated screen view tracking and feature usage event logging.

### 🇹🇷 Türkçe
#### ✨ Yenilikler
- **Günlük Hatırlatma Bildirimleri:** Her sabah 09:00'da çalışan akıllı burç bildirim altyapısı eklendi (Android 13+ izin uyumlu).
- **Uygulama İçi Güncelleme:** Esnek güncelleme mekanizması (`AppUpdateManager`) entegre edildi.
- **Uygulama İçi Değerlendirme:** Google Play değerlendirme penceresi entegre edildi.
- **Firebase Analytics:** Ekran geçişleri ve özellik kullanımı event loglama altyapısı kuruldu.

---

## [v1.0.2] - 2026-07-05 (Closed Beta)

### 🇬🇧 English

#### ✨ Features & Visuals
- **Dark Mode Arrived:** You can now choose your preferred theme (Light/Dark/System) directly from the Profile tab.
- **Visual Upgrades:** Color palettes across all screens have been updated with premium and mystical tones.

#### ⚙️ Infrastructure
- **Supabase Migration:** The backend database and edge functions have been entirely migrated from Firebase to Supabase for improved performance and structure.

#### 🛠️ Fixes & Improvements
- **Text Visibility Fix:** Resolved the issue where text fields (like Name, Birthdate) were unreadable when switching to the dark theme.
### 🇹🇷 Türkçe

#### ✨ Yenilikler ve Görsellik
- **Karanlık Mod Eklendi:** Profilinizden temanızı (Açık/Koyu/Sistem) dilediğiniz gibi seçebilirsiniz.
- **Görsel Yenilikler:** Tüm ekranlardaki renk paletleri daha premium ve mistik tonlarla güncellendi.

#### ⚙️ Altyapı
- **Supabase Geçişi:** Daha iyi performans ve yapısal bütünlük için arka plan veritabanı ve Edge Function işlemleri Firebase'den tamamen Supabase'e taşındı.

#### 🛠️ İyileştirmeler ve Hata Düzeltmeleri
- **Metin Görünürlüğü Hatası:** Koyu temaya geçildiğinde metin kutularındaki yazıların okunmama sorunu tamamen çözüldü.

---

## [v1.0.1] - 2026-06-28 (Closed Beta)

### 🇬🇧 English

#### ✨ Features
- **Splash Screen:** A 2-second splash screen containing the logo and legal disclaimer has been added to the app startup.
- **Card Flip Animation:** Added a flip animation for an immersive experience in the Tarot tab; clicking on the cards flips them to reveal their meanings.
- **"Report Bug" Button:** Added a button in the Profile tab for users to quickly provide feedback (Email subject: "HATA BİLDİRİMİ").
- **Version Info & Disclaimer:** The current version info (`AstroYorum v1.0.1 (Internal Testing)`) and updated legal disclaimers were added to the bottom of the Profile screen.

#### 🛠️ Fixes & Improvements
- **Profile Editing System Revamped:** Users can now edit their data directly from the profile tab without resetting all app data and being redirected to the registration screen.
- **Onboarding Fix:** Fixed the bug where the birth year couldn't be selected on the initial registration screen.
- **UI Responsiveness:** Improved the responsiveness of the Profile and Onboarding screens; overflow issues on narrow-screen devices were fixed.
- **Dynamic Firebase Data:** Dynamic data (Astrological energies, Moon phases, etc.) is now configured to be fetched entirely from Firebase.
- **AdMob Production IDs:** AdMob ad IDs (App, Banner, Interstitial, Rewarded) were switched from Test IDs to real Production IDs.

---

### 🇹🇷 Türkçe

#### ✨ Yenilikler
- **Splash Ekranı:** Uygulama açılışına logo ve yasal uyarı içeren 2 saniyelik Splash Ekranı eklendi.
- **Kart Çevirme Animasyonu:** Tarot sekmesinde sürükleyici bir deneyim için animasyon eklendi; kartlara tıklandığında dönerek anlamlarını gösteriyor.
- **"Hata Bildir" Butonu:** Profil sekmesine kullanıcıların hızlı geri bildirim verebilmesi için bir buton eklendi.
- **Sürüm Bilgisi ve Yasal Uyarı:** Profil ekranının en altına mevcut sürüm bilgisi ve güncellenmiş yasal mevzuat uyarıları eklendi.

#### 🛠️ İyileştirmeler ve Hata Düzeltmeleri
- **Profil Düzenleme Sistemi Yenilendi:** Kullanıcıların bilgilerini güncellemek istediklerinde tüm uygulama verilerinin sıfırlanıp kayıt ekranına atılması engellendi; artık profil sekmesinden veriler doğrudan düzenlenebiliyor.
- **Kayıt (Onboarding) Düzeltmesi:** İlk kayıt ekranındaki doğum yılı seçememe hatası giderildi.
- **Arayüz Duyarlılığı:** Profil ve Kayıt ekranlarının duyarlılığı iyileştirildi, dar ekranlı cihazlarda taşmalar düzeltildi.
- **Dinamik Firebase Verileri:** Dinamik veriler tamamen Firebase üzerinden çekilecek şekilde yapılandırıldı.
- **AdMob Canlı Kimlikleri:** AdMob reklam kimlikleri Test ID'lerinden çıkartılarak gerçek Production ID'lerine çevrildi.

---

## [v1.0.0] - Initial Release (İlk Yayın)

### 🇬🇧 English

#### ✨ Features
- **Daily Horoscopes:** Gemini AI-powered, dynamic astrological readings tailored to the user's name, birth date, and location.
- **Tarot Reading:** A random 3-card spread reading system for Love, Career, and General categories.
- **Moon Phases:** A tracking module that shows the current phase of the moon and its astrological energy.
- **Vibecoder Design Language:** A modern UI design featuring a Dark Astro theme, glassmorphism effects, and smooth animations.
- **User Registration:** Offline profile management that stores the user's basic info locally via DataStore.

#### ⚙️ Infrastructure
- **Jetpack Compose:** Developed a fully declarative UI at the presentation layer.
- **MVVM Architecture:** Adopted Model-View-ViewModel architectural principles.
- **Firebase Cloud Functions:** AI logic was routed through a Node.js backend for security, rather than being called directly from the app.
- **Google AdMob:** Integrated Banner, Interstitial, and Rewarded ads.

---

### 🇹🇷 Türkçe

#### ✨ Yenilikler
- **Günlük Burç Yorumları:** Gemini AI destekli; kullanıcının ismine, doğum tarihine ve bulunduğu şehre özel, dinamik astrolojik yorumlar.
- **Tarot Okuması:** Aşk, Kariyer ve Genel kategorilerinde rastgele 3 kartlık okuma sistemi.
- **Ayın Evreleri:** O günkü Ay'ın şeklini ve enerjisini gösteren takip modülü.
- **Vibecoder Tasarım Dili:** Karanlık temalı, cam efektli ve pürüzsüz animasyonlara sahip modern arayüz tasarımı.
- **Kullanıcı Kaydı:** Kullanıcının temel bilgilerini cihazda tutan çevrimdışı profil yönetimi.

#### ⚙️ Altyapı
- **Jetpack Compose:** UI katmanında tamamen bildirimsel bir arayüz geliştirildi.
- **MVVM Mimarisi:** Mimari olarak MVVM prensipleri benimsendi.
- **Firebase Cloud Functions:** Yapay Zeka mantığı güvenliği sağlamak amacıyla arka plan sunucusu üzerinden geçecek şekilde tasarlandı.
- **Google AdMob:** Banner, Geçiş ve Ödüllü reklamlar entegre edildi.
