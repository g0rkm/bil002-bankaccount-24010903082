# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Görkem Mutlu
**Öğrenci No:** 24010903082
**Tarih:** 12 Aralık 2026
**Repo URL:** https://github.com/g0rkm/bil002-bankaccount-24010903082

---

## 1. Statik Test Sonuçları

Projede statik kod analizi aracı olarak `pom.xml` ve `checkstyle.xml` ile yapılandırılan **Checkstyle** (`maven-checkstyle-plugin`, `failOnViolation=true`) kullanılmıştır; **SonarQube kullanılmamıştır**.

Yerel çalıştırmada `mvn checkstyle:check` komutu **`You have 0 Checkstyle violations.`** çıktısı ve **`BUILD SUCCESS`** durumuyla **0 ihlal** ile tamamlanmıştır. Aynı doğrulama, CI pipeline'ında (`.github/workflows/ci.yml`) `mvn -B checkstyle:check` adımıyla her `push` ve `pull_request` üzerinde otomatik olarak çalıştırılmaktadır.

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | - | İhlal yok (`You have 0 Checkstyle violations.`) | - | Yerel çalıştırmada (`BUILD SUCCESS`) ve CI (`mvn -B checkstyle:check`) adımında 0 ihlal ile geçti. |

---

## 2. Kara Kutu Test Vakaları

### 2.1 Denklik Sınıfı (EP)

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|
| `deposit_gecerliMiktar_basarili` | `ACTIVE` `STANDARD` hesap (bakiye: `100.0`), `deposit(no, 500.0)` | Başarılı; yeni bakiye `600.0` (R-2.5) | Başarılı; yeni bakiye `600.0` | ✔ |
| `deposit_sifirMiktar_reddedilmeli` | `ACTIVE` `STANDARD` hesap (bakiye: `100.0`), `deposit(no, 0.0)` | `IllegalArgumentException` fırlatılarak reddedilir (R-2.2) | İstisna fırlatılmadı; `0.0` TL yatırma kabul edildi | ✘ (H-01) |
| `deposit_negatifMiktar_reddedilmeli` | `ACTIVE` `STANDARD` hesap (bakiye: `100.0`), `deposit(no, -50.0)` | `IllegalArgumentException` fırlatılarak reddedilir (R-2.2) | `IllegalArgumentException` fırlatıldı | ✔ |
| `deposit_dondurulmusHesap_reddedilmeli` | `FROZEN` `STANDARD` hesap (bakiye: `100.0`), `deposit(no, 100.0)` | `InvalidAccountStateException` fırlatılarak reddedilir (R-2.3) | `InvalidAccountStateException` fırlatıldı | ✔ |
| `deposit_kapaliHesap_reddedilmeli` | `CLOSED` `STANDARD` hesap (bakiye: `100.0`), `deposit(no, 100.0)` | `InvalidAccountStateException` fırlatılarak reddedilir (R-2.3) | `InvalidAccountStateException` fırlatıldı | ✔ |
| `deposit_olmayanHesap_reddedilmeli` | Sistemde olmayan hesap (`"9999999999"`), `deposit("9999999999", 100.0)` | `AccountNotFoundException` fırlatılarak reddedilir (R-2.1) | `AccountNotFoundException` fırlatıldı | ✔ |

### 2.2 Sınır Değer Analizi (BVA)

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|
| `deposit_sifirTL_sinirDegeri` | Yatırma tutarı (`STANDARD`) | Alt sınır noktası (`0`) | `0.0` (bakiye: `100.0`) | `IllegalArgumentException` ile reddedilir (R-2.2) | İstisna fırlatılmadı; `0.0` TL kabul edildi | ✘ (H-01) |
| `deposit_birKurus_minimumGecerli` | Yatırma tutarı (`STANDARD`) | Alt sınır üstü min. geçerli (`0,01`) | `0.01` (bakiye: `100.0`) | Başarılı; yeni bakiye `100.01` (R-2.2, G-1) | Başarılı; yeni bakiye `100.01` | ✔ |
| `deposit_standartMaksimum_10000TL` | Yatırma tutarı (`STANDARD`) | Üst sınır noktası (`10.000` dahil) | `10000.0` (bakiye: `100.0`) | Başarılı; yeni bakiye `10100.0` (R-2.4) | Başarılı; yeni bakiye `10100.0` | ✔ |
| `deposit_standartMaksimumuAsan_10001TL` | Yatırma tutarı (`STANDARD`) | Üst sınır üstü (`> 10.000`) | `10001.0` (bakiye: `100.0`) | `LimitExceededException` ile reddedilir (R-2.4) | `LimitExceededException` fırlatıldı | ✔ |
| `deposit_premiumMaksimum_50000TL` | Yatırma tutarı (`PREMIUM`) | Üst sınır noktası (`50.000` dahil) | `50000.0` (bakiye: `100.0`) | Başarılı; yeni bakiye `50100.0` (R-2.4) | Başarılı; yeni bakiye `50100.0` | ✔ |
| `deposit_premiumMaksimumuAsan_50001TL` | Yatırma tutarı (`PREMIUM`) | Üst sınır üstü (`> 50.000`) | `50001.0` (bakiye: `100.0`) | `LimitExceededException` ile reddedilir (R-2.4) | `LimitExceededException` fırlatıldı | ✔ |
| `withdraw_tamBakiye_cekilebilmeli` | Çekim tutarı (`STANDARD`) | Üst sınır noktası (`amount == bakiye`) | `100.0` (bakiye: `100.0`) | Başarılı; yeni bakiye `0.0` (R-3.4) | `InsufficientBalanceException` fırlatıldı (`amount >= balance`) | ✘ (H-02) |
| `withdraw_bakiyedenFazla_reddedilmeli` | Çekim tutarı (`STANDARD`) | Bakiye üstü (`amount > bakiye`) | `1000.0` (bakiye: `100.0`) | `InsufficientBalanceException` ile reddedilir (R-3.4) | `InsufficientBalanceException` fırlatıldı | ✔ |
| `withdraw_gunlukLimitTam_5000_cekilebilmeli` | Günlük çekim tutarı (`STANDARD`) | Günlük limit noktası (`5.000` dahil) | `5000.0` (bakiye: `10000.0`) | Başarılı; yeni bakiye `5000.0` (R-3.5) | Başarılı; yeni bakiye `5000.0` | ✔ |
| `withdraw_gunlukLimitiAsan_5001_reddedilmeli` | Günlük çekim tutarı (`STANDARD`) | Günlük limit üstü (`> 5.000`) | `5001.0` (bakiye: `10000.0`) | `LimitExceededException` ile reddedilir (R-3.5) | `LimitExceededException` fırlatıldı | ✔ |
| `withdraw_premiumGunlukLimitTam_20000_cekilebilmeli` | Günlük çekim tutarı (`PREMIUM`) | Günlük limit noktası (`20.000` dahil) | `20000.0` (bakiye: `30000.0`) | Başarılı; yeni bakiye `10000.0` (R-3.5) | `LimitExceededException` fırlatıldı (`total >= 20000`) | ✘ (H-06) |

### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 |
|---|---|---|---|---|---|---|---|
| **Koşul C1:** `amount > 0` (R-4.1) | E | H (`0.0`) | E | E | E | E | E |
| **Koşul C2:** Her iki hesap mevcut (R-4.2) | E | E | H (`"9999999999"`) | E | E | E | E |
| **Koşul C3:** `fromAccount != toAccount` (R-4.4) | E | E | E | H (aynı hesap) | E | E | E |
| **Koşul C4:** Kaynak hesap `ACTIVE` (R-4.3) | E | E | E | E | H (`FROZEN`) | E | E |
| **Koşul C5:** Hedef hesap `ACTIVE` (R-4.3) | E | E | — | E | E | H (`FROZEN`) | E |
| **Koşul C6:** Kaynak bakiye >= `amount` (R-4.5) | E | E | E | E | E | E | H (`100.0 < 200.0`) |
| **Eylem (Beklenen):** | Transfer başarılı (`500→300`, `100→300`) | Red (`IllegalArgumentException`) | Red (`AccountNotFoundException`) | Red (`IllegalArgumentException`) | Red (`InvalidAccountStateException`) | Red (`InvalidAccountStateException`) | Red (`InsufficientBalanceException`) |
| **Eylem (Gerçekleşen):** | Transfer başarılı (`300.0`, `300.0`) | `IllegalArgumentException` fırlatıldı | `AccountNotFoundException` fırlatıldı | İstisna fırlatılmadı; aynı hesaba transfer geçti | `InvalidAccountStateException` fırlatıldı | İstisna fırlatılmadı; `FROZEN` hedefe transfer geçti | `InsufficientBalanceException` fırlatıldı |
| **Test ID** | `transfer_ikisiDeAktif_basarili` | `transfer_sifirTutar_reddedilmeli` | `transfer_olmayanHedefHesap_reddedilmeli` | `transfer_ayniHesap_reddedilmeli` | `transfer_kaynakDondurulmus_reddedilmeli` | `transfer_hedefDondurulmus_reddedilmeli` | `transfer_yetersizBakiye_reddedilmeli` |
| **Sonuç** | ✔ | ✔ | ✔ | ✘ (H-04) | ✔ | ✘ (H-05) | ✔ |

### 2.4 Durum Geçiş

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---|---|---|---|---|---|
| `hesap_aktiftenDonduruldu` | `ACTIVE` (bakiye: `100.0`) | `freezeAccount` | `FROZEN` (R-5.1, R-5.2) | `FROZEN` | ✔ |
| `hesap_donduruldutanAktife` | `FROZEN` (bakiye: `100.0`) | `unfreezeAccount` | `ACTIVE` (R-6.1, R-6.2) | `ACTIVE` | ✔ |
| `hesap_aktiftenKapali` | `ACTIVE` (bakiye: `0.0`) | `closeAccount` | `CLOSED` (R-7.1, R-7.2, R-7.3) | `CLOSED` | ✔ |
| `hesap_kapaliHesapYenidenAcilamaz` | `CLOSED` (bakiye: `0.0`) | `unfreezeAccount` | `CLOSED` (red — `InvalidAccountStateException`, R-7.4) | `CLOSED` (`InvalidAccountStateException` fırlatıldı) | ✔ |
| `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` | `FROZEN` (bakiye: `0.0`) | `closeAccount` | `CLOSED` (R-7.1, R-7.2) | `CLOSED` | ✔ |
| `hesap_dondurulmusHesapKapatma_bakiyeVarsa` | `FROZEN` (bakiye: `100.0`) | `closeAccount` | `FROZEN` (red — `InvalidAccountStateException`, R-7.2) | `CLOSED` (istisna fırlatılmadı; bakiyeli hesap kapatıldı) | ✘ (H-03) |
| `hesap_bakiyeliHesapKapatilamaz` | `ACTIVE` (bakiye: `100.0`) | `closeAccount` | `ACTIVE` (red — `InvalidAccountStateException`, R-7.2) | `CLOSED` (istisna fırlatılmadı; bakiyeli hesap kapatıldı) | ✘ (H-03) |

---

## 3. Beyaz Kutu Test Sonuçları

Beyaz kutu testleri, `AccountService` kaynak kodu incelenerek tüm karar noktaları, kısa devre (`||`, `&&`) alt dalları, `null` kontrolleri ve geçersiz durum geçişleri hedeflenerek `src/test/java/tr/edu/sakarya/bil002/whitebox/AccountServiceWhiteBoxTest.java` sınıfında **16 test metodu** olarak yazılmıştır. Kapsama ölçümleri JaCoCo raporu (`docs/kapsama/jacoco.csv`) üzerinden `tr.edu.sakarya.bil002.service` paketi için hesaplanmıştır.

JaCoCo HTML raporuna ait paket/sınıf bazlı kapsama ekran görüntüsü (`target/site/jacoco/index.html`, tüm test grupları birlikte çalıştırılarak üretilmiştir):

![JaCoCo Kapsama Raporu](img/jacoco-kapsama.png)

