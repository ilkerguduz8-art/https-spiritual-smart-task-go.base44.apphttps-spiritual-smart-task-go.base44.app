# https-spiritual-smart-task-go.base44.apphttps-spiritual-smart-task-go.base44.app
# ShieldFive

Android için 5 haneli PIN, AI Guard X demo sohbeti, çevrimdışı dosya özeti, izin özeti ve araba oyunu içeren Compose uygulaması.

## Özellikler

- 5 haneli PIN oluşturma, değiştirme ve uygulama kilitleme
- PIN alanları maskelenir; ilk kurulumda PIN iki kez doğrulanır
- ShieldFive ekranları için PIN; iki yanlış girişten sonra bir dakika bekletir
- ShieldFive başka uygulamaları izlemez veya kilitlemez
- Telefon numarası, arama, SMS, rehber veya internet izni istemez
- Başlatıcıda görünen uygulamaların hassas izinlerini kontrol eden yerel tarama
- Hassas izin isteyen uygulamaların adlarını ve izinlerini gösterir
- Uygulama izinlerini veya Android güvenlik ayarlarını açmak için kısayollar
- Sınırlı, hazır yanıtlar veren çevrimdışı yardım (ChatGPT veya genel amaçlı yapay zekâ değildir)
- Seçilen dosyanın adını, boyutunu ve cihazda hesaplanan SHA-256 özetini gösterir
- Cihazda çalışan basit araba oyunu
- Koyu yeşil, modern güvenlik paneli

## Android Studio

1. Depoyu Android Studio'da açın.
2. Gradle senkronizasyonu tamamlanınca uygulamayı çalıştırın.
3. Minimum Android sürümü 8.0 (API 26)'dır; Android 16 (API 36) hedeflenir.

> İzin denetimi ve dosya özeti antivirüs taraması değildir; dosya özeti zararlı yazılım tespit etmez. Seçilen dosya SHA-256 hesaplamak için cihazda okunur, ShieldFive tarafından saklanmaz veya sunucuya gönderilmez. ShieldFive başka uygulamaları kilitlemez veya izlemez.

## Google Play hazırlığı

İmzalı AAB ve Console kontrol listesi için [`docs/PLAY_STORE_RELEASE.md`](docs/PLAY_STORE_RELEASE.md) dosyasına bakın. Gizlilik politikası [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) dosyasındadır. Yayın için Play Console hesabı ve kullanıcıya ait gizli yükleme anahtarı gerekir.