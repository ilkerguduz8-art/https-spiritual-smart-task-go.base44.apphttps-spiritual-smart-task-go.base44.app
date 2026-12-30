# https-spiritual-smart-task-go.base44.apphttps-spiritual-smart-task-go.base44.app
# ShieldFive

Android için gizli 5 haneli PIN, yerel güvenlik taraması, erişilebilirlik izniyle seçili uygulama kilidi, iki yanlış denemeden sonra bekleme ve çevrimdışı oyun yardımcısı içeren Compose uygulaması.

## Özellikler

- 5 haneli PIN oluşturma, değiştirme ve uygulama kilitleme
- PIN alanları maskelenir; ilk kurulumda PIN iki kez doğrulanır
- Oyun ekranı ve seçili uygulamalar açılırken PIN ister; iki yanlış girişten sonra bir dakika bekletir
- İsteğe bağlı Erişilebilirlik hizmeti yalnızca öndeki uygulamanın adını alır, ekran içeriğini okuyamaz
- Kurulu üçüncü taraf uygulamaların hassas izinlerini kontrol eden yerel tarama
- Kilitlenecek uygulamaları seçme
- Üç haneli sayı oyunu ve internet kullanmayan temel oyun ipucu yardımcısı
- Google Play Protect ve Android Güvenlik ayarlarına bağlantı

## Android Studio

1. Depoyu Android Studio'da açın.
2. Gradle senkronizasyonu tamamlanınca uygulamayı çalıştırın.
3. Minimum Android sürümü 8.0 (API 26)'dır.

> Oyun yardımcısı sınırlı, çevrimdışı ipuçları verir; gerçek bir çevrimiçi yapay zekâ değildir. Tarama diğer uygulamaların özel dosyalarını inceleyemez ve tam antivirüs değildir. Uygulama kilidi için kullanıcı Erişilebilirlik hizmetini Android ayarlarından açmalıdır.