- **Branch Coverage:** %98,2 (`tr.edu.sakarya.bil002.service` paketi: `55 / 56` — `AccountService`: `55/56`, `TransactionService`: `0/0`). Hedef ≥%80 fazlasıyla karşılanmıştır. Kapsanmayan tek dal, TDD ile eklenen `searchByOwner` metodundaki `getOwnerName() != null` savunma amaçlı null kontrolüdür; kalıcı hesaplarda `ownerName` hiçbir zaman null olmadığından bu dal normal akışta erişilemezdir.
- **Statement Coverage:** %100 (`tr.edu.sakarya.bil002.service` paketi instruction kapsamı: `655 / 655` — `AccountService`: `589/589`, `TransactionService`: `66/66`; satır kapsamı: `130 / 130`)

### Servis Paketi JaCoCo Kapsama Özeti

| Sınıf | Instruction (Statement) | Branch (Dal) | Line (Satır) | Method |
|-------|-------------------------|--------------|--------------|--------|
| `AccountService` | 589 / 589 (%100) | 55 / 56 (%98,2) | 114 / 114 (%100) | 23 / 23 (%100) |
| `TransactionService` | 66 / 66 (%100) | 0 / 0 (dal yok) | 16 / 16 (%100) | 5 / 5 (%100) |
| **Toplam (`tr.edu.sakarya.bil002.service`)** | **655 / 655 (%100)** | **55 / 56 (%98,2)** | **130 / 130 (%100)** | **28 / 28 (%100)** |

### Metot, Dal ve Beyaz Kutu Test Eşleşmeleri

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| `createAccount` | `ownerName == null` (null ad alt-dalı) | `createAccount_nullAd_reddedilmeli` | Evet |
| `createAccount` | `ownerName.isBlank()` (boş ad alt-dalı) | `createAccount_bosAd_reddedilmeli` | Evet |
| `createAccount` | `!STANDARD.equals(accountType) && !PREMIUM.equals(accountType)` (geçersiz hesap türü) | `createAccount_gecersizTur_reddedilmeli` | Evet |
| `createAccount` | `initialBalance != null ? initialBalance : 0.0` (`null` bakiye dalı) | `createAccount_nullBakiye_sifirKabul` | Evet |
| `createAccount` | `initialBalance < 0` kontrolü (negatif başlangıç bakiyesi) | `createAccount_negatifBakiye_reddedilmeli` | Kodda dal yok (H-08 tespit edildi) |
| `deposit` | `amount == null` (null tutar alt-dalı) | `deposit_nullTutar_reddedilmeli` | Evet |
| `withdraw` | `amount == null` (null tutar alt-dalı) | `withdraw_nullTutar_reddedilmeli` | Evet |
| `withdraw` | `amount <= 0` (`0.0` sınır değeri) | `withdraw_sifirTutar_reddedilmeli` | Evet |
| `withdraw` | `amount <= 0` (negatif tutar) | `withdraw_negatifTutar_reddedilmeli` | Evet |
| `withdraw` (`checkDailyWithdrawalLimit`) | `STANDARD` hesap günlük limit aşımı (`total > 5000.0`) | `withdraw_gunlukLimitKontrol_standart` | Evet |
| `withdraw` (`checkDailyWithdrawalLimit`) | `PREMIUM` hesap günlük limit aşımı (`total >= 20000.0`) | `withdraw_gunlukLimitKontrol_premium` | Evet |
| `transfer` | `amount == null` (null tutar alt-dalı) | `transfer_nullTutar_reddedilmeli` | Evet |
| `calculateInterest` | `PREMIUM.equals(accountType) ? 5 : 3` (`STANDARD` / `false` dalı) | `calculateInterest_standartHesap_dogruFaiz` | Evet (H-07 tespit edildi) |
| `calculateInterest` | `PREMIUM.equals(accountType) ? 5 : 3` (`PREMIUM` / `true` dalı) | `calculateInterest_premiumHesap_dogruFaiz` | Evet (H-07 tespit edildi) |
| `freezeAccount` | `account.getStatus() == AccountStatus.CLOSED` (kapalı hesap dondurma) | `freeze_kapaliHesap_reddedilmeli` | Evet |
| `closeAccount` | `account.getStatus() == AccountStatus.CLOSED` (zaten kapalı hesabı kapatma) | `close_zatenKapali_reddedilmeli` | Evet |

### Bulguların Kısa Değerlendirmesi

- `AccountServiceWhiteBoxTest` içindeki 16 testin 13'ü mevcut doğrulama ve durum kontrol dallarının beklenen istisnaları (`IllegalArgumentException`, `LimitExceededException`, `InvalidAccountStateException`) ürettiğini doğrulamıştır.
- `@Tag("hata")` ile işaretlenen 3 beyaz kutu testi iki kaynak kod hatasını doğrudan ortaya çıkarmıştır:
  - **H-07 (`calculateInterest`):** `STANDARD` ve `PREMIUM` dallarının her ikisi de yürütülmesine karşın `account.getBalance().longValue() * annualRate / 100 / 12` tamsayı bölmesi kuruş hassasiyetini kaybetmektedir (1.000 TL için `STANDARD` 2,50 yerine 2,00; `PREMIUM` 4,17 yerine 4,00 hesaplanmaktadır).
  - **H-08 (`createAccount`):** Kaynak kodda `initialBalance < 0` kontrolü bulunmadığından negatif başlangıç bakiyesi (`-100.0`) reddedilmemektedir.

---

## 4. TDD Uygulaması

Test Odaklı Geliştirme (TDD) yaklaşımı, mevcut bankacılık API'sine yeni bir özellik eklenirken **Kırmızı (Red) → Yeşil (Green) → Yeniden Düzenleme (Refactor)** döngüsü izlenerek uygulanmıştır.

