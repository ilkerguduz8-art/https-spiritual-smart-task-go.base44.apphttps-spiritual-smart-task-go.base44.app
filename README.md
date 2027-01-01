# https-spiritual-smart-task-go.base44.apphttps-spiritual-smart-task-go.base44.app
# ShieldFive

Android için 5 haneli PIN, isteğe bağlı seçili uygulama kilidi, çevrimdışı yardım ve araba oyunu içeren Compose uygulaması.

## Özellikler

- 5 haneli PIN oluşturma, değiştirme ve uygulama kilitleme
- PIN alanları maskelenir; ilk kurulumda PIN iki kez doğrulanır
- ShieldFive ve kullanıcının seçtiği uygulamalar için PIN; iki yanlış girişten sonra bir dakika bekletir
- Seçili uygulama kilidi için kullanıcının Android Erişilebilirlik ayarından ayrıca özel erişim vermesi gerekir
- Telefon numarası, arama, SMS, rehber veya internet izni istemez
- Kilit hizmeti yalnızca seçilen uygulamanın açılma olayını izler; ekran içeriğini veya tuş girişlerini okumaz
- Başlatıcıda görünen uygulamaların hassas izinlerini kontrol eden yerel tarama
- Hassas izin isteyen uygulamaların adlarını ve izinlerini gösterir
- Uygulama izinlerini veya Android güvenlik ayarlarını açmak için kısayollar
- Sınırlı, hazır yanıtlar veren çevrimdışı yardım (ChatGPT veya genel amaçlı yapay zekâ değildir)
- Cihazda çalışan basit araba oyunu
- Koyu yeşil, modern güvenlik paneli

## Android Studio

1. Depoyu Android Studio'da açın.
2. Gradle senkronizasyonu tamamlanınca uygulamayı çalıştırın.
3. Minimum Android sürümü 8.0 (API 26)'dır; Android 16 (API 36) hedeflenir.

> İzin denetimi uygulamaların bildirdiği izinleri listeler; özel dosyaları inceleyemez ve antivirüs değildir. Uygulama kilidi Android özel erişimine bağlıdır; ayarlardan kapatılabilir ve cihazı tam koruma altına almaz.

## Google Play hazırlığı

İmzalı AAB ve Console kontrol listesi için [`docs/PLAY_STORE_RELEASE.md`](docs/PLAY_STORE_RELEASE.md) dosyasına bakın. Gizlilik politikası [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) dosyasındadır. Yayın için Play Console hesabı ve kullanıcıya ait gizli yükleme anahtarı gerekir.