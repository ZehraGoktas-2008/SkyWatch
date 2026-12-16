# SkyWatch

SkyWatch, Türkçe arayüzlü, Kotlin ve Jetpack Compose ile geliştirilmiş Android astronomi uygulamasıdır. Uygulama; gökyüzü olaylarını kaynak bilgileriyle sunmayı, astronomi konularını keşfetmeyi ve gözlem notlarını cihazda saklamayı amaçlar.

## Mevcut özellikler

- Ana sayfa, gökyüzü takvimi, keşif kataloğu, gözlem günlüğü ve ayarlar ekranları
- NASA tutulma takvimleri ve International Meteor Organization (IMO) meteor takvimi için kaynaklı olay deposu; çevrimdışı kullanım için Room önbelleği
- NASA, IAU ve SIMBAD kaynaklarına dayanan, kaynak bağlantıları içeren astronomi keşif kataloğu
- Room ile cihazda saklanan gözlem kayıtları
- DataStore tabanlı uygulama tercihleri ve konum izni akışı
- Compose, MVVM, StateFlow ve Navigation Compose

Ağ kaynakları erişilebilir olmadığında olay verisi alınamayabilir; daha önce önbelleğe alınmış veriler kullanılabilir. Uygulama, veri kaynağından doğrulanmayan olayları gerçekmiş gibi sunmamayı hedefler. Ayarlar ekranındaki bildirim tercihi, bildirim gönderim sistemi anlamına gelmez. Kimlik doğrulama, bulut eşitleme, kamera ekleri, bildirim gönderimi ve etkileşimli gökyüzü haritası bu sürümde yer almaz.

## Geliştirme ortamı

- Android Studio ve JDK 21 (Gradle daemon)
- Android SDK Platform 37
- Android emülatörü veya USB hata ayıklaması açık Android cihaz

## Çalıştırma

Projeyi Android Studio'da açıp Gradle eşitlemesini tamamlayın. Bir emülatör başlatın veya Android cihazınızı bağlayın ve `app` yapılandırmasını çalıştırın.

Windows komut satırından:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

APK yolu: `app/build/outputs/apk/debug/app-debug.apk`.

## Proje yapısı

- `app/src/main/java/com/skywatch/app/data`: Room, DataStore, konum ve olay/keşif depoları
- `app/src/main/java/com/skywatch/app/domain`: alan modelleri
- `app/src/main/java/com/skywatch/app/ui`: Compose ekranları, bileşenler, tema ve ViewModel'ler
- `app/src/main/java/com/skywatch/app/navigation`: uygulama gezinmesi
- `app/src/test` ve `app/src/androidTest`: birim ve enstrümantasyon testleri
- `gradle/libs.versions.toml`: sürüm kataloğu