- **Özellik:** Hesap sahibine göre arama (`GET /api/accounts?owner=...`). `owner` sorgu parametresi verildiğinde, `ownerName` alanı aranan metni büyük/küçük harf duyarsız olarak içeren hesapları filtreleyip döndürür; parametre verilmediğinde veya boş bırakıldığında mevcut davranışı koruyarak tüm hesapları listeler.
- **Kırmızı (Red):** Uygulama kodunda herhangi bir değişiklik yapılmadan önce `src/test/java/tr/edu/sakarya/bil002/tdd/OwnerSearchTest.java` dosyasında `@SpringBootTest` ve `@AutoConfigureMockMvc` (`MockMvc`) kullanılarak beklenen davranışı tanımlayan 2 test yazılmıştır:
  - `ownerAramasi_sadeceEslesenHesaplariDondurur`: `ZZArananSahip` ve `ZZBaskaSahip` adlarıyla iki hesap oluşturup `GET /api/accounts?owner=ZZArananSahip` isteğinde yalnızca eşleşen 1 hesabın dönmesini doğrular.
  - `ownerAramasi_buyukKucukHarfDuyarsiz`: `ZZKaraMustafa` hesabı oluşturulduktan sonra `GET /api/accounts?owner=zzkaramustafa` isteğinde büyük/küçük harf duyarsız eşleşmeyle 1 hesabın dönmesini doğrular.

  Özellik henüz geliştirilmediği için `owner` parametresi yok sayılmış, endpoint tüm hesapları döndürmüş ve testler beklenen şekilde başarısız olmuştur:

  ```text
  JSON path "$.length()" expected:<1> but was:<3>
  ```

- **Yeşil (Green):** Başarısız olan testleri geçirmek için gereken en küçük kod değişikliği iki dosyada yapılmıştır:
  - `src/main/java/tr/edu/sakarya/bil002/service/AccountService.java`: `@Transactional(readOnly = true)` anotasyonlu `searchByOwner(String owner)` metodu eklenmiştir. `owner` değeri `null` veya boş (`isBlank()`) ise `getAllAccounts()` çağrılır; aksi durumda `accountRepository.findAll()` sonucu `ownerName != null` ve büyük/küçük harf duyarsız içerme (`toLowerCase().contains(aranan)`) koşuluyla filtrelenerek döndürülür.
  - `src/main/java/tr/edu/sakarya/bil002/controller/AccountController.java`: `@GetMapping` ile tanımlı `getAllAccounts` metoduna opsiyonel `@RequestParam(required = false) String owner` parametresi eklenmiştir. İlk aşamada `if (owner != null)` kontrolü ile `accountService.searchByOwner(owner)`, aksi durumda `accountService.getAllAccounts()` çağrılmış ve her iki test de geçmiştir.
- **Yeniden düzenleme (Refactor):** `AccountService.searchByOwner(String owner)` metodu `owner` değerinin `null` veya boş olması halinde zaten tüm hesapları döndürdüğü için `AccountController.getAllAccounts` içindeki `if (owner != null)` dallanması gereksiz bulunarak kaldırılmıştır. Controller metodu tek satırlık `return ResponseEntity.ok(accountService.searchByOwner(owner));` çağrısına sadeleştirilmiş; davranış değişmeden tüm testlerin yeşil kaldığı doğrulanmıştır.
- **İlgili commit'ler:**
  - `1612831` — `TDD kırmızı: sahibe göre arama testi (GET /api/accounts?owner=) - henüz başarısız`
  - `7015cd0` — `TDD yeşil: sahibe göre arama özelliğini uygula - test geçiyor`
  - `ead921a` — `TDD refactor: controller'daki gereksiz dallanmayi kaldir - testler yesil`

---

## 5. BDD Senaryoları

Projenin davranış odaklı geliştirme (BDD) testleri Cucumber kullanılarak hazırlanmıştır. Feature dosyaları `src/test/resources/features/` dizini altında, adım tanımları ise `src/test/java/tr/edu/sakarya/bil002/bdd/` paketi altındaki sınıflarda (`ParaCekmeAdimlari`, `TransferAdimlari`, `HesapDondurmaAdimlari`, `HesapKapatmaAdimlari`, `FaizAdimlari`) yer almaktadır. Örnek amaçlı `ornek_senaryo.feature` dosyası kapsam dışında tutulduğunda toplam **5 feature** dosyasında **11 senaryo** bulunmakta ve tüm senaryolar başarıyla geçmektedir.

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
| --- | :---: | --- | :---: |
| `para_cekme.feature` | 2 | Geçerli miktarda para çekme ve yetersiz bakiye durumunda çekim işleminin reddi | ✔ |
| `transfer.feature` | 2 | Hesaplar arası geçerli para transferi ve yetersiz bakiye durumunda transferin reddi | ✔ |
| `hesap_dondurma.feature` | 3 | Aktif hesabın dondurulması, tekrar aktifleştirilmesi ve dondurulmuş hesaba para yatırma reddi | ✔ |
| `hesap_kapatma.feature` | 2 | Bakiyesi sıfır olan hesabın kapatılması ve kapalı hesabın tekrar kapatılmasının reddi | ✔ |
| `faiz.feature` | 2 | Aktif hesaba aylık faiz uygulanması ve dondurulmuş hesaba faiz uygulama işleminin reddi | ✔ |
| **Toplam** | **11** | **Tüm BDD senaryoları** | **✔** |

### Feature Bazında Senaryo Listesi

- **`para_cekme.feature` (Para Çekme İşlemi — `ParaCekmeAdimlari`)**
  - Geçerli miktarda para çekme
  - Bakiyeden fazla para çekme girişimi
- **`transfer.feature` (Para Transferi İşlemi — `TransferAdimlari`)**
  - Geçerli miktarda para transferi
  - Bakiyeden fazla para transferi girişimi
- **`hesap_dondurma.feature` (Hesap Dondurma ve Çözme — `HesapDondurmaAdimlari`)**
  - Aktif hesabı dondurma
  - Dondurulmuş hesabı tekrar aktifleştirme
  - Dondurulmuş hesaba para yatırma reddi
- **`hesap_kapatma.feature` (Hesap Kapatma — `HesapKapatmaAdimlari`)**
  - Bakiyesi sıfır hesabı kapatma
  - Zaten kapalı hesabı tekrar kapatma girişimi
