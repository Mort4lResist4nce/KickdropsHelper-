# Kick Drops Yardımcısı (Android) v3.41

Kick yayınını telefonda **arka planda, ekran kapalıyken** açık tutan ve Drop için izlemeye devam eden bir Android uygulaması.
Redmi 10C / Android 13 için hazırlandı. Resmi Kick uygulaması değildir.

## Nasıl çalışır

- **Ön plan servisi** (kalıcı bildirim + wake lock + Wi-Fi lock) uygulamayı canlı tutar.
- Kick yayını gerçek bir WebView'de oynatılır: **sessiz**, ekranda görünmez (2×2 px), en düşük kaliteye ayarlanmaya çalışılır. Telefonu normal kullanabilirsin.
- Oynatıcı her 5 saniyede doğrulanır (video gerçekten ilerliyor mu, gerçek çözünürlük ne). Takılırsa yayın yeniden yüklenir; ağ giderse geri gelince devam eder; yayın kapanırsa listedeki sıradaki yayına geçer; hepsi başarısız olursa **bildirimle durur**.
- **Sahte izleme olayı, sahte istek veya ödül API'sine müdahale yoktur.** Uygulama yalnızca yayını gerçekten oynatır.

## Uygulama içinden yönetim (v2.2)

Kick'e yalnızca **bir kez giriş** için girersin; gerisi uygulamanın içinde:

