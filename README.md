# https-spiritual-smart-task-go.base44.apphttps-spiritual-smart-task-go.base44.app
# ShieldFive

Android için gizli 5 haneli PIN, yerel izin kontrolü ve çevrimdışı asistan içeren Compose uygulaması.

## Özellikler

- 5 haneli PIN oluşturma, değiştirme ve uygulama kilitleme
- PIN alanları maskelenir; ilk kurulumda PIN iki kez doğrulanır
- Uygulama ve asistan ekranı PIN ister; iki yanlış girişten sonra bir dakika bekletir
- PIN yalnızca ShieldFive'ı korur; diğer uygulamaları kilitlemez
- Telefon numarası, arama, SMS, rehber veya internet izni istemez
- Başlatıcıda görünen uygulamaların hassas izinlerini kontrol eden yerel tarama
- Üç haneli sayı oyunu ve internet kullanmayan temel oyun ipucu yardımcısı
- Google Play Protect ve Android Güvenlik ayarlarına bağlantı

## Android Studio

1. Depoyu Android Studio'da açın.
2. Gradle senkronizasyonu tamamlanınca uygulamayı çalıştırın.
3. Minimum Android sürümü 8.0 (API 26)'dır; Android 16 (API 36) hedeflenir.

> Oyun yardımcısı sınırlı, çevrimdışı ipuçları verir; gerçek bir çevrimiçi yapay zekâ değildir. Tarama uygulama izinlerine bakar; özel dosyaları inceleyemez ve antivirüs değildir.

## Google Play hazırlığı

İmzalı AAB ve Console kontrol listesi için [`docs/PLAY_STORE_RELEASE.md`](docs/PLAY_STORE_RELEASE.md) dosyasına bakın. Gizlilik politikası [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) dosyasındadır. Yayın için Play Console hesabı ve kullanıcıya ait gizli yükleme anahtarı gerekir.