- **`faiz.feature` (Faiz Uygulama — `FaizAdimlari`)**
  - Aktif hesaba faiz uygulama bakiyeyi artırır
  - Dondurulmuş hesaba faiz uygulama reddi

---

## 6. Entegrasyon ve API Testleri

Entegrasyon testleri `src/test/java/tr/edu/sakarya/bil002/integration/AccountControllerIntegrationTest.java` sınıfında `@SpringBootTest` ve `MockMvc` kullanılarak HTTP katmanından veritabanına kadar uçtan uca koşturulmuştur. Toplam **18** entegrasyon testi, `docs/API.md` içinde tanımlı **12** API ucunun tamamını ve `200`, `201`, `400`, `404`, `409`, `422` HTTP durum kodlarını kapsamaktadır. Bu testlerden **16**'sı başarılı (`✔`) sonuçlanmış; `@Tag("hata")` ile işaretlenen **2** test (`API-01` / `H-09` ve `API-12` / `H-04`) ise kasıtlı hataları HTTP katmanında yakalayarak beklenen kod yerine `200` dönüldüğünü (`✘`) kanıtlamıştır.

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | GET | `/api/accounts/9999999999` (`getAccount_bulunamayan_404Donmeli`) | 404 | 200 | ✘ (H-09) |
| API-02 | POST | `/api/accounts` (`createAccount_gecerliIstek_201Donmeli`) | 201 | 201 | ✔ |
| API-03 | POST | `/api/accounts/{accountNumber}/deposit` (`deposit_aktifHesap_200Donmeli`) | 200 | 200 | ✔ |
| API-04 | POST | `/api/accounts/{accountNumber}/deposit` (`deposit_dondurulmusHesap_409Donmeli`) | 409 | 409 | ✔ |
| API-05 | POST | `/api/accounts/{accountNumber}/deposit` (`deposit_limitAsimi_422Donmeli`) | 422 | 422 | ✔ |
| API-06 | POST | `/api/accounts/{accountNumber}/withdraw` (`withdraw_yetersizBakiye_422Donmeli`) | 422 | 422 | ✔ |
| API-07 | POST | `/api/transactions/transfer` (`transfer_gecerli_200Donmeli`) | 200 | 200 | ✔ |
| API-08 | POST | `/api/accounts` (`createAccount_gecersizTur_400Donmeli`) | 400 | 400 | ✔ |
| API-09 | POST | `/api/accounts` (`createAccount_bozukJson_400Donmeli`) | 400 | 400 | ✔ |
| API-10 | POST | `/api/accounts/{accountNumber}/freeze` → `/unfreeze` (`freeze_sonra_unfreeze_200Donmeli`) | 200 | 200 | ✔ |
| API-11 | POST | `/api/accounts/{accountNumber}/interest` (`interest_aktifHesap_200Donmeli`) | 200 | 200 | ✔ |
| API-12 | POST | `/api/transactions/transfer` (`transfer_ayniHesap_400Donmeli`) | 400 | 200 | ✘ (H-04) |
| API-13 | GET | `/api/accounts/{accountNumber}/transactions` (`getTransactions_200Donmeli`) | 200 | 200 | ✔ |
| API-14 | GET | `/api/accounts/{accountNumber}` (`getAccount_mevcut_200Donmeli`) | 200 | 200 | ✔ |
| API-15 | GET | `/api/accounts` (`getAllAccounts_200Donmeli`) | 200 | 200 | ✔ |
| API-16 | POST | `/api/accounts/{accountNumber}/withdraw` (`withdraw_basarili_200Donmeli`) | 200 | 200 | ✔ |
| API-17 | POST | `/api/accounts/{accountNumber}/close` (`close_bakiyeSifir_200Donmeli`) | 200 | 200 | ✔ |
| API-18 | GET | `/api/transactions/{accountNumber}` (`transactions_alternatifYol_200Donmeli`) | 200 | 200 | ✔ |

### Postman Koleksiyonu ve Canlı Doğrulama Özeti

- **Ana Akış (`docs/postman/bankaccount.postman_collection.json`):** `01`–`14` numaralı **14** sıralı istekten oluşur; hesap açma, listeleme, sorgulama, para yatırma/çekme, transfer, işlem geçmişi, faiz, dondurma/çözme, kapatma ve olmayan hesap kontrolünü kapsar. Canlı Collection Runner çalıştırmasında (`docs/postman/BankAccount API.postman_test_run.json`) 21 doğrulamanın **20**'si geçmiş, 14. istek olan `GET /api/accounts/9999999999` beklenen `404` yerine `200` dönerek **H-09** hatasını göstermiştir.
- **Canlı Hata Doğrulama (`HATA DOGRULAMA (canli) - H01..H09`):** Koleksiyon alt klasöründe **9** hazırlık (setup) isteği ve **H-01..H-09** hatalarını hedefleyen **9** doğrulama isteği yer alır. Canlı çalıştırmada (`docs/postman/BankAccount API-2.postman_test_run`) 9 setup doğrulaması geçmiş, 9 hata doğrulama testinin tamamı beklenen şartname davranışından saparak (`H-01`, `H-03`, `H-04`, `H-05`, `H-09` için `200`; `H-02`, `H-06` için `422`; `H-08` için `201`; `H-07` için `1002.50` yerine `1002.00` bakiye) **9** hatanın tamamını canlı ortamda doğrulamıştır.

---

## 7. Performans Testi Sonuçları

JMeter performans testleri canlı servis üzerinde, her sanal kullanıcı döngüsünde `hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET)` akışı çalıştırılarak üç senaryoda gerçekleştirilmiştir.

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| Yük Testi (Load — 10 dk) | 50 | 113 | 131 | 170.5 | %0.00 |
| Stres Testi (Tırmanış) | 1000 | 2695 | 8548 | 266 | %0.02 |
| Dayanıklılık Testi (Soak — 2 saat) | 20 | 498 | 1034 | 40 | %0.01 |

### Değerlendirme