- **Farm:** Başlat/Durdur, izlenen yayın, **yalnızca ilerlemesi %1 ve üzeri olan aktif kampanyalar** (%0 olanlar yalnızca Drops'ta), yayın sırası. Çalışırken yayın ekleyip silebilir, sırayı değiştirebilirsin.
- **Drops:** Kick'ten gelen kampanyalar (**Aktif / Tamamlanan / Hepsi**), ödüller ve ilerleme çubukları. Yalnızca **Emote ve Badge** ödülleri (orijinal görselleriyle) gösterilir, oyun içi itemler gizlenir. Her kampanya tek kategoridedir: Aktif / Tamamlanan (süresi dolan veya tüm ödülleri %100) ve henüz başlamamış kampanyalar yalnızca Hepsi'nde görünür. **Canlı yayın bul** kategori sayfasından yayın listeler, **＋ Ekle** ile sıraya alırsın.
- **Ayarlar:** Hesap (girişliyse kullanıcı adı ve Çıkış yap, değilse Giriş yap), kurulum adımları (pil optimizasyonu ve bildirim izni sistemden otomatik okunur, tamamlanınca yeşil tik ve "Tamamlandı"; diğer adımlar "Yaptım" ile işaretlenir ve saklanır), genel ayarlar (yayın değişince bildirim, çevrimdışı yayını yeniden deneme süresi, kampanya verisi yenileme sıklığı), MIUI pil ayarları, sandık/ödül tanılama günlüğü.

**Otomatik sıradaki kanala geçiş:** Yayın bitince (veya çevrimdışı olunca) uygulama ~20 sn içinde sıradaki yayına geçer. Çevrimdışı bulunan yayın (varsayılan) 10 dk atlanır, sonra yeniden denenir. Hepsi başarısız olursa bildirimle durur.

## İlerleme doğrulaması (dürüst sınırlar)

| Gösterilen | Anlamı |
|---|---|
| Oynatıcı doğrulamalı süre | Oynatıcının gerçekten ilerlediği saniyeler. **Kick'in onayladığı Drop süresi değildir.** |
| Kick'ten ilerleme | Kick'in kendi sunucusundan, senin oturumunla çekilen yanıt. Okunamazsa sebep yazılır, tahmin gösterilmez. Ham yanıt da görülebilir. |

Kick'in Drop uç noktaları resmi olarak belgelenmiş değildir; alan adları değişirse "Kick'ten ilerleme" okunamayabilir. Bu durumda Drops sekmesindeki "Ham yanıt"ı kopyalayıp bildir, ya da resmî sayfadan kontrol et.

## Kurulum (APK)

1. GitHub'da bu reponun **Releases** sayfasını aç, en son `KickDropsHelper.apk` dosyasını telefondan indir.
   (Alternatif: **Actions → Build Android APK → son çalışma → Artifacts**.)
2. APK'ya dokun → "Bilinmeyen kaynaklardan kuruluma izin ver" → Kur.
3. Uygulamayı aç, bildirim iznini ver.
4. **Kick'i aç / giriş yap** → e-posta ile giriş yap (Google/Apple girişi uygulama içi tarayıcıda engellenebilir).
5. Bir yayın ekle: **Kick'te yayın seç** / **Drop kampanyalarını gör** → yayına gir → **＋ Bu yayını ekle**. Ya da kullanıcı adını elle yaz.
6. **Başlat**. Uygulamadan çıkabilir, ekranı kapatabilirsin.

APK her `main` push'unda GitHub Actions ile otomatik derlenir. Aynı sabit imza kullanıldığı için yeni sürüm eskisinin **üstüne** kurulur, oturumun silinmez.

## Ekran kapalıyken çalışması için (MIUI)

1. Uygulama içinden **Pil optimizasyonunu kapat**.
2. Ayarlar → Uygulamalar → Kick Drops Yardımcısı → **Pil tasarrufu → Kısıtlama yok**.
3. **Otomatik başlatma** açık.
4. Son uygulamalar ekranında uygulamanın kartını aşağı çekip **kilitle**.
5. "Arka plan izleme" bildirimini kapatma.

## Derleme (kendin)

**Android Studio:** klasörü aç → Gradle sync → **Build → Build APK(s)**. (JDK 17, Android SDK 35)

**Komut satırı:** JDK 17 + Android SDK + Gradle 8.9 ile
```
gradle assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`

Sabit imza anahtarını kullanmak istersen: `base64 -d app/kdh.keystore.b64 > app/kdh.keystore` (yoksa varsayılan debug anahtarı kullanılır).

> `app/kdh.keystore.b64` herkese açık repoda duran, yalnızca bu kişisel yan-yükleme için üretilmiş bir anahtardır; Play Store imzası değildir.

## Dosyalar

- `WatchService.java` — ön plan servisi, kilitler, bekçi (takılma/çevrimdışı/ağ kurtarma), bildirimler
- `KickWeb.java` — kalıcı Kick WebView (oturum + oynatma)
- `assets/inject.js` — oynatıcı kontrolü, doğrulama raporu, Kick'ten ilerleme isteği, tanılama günlüğü
- `assets/scrape.js` — kategori sayfasından canlı yayın listesi
- `assets/panel.html` — Türkçe arayüz (siyah/yeşil)
- `MainActivity.java`, `Store.java`, `State.java`

## Arayüz sesleri (v3.0)

Kısa, düşük seviyeli sesler (tıklama, sekme geçişi, işlem tamamlama, yayın değişimi). Ayarlar → Genel ayarlar → **Arayüz sesleri** ile açılıp kapanır, tercih saklanır. Sesler uygulama içinde üretilir, dosya yoktur. Android bildirim sesi sistem ayarlarından yönetilir.

## Hata günlüğü (v3.2)

Çökme, WebView/oynatıcı çökmesi, Drops ağ hataları, sayfa hataları ve bekçi olayları otomatik olarak uygulama içi `kdh-log.txt` dosyasına yazılır (en fazla ~200 KB). **Ayarlar → Hata günlüğü**: Yenile / Kopyala / **İndirilenlere kaydet** (`KickDrops-log.txt`) / Temizle.

**Kalan süre:** yalnızca Kick'in verdiği gereksinim ve ilerlemeden hesaplanır; bilinmiyorsa "Kick bildirmiyor" yazılır. Birim açıkça belirtilmemişse (yalnızca `required_units`) ve kampanya ilerlemesiyle doğrulanamıyorsa satırda "(birim dakika varsayıldı)" notu görünür.

## Kalite (v3.3)

Farm çalışırken her oynatıcı oturumunda (her yayın/yeniden yükleme) Kick'in ana HLS listesi indirilip yalnızca **en düşük çözünürlüklü** seçenek bırakılır (160p, yoksa en düşük). Kick'in menüsüne tıklamaya bağlı değildir. Menü yöntemi yedek olarak kalır. Seçilen kalite Farm ekranındaki çözünürlük satırında görünür. `WatchService` bekçi adımı artık beklenmeyen bir hatada uygulamayı çökertmez; hata günlüğe yazılıp bekçi sürer.

## Akıcılık (v3.4)

Dokunma gecikmesine karşı: ses artık dokunmanın görsel tepkisinden sonra çalınır (ses bağlamı boştayken oluşturulur); butonlara `touch-action: manipulation`; oturum denetimi (çerez) 5 sn önbelleğe alınır. Kick sayfası panelle aynı WebView sürecini paylaştığından, Farm sırasında Kick sayfasında resimler, analitik/çerez-onay betikleri ve CSS animasyonları kapatılır (yalnızca izleme sırasında; giriş/gezinme etkilenmez).

## Ödül görselleri (v3.5)

Her Emote/Badge için görsel, ödülün kendi nesnesinden (iç içe alanlar ve dizi/boyut seçenekleri dahil) en yüksek kaliteli sürüm seçilerek alınır; kategori/oyun görselleri ödüle karıştırılmaz. Küçük boyut parametreleri büyütülür. Görsel yoksa ya da yüklenemezse harf yerine Emote/Badge'e uygun varsayılan simge gösterilir.

## Ekran kapalı / AFK kararlılığı (v3.6)

Ekran kapalıyken kısa ağ kesintisi ya da oynatıcı hatası ("Internet Connection Problem") yayını yanlışlıkla "bitti/çevrimdışı" sayıp durdurabiliyordu. Nedenler ve düzeltmeler:
- Çevrimdışı tespiti tüm sayfa metninde "offline" arıyordu (kenar çubuğundaki "Offline" etiketleri dahil). Artık yalnızca ana alandaki "… is offline" metni ve `navigator.onLine` doğruyken sayılır.
- Tek bir çevrimdışı sinyali artık yayını geçmez/durdurmaz: önce yeniden yüklenir, ancak ikinci doğrulamada sıradakine geçilir.
- Sistem ağın olmadığını bildirirken (veya ağ yeni döndüğünde 30 sn) hata sayaçları işlemez; ağ dönünce yayın otomatik yeniden yüklenir. Ağ durumu her turda sistemden de okunur. Ağ olayları hata günlüğüne yazılır.

**Drops filtresi (v3.6):** "Tamamlanan" yalnızca tüm ödülleri %100 olan kampanyaları gösterir; süresi dolup %100 olmayanlar yalnızca "Hepsi"nde ("Bitti") görünür.

## Dil desteği (v3.7)

Ayarlar → Genel ayarlar → **Dil**: Türkçe, English, Azərbaycanca, Русский, Español, Deutsch, العربية. Seçim anında uygulanır (panel metinleri, durum satırı, kampanya kartları, tarih/saat biçimi; Arapçada sağdan sola), kaydedilir ve uygulama yeniden açılınca korunur. Bildirimler, bildirim kanalı adları, "Durdur" eylemi, tarayıcı çubuğu düğmeleri ve toast mesajları da seçili dilde gösterilir.

Tüm metinler tek kaynaktan gelir: `tools/gen_i18n.py` → `app/src/main/assets/i18n.js` (panel ve Java aynı dosyayı okur). Üretici, her anahtarın 7 dilde dolu ve yer tutucularının (`{0}`…) uyumlu olduğunu doğrular. Yeni metin eklemek için `k(...)` satırı ekleyip `python3 tools/gen_i18n.py app/src/main/assets/i18n.js` çalıştır. Uygulama adı (başlatıcıdaki etiket) çeviri dışıdır.

## Gece AFK düzeltmesi (v3.8)

Loglardaki RENDER-GONE / ERR_INTERNET_DISCONNECTED / Failed to fetch / takıldı zincirine karşı:
- Kick WebView'inin render süreci artık `RENDERER_PRIORITY_IMPORTANT` (arka planda düşmez, ekran kapalıyken sistem tarafından öldürülme riski azalır).
- Render süreci ölürse WebView 1,5 sn sonra yeniden kurulup yayın yüklenir; 10 dk içinde 4. çöküşten sonra 60 sn beklenir (döngü yok).
- Yayın sayfası ağ hatasıyla yüklenemezse 5/10/20/40/60 sn aralıklarla (üst sınır 60 sn) yeniden denenir; oynatıcı ilerleyince sayaç sıfırlanır.
- Ağ yokken Drops isteği atılmaz; ağ dönünce (5 sn sonra) bir kez yeniden denenir.
- Wake/Wi-Fi kilitleri her dakika kontrol edilip düşmüşse yeniden alınır.

## Kanal bulucu: yalnızca kampanyaya katılan kanallar (v3.9)

Kampanya Kick'ten katılımcı kanal listesi veriyorsa ("Canlı yayın bul" artık) yalnızca bu kanalları listeler; kategori taramasında canlı çıkanlar üstte "Canlı" etiketiyle, diğerleri "Canlı durumu doğrulanamadı" ile gösterilir (çevrimdışı kanalı farm otomatik atlar). Kampanya liste vermiyorsa (her kanalda geçerli) eski kategori taraması aynen çalışır.

## Servis artık kendi kendine durmuyor (v3.10)

Gece logunda servis, tek yayın kalınca (yayıncı yayını bitirince) "tüm yayınlar denendi" diyerek kendini kapatıyordu. Artık tüm yayınlar denendiğinde servis **durmaz**: tek bir bildirim gösterir ("Yayınlar bekleniyor"), 5 dakika bekler ve yayınları sırayla yeniden dener; yayın dönünce farm kendiliğinden devam eder. Yalnızca sen "Durdur"a basınca durur. Hata günlüğünde `WATCH-WAIT` satırı görünür.

## Yalnızca rozet (v3.11)

Drops ve Farm artık yalnızca **Badge (rozet)** ödüllerini gösterir; Emote ödülleri listelenmez. Yalnızca Emote içeren kampanyalar tamamen gizlenir; karışık kampanyalarda sadece rozet ödülü görünür.

## Açılışta donma düzeltmesi (v3.12)

Uygulama açılırken yaşanan anlık donma azaltıldı: çeviri sözlüğü artık tamamı yerine yalnızca seçili dil için, arka planda ayrıştırılıyor; alt çubuk metinleri arka planda hazırlanıyor; panelin ilk ağır çizimleri (kampanya kartları, kurulum) ilk ekran çizildikten sonra yapılıyor. Davranış ve tasarım değişmedi.

## Sekme geçişinde donma düzeltmesi (v3.13)

Panel, Farm/Drops sekmesi açılırken veri 2 dakikadan eskiyse gizli Kick WebView'ine kick.com ana sayfasını yükletiyordu; bu ağır sayfa panelle aynı WebView işlemini kullandığı için yüklenirken panel dokunuşlara yanıt vermiyordu. Artık otomatik Kick isteği yalnızca hiç veri alınmadıysa yapılır. Sonrası "Kick'ten yenile" düğmesi ve Farm çalışırken servisin 5 dakikalık yenilemesiyle sürer.

## Görünüm güncellemesi (v3.14)

- **İlerleme halkası:** rozet görselinin etrafında Kick'ten gelen gerçek yüzdeyi gösteren halka (yumuşak dolma animasyonuyla). Yüzde yazısı ve kalan süre aynen duruyor.
- **Tamamlanma animasyonu:** uygulama açıkken bir rozet %100'e ulaşınca halka dalgası, karttan geçen ışık süpürmesi ve alttan kayan cam efektli bir "Rozet tamamlandı" bildirimi (konfeti yok). "Animasyonları azalt" ayarı açıksa animasyonlar kapanır.
- **Rozet koleksiyonu:** Drops sekmesinin altında, Kick'in ilerleme verisinde "alınmış" görünen rozetlerin galerisi.
- **Vurgu rengi:** Ayarlar → Genel'den yeşil / mor / mavi / turuncu.

## Rozet detayı, canlı özet, geçiş animasyonları (v3.15)

- **Rozet detayı:** Drops/Farm'daki bir rozete ya da koleksiyondaki rozete dokununca alttan açılan bir sayfa: büyük halka, kampanya, kategori, bitiş tarihi, birim sayıları, kalan süre ve "Canlı yayın bul" düğmesi. Veriler yalnızca Kick'ten gelenlerdir.
- **Farm canlı özeti:** Farm çalışırken sekmenin üstünde izlenen kanal (baş harfli avatar, izleme sırasında nabız efekti), doğrulanmış süre ve ilerlemesi en yüksek rozetin halkası. Kanal avatarı için doğrulanmış bir veri kaynağı olmadığından baş harf kullanılır.
- **Geçiş animasyonları:** Sekme geçişinde yumuşak kayma ve kartların sırayla belirmesi. "Animasyonları azalt" açıksa kapanır.

## Bildirimde en yakın rozet (v3.16)

Farm çalışırken kalıcı bildirimde kanal adı ve doğrulanmış süreye ek olarak, Kick'in ilerleme verisine göre ilerlemesi en yüksek henüz bitmemiş rozetin adı ve yüzdesi görünür (genişletilmiş bildirimde ayrı satır). Yüzde yalnızca Kick'in verdiği değerdir, tahmin değildir; veri her yenilemede güncellenir.

## Hata düzeltmeleri (v3.17)

- Geri tuşu artık açık rozet detay sayfasını önce kapatır (eskiden uygulamayı arka plana atıyordu).
- Farm canlı özetindeki durum yazısı ("izleniyor / çevrimdışı / duraklatıldı") durum değişince anında güncellenir.
- Canlı özetteki rozet satırı dokunulabilir görünür.

## Rozet detayında tarihler (v3.18)

Rozet detay sayfası artık Kick'in kendi kampanya verisinden başlangıç (yoksa kampanyanın oluşturulma) ve bitiş tarihini saatiyle, cihaz saat dilimine göre gösterir. Rozet alınmışsa alınma zamanı: Kick ödül verisinde alınma zamanı alanı varsa o, yoksa yalnızca uygulamanın %100'e ulaştığını tespit ettiği zaman ("uygulama tespit etti" notuyla); hiçbiri yoksa "Kick bu saati vermiyor" yazar. Hiçbir tarih tahmin edilmez.

## Açılış animasyonu (v3.19)

Uygulama her açıldığında yaklaşık 1,9 sn'lik kısa bir açılış: logo etrafında çizilen halka, logoya süpürülen ışık, yumuşak parlama, başlık ve ince yükleme çizgisi; ardından yumuşakça panele geçiş. Panel arkada aynı anda hazırlandığı için bekletmez; dokunarak hemen geçilebilir. Seçili vurgu rengini kullanır, çeviri 7 dilde çalışır, "animasyonları kaldır" açıksa gösterilmez.

## Uygulama logosu her yerde (v3.20)

Panel başlığındaki ve açılış animasyonundaki düz "K" harfi, uygulamanın kendi logosuyla (taçlı K + televizyon) değiştirildi. Bildirim çubuğu ikonu da aynı logonun tek renkli silüeti oldu (Android bildirim ikonları tek renk olmak zorundadır). Başlatıcı ikonu zaten bu logoydu.

## Bildirimler, tema, haftalık grafik (v3.21)

- **Rozet bildirimleri:** Farm servisi çalışırken Kick'in kampanya/ilerleme verisi her yenilendiğinde karşılaştırılır; yeni bir rozet kampanyası eklenirse ya da izlediğin bir rozet %100'e ulaşırsa bildirim gelir (Ayarlar'dan kapatılabilir). İlk çalıştırmada mevcut kampanyalar sessizce kaydedilir, bildirim yağmuru olmaz. Kick'e ek istek gönderilmez; yalnızca zaten çekilen veri karşılaştırılır. Farm kapalıyken veri çekilmediği için bildirim de gelmez.
- **Hepsini ekle:** Canlı yayın bulucuda sıraya eklenmemiş birden fazla yayın varsa tek dokunuşla hepsi eklenir (tek tek "＋ Ekle" zaten vardı).
- **Tema modları:** Koyu, saf siyah, açık. Durum/gezinme çubuğu da temayla eşleşir.
- **Haftalık grafik:** Farm sekmesinin altında son 7 günün uygulama tarafından doğrulanan izleme süresi. Kick'in onayladığı süre değildir; kartta belirtilir.

## Kuyruk sıralaması (v3.22)

Yayın sırasındaki her kanalın solunda bir tutamaç (⋮⋮) var: basılı tutup sürükleyerek kanalın yerini değiştirirsin; diğer satırlar yerlerini yumuşakça açar, bırakınca yeni sıra kaydedilir. Sürüklerken liste yeniden çizilmez. Mevcut ↑ düğmesi ve ✕ aynen duruyor.

## Drops arama/sıralama ve kuyruk uygunluğu (v3.23)

- **Drops'ta arama ve sıralama:** Kampanya, oyun veya rozet adına göre arama (büyük/küçük harf ve aksan duyarsız, ör. "solen" → "Şölen") ve sıralama: Önerilen (eski davranış), İlerleme, Bitiş tarihi, A–Z. Seçilen sıralama hatırlanır.
- **Kuyruk uygunluk işareti:** Kuyruktaki her kanalın altında, Kick'in kampanya verisindeki kanal listelerine göre bir not: "Rozet için uygun" (listede), "Kategoriye bağlı" (kanal kısıtı olmayan kategori kampanyası var; uygunluk kanalın yayınladığı kategoriye bağlı), "Aktif rozet kampanyalarında yok" (tüm aktif kampanyalar kanal kısıtlı ve bu kanal listede değil). Yalnızca bilgidir; Farm'ın davranışı değişmedi.

## Sadeleştirilmiş Ayarlar (v3.24)

Ayarlar ekranından "Tanılama" ve "Hata günlüğü" bölümleri kaldırıldı (yalnızca arayüz). Hata günlüğü ve ağ kaydı arka planda tutulmaya devam eder (`kdh-log.txt`); yeniden görünür yapmak gerekirse arayüz bölümleri geri eklenebilir.

## v3.25 — Günlük ödül sekmesi
- Yeni alt sekme **Günlük** (📅): "Bugünkü ödülü aldım" butonu, seri, en iyi seri, toplam ve son 14 gün noktaları.
- Elle işaretleme takipçisidir; Kick verisi okumaz, ödülü otomatik ALMAZ (Kick'te kendin alırsın). Bildirim yok.
- Veri yalnızca cihazda (localStorage) tutulur; her gün yerel saate göre sıfırlanır.
- "Kick'i aç" butonu uygulama içi Kick tarayıcısını açar.

## v3.26 — Geçici tanılama (günlük ödül sayfası yakalama)
- Ayarlar'a "Tanılama" kartı geri eklendi (geçici). Kick'te günlük ödül sayfasını açınca Kick'in kendi API çağrıları kaydedilir (yalnızca okuma).
- Kayıt gövde sınırı 900 → 2200 karakter. Amaç: gerçek günlük ödül verisini bilmek. Claim yapılmaz.

## v3.27 — Tanılama genişletildi
- Yakalama artık Kick'in `/api/` olmayan isteklerini de kaydeder (statik dosyalar hariç); kayıt sınırı 300.
- "Daily Reward" paneli ekrandaysa metni (seri, ödüller, sıfırlanma saati) `diag://dailypanel` satırı olarak kaydedilir. Yalnızca okuma.

## v3.28 — Tanılama: adres düzeltmesi
- Yakalanan isteklerin adresi artık yanıtın gerçek adresinden alınır (önceden bazı kayıtlarda boştu).
- Ödül/seri yanıtları 9000 karaktere kadar kaydedilir (liste ortadan kesilmesin).

## v3.29 — Günlük / haftalık / sezonluk ödül kutuları (gerçek Kick verisi)
- **Günlük** sekmesi artık Kick'in kendi verisini gösterir (`/gamification/challenges`, `/gamification/streak`): Daily, Weekly ve sezonluk (ör. Christmas) kutular tek yerde; ilerleme çubuğu, kalan dakika, sıfırlanma / etkinlik bitiş sayacı, nadirlik oranları, seri ve yedek hakkı.
- Kutu açılmaya hazır olunca (ilerleme eşiğe ulaştı ve durum "claimed" değil) **bildirim** (Ayarlar'dan kapatılır). Yalnızca farm/servis çalışırken; yeni hazır olanlar için bir kez.
- Uygulama kutuyu AÇMAZ ve claim isteği göndermez; "Kick'te aç" butonu Kick'e götürür.
- Veri alınamazsa (giriş yok vb.) önceki manuel takip kartı görünür.

## v3.30 — Kutu görselleri
- Günlük sekmesinde her kutunun kendi resmi: günlük (siyah), haftalık (yeşil desenli), sezonluk (Christmas). Kartın solunda, sağında ad/durum/ilerleme.

## v3.31 — Neon sekme çubuğu, tanılama kaldırıldı
- Alt sekme çubuğu: neon çizgi ikonlar (filiz, hediye, takvim-yıldız, dişli), seçili sekmede parlayan çerçeve. Renk vurgu rengini izler; vurgu rengine lime, cyan, pembe ve kırmızı eklendi.
- Tanılama kartı, ağ yakalama (inject.js + Java) ve panel hata kaydı bağlantısı kaldırıldı.

## v3.32 — Bugfix: Günlük sekmesinde donma riski
- Ödül verisi isteği, Kick sayfası açık değilken ve veri tazeyken (30 dk) tüm kick.com'u yeniden yüklemez; panel donmaz.
- Günlük sekmesi kartları artık yalnızca veri değişince / dakikada bir yeniden çizilir (dokunma kaçırmaz).

## v3.33 — Cilalar
- Günlük sekmesi kartları sırayla belirir, ilerleme çubukları soldan dolar, kutu resimleri hafifçe süzülür; açılmaya hazır kutu nabız gibi parlar.
- Boş durum ekranları (kuyruk, Farm, Drops) ortalanmış ve ikonlu.
- Düğmelere basınca hafif küçülme geri bildirimi. "Hareketi azalt" ayarında animasyonlar kapanır.

## v3.34 — Seviye kartı
- Günlük sekmesinin üstünde seviye kartı (Kick `/gamification/user/level`): seviye rozeti ve ilerleme halkası, XP ilerlemesi, sonraki seviyeye kalan XP, toplam XP ve (varsa) sonraki seviyenin rozeti.

## v3.35 — Seviye kartı Kick tarzı
- Seviye kartı küçültüldü ve Kick'in kendi seviye göstergesi gibi yapıldı: koyu daire içinde rozet, çevresinde yeşil ilerleme yayı, yanında ince XP çubuğu. Günlük serinin üstünde.

## v3.36 — Bugfix ve optimizasyon
- Drops sekmesindeki "Ham yanıt" tanılama kartı kaldırıldı; her veri yenilemesinde büyük JSON'u yeniden yazan kod da gitti (panel daha hafif).
- Hazır kutunun nabız animasyonu (ekranı sürekli yeniden boyayan) sabit bir parıltıya çevrildi.
- Ödül bildirimi kapalıysa servis arka planda ödül verisi çekmez.
- Kullanılmayan metinler temizlendi.

## v3.37 — Uzun oturumda kasma azaltma (Redmi 10C)
- Kalıcı bildirimdeki süre saniyesiz (SS:DD) gösterilir: bildirim her 5 saniyede değil dakikada bir güncellenir (SystemUI yükü azalır).
- Aynı yayın ~2,5 saatte bir temiz yeniden yüklenir; sayfa belleği şişmez. Sistem bellek darlığı (kritik) bildirirse de en fazla 10 dakikada bir yeniden yüklenir.
- Uygulama arka plandayken panel WebView'i durdurulur (Kick WebView'i etkilenmez).
- Oynatma sürerken "Start watching" düğmesi taraması yapılmaz.

## v3.38 — Bildirimde canlı süre (ucuz)
- Oynatma sürerken doğrulanmış süre bildirim başlığında sistem tarafından saniye saniye sayılır; uygulama bildirimi güncellemez. Metindeki süre dakikada bir güncellenir. Duraklayınca sayaç durur.

## v3.39 — Bildirim süresi eski yerine
- Başlıktaki sistem sayacı geri alındı. Süre yine metinde (SS:DD:SS) gösterilir; 30 saniyede bir yenilenir (önceden 5 sn). Durum/mesaj değişince hemen güncellenir.

## v3.40 — Hata düzeltme ve temizlik
- Yayın sayfası yüklenirken ya da hata durumundayken Drop/ödül verisi istenirse Kick ana sayfasına gidilmez; yayın kopmaz, istek sayfa açılınca çalışır. Aynı bekleyen istek tekrar kuyruğa eklenmez.
- Çökme kaydı Service/Activity bağlamını tutmaz (bellek sızıntısı önlendi).
- Arayüzü kaldırılmış hata günlüğü dışa aktarma kodu ve kullanılmayan metinler silindi (daha küçük, daha sade).

## v3.41 — Bellek azaltma
- Uygulama arka plandayken (oyun/başka uygulama açıkken) 20 saniye sonra panel sayfası bellekten atılır; uygulamaya dönünce otomatik yeniden yüklenir. Yayın izleme etkilenmez.
- Yayın bulucunun gizli WebView'i iş bitince tamamen kapatılır (önceden bellekte boş duruyordu); yeni aramada yeniden kurulur.
