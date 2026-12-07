# Güvenlik Tarayıcı (Masaüstü)

APK Güvenlik Tarayıcı Android uygulamasının Windows masaüstü sürümü. Kendi derlediğin
APK/AAB dosyalarını analiz eder; reklam/analitik SDK'ları, hassas izinleri ve
imza/debuggable/backup bayraklarını tespit edip bir güvenlik verdiği (GÜVENLİ / DİKKAT /
TEHLİKELİ) ve sağlamlaştırma önerileri sunar.

Bu uygulama **salt okunur bir analiz aracıdır**: hiçbir APK/AAB dosyasını değiştirmez,
korumalarını kırmaz veya kaldırmaz.

Android sürümü: [Guvenlik-Tarayici](https://github.com/mitturkeyhack/Guvenlik-Tarayici)

## Özellikler

- APK veya AAB dosyasını seçip tarama (Malzeme taraması, izin kontrolü, reklam SDK analizi,
  imza/bütünlük kontrolü)
- 13 bilinen reklam/analitik SDK'sının statik tespiti (AdMob, Meta Audience Network, Unity Ads,
  AppLovin, MoPub, ironSource, Chartboost, Vungle, AdColony, StartApp, InMobi, Firebase
  Analytics, Firebase Crashlytics)
- ~19 bilinen tehlikeli Android izninin açıklamalı listesi + bilinmeyen izinler için otomatik
  sınıflandırma
- Son 50 taramanın yerel geçmişi (`~/.guvenlik-tarayici/history.json`)
- Detaylı rapor ekranı: tespit edilen SDK'lar, hassas izinler, sağlamlaştırma önerileri

## Teknoloji

- Kotlin 2.0.21 + Compose Multiplatform for Desktop (JVM)
- [`net.dongliu:apk-parser`](https://github.com/hsiafan/apk-parser) ile Android bağımlılığı
  olmadan manifest ayrıştırma
- `kotlinx.serialization` ile JSON tabanlı yerel geçmiş
- Kotlin Coroutines

## Geliştirme

```bash
./gradlew test                     # Birim testleri çalıştır
./gradlew run                       # Uygulamayı çalıştır
./gradlew createDistributable       # Dağıtılabilir uygulama klasörü oluştur
./gradlew createReleaseDistributable  # Yayın (release) sürümü oluştur
```

## AAB desteği hakkında not

`net.dongliu:apk-parser` kütüphanesi AAB (Android App Bundle) formatının protobuf tabanlı
manifest yapısını okuyamadığı için, `.aab` dosyalarında manifest/izin bilgisi sınırlıdır.
Bu durumlarda yalnızca imza ve reklam SDK kontrolü yapılabilir; uygulama arayüzünde bu durum
açıkça belirtilir. Android sürümünde de aynı sınırlama geçerlidir.

## Lisans / Kullanım amacı

Bu araç yalnızca kendi uygulamalarını analiz etmek isteyen geliştiriciler için tasarlanmıştır.