- **Yük Testi (50 kullanıcı, 10 dk):** 135.158 istekte %0.00 hata ile tamamlanmıştır. Ortalama 113 ms (medyan 109 ms, 90p 131 ms, 99p 165 ms, maks. 1219 ms) yanıt süresiyle servis normal yükü rahatlıkla karşılamaktadır.
- **Stres Testi (1000 kullanıcıya tırmanış):** Servisin throughput tavanı **~266 istek/sn** olarak ölçülmüştür. Kapasite üzerindeki aşırı yük altında servis çökmemiş ve 154.590 istekte hata oranını **%0.02** düzeyinde tutarak **graceful degradation** sergilemiştir; ancak isteklerin kuyruğa girmesi nedeniyle yanıt süreleri saniyeler mertebesine yükselmiştir (ort. 2695 ms, medyan 1339 ms, 90p 8548 ms, 99p 11991 ms, maks. 18916 ms).
- **Dayanıklılık Testi (Soak — 20 kullanıcı, 2 saat):** 2 saat kesintisiz yük altında toplam 287.896 istek işlenmiş ve hata oranı **%0.01 (~%0)** seviyesinde kalmıştır. Uzun süreli çalışmada hata birikimi veya bozulma gözlenmemiş, servis stabil kalmıştır.

### JMeter Ekran Görüntüleri

#### Yük Testi (50 Kullanıcı, 10 dk)
![Yük Testi Summary Report](img/yuk-summary.png)
![Yük Testi Aggregate Report](img/yuk-aggregate.png)

#### Stres Testi (1000 Kullanıcıya Tırmanış)
![Stres Testi Summary Report](img/stres-summary.png)
![Stres Testi Aggregate Report](img/stres-aggregate.png)

#### Dayanıklılık Testi (Soak — 20 Kullanıcı, 2 saat)
![Soak Testi Summary Report](img/soak-summary.png)
![Soak Testi Aggregate Report](img/soak-aggregate.png)

---

## 8. CI/CD Pipeline

Projenin sürekli entegrasyon (CI) süreci `.github/workflows/ci.yml` dosyasında **BIL002 CI Pipeline** adıyla tanımlanmıştır. Pipeline, `main` ve `develop` dallarına yapılan `push` ve `pull_request` olaylarında tetiklenir ve `ubuntu-latest` ortamında `test-and-report` işini (job) çalıştırır.

### Pipeline Adımları

1. **Kodu çek (checkout)** (`actions/checkout`): Depodaki kaynak kodu çalıştırıcı (runner) ortamına indirir.
2. **Java 17 kurulumu (Temurin)** (`actions/setup-java`): `temurin` dağıtımı ile Java 17 ortamını hazırlar.
3. **Maven bağımlılıklarını cache'le** (`actions/cache`): `pom.xml` dosyalarının hash değerini anahtar olarak kullanarak `~/.m2/repository` dizinini önbelleğe alır ve derleme sürelerini kısaltır.
4. **Checkstyle kontrolü** (`mvn -B checkstyle:check`): Kodun belirlenen stil ve yazım kurallarına uygunluğunu denetler.
5. **Derleme** (`mvn -B compile`): Proje kaynak kodlarını derler.
6. **Ana testleri çalıştır** (`mvn -B test -DexcludedGroups=hata`): `@Tag("hata")` / `@hata` grubuna dahil olmayan tüm testleri çalıştırır; bu testlerin tamamının geçmesi zorunludur.
7. **Test sonuçlarını ayır** (`if: always()`): Ana testlere ait Surefire raporlarını ve Cucumber raporunu ayrı bir dizine taşır, ardından sonraki test adımıyla karışmaması için `target/surefire-reports` klasörünü temizler.
8. **Bulunan hata testlerini çalıştır (@hata)** (`if: always()`, `continue-on-error: true`, `mvn -B test -Dgroups=hata`): Yalnızca `@Tag("hata")` / `@hata` grubundaki testleri çalıştırır.
9. **Bulunan hata testlerinin özeti** (`if: always()`): `@hata` testlerinin Surefire XML çıktısını kopyalar; Python betiği ile toplam test sayısını, hatayı yakalayan (kırmızı) test sayısını ve geçen test sayısını hesaplayarak `GITHUB_STEP_SUMMARY` iş özetine yazar.
10. **JaCoCo raporu üret** (`if: always()`, `mvn -B jacoco:report`): Birleştirilmiş test çalıştırmalarına ait kod kapsama (coverage) raporunu oluşturur.
11. **Artifact yükleme** (`if: always()`, `actions/upload-artifact`): Üretilen çıktıları üç ayrı artifact olarak yükler: `jacoco-report` (`target/site/jacoco/`), `surefire-reports` (`target/test-results/`) ve `checkstyle-report` (`target/checkstyle-result.xml`).

### İki Test Grubunun Çalışma Mantığı

Pipeline, testleri iki ayrı grupta ele alarak hem regresyon güvenliğini hem de tespit edilen kasıtlı hataların izlenebilirliğini birlikte sağlar:

- **Normal (ana) testler (`-DexcludedGroups=hata`):** Sistemin doğru çalışması gereken senaryolarını doğrular. Bu gruptaki herhangi bir başarısızlık pipeline'ı doğrudan durdurur ve kırmızıya çevirir (**zorunlu yeşil**).
- **Hata testleri (`-Dgroups=hata`):** Projede tespit edilen kasıtlı hataları ortaya çıkaran testlerdir. Bu testlerin hata yakalayarak **kırmızı** sonuç vermesi beklenir. Adımda `continue-on-error: true` tanımlı olduğu için test başarısızlığı pipeline'ı kırmaz; sonuçlar `GITHUB_STEP_SUMMARY` üzerinden özetlenir ve kapsama verisi ana testlerle birleştirilir.

### GitHub Actions Ekran Görüntüsü

> **Not:** GitHub Actions üzerinde pipeline'ın yeşil (başarılı) tamamlandığını gösteren ekran görüntüsü `docs/img/` dizini altına eklenecektir.

