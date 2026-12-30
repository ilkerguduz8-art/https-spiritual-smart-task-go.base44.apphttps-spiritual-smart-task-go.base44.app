# Google Play yayını

ShieldFive, Android App Bundle (AAB) üretmek üzere ayarlandı. Yayın için geliştirici hesabı sahibinin Play Console doğrulamasını, beyanları ve gönderimi kendisinin tamamlaması gerekir.

## Yükleme anahtarı

Güvendiğin bir bilgisayarda ayrı bir yükleme anahtarı oluşturup güvenli biçimde yedekle. Anahtar dosyasını veya parolalarını bu depoya ekleme. GitHub Actions kullanacaksan depoda şu Actions secret değerlerini ayarla:

- `SHIELDFIVE_UPLOAD_KEYSTORE_BASE64`: base64-encoded upload keystore
- `SHIELDFIVE_UPLOAD_STORE_PASSWORD`: keystore password
- `SHIELDFIVE_UPLOAD_KEY_ALIAS`: key alias
- `SHIELDFIVE_UPLOAD_KEY_PASSWORD`: key password

Yalnızca release derlemesi bu değerleri kullanır. Actions içinden **Build signed Play Store bundle** iş akışını çalıştır veya bir sürüm etiketi gönder; `app-release.aab` dosyasını iş akışı artifact'inden indir. Bu, yayımlanmış bir sürüm değildir; imzalı AAB 30 gün tutulur.

## Play Console kontrol listesi

Göndermeden önce Play Console'un güncel koşullarını kontrol et ve formları uygulamanın gerçek davranışına göre doldur:

- `PRIVACY_POLICY.md` dosyasını herkese açık, kalıcı bir HTTPS adresinde yayımla ve adresini Play Console'a gir.
- Uygulama Android 16 / API 36'yı hedefler; yeni Play Console gereksinimlerini gönderim gününde yeniden kontrol et.
- Erişilebilirlik hizmetini beyan et. Uygulama içindeki açıklama ve Console beyanında, hizmetin yalnızca kullanıcının seçtiği uygulamalarda PIN katmanı göstermek için öndeki uygulamanın kimliğini kullandığını belirt. Pencere içeriği okunmaz ve kullanım olayları gönderilmez. İznin kabul edilip edilmeyeceğine Google karar verir; onay garanti değildir.
- Paket görünürlüğü ve uygulama erişimi beyanlarını kontrol et. Uygulama `QUERY_ALL_PACKAGES` yerine başlatıcı uygulamalarını sorgular.
- Data safety, içerik derecelendirmesi, hedef kitle, uygulama erişimi ve mağaza sayfası formlarını güncel politikalara göre tamamla.
- Daha geniş yayından önce imzalı paketi Play'in dahili test kanalında tabletinde kurup dene.

Yerel izin denetleyicisi zararlı yazılım tarayıcısı değildir; çevrimdışı asistan da üretken yapay zekâ hizmeti değildir. Mağaza sayfasında özellikleri olduğundan güçlü gösterme.