![GitHub Actions CI Pipeline](img/github-actions-ci.png)

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---|---|---|---|
| H-01 | **R-2.2** (`deposit_sifirMiktar_reddedilmeli`, `deposit_sifirTL_sinirDegeri`): 0 TL yatırma `IllegalArgumentException` (400) ile reddedilmesi gerekirken `amount < 0` kontrolü nedeniyle kabul ediliyor (canlı serviste 200). | Kara Kutu (EP & BVA) | Orta |
| H-02 | **R-3.4** (`withdraw_tamBakiye_cekilebilmeli`): Bakiyenin tamamının çekilebilmesi gerekirken `amount >= account.getBalance()` kontrolü nedeniyle tam bakiye çekimi 422 ile reddediliyor. | Kara Kutu (BVA) | Yüksek |
| H-03 | **R-7.2** (`hesap_bakiyeliHesapKapatilamaz`, `hesap_dondurulmusHesapKapatma_bakiyeVarsa`): Bakiyeli hesabın kapatılmasının reddedilmesi (409) gerekirken `closeAccount` bakiye kontrolü yapmadığından ACTIVE ve FROZEN bakiyeli hesaplar kapatılabiliyor. | Kara Kutu (Durum Geçiş / Guard) | Kritik |
| H-04 | **R-4.4** (`transfer_ayniHesap_reddedilmeli`): Aynı hesaba transferin `IllegalArgumentException` (400) ile reddedilmesi gerekirken kontrol yapılmadığı için işlem gerçekleşiyor (HTTP katmanında `transfer_ayniHesap_400Donmeli` ile de doğrulandı). | Kara Kutu (Karar Tablosu — K4) + Entegrasyon | Orta |
| H-05 | **R-4.3** (`transfer_hedefDondurulmus_reddedilmeli`): Hedef hesap FROZEN/CLOSED iken transferin 409 ile reddedilmesi gerekirken yalnızca kaynak hesap kontrol edildiğinden transfer gerçekleşiyor. | Kara Kutu (Karar Tablosu — K6) | Yüksek |
| H-06 | **R-3.5** (`withdraw_premiumGunlukLimitTam_20000_cekilebilmeli`): PREMIUM hesapta günlük tam 20.000 TL çekimin kabul edilmesi gerekirken `total >= 20000` koşulu nedeniyle 422 ile reddediliyor. | Kara Kutu (BVA) | Orta |
| H-07 | **R-8.3** (`calculateInterest_standartHesap_dogruFaiz`, `calculateInterest_premiumHesap_dogruFaiz`): Aylık faizin kuruşa yuvarlanması gerekirken `.longValue()` ve tamsayı bölmesi (`/ 100 / 12`) kullanıldığından kuruş kaybı yaşanıyor (örn. 1.000 TL'de 2,50 yerine 2,00 TL). | Beyaz Kutu (Dal Kapsama) | Yüksek |
| H-08 | **R-1.4** (`createAccount_negatifBakiye_reddedilmeli`): Negatif başlangıç bakiyesinin `IllegalArgumentException` (400) ile reddedilmesi gerekirken kontrol olmadığı için negatif bakiyeyle hesap açılabiliyor (canlı serviste 201). | Beyaz Kutu (Dal Kapsama) | Kritik |
| H-09 | **R-10.2** (`getAccount_bulunamayan_404Donmeli`): Mevcut olmayan hesap sorgusunda `404 Not Found` dönmesi gerekirken `orElse(ResponseEntity.ok(null))` nedeniyle `200 OK` ve `null` gövde dönüyor. | Entegrasyon Testi (MockMvc) + Canlı API (Postman) | Orta |

- **H-01 (R-2.2):** `AccountServiceBlackBoxTest` içindeki `deposit_sifirMiktar_reddedilmeli` ve `deposit_sifirTL_sinirDegeri` testleri tarafından yakalanmıştır. Beklenen `amount <= 0` tutarların `IllegalArgumentException` (400) ile reddedilmesi iken, kod `amount < 0` kontrolü yaptığı için 0 TL yatırma işlemi kabul edilmektedir.
- **H-02 (R-3.4):** `AccountServiceBlackBoxTest` içindeki `withdraw_tamBakiye_cekilebilmeli` sınır değer testi tarafından yakalanmıştır. Beklenen bakiyenin tamamının çekilebilmesi ve bakiyenin 0'a düşmesi iken, `ensureSufficientBalance` metodu `amount >= account.getBalance()` kontrolü kullandığından işlem `InsufficientBalanceException` (422) ile reddedilmektedir.
- **H-03 (R-7.2):** `AccountServiceBlackBoxTest` içindeki `hesap_bakiyeliHesapKapatilamaz` ve `hesap_dondurulmusHesapKapatma_bakiyeVarsa` durum geçiş testleriyle yakalanmıştır. Beklenen bakiye sıfırdan farklıyken kapatmanın `InvalidAccountStateException` (409) ile engellenmesi iken, `closeAccount` bakiye kontrolü yapmadığından hem `ACTIVE` hem `FROZEN` bakiyeli hesaplar `CLOSED` durumuna geçirilebilmektedir.
- **H-04 (R-4.4):** `AccountServiceBlackBoxTest` içindeki `transfer_ayniHesap_reddedilmeli` karar tablosu testiyle yakalanmış, ayrıca `AccountControllerIntegrationTest` içindeki `transfer_ayniHesap_400Donmeli` testiyle HTTP katmanında da doğrulanmıştır. Beklenen `fromAccount == toAccount` durumunda `IllegalArgumentException` (400) fırlatılması iken, kontrol bulunmadığı için aynı hesaba transfer 200 ile tamamlanmaktadır.
- **H-05 (R-4.3):** `AccountServiceBlackBoxTest` içindeki `transfer_hedefDondurulmus_reddedilmeli` karar tablosu testi tarafından yakalanmıştır. Beklenen her iki hesabın da `ACTIVE` olmaması durumunda `InvalidAccountStateException` (409) fırlatılması iken, `validateTransferParties` yalnızca kaynak hesabı kontrol ettiği için `FROZEN`/`CLOSED` hedef hesaba transfer gerçekleşmektedir.
- **H-06 (R-3.5):** `AccountServiceBlackBoxTest` içindeki `withdraw_premiumGunlukLimitTam_20000_cekilebilmeli` sınır değer testi tarafından yakalanmıştır. Beklenen `PREMIUM` hesapta günlük tam 20.000 TL çekimin kabul edilmesi iken, `checkDailyWithdrawalLimit` içindeki `PREMIUM` dalı `total >= 20000` kullandığından tam limit tutarı `LimitExceededException` (422) ile reddedilmektedir.
- **H-07 (R-8.3):** `AccountServiceWhiteBoxTest` içindeki `calculateInterest_standartHesap_dogruFaiz` ve `calculateInterest_premiumHesap_dogruFaiz` beyaz kutu testleri tarafından yakalanmıştır. Beklenen ondalıklı hesaplamayla 1.000 TL için `STANDARD` (%3) hesapta 2,50 TL (1.002,50 TL) ve `PREMIUM` (%5) hesapta 4,17 TL (1.004,17 TL) faiz eklenmesi iken, kod `.longValue() * annualRate / 100 / 12` tamsayı aritmetiği kullandığından sırasıyla 2,00 TL (1.002,00 TL) ve 4,00 TL (1.004,00 TL) hesaplamaktadır.
- **H-08 (R-1.4):** `AccountServiceWhiteBoxTest` içindeki `createAccount_negatifBakiye_reddedilmeli` beyaz kutu testi tarafından yakalanmıştır. Beklenen negatif `initialBalance` değerinin `IllegalArgumentException` (400) ile reddedilmesi iken, `createAccount` metodunda negatif bakiye kontrolü bulunmadığından eksi bakiyeli hesap oluşturulabilmektedir.
- **H-09 (R-10.2):** `AccountControllerIntegrationTest` içindeki `getAccount_bulunamayan_404Donmeli` entegrasyon testiyle yakalanmış ve canlı serviste Postman üzerinden de doğrulanmıştır. Beklenen var olmayan hesap sorgusunda `404 Not Found` yanıtı dönmesi iken, `AccountController.getAccount` metodu `findAccount(...).orElse(ResponseEntity.ok(null))` kullandığından `200 OK` ve `null` gövde dönmektedir.

---

## 10. Sonuç ve Değerlendirme

Bu çalışmada BankAccount API sistemi; statik analiz, kara kutu (31 test: denklik sınıfı bölümleme, sınır değer analizi, karar tablosu ve durum geçiş teknikleri), beyaz kutu (16 test), katmanlar arası entegrasyon (18 MockMvc testi ile 200, 201, 400, 404, 409 ve 422 HTTP durum kodları), BDD (5 feature dosyası, 11 senaryo) ve TDD (sahibe göre arama özelliği için kırmızı/yeşil/refactor döngüsü) yaklaşımlarıyla çok katmanlı biçimde test edilmiştir. Fonksiyonel ve API düzeyindeki doğrulama, 14 istekten oluşan Postman koleksiyonu ile canlı servis üzerinde yinelenmiş; performans davranışı ise JMeter altında yük, stres ve dayanıklılık (soak) senaryolarıyla ölçülmüştür.

Yürütülen testler sonucunda gereksinimlerle çelişen toplam 9 kasıtlı hata (`H-01`–`H-09`) tespit edilmiş; bunların 6'sı kara kutu, 2'si beyaz kutu ve 1'i entegrasyon testleriyle ortaya çıkarılmıştır. Finansal tutarlılık ve veri bütünlüğü açısından en kritik bulgular, bakiye sıfırlanmadan hem aktif hem dondurulmuş hesapların kapatılabilmesine yol açan `H-03` ile hesap açılışında negatif başlangıç bakiyesini engellemeyen `H-08` hatalarıdır. Bunların yanında sınır değeri ve iş kuralı eksikliklerinden kaynaklanan 0 TL para yatırma (`H-01`), tam bakiye çekememe (`H-02`), aynı hesaba (`H-04`) veya dondurulmuş/kapatılmış hedef hesaba (`H-05`) transfer yapabilme, PREMIUM hesapta 20.000 TL günlük çekim sınırının reddedilmesi (`H-06`), faiz hesabında tamsayı aritmetiği nedeniyle kuruş kaybı oluşması (`H-07`) ve bulunamayan hesap sorgusunda 404 yerine 200 ile boş gövde dönülmesi (`H-09`) hatalarının tamamı `@Tag("hata")` ile etiketlenerek hem yerelde hem de Postman aracılığıyla canlı serviste doğrulanmıştır.

- **Kapsama (Coverage):** Tüm test gruplarının (normal + @hata) birleşimiyle `AccountService` sınıfında %98,2 dal kapsamı (55/56 dal) ile %100 komut ve satır kapsamı (589/589 komut, 114/114 satır) elde edilerek ≥%80 hedefi fazlasıyla aşılmıştır. Kapsanmayan tek dal, TDD ile eklenen `searchByOwner` metodundaki erişilemez savunma amaçlı null kontrolüdür.
- **Statik Analiz ve Test Durumu:** Checkstyle denetimi 0 ihlal ile tamamlanmış; `@Tag("hata")` dışındaki tüm normal testler, BDD senaryoları ve TDD testleri yeşil geçmiştir.
- **CI Yapılandırması:** GitHub Actions iş akışı; Checkstyle kontrolü, derleme, normal testlerin (`-DexcludedGroups=hata`) zorunlu koşumu, hata testlerinin (`-Dgroups=hata`) ayrıştırılarak özetlenmesi ve JaCoCo, Surefire ile Checkstyle çıktılarının artifact olarak üretilmesi adımlarıyla şartnameye uygun biçimde yapılandırılmıştır.
- **Canlı Servis ve Performans:** Canlı serviste 9 hatanın tamamı Postman doğrulama klasörüyle teyit edilmiş; JMeter ölçümlerinde servis normal yükte (50 kullanıcı, 135.158 istek) ortalama 113 ms yanıt süresi ve %0,00 hata oranıyla çalışmış, 1000 kullanıcıya tırmanan stres testinde ~266 istek/sn tavanında çökmeden yavaşlamış (%0,02 hata) ve 2 saatlik soak testinde (287.896 istek) %0,01 hata oranıyla kararlılığını korumuştur.
