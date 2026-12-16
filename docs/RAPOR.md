# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Görkem Mutlu\
**Öğrenci No:** 24010903082\
**Tarih:** 16 Aralık 2026\
**Kısım 1 Repo URL (BankAccount):** https://github.com/g0rkm/bil002-bankaccount-24010903082\
**Kısım 2 Repo URL (Selenium + Cucumber):** https://github.com/g0rkm/bil002-selenium-24010903082

> **Bölüm 1–10** Kısım 1'i (BankAccount API testleri), en sondaki **Kısım 2** başlığı ise Selenium + Cucumber web otomasyonu çalışmasını kapsar.

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

Projede statik kod analizi aracı olarak `pom.xml` ve `checkstyle.xml` ile yapılandırılan **Checkstyle** (`maven-checkstyle-plugin`, `failOnViolation=true`) kullanılmıştır; **SonarQube kullanılmamıştır**.

Yerel çalıştırmada `mvn checkstyle:check` komutu **`You have 0 Checkstyle violations.`** çıktısı ve **`BUILD SUCCESS`** durumuyla **0 ihlal** ile tamamlanmıştır. Aynı doğrulama, CI pipeline'ında (`.github/workflows/ci.yml`) `mvn -B checkstyle:check` adımıyla `main` ve `develop` dallarına yapılan her `push` ve `pull_request` üzerinde otomatik olarak çalıştırılmaktadır.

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
| `deposit_kapaliHesap_reddedilmeli` | Bakiyesi `0.0` iken kurallara uygun kapatılmış `CLOSED` `STANDARD` hesap (R-7.2), `deposit(no, 100.0)` | `InvalidAccountStateException` fırlatılarak reddedilir (R-2.3) | `InvalidAccountStateException` fırlatıldı | ✔ |
| `deposit_olmayanHesap_reddedilmeli` | Sistemde olmayan hesap (`"9999999999"`), `deposit("9999999999", 100.0)` | `AccountNotFoundException` fırlatılarak reddedilir (R-2.1) | `AccountNotFoundException` fırlatıldı | ✔ |
| `createAccount_gecerliStandart_basarili` | `createAccount("Görkem", "STANDARD", 100.0)` | `ACTIVE` hesap; bakiye `100.0`; 10 haneli, yalnızca rakamlı, ilk hanesi 0 olmayan numara (R-1.2, R-1.6, §2.1) | Beklendiği gibi oluşturuldu | ✔ |
| `createAccount_gecerliPremium_basarili` | `createAccount("Görkem", "PREMIUM", 2500.0)` | `ACTIVE` `PREMIUM` hesap; bakiye `2500.0` (R-1.2, R-1.6) | Beklendiği gibi oluşturuldu | ✔ |
| `createAccount_kucukHarfTur_reddedilmeli` | `createAccount("Görkem", "standard", 100.0)` | `IllegalArgumentException` ile reddedilir (R-1.2 — birebir büyük harf) | `IllegalArgumentException` fırlatıldı | ✔ |
| `createAccount_nullTur_reddedilmeli` | `createAccount("Görkem", null, 100.0)` | `IllegalArgumentException` ile reddedilir (R-1.2) | `IllegalArgumentException` fırlatıldı | ✔ |
| `createAccount_bosluktanOlusanAd_reddedilmeli` | `createAccount("   ", "STANDARD", 100.0)` (ad yalnızca üç boşluk karakterinden oluşur) | `IllegalArgumentException` ile reddedilir (R-1.1) | `IllegalArgumentException` fırlatıldı | ✔ |
| `createAccount_nullBaslangicBakiyesi_sifirKabul` | `createAccount("Görkem", "STANDARD", null)` | Hesap açılır; bakiye `0.0` (R-1.3) | Bakiye `0.0` | ✔ |
| `createAccount_negatifBaslangicBakiyesi_reddedilmeli` | `createAccount("Görkem", "STANDARD", -0.01)` | `IllegalArgumentException` ile reddedilir (R-1.4) | İstisna fırlatılmadı; negatif bakiyeli hesap açıldı | ✘ (H-08) |
| `withdraw_dondurulmusHesap_reddedilmeli` | `FROZEN` `STANDARD` hesap (bakiye: `1000.0`), `withdraw(no, 100.0)` | `InvalidAccountStateException` ile reddedilir; bakiye `1000.0` kalır (R-3.3, §4.3) | İstisna fırlatılmadı; çekim gerçekleşti (bakiye `900.0`) | ✘ (H-11) |
| `deposit_reddedilenDeneme_FAILEDKaydiOlusmali` | `ACTIVE` `STANDARD` hesap (bakiye: `100.0`), limit aşan `deposit(no, 20000.0)` ardından işlem geçmişi | Yatırma `LimitExceededException` ile reddedilir; geçmişte `DEPOSIT`/`FAILED`, tutar `20000.0`, `balanceAfter` `100.0` kaydı oluşur (R-2.7, §6) | Yatırma reddedildi ancak geçmişte hiç kayıt yok | ✘ (H-13) |
| `withdraw_reddedilenDeneme_FAILEDKaydiOlusmali` | `ACTIVE` `STANDARD` hesap (bakiye: `100.0`), yetersiz bakiyeli `withdraw(no, 500.0)` ardından işlem geçmişi | Çekim `InsufficientBalanceException` ile reddedilir; geçmişte `WITHDRAWAL`/`FAILED`, tutar `500.0`, `balanceAfter` `100.0` kaydı oluşur (R-3.8, §6) | Çekim reddedildi ancak geçmişte hiç kayıt yok | ✘ (H-13) |

### 2.2 Sınır Değer Analizi (BVA)

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|
| `deposit_sifirTL_sinirDegeri` | Yatırma tutarı (`STANDARD`) | Alt sınır noktası (`0`) | `0.0` (bakiye: `100.0`) | `IllegalArgumentException` ile reddedilir (R-2.2) | İstisna fırlatılmadı; `0.0` TL kabul edildi | ✘ (H-01) |
| `deposit_birKurus_minimumGecerli` | Yatırma tutarı (`STANDARD`) | Alt sınır üstü min. geçerli (`0,01`) | `0.01` (bakiye: `100.0`) | Başarılı; yeni bakiye `100.01` (R-2.2, G-1) | Başarılı; yeni bakiye `100.01` | ✔ |
| `deposit_standartMaksimum_10000TL` | Yatırma tutarı (`STANDARD`) | Üst sınır noktası (`10.000` dâhil) | `10000.0` (bakiye: `100.0`) | Başarılı; yeni bakiye `10100.0` (R-2.4) | Başarılı; yeni bakiye `10100.0` | ✔ |
| `deposit_standartMaksimumuAsan_10000_01TL` | Yatırma tutarı (`STANDARD`) | Üst sınır üstü (`10.000,01`) | `10000.01` (bakiye: `100.0`) | `LimitExceededException` ile reddedilir (R-2.4) | `LimitExceededException` fırlatıldı | ✔ |
| `deposit_premiumMaksimum_50000TL` | Yatırma tutarı (`PREMIUM`) | Üst sınır noktası (`50.000` dâhil) | `50000.0` (bakiye: `100.0`) | Başarılı; yeni bakiye `50100.0` (R-2.4) | Başarılı; yeni bakiye `50100.0` | ✔ |
| `deposit_premiumMaksimumuAsan_50000_01TL` | Yatırma tutarı (`PREMIUM`) | Üst sınır üstü (`50.000,01`) | `50000.01` (bakiye: `100.0`) | `LimitExceededException` ile reddedilir (R-2.4) | `LimitExceededException` fırlatıldı | ✔ |
| `withdraw_tamBakiye_cekilebilmeli` | Çekim tutarı (`STANDARD`) | Üst sınır noktası (`amount == bakiye`) | `100.0` (bakiye: `100.0`) | Başarılı; yeni bakiye `0.0` (R-3.4) | `InsufficientBalanceException` fırlatıldı (`amount >= account.getBalance()`) | ✘ (H-02) |
| `withdraw_bakiyedenFazla_reddedilmeli` | Çekim tutarı (`STANDARD`) | Bakiye üstü (`amount > bakiye`) | `1000.0` (bakiye: `100.0`) | `InsufficientBalanceException` ile reddedilir (R-3.4) | `InsufficientBalanceException` fırlatıldı | ✔ |
| `withdraw_gunlukLimitTam_5000_cekilebilmeli` | Günlük çekim tutarı (`STANDARD`) | Günlük limit noktası (`5.000` dâhil) | `5000.0` (bakiye: `10000.0`) | Başarılı; yeni bakiye `5000.0` (R-3.5) | Başarılı; yeni bakiye `5000.0` | ✔ |
| `withdraw_gunlukLimitiAsan_5000_01_reddedilmeli` | Günlük çekim tutarı (`STANDARD`) | Günlük limit üstü (`5.000,01`) | `5000.01` (bakiye: `10000.0`) | `LimitExceededException` ile reddedilir (R-3.5) | `LimitExceededException` fırlatıldı | ✔ |
| `withdraw_premiumGunlukLimitTam_20000_cekilebilmeli` | Günlük çekim tutarı (`PREMIUM`) | Günlük limit noktası (`20.000` dâhil) | `20000.0` (bakiye: `30000.0`) | Başarılı; yeni bakiye `10000.0` (R-3.5) | `LimitExceededException` fırlatıldı (`total >= PREMIUM_DAILY_WITHDRAWAL_LIMIT`) | ✘ (H-06) |
| `limit_premiumGunlukLimitiAsan_reddedilmeli` | Günlük çekim tutarı (`PREMIUM`) | Günlük limit üstü (`20.000,01`) | `20000.01` (bakiye: `30000.0`) | `LimitExceededException` ile reddedilir; bakiye değişmez (R-3.5) | `LimitExceededException` fırlatıldı | ✔ |
| `createAccount_sifirBaslangicBakiyesi_kabul` | Başlangıç bakiyesi | Alt sınır noktası (`0` dâhil) | `0.0` | Hesap `ACTIVE` açılır; bakiye `0.0` (R-1.4) | Bakiye `0.0`, durum `ACTIVE` | ✔ |
| `createAccount_negatifBaslangicBakiyesi_reddedilmeli` | Başlangıç bakiyesi | Alt sınır altı (`-0,01`) | `-0.01` | `IllegalArgumentException` ile reddedilir (R-1.4) | Hesap açıldı | ✘ (H-08) |

### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 |
|---|---|---|---|---|---|---|---|
| **Koşul C1:** `amount > 0` (R-4.1) | E | H (`0.0`) | E | E | E | E | E |
| **Koşul C2:** Her iki hesap mevcut (R-4.2) | E | E | H (`"9999999999"`) | E | E | E | E |
| **Koşul C3:** `fromAccount != toAccount` (R-4.4) | E | E | E | H (aynı hesap) | E | E | E |
| **Koşul C4:** Kaynak hesap `ACTIVE` (R-4.3) | E | E | E | E | H (`FROZEN`) | E | E |
| **Koşul C5:** Hedef hesap `ACTIVE` (R-4.3) | E | E | — | E | E | H (`FROZEN`) | E |
| **Koşul C6:** Kaynak bakiye >= `amount` (R-4.5) | E | E | E | E | E | E | H (`100.0 < 200.0`) |
| **Eylem (Beklenen):** | Transfer başarılı (`500→300`, `100→300`) | Ret (`IllegalArgumentException`) | Ret (`AccountNotFoundException`) | Ret (`IllegalArgumentException`) | Ret (`InvalidAccountStateException`) | Ret (`InvalidAccountStateException`) | Ret (`InsufficientBalanceException`) |
| **Eylem (Gerçekleşen):** | Transfer başarılı (`300.0`, `300.0`) | `IllegalArgumentException` fırlatıldı | `AccountNotFoundException` fırlatıldı | İstisna fırlatılmadı; aynı hesaba transfer geçti | `InvalidAccountStateException` fırlatıldı | İstisna fırlatılmadı; `FROZEN` hedefe transfer geçti | `InsufficientBalanceException` fırlatıldı |
| **Test ID** | `transfer_ikisiDeAktif_basarili` | `transfer_sifirTutar_reddedilmeli` | `transfer_olmayanHedefHesap_reddedilmeli` | `transfer_ayniHesap_reddedilmeli` | `transfer_kaynakDondurulmus_reddedilmeli` | `transfer_hedefDondurulmus_reddedilmeli` | `transfer_yetersizBakiye_reddedilmeli` |
| **Sonuç** | ✔ | ✔ | ✔ | ✘ (H-04) | ✔ | ✘ (H-05) | ✔ |

#### Limit Kuralları Karar Tablosu (Hesap Türü × Tutar)

Bölüm 3'teki limitler hesap türüne göre değiştiğinden, aynı tutarın iki hesap türünde farklı sonuç verdiği kombinasyonlar seçilmiştir. L2/L3, aynı `20.000 TL` yatırma tutarının hesap türüne göre farklı sonuç verdiğini gösterir; L7 ise `STANDARD` günlük çekim limitini (`5.000 TL`, L5/L6) aşan `10.000 TL`'lik çekimin `PREMIUM` hesapta kabul edildiğini gösterir.

| Koşul / Eylem | L1 | L2 | L3 | L4 | L5 | L6 | L7 | L8 |
|---|---|---|---|---|---|---|---|---|
| **Koşul C1:** Hesap türü | STANDARD | STANDARD | PREMIUM | PREMIUM | STANDARD | STANDARD | PREMIUM | PREMIUM |
| **Koşul C2:** İşlem | Yatırma | Yatırma | Yatırma | Yatırma | Çekim | Çekim | Çekim | Çekim |
| **Koşul C3:** Tutar (çekimde günlük toplam) | `10.000` | `20.000` | `20.000` | `50.000,01` | `3.000 + 2.000 = 5.000` | `3.000 + 2.000,01` | `10.000` | `20.000,01` |
| **Koşul C4:** Türün limitini aşıyor mu? | H | E | H | E | H | E | H | E |
| **Eylem (Beklenen):** | Kabul (R-2.4) | Ret, 422 | Kabul | Ret, 422 | Kabul (R-3.5) | Ret, 422 | Kabul | Ret, 422 |
| **Eylem (Gerçekleşen):** | Kabul | `LimitExceededException` | Kabul | `LimitExceededException` | Kabul | `LimitExceededException` | Kabul | `LimitExceededException` |
| **Test ID** | `deposit_standartMaksimum_10000TL` | `limit_standartHesap_20000Yatirma_reddedilmeli` | `limit_premiumHesap_20000Yatirma_kabul` | `deposit_premiumMaksimumuAsan_50000_01TL` | `limit_standartGunlukKumulatif_5000_kabul` | `limit_standartGunlukKumulatif_asim_reddedilmeli` | `limit_premiumHesap_10000Cekim_kabul` | `limit_premiumGunlukLimitiAsan_reddedilmeli` |
| **Sonuç** | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |

> `STANDARD` yatırmadaki tam sınır noktası (`10.000`) bu tabloda L1 olarak yer alır. `PREMIUM` günlük çekimin tam sınır noktası (`20.000`) ise bu tabloda değil, BVA tablosunda (`withdraw_premiumGunlukLimitTam_20000_cekilebilmeli`) test edilmiştir; bu noktadaki çekimin reddedilmesi **H-06** olarak raporlanmıştır.

### 2.4 Durum Geçiş

Gereksinimler §4.2 tablosundaki **11 satırın tamamı** (geçerli ve geçersiz geçişler) test edilmiştir; tablo §4.2 satır sırasıyla verilmiştir.

| Test ID | §4.2 Satırı | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---|---|---|---|---|---|---|
| `hesap_aktiftenDonduruldu` | 1 | `ACTIVE` (bakiye: `100.0`) | `freezeAccount` | `FROZEN` (R-5.1, R-5.2) | `FROZEN` | ✔ |
| `hesap_aktifHesapCozulemez` | 2 | `ACTIVE` (bakiye: `100.0`) | `unfreezeAccount` | `ACTIVE` (ret — `InvalidAccountStateException`, R-6.1) | `ACTIVE` (`InvalidAccountStateException` fırlatıldı) | ✔ |
| `hesap_aktiftenKapali` | 3 | `ACTIVE` (bakiye: `0.0`) | `closeAccount` | `CLOSED` (R-7.1, R-7.2, R-7.3) | `CLOSED` | ✔ |
| `hesap_bakiyeliHesapKapatilamaz` | 4 | `ACTIVE` (bakiye: `100.0`) | `closeAccount` | `ACTIVE` (ret — `InvalidAccountStateException`, R-7.2) | `CLOSED` (istisna fırlatılmadı; bakiyeli hesap kapatıldı) | ✘ (H-03) |
| `hesap_dondurulmusHesapTekrarDondurulamaz` | 5 | `FROZEN` (bakiye: `100.0`) | `freezeAccount` | `FROZEN` (ret — `InvalidAccountStateException`, R-5.1) | `FROZEN` (istisna fırlatılmadı; işlem kabul edildi) | ✘ (H-10) |
| `hesap_donduruldutanAktife` | 6 | `FROZEN` (bakiye: `100.0`) | `unfreezeAccount` | `ACTIVE` (R-6.1, R-6.2) | `ACTIVE` | ✔ |
| `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` | 7 | `FROZEN` (bakiye: `0.0`) | `closeAccount` | `CLOSED` (R-7.1, R-7.2) | `CLOSED` | ✔ |
| `hesap_dondurulmusHesapKapatma_bakiyeVarsa` | 8 | `FROZEN` (bakiye: `100.0`) | `closeAccount` | `FROZEN` (ret — `InvalidAccountStateException`, R-7.2) | `CLOSED` (istisna fırlatılmadı; bakiyeli hesap kapatıldı) | ✘ (H-03) |
| `hesap_kapaliHesapDondurulamaz` | 9 | `CLOSED` (bakiye: `0.0`) | `freezeAccount` | `CLOSED` (ret — `InvalidAccountStateException`, R-5.1) | `CLOSED` (`InvalidAccountStateException` fırlatıldı) | ✔ |
| `hesap_kapaliHesapYenidenAcilamaz` | 10 | `CLOSED` (bakiye: `0.0`) | `unfreezeAccount` | `CLOSED` (ret — `InvalidAccountStateException`, R-7.4) | `CLOSED` (`InvalidAccountStateException` fırlatıldı) | ✔ |
| `hesap_kapaliHesapTekrarKapatilamaz` | 11 | `CLOSED` (bakiye: `0.0`) | `closeAccount` | `CLOSED` (ret — `InvalidAccountStateException`, R-7.1) | `CLOSED` (`InvalidAccountStateException` fırlatıldı) | ✔ |

Ret beklenen satırlarda (2, 4, 5 ve 8–11) testler, istisnanın yanı sıra işlem sonrasındaki hesap durumunu da `getAccount(...).getStatus()` ile doğrular. `@hata` etiketli testlerde (satır 4, 5 ve 8) bu doğrulamalar `assertAll` ile birlikte çalıştırılır. Böylece istisna fırlatılmasa da gerçekleşen durum test çıktısında görülür: satır 4'te `expected: <ACTIVE> but was: <CLOSED>`, satır 8'de `expected: <FROZEN> but was: <CLOSED>`. Satır 5'te ise durumun `FROZEN`, bakiyenin `100.0` kaldığı doğrulanır ve yalnızca istisna beklentisi başarısız olur.

---

## 3. Beyaz Kutu Test Sonuçları

Beyaz kutu testleri, `AccountService` kaynak kodu incelenerek tüm karar noktaları, kısa devre (`||`, `&&`) alt dalları, `null` kontrolleri ve geçersiz durum geçişleri hedeflenerek `src/test/java/tr/edu/sakarya/bil002/whitebox/AccountServiceWhiteBoxTest.java` sınıfında **17 test metodu** olarak yazılmıştır. Kapsama ölçümleri JaCoCo raporu (`docs/kapsama/jacoco.csv`) üzerinden `tr.edu.sakarya.bil002.service` paketi için hesaplanmıştır.

JaCoCo HTML raporu (`target/site/jacoco/index.html`) ve `docs/kapsama/jacoco.csv`, sınıflar Maven ile temiz derlendikten sonra tüm test grupları birlikte çalıştırılarak üretilmiştir: `mvn clean test jacoco:report -Dmaven.test.failure.ignore=true`. Bu koşumda `@hata` testlerinin beklenen kırmızı sonucu raporun üretilmesini engellemez. `clean` adımı ölçümün tekrarlanabilirliği için gereklidir. IDE'nin (VS Code Java eklentisi) aynı `target/classes` klasörüne Eclipse derleyicisiyle (ECJ) yazdığı sınıflar kullanıldığında satır sayıları (servis paketinde `128` yerine `130`) ve bazı sınıfların komut sayıları (ör. `AccountStatus` enum'unda `21` yerine `34`) farklı çıkar; servis paketinin dal (`55/56`), komut (`655/655`) ve metot (`28/28`) değerleri ise iki derlemede de aynıdır. Paket/sınıf bazlı kapsama ekran görüntüsü aynı koşuma aittir:

![JaCoCo Kapsama Raporu](img/jacoco-kapsama.png)

- **Branch Coverage:** %98,2 (`tr.edu.sakarya.bil002.service` paketi: `55 / 56` — `AccountService`: `55/56`, `TransactionService`: `0/0`). Hedef ≥%80 fazlasıyla karşılanmıştır. Kapsanmayan tek dal, TDD ile eklenen `searchByOwner` metodundaki `getOwnerName() != null` savunma amaçlı null kontrolüdür; kalıcı hesaplarda `ownerName` hiçbir zaman null olmadığından bu dal normal akışta erişilemezdir.
- **Statement Coverage:** %100 (`tr.edu.sakarya.bil002.service` paketi instruction kapsamı: `655 / 655` — `AccountService`: `589/589`, `TransactionService`: `66/66`; satır kapsamı: `128 / 128`)

### Servis Paketi JaCoCo Kapsama Özeti

| Sınıf | Instruction (Statement) | Branch (Dal) | Line (Satır) | Method |
|-------|-------------------------|--------------|--------------|--------|
| `AccountService` | 589 / 589 (%100) | 55 / 56 (%98,2) | 114 / 114 (%100) | 23 / 23 (%100) |
| `TransactionService` | 66 / 66 (%100) | 0 / 0 (dal yok) | 14 / 14 (%100) | 5 / 5 (%100) |
| **Toplam (`tr.edu.sakarya.bil002.service`)** | **655 / 655 (%100)** | **55 / 56 (%98,2)** | **128 / 128 (%100)** | **28 / 28 (%100)** |

### Metot, Dal ve Beyaz Kutu Test Eşleşmeleri

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| `createAccount` | `ownerName == null` (null ad alt dalı) | `createAccount_nullAd_reddedilmeli` | Evet |
| `createAccount` | `ownerName.isBlank()` (boş ad alt dalı) | `createAccount_bosAd_reddedilmeli` | Evet |
| `createAccount` | `!STANDARD.equals(accountType) && !PREMIUM.equals(accountType)` (geçersiz hesap türü) | `createAccount_gecersizTur_reddedilmeli` | Evet |
| `createAccount` | `initialBalance != null ? initialBalance : 0.0` (`null` bakiye dalı) | `createAccount_nullBakiye_sifirKabul` | Evet |
| `createAccount` | `initialBalance < 0` kontrolü (negatif başlangıç bakiyesi) | `createAccount_negatifBakiye_reddedilmeli` | Kodda dal yok (H-08 tespit edildi) |
| `deposit` | `amount == null` (null tutar alt dalı) | `deposit_nullTutar_reddedilmeli` | Evet |
| `withdraw` | `amount == null` (null tutar alt dalı) | `withdraw_nullTutar_reddedilmeli` | Evet |
| `withdraw` | `amount <= 0` (`0.0` sınır değeri) | `withdraw_sifirTutar_reddedilmeli` | Evet |
| `withdraw` | `amount <= 0` (negatif tutar) | `withdraw_negatifTutar_reddedilmeli` | Evet |
| `withdraw` (`checkDailyWithdrawalLimit`) | `STANDARD` hesap günlük limit aşımı (`total > STANDARD_DAILY_WITHDRAWAL_LIMIT`, `5000.0`) | `withdraw_gunlukLimitKontrol_standart` | Evet |
| `withdraw` (`checkDailyWithdrawalLimit`) | `PREMIUM` hesap günlük limit aşımı (`total >= PREMIUM_DAILY_WITHDRAWAL_LIMIT`, `20000.0`) | `withdraw_gunlukLimitKontrol_premium` | Evet |
| `transfer` | `amount == null` (null tutar alt dalı) | `transfer_nullTutar_reddedilmeli` | Evet |
| `calculateInterest` | `PREMIUM.equals(accountType) ? 5 : 3` (`STANDARD` / `false` dalı) | `calculateInterest_standartHesap_dogruFaiz` | Evet (H-07 tespit edildi) |
| `calculateInterest` | `PREMIUM.equals(accountType) ? 5 : 3` (`PREMIUM` / `true` dalı) | `calculateInterest_premiumHesap_dogruFaiz` | Evet (H-07 tespit edildi) |
| `freezeAccount` | `account.getStatus() == AccountStatus.CLOSED` (kapalı hesap dondurma) | `freeze_kapaliHesap_reddedilmeli` | Evet |
| `closeAccount` | `account.getStatus() == AccountStatus.CLOSED` (zaten kapalı hesabı kapatma) | `close_zatenKapali_reddedilmeli` | Evet |
| `withdraw` (`TransactionService.getDailyWithdrawalTotal`) | Günlük toplamın yalnızca bugünün çekimlerinden oluşması (dün tarihli kayıt repository ile hazırlanarak) | `withdraw_gunlukLimit_oncekiGunCekimleriSayilmamali` | Kodda tarih filtresi yok (H-12 tespit edildi) |

### Bulguların Kısa Değerlendirmesi

- `AccountServiceWhiteBoxTest` içindeki 17 testin 13'ü yeşil geçmiştir. Bunların 12'si mevcut doğrulama ve durum kontrol dallarının beklenen istisnaları (`IllegalArgumentException`, `LimitExceededException`, `InvalidAccountStateException`) ürettiğini, biri (`createAccount_nullBakiye_sifirKabul`) ise `null` başlangıç bakiyesinin `0.0` olarak kabul edildiğini doğrulamıştır.
- `@Tag("hata")` ile işaretlenen 4 beyaz kutu testi üç kaynak kod hatasını doğrudan ortaya çıkarmıştır:
  - **H-07 (`calculateInterest`):** `STANDARD` ve `PREMIUM` dallarının her ikisi de yürütülmesine karşın `account.getBalance().longValue() * annualRate / 100 / 12` tam sayı bölmesi kuruş hassasiyetini kaybetmektedir (1.000 TL için `STANDARD` 2,50 yerine 2,00; `PREMIUM` 4,17 yerine 4,00 hesaplanmaktadır).
  - **H-08 (`createAccount`):** Kaynak kodda `initialBalance < 0` kontrolü bulunmadığından negatif başlangıç bakiyesi (`-100.0`) reddedilmemektedir.
  - **H-12 (`TransactionService.getDailyWithdrawalTotal`):** Günlük çekim toplamı `findByAccountNumberAndTypeAndStatus` ile hesabın **tüm** başarılı çekimleri üzerinden hesaplanmakta, `timestamp` için "bugün" filtresi uygulanmamaktadır. Test, zamana bağlı kuralı sınamak için dün tarihli 5.000 TL'lik bir çekim kaydını `TransactionRepository` ile doğrudan ekleyerek başlangıç verisini kontrol etmiş; bugünkü 1.000 TL'lik çekim limit aşımı gerekçesiyle reddedilmiştir.

---

## 4. TDD Uygulaması

Test Odaklı Geliştirme (TDD) yaklaşımı, mevcut bankacılık API'sine yeni bir özellik eklenirken **Kırmızı (Red) → Yeşil (Green) → Yeniden Düzenleme (Refactor)** döngüsü izlenerek uygulanmıştır.

- **Özellik:** Hesap sahibine göre arama (`GET /api/accounts?owner=...`). `owner` sorgu parametresi verildiğinde, `ownerName` alanı aranan metni büyük/küçük harfe duyarsız olarak içeren hesapları filtreleyip döndürür; parametre verilmediğinde veya boş bırakıldığında mevcut davranışı koruyarak tüm hesapları listeler.
- **Kırmızı (Red):** Uygulama kodunda herhangi bir değişiklik yapılmadan önce `src/test/java/tr/edu/sakarya/bil002/tdd/OwnerSearchTest.java` dosyasında `@SpringBootTest` ve `@AutoConfigureMockMvc` (`MockMvc`) kullanılarak beklenen davranışı tanımlayan 2 test yazılmıştır:
  - `ownerAramasi_sadeceEslesenHesaplariDondurur`: `ZZArananSahip` ve `ZZBaskaSahip` adlarıyla iki hesap oluşturup `GET /api/accounts?owner=ZZArananSahip` isteğinde yalnızca eşleşen 1 hesabın dönmesini doğrular.
  - `ownerAramasi_buyukKucukHarfDuyarsiz`: `ZZKaraMustafa` hesabı oluşturulduktan sonra `GET /api/accounts?owner=zzkaramustafa` isteğinde büyük/küçük harfe duyarsız eşleşmeyle 1 hesabın dönmesini doğrular.

  Özellik henüz geliştirilmediği için `owner` parametresi yok sayılmış ve endpoint tüm hesapları döndürmüştür. Eşleşmeyen hesapları da içeren bu sonuç nedeniyle filtreleme testi başarısız olmuş ve döngünün kırmızı aşaması elde edilmiştir:

  ```text
  Tests run: 2, Failures: 1, Errors: 0, Skipped: 0
  OwnerSearchTest.ownerAramasi_sadeceEslesenHesaplariDondurur:38 JSON path "$.length()" expected:<1> but was:<3>
  ```

  İki testten yalnızca biri kırmızı olmuştur. JUnit 5'in varsayılan metot sırasında `ownerAramasi_buyukKucukHarfDuyarsiz` önce çalışmıştır. Boş test veritabanında yalnızca bu testin oluşturduğu tek hesap bulunduğundan, filtre uygulanmadan da beklenen sonuç (1 hesap, `ZZKaraMustafa`) dönmüş ve test tesadüfen geçmiştir. Ardından çalışan `ownerAramasi_sadeceEslesenHesaplariDondurur` önceki testin hesabıyla birlikte 3 hesap gördüğü için başarısız olmuştur. Dolayısıyla büyük/küçük harf testi kırmızı aşamada özelliğin eksikliğini kanıtlamamıştır; testlerin aynı veritabanını paylaşması ve çalışma sırası sonucu etkilemiştir. Bu durum, kırmızı commit'i (`1612831`) tek başına yeniden çalıştırarak doğrulanmıştır.

- **Yeşil (Green):** Başarısız olan testi geçirmek için gereken en küçük kod değişikliği iki dosyada yapılmıştır:
  - `src/main/java/tr/edu/sakarya/bil002/service/AccountService.java`: `@Transactional(readOnly = true)` anotasyonlu `searchByOwner(String owner)` metodu eklenmiştir. `owner` değeri `null` veya boş (`isBlank()`) ise `getAllAccounts()` çağrılır; aksi durumda `accountRepository.findAll()` sonucu `ownerName != null` ve büyük/küçük harfe duyarsız içerme (`toLowerCase().contains(aranan)`) koşuluyla filtrelenerek döndürülür.
  - `src/main/java/tr/edu/sakarya/bil002/controller/AccountController.java`: `@GetMapping` ile tanımlı `getAllAccounts` metoduna opsiyonel `@RequestParam(required = false) String owner` parametresi eklenmiştir. İlk aşamada `if (owner != null)` kontrolü ile `accountService.searchByOwner(owner)`, aksi durumda `accountService.getAllAccounts()` çağrılmış ve her iki test de geçmiştir.
- **Yeniden düzenleme (Refactor):** `AccountService.searchByOwner(String owner)` metodu `owner` değerinin `null` veya boş olması hâlinde zaten tüm hesapları döndürdüğü için `AccountController.getAllAccounts` içindeki `if (owner != null)` dallanması gereksiz bulunarak kaldırılmıştır. Controller metodu tek satırlık `return ResponseEntity.ok(accountService.searchByOwner(owner));` çağrısına sadeleştirilmiş; davranış değişmeden sahibe göre arama için yazılan iki TDD testinin yeşil kaldığı doğrulanmıştır.
- **İlgili commit'ler:**
  - `1612831` — `TDD kırmızı: sahibe göre arama testi (GET /api/accounts?owner=) - henüz başarısız`
  - `7015cd0` — `TDD yeşil: sahibe göre arama özelliğini uygula - test geçiyor`
  - `ead921a` — `TDD refactor: controller'daki gereksiz dallanmayi kaldir - testler yesil`
- **Döngü sonrası eklenen test:** TDD döngüsü tamamlandıktan sonra `6776740` commit'inde, boş `owner` parametresini (`GET /api/accounts?owner=`) sınayan üçüncü test `ownerAramasi_bosOwner_tumHesaplariDondurur` eklenmiştir. Bu test, `searchByOwner` içindeki `isBlank()` dalını kapsar. HTTP `200` yanıtını, yanıtın dizi biçiminde olduğunu, dönen kayıt sayısının sistemdeki toplam hesap sayısına eşit olduğunu ve testte açılan iki hesabın (`ZZBosOwnerBir`, `ZZBosOwnerIki`) listede yer aldığını doğrular. Kayıt sayısı ve içerik doğrulamaları teste teslim öncesinde eklenmiştir. Böylece `OwnerSearchTest` sınıfında toplam **3** test bulunmaktadır.

---

## 5. BDD Senaryoları

Projenin davranış odaklı geliştirme (BDD) testleri Cucumber kullanılarak hazırlanmıştır. Feature dosyaları `src/test/resources/features/` dizini altında, adım tanımları ise `src/test/java/tr/edu/sakarya/bil002/bdd/` paketi altındaki sınıflarda (`ParaCekmeAdimlari`, `TransferAdimlari`, `HesapDondurmaAdimlari`, `HesapKapatmaAdimlari`, `FaizAdimlari`) yer almaktadır; şablonla gelen `ornek_senaryo.feature` dosyasının adımları ise `ParaYatirmaAdimlari` sınıfındadır. Aynı adım cümlesi iki sınıfta tanımlanmamıştır. Adım tanımları HTTP katmanını değil, Spring bağlamındaki (`@SpringBootTest`) `AccountService` metotlarını doğrudan çağırır; senaryolar bu nedenle servis katmanındaki iş kurallarını davranış odaklı olarak doğrular. Örnek amaçlı `ornek_senaryo.feature` hariç **5 feature** dosyasında **13 senaryo** (4'ü `Scenario Outline` + `Examples`) bulunmaktadır; Examples satırlarıyla birlikte **22 senaryo örneği** çalışır. Kasıtlı bir hatayı yakalayan örnekler ayrı `@hata` etiketli `Examples` bloklarına veya `@hata` etiketli senaryolara ayrılmıştır; bunların dışındaki 16 örnek yeşil, `@hata` etiketli **6** örnek ise beklendiği gibi kırmızıdır.

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
| --- | :---: | --- | :---: |
| `para_cekme.feature` | 3 (2 Outline, 7 örnek) | Geçerli çekim; farklı tutarlarda çekim (Outline); bakiyeden fazla / günlük limit aşımı / sıfır tutar çekiminin reddi (Outline) | ✔ (6) / ✘ 1 örnek `@hata` (H-02) |
| `transfer.feature` | 2 | Hesaplar arası geçerli para transferi ve yetersiz bakiye durumunda transferin reddi | ✔ |
| `hesap_dondurma.feature` | 4 (1 Outline, 5 örnek) | Dondurma, tekrar aktifleştirme, dondurulmuş hesapta yatırma/çekim reddi (Outline), zaten dondurulmuş hesabı tekrar dondurma reddi | ✔ (3) / ✘ 2 örnek `@hata` (H-11, H-10) |
| `hesap_kapatma.feature` | 2 | Bakiyesi sıfır olan hesabın kapatılması ve kapalı hesabın tekrar kapatılmasının reddi | ✔ |
| `faiz.feature` | 2 (1 Outline, 6 örnek) | Gereksinimler §5.8 örnek tablosundaki değerlerle kuruşa yuvarlanmış aylık faiz (Outline); dondurulmuş hesaba faiz reddi | ✔ (3) / ✘ 3 örnek `@hata` (H-07) |
| **Toplam** | **13 senaryo / 22 örnek** | **16 örnek yeşil, 6 örnek `@hata` ile hata yakalıyor** | |

### Feature Bazında Senaryo Listesi

- **`para_cekme.feature` (Para Çekme İşlemi — `ParaCekmeAdimlari`)**
  - Geçerli miktarda para çekme
  - *Scenario Outline:* Bakiye ve günlük limit dahilinde farklı tutarlarda para çekme — Examples (bakiye − tutar = kalan): `1000 − 1 = 999`, `6000 − 5000 = 1000`; `@hata` Examples: tam bakiye `1000 − 1000 = 0` (R-3.4, **H-02**)
  - *Scenario Outline:* Kurala aykırı para çekme girişimi reddedilir — Examples: bakiyeden fazla (`1500`), günlük limit aşımı (`5001`), sıfır tutar (`0`)
- **`transfer.feature` (Para Transferi İşlemi — `TransferAdimlari`)**
  - Geçerli miktarda para transferi
  - Bakiyeden fazla para transferi girişimi
- **`hesap_dondurma.feature` (Hesap Dondurma ve Çözme — `HesapDondurmaAdimlari`)**
  - Aktif hesabı dondurma
  - Dondurulmuş hesabı tekrar aktifleştirme
  - *Scenario Outline:* Dondurulmuş hesapta para hareketi reddedilir ve bakiye korunur — Examples: yatırma; `@hata` Examples: çekim (R-3.3, **H-11**)
  - `@hata` Zaten dondurulmuş hesap tekrar dondurulamaz (R-5.1, **H-10**)
- **`hesap_kapatma.feature` (Hesap Kapatma — `HesapKapatmaAdimlari`)**
  - Bakiyesi sıfır hesabı kapatma
  - Zaten kapalı hesabı tekrar kapatma girişimi
- **`faiz.feature` (Faiz Uygulama — `FaizAdimlari`)**
  - *Scenario Outline:* Aylık faiz kuruşa yuvarlanarak bakiyeye eklenir — Examples (bakiye → yeni bakiye): `STANDARD 12000→12030.00`, `STANDARD 0→0.00`; `@hata` Examples: `STANDARD 1000→1002.50`, `PREMIUM 1000→1004.17`, `PREMIUM 2500.50→2510.92` (R-8.3, **H-07**)
  - Dondurulmuş hesaba faiz uygulama reddi

---

## 6. Entegrasyon ve API Testleri

Entegrasyon testleri `src/test/java/tr/edu/sakarya/bil002/integration/AccountControllerIntegrationTest.java` sınıfında `@SpringBootTest` ve `MockMvc` kullanılarak HTTP katmanından veritabanına kadar uçtan uca koşturulmuştur. Toplam **30** entegrasyon testi, `docs/API.md` içinde tanımlı **12** API ucunun tamamını ve `200`, `201`, `400`, `404`, `406`, `409`, `422` HTTP durum kodlarını kapsamaktadır. API-19…API-30 arasındaki 12 hatalı istek testinin 9'unda yalnızca durum kodu değil, §7'deki JSON hata gövdesinin `status` alanı (ve uygun testlerde `message` ile `path` alanları) da `jsonPath` ile doğrulanmıştır; API-21 ve API-26 ise beklenen `409` yerine `200` dönüldüğü için hatayı HTTP durum kodu düzeyinde yakalamaktadır. API-30'da istemci JSON kabul etmediğinden §7 JSON hata gövdesi yazılamaz; bu testte durum kodunun yanı sıra yanıt gövdesinin boş olduğu da (`content().string("")`) doğrulanır. Bu testlerden **26**'sı başarılı (`✔`) sonuçlanmış; `@Tag("hata")` ile işaretlenen **4** test (`API-01` / `H-09`, `API-12` / `H-04`, `API-21` / `H-10`, `API-26` / `H-11`) kasıtlı hataları HTTP katmanında yakalayarak beklenen kod yerine `200` dönüldüğünü (`✘`) kanıtlamıştır.

> `GET /api/accounts` (tüm hesaplar) ucu için Gereksinimler §7 ve API referansında bir iş kuralı hatası tanımlanmamıştır. Controller yalnızca `application/json` ürettiğini bildirdiğinden (`produces = MediaType.APPLICATION_JSON_VALUE`), bu ucun hatalı istek testi olarak desteklenmeyen bir yanıt biçimi (`Accept: application/xml`) isteyen API-30 yazılmış ve `406 Not Acceptable` beklenmiştir. Böylece **12/12** ucun her biri için en az bir başarılı ve bir hatalı istek testi bulunmaktadır.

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
| API-19 | POST | `/api/accounts/9999999999/freeze` (`freeze_olmayanHesap_404Donmeli`) | 404 | 404 | ✔ |
| API-20 | POST | `/api/accounts/{accountNumber}/freeze` — `CLOSED` hesap (`freeze_kapaliHesap_409Donmeli`) | 409 | 409 | ✔ |
| API-21 | POST | `/api/accounts/{accountNumber}/freeze` — `FROZEN` hesap (`freeze_dondurulmusHesap_409Donmeli`) | 409 | 200 | ✘ (H-10) |
| API-22 | POST | `/api/accounts/{accountNumber}/unfreeze` — `ACTIVE` hesap (`unfreeze_aktifHesap_409Donmeli`) | 409 | 409 | ✔ |
| API-23 | POST | `/api/accounts/{accountNumber}/close` — zaten `CLOSED` (`close_zatenKapali_409Donmeli`) | 409 | 409 | ✔ |
| API-24 | POST | `/api/accounts/9999999999/close` (`close_olmayanHesap_404Donmeli`) | 404 | 404 | ✔ |
| API-25 | POST | `/api/accounts/{accountNumber}/interest` — `FROZEN` hesap (`interest_dondurulmusHesap_409Donmeli`) | 409 | 409 | ✔ |
| API-26 | POST | `/api/accounts/{accountNumber}/withdraw` — `FROZEN` hesap (`withdraw_dondurulmusHesap_409Donmeli`) | 409 | 200 | ✘ (H-11) |
| API-27 | GET | `/api/accounts/9999999999/transactions` (`getTransactions_olmayanHesap_404Donmeli`) | 404 | 404 | ✔ |
| API-28 | GET | `/api/transactions/9999999999` (`transactionsAlternatifYol_olmayanHesap_404Donmeli`) | 404 | 404 | ✔ |
| API-29 | POST | `/api/transactions/transfer` — `toAccount` eksik (`transfer_eksikAlan_400Donmeli`) | 400 | 400 | ✔ |
| API-30 | GET | `/api/accounts` — `Accept: application/xml` (`getAllAccounts_desteklenmeyenFormat_406Donmeli`) | 406 | 406 | ✔ |

### Postman Koleksiyonu ve Canlı Doğrulama Özeti

Koleksiyonun tamamı (`docs/postman/bankaccount.postman_collection.json`) Postman Collection Runner ile canlı servis üzerinde tek seferde çalıştırılmış (16 Aralık 2026), sonuç `docs/postman/BankAccount API.postman_test_run` olarak dışa aktarılmıştır: **46** istek, **56** doğrulama; **41** geçen, **15** kırmızı. Servis adresi (`baseUrl`) ve hesap numaraları Postman ortamından (`BankAccount Canli`) okunur; ortam şablonu `docs/postman/bankaccount.postman_environment.json` dosyasındadır. (Dışa aktarılan dosyadaki ve ortam şablonundaki kişisel erişim token'ı `<TOKEN>` ile maskelenmiştir.)

- **Ana Akış (`01`–`14`, `09b`, `09c`):** **16** sıralı istekten oluşur; hesap açma, listeleme, sorgulama, para yatırma/çekme, transfer, işlem geçmişinin iki yolu (`/api/accounts/{no}/transactions` ve `/api/transactions/{no}`), faiz, dondurma/çözme, kapatma ve olmayan hesap kontrollerini kapsar. Hesap numaraları Postman ortam değişkenleriyle (`pm.environment.set`: `hesapNo`, `hesapNo2`, `hesapNo3`) istekler arasında taşınır. **25** doğrulamanın **24**'ü geçmiş; 14. istek olan `GET /api/accounts/9999999999` beklenen `404` yerine `200` dönerek **H-09** hatasını göstermiştir.
- **Canlı Hata Doğrulama (`HATA DOGRULAMA (canli) - H01..H11, H13`):** **30** istekten oluşur. Hesap gerektiren her hata için önce hazırlık (setup) istekleriyle ayrı bir hesap açılıp başlangıç durumu kurulur, ardından şartnamedeki doğru davranışı bekleyen doğrulama isteği gönderilir; açılan hesapların numaraları da ortam değişkenleriyle (`hA`…`hM`) taşınır. Klasördeki **17** hazırlık doğrulamasının tamamı geçmiş; **12** hatayı hedefleyen **14** doğrulama testinin tamamı kırmızı sonuçlanmıştır: `H-01`, `H-03`, `H-04`, `H-05`, `H-09`, `H-10`, `H-11` için `200`; `H-02`, `H-06` için `422`; `H-08` için `201`; `H-07` için beklenen `1002.50` bakiye doğrulamasının başarısız olması (yerel testte gerçekleşen bakiye `1002.00`); `H-11` kontrolünde dondurulmuş hesabın bakiyesinin `1000.0` olarak korunmaması; `H-13` için reddedilen yatırma ve çekim denemelerinden sonra `DEPOSIT`/`FAILED` ve `WITHDRAWAL`/`FAILED` kayıt doğrulamalarının başarısız olması. Dışa aktarılan çalıştırma dosyası yanıt gövdelerini değil yalnızca doğrulama sonuçlarını içerdiğinden kesin gerçekleşen değerler yerel testlerden alınmıştır.
- **Kapsam dışı:** Zamana bağlı **H-12** canlıda kurulamadığından klasörde yer almaz (gerekçe: Bölüm 9, H-12). Böylece Postman ile `H-12` dışındaki **12** hatanın (`H-01`–`H-11`, `H-13`) tamamı canlı ortamda doğrulanmıştır. Eşzamanlılığa bağlı `H-14` ise canlı serviste JMeter eşzamanlılık senaryosuyla doğrulanmıştır (Bölüm 7).
- **API ucu kapsamı:** `MockMvc` entegrasyon testleri ve canlı Postman koleksiyonu **12** API ucunun tamamını kapsar (**12/12**). `GET /api/transactions/{accountNumber}` alternatif işlem geçmişi yolu yerelde API-18 (başarılı sorgu) ve API-28 (olmayan hesap için `404`) ile, canlıda ise `09b` ve `09c` istekleriyle sınanmıştır: `09b` mevcut hesap için `200`, dizi yanıtı ve tüm kayıtların sorgulanan hesaba ait olduğunu; `09c` ise olmayan hesap (`9999999999`) için `404` döndüğünü doğrulamış, iki istekteki **4** doğrulamanın tamamı geçmiştir.

---

## 7. Performans Testi Sonuçları

JMeter performans testleri canlı servis üzerinde dört senaryoda koşulmuştur. Yük, stres ve dayanıklılık (soak) testlerinde her sanal kullanıcı döngüsünde kendi hesabıyla `hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET)` akışı çalışır. Eşzamanlılık testinde ise tüm sanal kullanıcılar **aynı hesaba** ya da **aynı iki hesap arasında** işlem yapar ve sonunda bakiye tutarlılığı doğrulanır. Test planları `performans/` altındadır: yük testi `bankaccount-yuk-testi.jmx`, stres testi `BankAccount-02-Stress.jmx`, dayanıklılık testi `BankAccount-03-Soak.jmx`, eşzamanlılık testi `BankAccount-04-Eszamanlilik.jmx`.

Yük, stres ve eşzamanlılık testleri 16 Aralık 2026'da komut satırından (`performans/kos-cli.bat`, GUI'siz) koşulmuştur. Her isteğin ham kaydı `performans/sonuclar/<senaryo>-canli-<zaman>/sonuc.jtl.gz` dosyasında saklanır. `performans/sabit_yuk_analizi.py` betiği bu kayıttan tüm koşumun ve **sabit yük aralığının** istatistiklerini ayrı ayrı (`sabit-yuk-ozet.csv`), 30 saniyelik dilimlerle zaman serisini (`zaman-serisi.csv`) çıkarır. Sabit yük aralığı, aktif kullanıcı sayısının (`allThreads`) hedef değere ulaştığı ilk örnekten hedefte kaldığı son örneğe kadar olan aralıktır; böylece tırmanış (ramp-up) ve kapanış dönemlerindeki düşük yüklü örnekler ayrı tutulur. Sayısal özet `performans/sonuclar/ozet-sonuclar.csv` ve `performans/sonuclar/SONUCLAR.md` dosyalarındadır.

| Senaryo | Kullanıcı Sayısı | Ölçüm Aralığı | İstek | Ort. Yanıt Süresi (ms) | 90p (ms) | 99p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|---------------|------:|-----------------------:|---------:|---------:|----------------------:|-------:|
| Yük Testi — sabit yük | 50 | 541 sn (60 sn tırmanıştan sonra) | 233.108 | 116 | 138 | 204 | 430.6 | %0.02¹ |
| Yük Testi — tüm koşum | 0 → 50 | 600 sn | 247.536 | 115 | 137 | 202 | 412.5 | %0.02¹ |
| Stres Testi — sabit yük | 1000 | 335 sn (300 sn tırmanıştan sonra) | 25.040 | 12751 | 16320 | 20015 | 74.8 | %0.00 |
| Stres Testi — tüm koşum | 0 → 1000 | 613 sn | 82.603 | 5535 | 13698 | 18524 | 134.7 | %0.00 |
| Dayanıklılık Testi (Soak — 2 saat)² | 20 | 2 saat | 287.896 | 498 | 1034 | 2160 | 40 | %0.01 |

> ¹ Yük testindeki 52 başarısız isteğin 35'i, testin ~240. saniyesinde kısa süreli `502 Bad Gateway` yanıtıdır (servisin önündeki ağ geçidi). Kalan 17'si, bu sırada hesabı açılamayan kullanıcıların ardından gönderdiği para yatırma isteklerinin `404` almasıdır.
>
> ² Soak testi 15 Aralık 2026'da JMeter arayüzüyle koşulmuş, değerler Aggregate Report'tan alınmıştır. Ham kayıt saklanmadığından zaman serisi ve sabit yük ayrımı yoktur (kullanıcı sayısı 60 sn'de 20'ye ulaşır, sonra 2 saat sabit kalır).
>
> Yüzdelikler, tüm örnekler sıralanarak en yakın sıra (*nearest-rank*) yöntemiyle hesaplanmıştır. JMeter HTML panosundaki istatistik tablosu yüzdelikleri varsayılan olarak yalnızca son 20.000 örnekten hesapladığından (`jmeter.reportgenerator.statistic_window`), tablodaki değerler panodan değil betikten alınmıştır. Panodan yalnızca zaman grafikleri kullanılmıştır.
>
> **İlk koşumlar:** Yük ve stres testlerinin 14–15 Aralık'taki ilk koşumları yeniden yapılmıştır. İlk yük testinde tırmanış süresi test süresine eşitti (600 sn), bu yüzden 50 kullanıcıya ancak testin sonunda ulaşılmıştı. İlk stres testinde ise ara ölçüm tırmanış dönemini de içeriyordu ve ham kayıt saklanmamıştı. İlk koşumların değerleri `performans/sonuclar/SONUCLAR.md` içinde arşivlenmiştir. Canlı servis paylaşımlı olduğundan ve koşumlar arasında veritabanında biriken hesap sayısı değiştiğinden, ilk koşumlarla yeni koşumlar doğrudan karşılaştırılmamıştır.

### Eşzamanlılık ve Bakiye Tutarlılığı Testi

`BankAccount-04-Eszamanlilik.jmx` planı, ödev rehberindeki "aynı iki hesap arasında eşzamanlı transfer (bakiye tutarlılığını da kontrol edin)" senaryosunu ve aynı hesaba eşzamanlı para yatırmayı sınar:

1. **Kurulum (setUp):** Her biri `10.000 TL` başlangıç bakiyeli `D` (yatırma), `A` ve `B` (transfer) hesapları açılır.
2. **Aynı hesaba eşzamanlı yatırma:** **50** iş parçacığı **20** tur boyunca `D` hesabına `10 TL` yatırır (**1000** istek). `Synchronizing Timer` her turda 50 isteği aynı anda serbest bırakır.
3. **Aynı iki hesap arasında eşzamanlı transfer:** **50** iş parçacığı **20** tur boyunca `10 TL` transfer eder (**1000** istek); çift numaralı iş parçacıkları `A → B`, tek numaralılar `B → A` yönünde çalışır.
4. **Kapanış (tearDown):** Son bakiyeler ve işlem geçmişleri okunur. `99d Tutarlilik sonucu` adlı JSR223 doğrulaması şunları karşılaştırır:
   - `D`'nin beklenen bakiyesi (`10.000 + 10 × HTTP 200 alan yatırma sayısı`) ile gerçekleşen bakiye,
   - işlem geçmişindeki `DEPOSIT` kayıtları ve aynı `balanceAfter` değerini taşıyan kayıt sayısı (yatırmalar sırayla işlenseydi her kaydın `balanceAfter` değeri farklı olurdu),
   - `A` ve `B`'nin başarılı transferlerin net tutarına göre beklenen bakiyeleri ve `A + B` toplamının korunması.

   Tutarsızlıkta örnek başarısız olur; sonuç `eszamanlilik-sonuc.txt` ve `eszamanlilik-ozet.csv` dosyalarına yazılır.

Senaryo canlı serviste **3** kez, karşılaştırma için yerel uygulamada (`localhost:8080`, H2) **1** kez koşulmuştur:

| Koşum | Yatırma: HTTP 200 | `D` beklenen / gerçekleşen (TL) | Kaybolan yatırma | Aynı `balanceAfter`'lı kayıt | Transfer: HTTP 200 / 500 | `A` + `B` toplamı (TL) | Sonuç |
|---|---:|---:|---:|---:|---:|---:|---|
| Canlı 1 | 1000 / 1000 | 20.000 / 11.710 | 829 | 827 | 879 / 121 | 20.000 → 20.000³ | TUTARSIZ |
| Canlı 2 | 1000 / 1000 | 20.000 / 11.880 | 812 | 812 | 895 / 105 | 20.000 → 20.110 | TUTARSIZ |
| Canlı 3 | 1000 / 1000 | 20.000 / 12.300 | 770 | 763 | 910 / 90 | 20.000 → 19.920 | TUTARSIZ |
| Yerel | 1000 / 1000 | 20.000 / 12.480 | 752 | 749 | 814 / 186 | 20.000 → 19.970 | TUTARSIZ |

> ³ Toplam korunmuş olsa da `A` ve `B` ayrı ayrı beklenen bakiyeden `130 TL` sapmıştır (`A`: beklenen `9.970`, gerçekleşen `9.840`; `B`: beklenen `10.030`, gerçekleşen `10.160`). Kaybolan yatırma sayısı `(beklenen − gerçekleşen) / 10` ile hesaplanmıştır. Sonuç dosyaları: `performans/sonuclar/eszamanlilik-canli-20261216-174329/` (3 koşum ve `eszamanlilik-ozet.csv`), `performans/sonuclar/eszamanlilik-yerel-20261216-174048/`.

Canlı 1. koşumun `eszamanlilik-sonuc.txt` çıktısı:

```text
[1] AYNI HESABA ESZAMANLI PARA YATIRMA (hesap D=2526223948)
  Gonderilen yatirma istegi        : 1000 (50 thread x 20 tur, her biri 10.00 TL)
  HTTP 200 / diger                 : 1000 / 0
  Baslangic bakiyesi               : 10000.00
  Beklenen son bakiye              : 20000.00  (= baslangic + 1000 x 10.00)
  Gerceklesen son bakiye           : 11710.00
  Fark (beklenen - gerceklesen)    : 8290.00 TL  (~829 yatirma kayboldu)
  Islem gecmisinde DEPOSIT kaydi   : 1000 kayit, toplam 10000.00 TL
  Ayni balanceAfter tasiyan kayit  : 827  (sirali yurutmede 0 olmali)
  SONUC                            : TUTARSIZ

[2] AYNI IKI HESAP ARASINDA ESZAMANLI TRANSFER (A=9764471451, B=9537447768)
  HTTP 200  A->B / B->A            : 441 / 438   diger: 121
  A: baslangic / beklenen / gercek : 10000.00 / 9970.00 / 9840.00
  B: baslangic / beklenen / gercek : 10000.00 / 10030.00 / 10160.00
  SONUC                            : TUTARSIZ
```

### Değerlendirme

- **Darboğaz var mı? Yük testi (50 kullanıcı):** Sabit 50 kullanıcı yükünde ortalama yanıt süresi 116 ms (medyan 108 ms, 90p 138 ms, 99p 204 ms), throughput **430.6 istek/sn** olmuştur. Hata oranı `%0.02` düzeyinde kalmıştır ve hataların tamamı kısa bir ağ geçidi kesintisinden kaynaklanmıştır. Bu yükte belirgin bir darboğaz yoktur. Kullanıcı sayısı sabit kaldığı hâlde throughput 1. dakikadaki ~480 istek/sn'den son dakikada ~375 istek/sn'ye düşmüş, para yatırma ve hesap sorgulama isteklerinin dakikalık ortalaması 100 ms'den 146 ms'ye çıkmıştır. Hesap açma ise 101–112 ms arasında neredeyse sabit kalmıştır (aşağıdaki grafik; 17:49'daki ortak sıçrama ağ geçidi kesintisine denk gelir). Yavaşlayan istekler hesabı numarasıyla arayan isteklerdir (`findByAccountNumber`). Her döngü yeni bir hesap açtığından tablo sürekli büyür ve `Account.accountNumber` sütununda benzersizlik kısıtı ya da dizin (index) bulunmaz (`@Column(nullable = false, length = 10)`). Bu nedenle olası açıklama, arama maliyetinin tablo büyüdükçe artmasıdır. Sunucu tarafı ölçüm yapılamadığından bu açıklama doğrudan ölçülmemiş, kaynak kod ve ölçümlerle tutarlı bir çıkarım olarak verilmiştir.
- **Darboğaz var mı? Stres testi (1000 kullanıcı):** Throughput tırmanışın ilk dakikasında, yaklaşık 100–300 eşzamanlı kullanıcıda **335–359 istek/sn** ile en yüksek değerine ulaşmıştır. Kullanıcı sayısı arttıkça artmamış, aksine düşmüştür: ~400 kullanıcıda 314, ~535 kullanıcıda ~162, ~900 kullanıcıda ~100 istek/sn, sabit 1000 kullanıcı yükünde ise **74.8 istek/sn** ölçülmüştür (`zaman-serisi.csv`). Sabit yükte ortalama yanıt süresi **12,8 sn** (90p 16,3 sn, 99p 20,0 sn) olmuştur. Bu değerler, sunucunun doygun olduğunu ve isteklerin kuyrukta beklediğini gösterir (Little yasası: `1000 kullanıcı / 12,75 sn ≈ 78 istek/sn`). Hata oranı `%0.00` olduğundan servis çökmemiş, ancak ~300–400 eşzamanlı kullanıcının üzerinde kapasite sınırına ulaşmıştır. Sabit 1000 kullanıcıda da throughput 5 dakikada 92.5'ten 71.5 istek/sn'ye düşmüş, ortalama yanıt süresi 10,8 sn'den 14,0 sn'ye çıkmıştır. Bu, yük testindeki büyüyen tablo etkisiyle tutarlıdır.
- **Dayanıklılık Testi (Soak — 20 kullanıcı, 2 saat):** 2 saat boyunca toplam 287.896 istek işlenmiş ve hata oranı **%0.01 (~%0)** seviyesinde kalmıştır. Test sonundaki toplam değerler belirgin bir hata birikimi göstermemektedir. Ancak bu koşumda ham kayıt saklanmadığından yanıt sürelerinin zaman içindeki eğilimi incelenememiştir.
- **Eşzamanlılık bir hataya yol açtı mı? Evet — `H-14`:** Aynı hesaba eşzamanlı gönderilen 1000 para yatırma isteğinin tamamı `200 OK` ile onaylanmış ve işlem geçmişine 1000 `DEPOSIT`/`SUCCESS` kaydı yazılmıştır. Buna karşın bakiyeye canlı serviste yalnızca 171–230 yatırma yansımış, yatırmaların **%77–83**'ü (**7.700–8.290 TL**) kaybolmuştur. Ters yönlü eşzamanlı transferlerin **%9–12**'si `500` ile reddedilmiş, başarılı transferlerden sonra `A` ve `B` bakiyeleri beklenenden 30–140 TL sapmış, `A + B` toplamı iki koşumda değişmiştir (`+110 TL`, `−80 TL`). Yük, stres ve soak testlerindeki düşük HTTP hata oranları bu hatayı göstermez, çünkü kaybolan yatırmalar da `200 OK` döner. Hata yalnızca sonucu bakiye ve işlem geçmişiyle karşılaştıran bu test sayesinde görülmüştür (ayrıntı: Bölüm 9, `H-14`).

### JMeter Grafikleri ve Ekran Görüntüleri

Yük ve stres testi grafikleri, ham kayıttan üretilen JMeter HTML panosunun (`jmeter -g sonuc.jtl -o html-rapor`, 1 dakikalık dilimler) "Response Times Over Time" ve "Transactions Per Second" panellerinden alınmıştır. Panolar `kos-cli.bat` ile her koşumda `html-rapor/` klasörüne üretilir; depo boyutunu küçük tutmak için Git'e eklenmemiştir. Soak testinin görüntüleri JMeter arayüzündeki Summary/Aggregate Report'tan alınmıştır. Başlık çubuğundaki `jmeter\BankAccount-03-Soak.jmx` yolu planın koşum sırasındaki konumudur; plan içeriği değişmeden `e78e999` commit'inde `performans/` klasörüne taşınmıştır.

#### Yük Testi (50 Kullanıcı, 60 sn Tırmanış, 10 dk)
![Yük Testi — Yanıt Süresi (zaman içinde)](img/yuk-zaman-yanit.png)
![Yük Testi — Saniyedeki İşlem (zaman içinde)](img/yuk-zaman-tps.png)

#### Stres Testi (1000 Kullanıcı, 300 sn Tırmanış + 5 dk Sabit Yük)
![Stres Testi — Yanıt Süresi (zaman içinde)](img/stres-zaman-yanit.png)
![Stres Testi — Saniyedeki İşlem (zaman içinde)](img/stres-zaman-tps.png)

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
6. **Testleri çalıştır** (ana testler, `mvn -B test -DexcludedGroups=hata`): `@Tag("hata")` / `@hata` grubuna dâhil olmayan tüm testleri çalıştırır; bu testlerin tamamının geçmesi zorunludur.
7. **Test sonuçlarını ayır** (`if: always()`): Ana testlere ait Surefire raporlarını ve Cucumber HTML raporunu (`target/cucumber-report.html`, `pom.xml` içindeki `cucumber.plugin` ayarıyla üretilir) `target/test-results/ana-testler/` dizinine kopyalar, ardından sonraki test adımıyla karışmaması için `target/surefire-reports` klasörünü siler.
8. **Bulunan hata testlerini çalıştır (@hata)** (`if: always()`, `continue-on-error: true`, `mvn -B test -Dgroups=hata`): Yalnızca `@Tag("hata")` / `@hata` grubundaki testleri çalıştırır.
9. **Bulunan hata testlerinin özeti** (`if: always()`): `@hata` testlerinin Surefire XML çıktısını kopyalar; Python betiği ile toplam test sayısını, hatayı yakalayan (kırmızı) test sayısını ve geçen test sayısını hesaplayarak `GITHUB_STEP_SUMMARY` iş özetine yazar.
10. **JaCoCo raporu üret** (`if: always()`, `mvn -B jacoco:report`): Birleştirilmiş test çalıştırmalarına ait kod kapsama (coverage) raporunu oluşturur.
11. **Artifact yükleme** (`if: always()`, `actions/upload-artifact`; iş akışında üç ayrı adım): Üretilen çıktıları üç ayrı artifact olarak yükler: `jacoco-report` (`target/site/jacoco/`), `surefire-reports` (`target/test-results/`) ve `checkstyle-report` (`target/checkstyle-result.xml`).

### İki Test Grubunun Çalışma Mantığı

Pipeline, testleri iki ayrı grupta ele alarak hem regresyon güvenliğini hem de tespit edilen kasıtlı hataların izlenebilirliğini birlikte sağlar:

- **Normal (ana) testler (`-DexcludedGroups=hata`):** Sistemin doğru çalışması gereken senaryolarını doğrular. Bu gruptaki herhangi bir başarısızlık iş akışının nihai sonucunu başarısız (kırmızı) yapar (**zorunlu yeşil**); yalnızca `if: always()` tanımlı raporlama ve hata testi adımları çalışmaya devam eder.
- **Hata testleri (`-Dgroups=hata`):** Projede tespit edilen kasıtlı hataları ortaya çıkaran testlerdir. Bu testlerin hata yakalayarak **kırmızı** sonuç vermesi beklenir. Adımda `continue-on-error: true` tanımlı olduğu için test başarısızlığı pipeline'ı kırmaz; sonuçlar `GITHUB_STEP_SUMMARY` üzerinden özetlenir ve kapsama verisi ana testlerle birleştirilir.

### GitHub Actions Ekran Görüntüsü

GitHub Actions üzerinde `BIL002 CI Pipeline` iş akışının yeşil (başarılı) tamamlandığını gösteren çalışma görünümü ve Summary sayfasındaki `@hata` özeti aşağıda yer almaktadır. Checkstyle kontrolü **0 ihlal** ile, etiketsiz ana testler adımı (`mvn test -DexcludedGroups=hata`, **99** test/örnek) tamamen yeşil olarak geçmekte; `Bulunan hata testlerini çalıştır (@hata)` adımı ise `continue-on-error: true` ayarı sayesinde beklenen kırmızı sonuçlarla pipeline'ı kırmadan tamamlanmaktadır.

![GitHub Actions CI Pipeline](img/github-actions-ci.png)

`.github/workflows/ci.yml` içindeki **Bulunan hata testlerinin özeti** adımı, `mvn test -Dgroups=hata` çalışmasının Surefire XML çıktılarını okuyarak Summary sayfasına `## Bulunan hata testleri (@hata)` başlığı altında üç metrik yazar. Yerel `mvn test -Dgroups=hata` çalıştırmasında bu değerler toplam **27** (**21** JUnit testi — **13** kara kutu, **4** beyaz kutu, **4** entegrasyon — ve **6** Cucumber örneği), hatayı yakalayan (kırmızı) **27** ve geçen **0** olarak üretilmiştir:

| Summary Alanı | Değer | Anlamı |
|---|---:|---|
| Toplam | **27** | `@Tag("hata")` / `@hata` grubunda koşulan toplam test ve senaryo örneği sayısı (21 JUnit + 6 Cucumber). |
| Hatayı yakalayan (kırmızı) | **27** | Kasıtlı hataları beklenen şekilde yakalayıp başarısız (kırmızı) sonuç veren test/örnek sayısı. |
| Geçen (hata artık yakalanmıyor olabilir) | **0** | Kasıtlı hata testlerinden geçenlerin sayısı; `0` olması tüm `@hata` testlerinin hatayı aktif biçimde yakaladığını gösterir. |

![GitHub Actions Summary — @hata özeti](img/github-actions-hata-ozeti.png)

Ekran görüntüleri `main` dalındaki `0b1d48b` commit'i için tetiklenen **#19** numaralı çalışmaya aittir (Status: **Success**). Summary sayfasında görünen **Annotations: 1 error** kaydı, `@hata` adımındaki testlerin bilerek kırmızı olması nedeniyle Maven'ın hata koduyla bitmesinden kaynaklanır; adım `continue-on-error: true` ile tanımlandığından pipeline'ı kırmaz ve iş akışı yeşil tamamlanır.

**Test sayılarının dökümü:** CI'daki **99** ana test/örnek; **39** kara kutu, **13** beyaz kutu, **26** entegrasyon, **3** TDD testi, **16** BDD örneği ve örnek olarak sağlanan `ornek_senaryo.feature` dosyasındaki **2** senaryodan oluşur (`CucumberRunnerTest` tüm `src/test/resources/features` dizinini çalıştırdığından bu dosya da koşulur). **27** `@hata` testi/örneği (**13** kara kutu, **4** beyaz kutu, **4** entegrasyon, **6** BDD örneği) ile birlikte toplam **126** test/örnek çalışmaktadır.

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---|---|---|---|
| H-01 | `0 TL` para yatırma işlemi reddedilmesi gerekirken kabul edilmektedir. | EP + BVA | Orta |
| H-02 | Hesaptaki bakiyenin tamamının çekilmesi `422` (`InsufficientBalanceException`) ile reddedilmektedir. | BVA + BDD | Orta |
| H-03 | Bakiyesi sıfırdan büyük olan `ACTIVE` ve `FROZEN` hesaplar kapatılabilmektedir. | Durum geçişi | Kritik |
| H-04 | Aynı hesaba transfer işlemi reddedilmesi gerekirken kabul edilmektedir. | Karar tablosu (K4) + API | Yüksek |
| H-05 | Hedef hesap `FROZEN` durumundayken transfer işlemi gerçekleştirilmektedir. | Karar tablosu (K6) | Yüksek |
| H-06 | `PREMIUM` hesapta günlük tam `20.000 TL` çekim işlemi `422` (`LimitExceededException`) ile reddedilmektedir. | BVA | Orta |
| H-07 | Aylık faiz hesaplamasında `.longValue()` ve tam sayı bölmesi nedeniyle kuruş kaybı oluşmaktadır. | Beyaz kutu + BDD | Kritik |
| H-08 | Negatif başlangıç bakiyesiyle hesap açılmasına izin verilmektedir. | Beyaz kutu + EP/BVA | Kritik |
| H-09 | Mevcut olmayan hesap sorgusunda `404 Not Found` yerine `200 OK` ve boş gövde dönmektedir. | API (MockMvc + Postman) | Orta |
| H-10 | Zaten `FROZEN` olan hesap tekrar dondurulmak istendiğinde `409` yerine `200` dönmektedir. | Durum geçişi + API + BDD | Orta |
| H-11 | `FROZEN` hesaptan para çekme işlemi reddedilmemekte, bakiyeyi düşürerek `200` dönmektedir. | EP (hesap durumu) + API + BDD | Yüksek |
| H-12 | Günlük çekim limiti hesabında önceki günlerin çekimleri de sayılmakta, bugünkü geçerli çekim limit aşımı gerekçesiyle reddedilmektedir (`LimitExceededException`; HTTP karşılığı `422`). | Beyaz kutu (kontrollü zaman verisi) | Orta |
| H-13 | Reddedilen para yatırma ve çekme denemeleri için `FAILED` durumlu işlem kaydı oluşturulmamaktadır. | EP (reddedilen deneme sınıfı) | Düşük |
| H-14 | Aynı hesaba eşzamanlı yatırma ve transfer işlemlerinde bakiye güncellemeleri birbirinin üzerine yazılmakta (*lost update*); `200 OK` ile onaylanan işlemler bakiyeye yansımamaktadır. | Performans (JMeter eşzamanlılık + bakiye tutarlılığı doğrulaması) | Kritik |

### H-01 — 0 TL Para Yatırmanın Kabul Edilmesi

| Alan | Değer |
|---|---|
| Açıklama | `0 TL` tutarında para yatırma işlemi reddedilmesi gerekirken `amount < 0` kontrolü nedeniyle kabul edilmektedir. |
| İhlal edilen gereksinim | `R-2.2` (§5.2, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}`<br>2) `POST /api/accounts/{no}/deposit` `{"amount":0}` |
| Beklenen | Servis katmanında `IllegalArgumentException` fırlatılması, API'nin `400 Bad Request` döndürmesi ve bakiye/durumun değişmemesi (`G-4`). |
| Gerçekleşen | `AccountService.deposit` içindeki `amount == null \|\| amount < 0` koşulu `0` değerini yakalamadığı için istisna fırlatılmamakta, API `200 OK` döndürerek işlemi kabul etmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_sifirMiktar_reddedilmeli`, `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri` |
| Hangi teknikle bulundu | EP + BVA |
| Etki seviyesi | Orta |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `200 OK` döndü). |

### H-02 — Tam Bakiye Çekiminin Reddedilmesi

| Alan | Değer |
|---|---|
| Açıklama | Hesaptaki bakiyenin tamamının çekilmek istenmesi `amount >= account.getBalance()` koşulu nedeniyle reddedilmektedir. |
| İhlal edilen gereksinim | `R-3.4` (§5.3, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}`<br>2) `POST /api/accounts/{no}/withdraw` `{"amount":1000}` |
| Beklenen | İstisna fırlatılmadan çekimin gerçekleşmesi, API'nin `200 OK` döndürmesi ve bakiyenin `0.0` olması (`R-3.6`). |
| Gerçekleşen | `AccountService.ensureSufficientBalance` içindeki `amount >= account.getBalance()` kontrolü nedeniyle servis katmanında `InsufficientBalanceException` fırlatılmakta ve API `422 Unprocessable Entity` döndürmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli`; `para_cekme.feature` — `"Bakiye ve günlük limit dahilinde farklı tutarlarda para çekme"` (`@hata` `Examples`: bakiye `1000`, tutar `1000`, kalan `0`) |
| Hangi teknikle bulundu | BVA + BDD |
| Etki seviyesi | Orta |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `422 Unprocessable Entity` döndü). |

### H-03 — Bakiyeli ACTIVE ve FROZEN Hesabın Kapatılabilmesi

| Alan | Değer |
|---|---|
| Açıklama | Bakiyesi sıfırdan büyük olan `ACTIVE` ve `FROZEN` hesaplar `closeAccount` içinde bakiye kontrolü yapılmadığı için kapatılabilmektedir. |
| İhlal edilen gereksinim | `R-7.2` (§4.2 satır 4 ve 8, §5.7, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}`<br>2) (`FROZEN` durumu için isteğe bağlı) `POST /api/accounts/{no}/freeze`<br>3) `POST /api/accounts/{no}/close`<br>Başlangıç bakiyesi Postman canlı doğrulamasında kullanılan değerle aynıdır; yerel kara kutu testleri aynı durumu `100.0` TL bakiyeli hesaplarla sınar. |
| Beklenen | Servis katmanında `InvalidAccountStateException` fırlatılması, API'nin `409 Conflict` döndürmesi ve hesabın `ACTIVE`/`FROZEN` durumunda kalması. |
| Gerçekleşen | `AccountService.closeAccount` yalnızca `CLOSED` durumunu kontrol edip bakiye kontrolü yapmadığından istisna fırlatılmamakta, API `200 OK` döndürerek bakiyeli hesabı `CLOSED` durumuna geçirmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.hesap_bakiyeliHesapKapatilamaz`, `AccountServiceBlackBoxTest.hesap_dondurulmusHesapKapatma_bakiyeVarsa` |
| Hangi teknikle bulundu | Durum geçişi |
| Etki seviyesi | Kritik |
| Canlı serviste doğrulama | `ACTIVE` varyantı doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `1000` bakiyeli `ACTIVE` hesabın kapatma isteği `200 OK` döndü). `FROZEN` varyantı canlıda ayrıca denenmemiş, yerel `hesap_dondurulmusHesapKapatma_bakiyeVarsa` testiyle doğrulanmıştır. |

### H-04 — Aynı Hesaba Transferin Kabul Edilmesi

| Alan | Değer |
|---|---|
| Açıklama | Gönderen ve alıcı hesap numarası aynı olduğunda transfer işlemi reddedilmesi gerekirken kabul edilmektedir. |
| İhlal edilen gereksinim | `R-4.4` (§5.4, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}`<br>2) `POST /api/transactions/transfer` `{"fromAccount":"{no}","toAccount":"{no}","amount":100}` |
| Beklenen | Servis katmanında `IllegalArgumentException` fırlatılması ve API'nin `400 Bad Request` döndürmesi. |
| Gerçekleşen | `AccountService.transfer` ve `validateTransferParties` içinde aynı hesap kontrolü bulunmadığından istisna fırlatılmamakta ve API `200 OK` döndürmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli`, `AccountControllerIntegrationTest.transfer_ayniHesap_400Donmeli` |
| Hangi teknikle bulundu | Karar tablosu (K4) + API |
| Etki seviyesi | Yüksek |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `200 OK` döndü). |

### H-05 — Hedef Hesap FROZEN İken Transferin Gerçekleşmesi

| Alan | Değer |
|---|---|
| Açıklama | Hedef hesap `FROZEN` durumundayken yapılan transfer, yalnızca kaynak hesabın durumu kontrol edildiği için gerçekleşmektedir. |
| İhlal edilen gereksinim | `R-4.3` (§4.3, §5.4, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}` (kaynak `{no1}`)<br>2) `POST /api/accounts` `{"ownerName":"Mutlu","accountType":"STANDARD","initialBalance":500}` (hedef `{no2}`)<br>3) `POST /api/accounts/{no2}/freeze`<br>4) `POST /api/transactions/transfer` `{"fromAccount":"{no1}","toAccount":"{no2}","amount":100}`<br>Başlangıç bakiyeleri ve transfer tutarı Postman canlı doğrulamasında kullanılan değerlerle aynıdır; yerel kara kutu testi (`transfer_hedefDondurulmus_reddedilmeli`) aynı durumu 500 TL ve 100 TL bakiyeli hesaplar arasında 200 TL transferle sınar. |
| Beklenen | Servis katmanında `InvalidAccountStateException` fırlatılması, API'nin `409 Conflict` döndürmesi ve her iki hesabın bakiyesinin değişmemesi (`G-4`, `G-5`). |
| Gerçekleşen | `AccountService.validateTransferParties` yalnızca `source.getStatus()` kontrolü yaptığından istisna fırlatılmamakta, API `200 OK` döndürerek `FROZEN` hedef hesaba transferi tamamlamaktadır. |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli` |
| Hangi teknikle bulundu | Karar tablosu (K6) |
| Etki seviyesi | Yüksek |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `200 OK` döndü). |

### H-06 — PREMIUM Hesapta Günlük Tam 20.000 TL Çekimin Reddedilmesi

| Alan | Değer |
|---|---|
| Açıklama | `PREMIUM` hesapta günlük çekim limiti olan tam `20.000 TL` çekilmek istendiğinde `total >= PREMIUM_DAILY_WITHDRAWAL_LIMIT` (`20000.0`) koşulu nedeniyle işlem reddedilmektedir. |
| İhlal edilen gereksinim | `R-3.5` + Bölüm 3 (§5.3, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"PREMIUM","initialBalance":30000}`<br>2) `POST /api/accounts/{no}/withdraw` `{"amount":20000}` |
| Beklenen | İstisna fırlatılmadan çekimin kabul edilmesi, API'nin `200 OK` döndürmesi ve bakiyenin `10000.0` olması. |
| Gerçekleşen | `AccountService.checkDailyWithdrawalLimit` içindeki `PREMIUM` dalı `total >= PREMIUM_DAILY_WITHDRAWAL_LIMIT` (`20000.0`) kontrolü yaptığından servis katmanında `LimitExceededException` fırlatılmakta ve API `422 Unprocessable Entity` döndürmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_premiumGunlukLimitTam_20000_cekilebilmeli` |
| Hangi teknikle bulundu | BVA |
| Etki seviyesi | Orta |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `422 Unprocessable Entity` döndü). |

### H-07 — Faiz Hesaplamasında Tam Sayı Aritmetiği Nedeniyle Kuruş Kaybı

| Alan | Değer |
|---|---|
| Açıklama | Aylık faiz `.longValue()` ve tam sayı bölmesi (`/ 100 / 12`) ile hesaplandığından kuruş hassasiyeti kaybolmakta ve bakiye eksik güncellenmektedir. |
| İhlal edilen gereksinim | `R-8.3` (§5.8) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}` (veya `PREMIUM` ile `1000` ya da `2500.50`)<br>2) `POST /api/accounts/{no}/interest`<br>3) `GET /api/accounts/{no}` |
| Beklenen | İstisna olmadan `200 OK` yanıtıyla aylık faizin kuruşa yuvarlanarak eklenmesi: `STANDARD 1000` için `1002,50`; `PREMIUM 1000` için `1004,17`; `PREMIUM 2500,50` için `2510,92`. |
| Gerçekleşen | HTTP `200 OK` dönmesine karşın `account.getBalance().longValue() * annualRate / 100 / 12` hesabı kuruş kısmını kırptığından bakiyeler sırasıyla `1002,00`, `1004,00` ve `2510,50` olarak güncellenmektedir. |
| Yakalayan test | `AccountServiceWhiteBoxTest.calculateInterest_standartHesap_dogruFaiz`, `AccountServiceWhiteBoxTest.calculateInterest_premiumHesap_dogruFaiz`; `faiz.feature` — `"Aylık faiz kuruşa yuvarlanarak bakiyeye eklenir"` (`@hata` `Examples`) |
| Hangi teknikle bulundu | Beyaz kutu + BDD |
| Etki seviyesi | Kritik (yanlış bakiye) |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `STANDARD 1000` hesabı için beklenen `1002.50` bakiye doğrulaması başarısız oldu; dışa aktarılan dosya yanıt gövdesini içermediğinden gerçekleşen `1002.00` değeri yerel testlerden alınmıştır). |

### H-08 — Negatif Başlangıç Bakiyesiyle Hesap Açılabilmesi

| Alan | Değer |
|---|---|
| Açıklama | `createAccount` metodunda negatif `initialBalance` kontrolü bulunmadığı için eksi bakiyeli hesap oluşturulabilmektedir. |
| İhlal edilen gereksinim | `R-1.4` (§5.1, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":-0.01}` |
| Beklenen | Servis katmanında `IllegalArgumentException` fırlatılması, API'nin `400 Bad Request` döndürmesi ve hesabın açılmaması. |
| Gerçekleşen | `AccountService.createAccount` içinde negatif bakiye kontrolü bulunmadığından istisna fırlatılmamakta ve API `201 Created` döndürerek negatif bakiyeli hesabı oluşturmaktadır. |
| Yakalayan test | `AccountServiceWhiteBoxTest.createAccount_negatifBakiye_reddedilmeli`, `AccountServiceBlackBoxTest.createAccount_negatifBaslangicBakiyesi_reddedilmeli` (`-0.01`) |
| Hangi teknikle bulundu | Beyaz kutu + EP/BVA |
| Etki seviyesi | Kritik |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `initialBalance: -100.0` ile gönderilen istek `201 Created` döndü). |

### H-09 — Olmayan Hesap Sorgusunda 404 Yerine 200 ve Boş Gövde Dönmesi

| Alan | Değer |
|---|---|
| Açıklama | Sistemde bulunmayan bir hesap numarası sorgulandığında `orElse(ResponseEntity.ok(null))` kullanımı nedeniyle `404 Not Found` yerine `200 OK` ve boş gövde dönmektedir. |
| İhlal edilen gereksinim | `R-10.2` (§5.10, §7) |
| Yeniden üretme adımları | 1) `GET /api/accounts/9999999999` |
| Beklenen | Bulunamayan hesabın `AccountNotFoundException` ile eşlenmesi ve API'nin `404 Not Found` döndürmesi. |
| Gerçekleşen | `AccountController.getAccount` metodu `findAccount(accountNumber).map(ResponseEntity::ok).orElse(ResponseEntity.ok(null))` döndürdüğünden istisna fırlatılmamakta ve API `200 OK` ile boş (`null`) gövde dönmektedir. |
| Yakalayan test | `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli` |
| Hangi teknikle bulundu | API (MockMvc entegrasyon + Postman) |
| Etki seviyesi | Orta |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe `200 OK` döndü). |

### H-10 — Zaten FROZEN Olan Hesabın Tekrar Dondurulabilmesi

| Alan | Değer |
|---|---|
| Açıklama | Zaten `FROZEN` durumundaki hesap tekrar dondurulmak istendiğinde `freezeAccount` yalnızca `CLOSED` durumunu kontrol ettiği için `409 Conflict` yerine `200 OK` dönmektedir. |
| İhlal edilen gereksinim | `R-5.1` + `§4.2` satır 5 (§5.5, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":100}`<br>2) `POST /api/accounts/{no}/freeze`<br>3) `POST /api/accounts/{no}/freeze` |
| Beklenen | İkinci dondurma isteğinde servis katmanında `InvalidAccountStateException` fırlatılması, API'nin `409 Conflict` döndürmesi ve durumun `FROZEN` kalması. |
| Gerçekleşen | `AccountService.freezeAccount` `FROZEN` durumunu kontrol etmediğinden istisna fırlatılmamakta, API `409 Conflict` yerine `200 OK` döndürmektedir (durum `FROZEN` kalmakta ve bakiye değişmemektedir). |
| Yakalayan test | `AccountServiceBlackBoxTest.hesap_dondurulmusHesapTekrarDondurulamaz`, `AccountControllerIntegrationTest.freeze_dondurulmusHesap_409Donmeli`, `hesap_dondurma.feature` — `"Zaten dondurulmuş hesap tekrar dondurulamaz"` |
| Hangi teknikle bulundu | Durum geçişi + API + BDD |
| Etki seviyesi | Orta (durum değişmiyor; yanlış yanıt kodu) |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe ikinci dondurma isteği `409` yerine `200 OK` döndü). |

### H-11 — FROZEN Hesaptan Para Çekilebilmesi

| Alan | Değer |
|---|---|
| Açıklama | `withdraw` metodunda hesap durumu kontrolü bulunmadığından `FROZEN` hesaptan para çekilebilmekte ve bakiye düşmektedir. |
| İhlal edilen gereksinim | `R-3.3` + `§4.3` (§5.3, §7) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":1000}`<br>2) `POST /api/accounts/{no}/freeze`<br>3) `POST /api/accounts/{no}/withdraw` `{"amount":100}` |
| Beklenen | Servis katmanında `InvalidAccountStateException` fırlatılması, API'nin `409 Conflict` döndürmesi ve bakiyenin `1000.0` olarak korunması (`G-4`). |
| Gerçekleşen | `AccountService.withdraw` içinde hesap durumunu doğrulayan bir kontrol bulunmadığından istisna fırlatılmamakta, API `409 Conflict` yerine `200 OK` döndürerek `1000.0 TL` bakiyeyi `900.0 TL`'ye düşürmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_dondurulmusHesap_reddedilmeli`, `AccountControllerIntegrationTest.withdraw_dondurulmusHesap_409Donmeli`, `hesap_dondurma.feature` — `"Dondurulmuş hesapta para hareketi reddedilir ve bakiye korunur"` (`@hata` `Examples`: çekim) |
| Hangi teknikle bulundu | EP (hesap durumu) + API + BDD |
| Etki seviyesi | Yüksek (yasaklı bir işleme izin veriliyor; bakiye yalnızca gerçekleşen çekim tutarı kadar düştüğünden hesaplama hatası veya yanlış bakiye yok) |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe çekim isteği `409` yerine `200 OK` döndü; ardından yapılan sorguda bakiyenin `1000.0` olarak korunmadığı görüldü). |

### H-12 — Günlük Çekim Limitine Önceki Günlerin Çekimlerinin Sayılması

| Alan | Değer |
|---|---|
| Açıklama | Günlük çekim limiti hesaplanırken yalnızca o günün değil, hesabın önceki günlerdeki başarılı çekimleri de toplandığından, gün değişse bile limit sıfırlanmamaktadır. |
| İhlal edilen gereksinim | Bölüm 3 (günlük çekim limiti hesabı) + `R-3.5` + `G-6` |
| Yeniden üretme adımları | 1) 1. gün: `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":10000}`<br>2) 1. gün: `POST /api/accounts/{no}/withdraw` `{"amount":5000}` (günlük limit tam kullanılır)<br>3) 2. gün (sunucu saatiyle 00:00'dan sonra): `POST /api/accounts/{no}/withdraw` `{"amount":1000}`<br>Testte bir gün beklenemeyeceği için 1–2. adımlar, dün tarihli `WITHDRAWAL`/`SUCCESS` kaydı `TransactionRepository` ile doğrudan eklenerek hazırlanmıştır. |
| Beklenen | Bugünkü toplam `1.000 TL <= 5.000 TL` olduğundan çekimin kabul edilmesi ve API'nin `200 OK` döndürmesi. API adımlarıyla son bakiye `4000.0` olmalıdır (`10.000 − 5.000 − 1.000`). Beyaz kutu testinde dünkü çekim yalnızca işlem kaydı olarak eklendiğinden başlangıç bakiyesi `10.000 TL` korunur ve beklenen son bakiye `9000.0`'dır. |
| Gerçekleşen | `TransactionService.getDailyWithdrawalTotal`, `findByAccountNumberAndTypeAndStatus` ile tarih filtresi olmadan tüm başarılı çekimleri topladığından toplam `6.000 TL` hesaplanmakta; servis katmanında `LimitExceededException` (`"Günlük çekim limiti aşıldı: 5000.0 TL"`) fırlatılmaktadır. `GlobalExceptionHandler` bu istisnayı `422 Unprocessable Entity` yanıtına eşlediğinden aynı durumun HTTP katmanındaki karşılığı `422`'dir; senaryo HTTP üzerinden ayrıca çalıştırılmamıştır. |
| Yakalayan test | `AccountServiceWhiteBoxTest.withdraw_gunlukLimit_oncekiGunCekimleriSayilmamali` |
| Hangi teknikle bulundu | Beyaz kutu (kontrollü zaman verisi) |
| Etki seviyesi | Orta (gün değişiminde günlük limit sıfırlanmadığından geçerli bir çekim hatalı biçimde reddediliyor; `422` limit aşımı için doğru koddur, hata reddin kendisidir; bakiye değişmiyor) |
| Canlı serviste doğrulama | Doğrulanamadı: kural zamana bağlıdır. API geçmiş tarihli işlem oluşturmayı desteklememekte ve canlı serviste sunucunun gün değişimini (gece yarısını) kapsayan bir koşum yapılmamıştır. Yalnızca yerel beyaz kutu testiyle doğrulanmıştır. |

### H-13 — Reddedilen Denemeler İçin FAILED İşlem Kaydı Oluşmaması

| Alan | Değer |
|---|---|
| Açıklama | Var olan bir hesapta iş kuralı nedeniyle reddedilen para yatırma ve çekme denemeleri için şartnamenin istediği `FAILED` durumlu işlem kaydı oluşturulmamaktadır. |
| İhlal edilen gereksinim | `R-2.7`, `R-3.8` + §6 (İşlem kaydı tablosu) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Görkem","accountType":"STANDARD","initialBalance":100}`<br>2) `POST /api/accounts/{no}/deposit` `{"amount":20000}` (limit aşımı, `422`) veya `POST /api/accounts/{no}/withdraw` `{"amount":500}` (yetersiz bakiye, `422`)<br>3) `GET /api/accounts/{no}/transactions` |
| Beklenen | Geçmişte reddedilen deneme için `DEPOSIT` (veya `WITHDRAWAL`) tipinde, `FAILED` durumunda, `amount` = istenen tutar ve `balanceAfter` = değişmemiş bakiye (`100.0`) olan bir kayıt bulunması. |
| Gerçekleşen | Denemeler doğru şekilde `LimitExceededException` / `InsufficientBalanceException` ile reddedilmekte, ancak `TransactionService.record` yalnızca `SUCCESS` kayıt üretip reddetme yolunda hiç çağrılmadığından işlem geçmişi boş (`[]`) dönmektedir. |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_reddedilenDeneme_FAILEDKaydiOlusmali`, `AccountServiceBlackBoxTest.withdraw_reddedilenDeneme_FAILEDKaydiOlusmali` |
| Hangi teknikle bulundu | EP (reddedilen deneme sınıfı; §6 tablosu) |
| Etki seviyesi | Düşük (kayıt eksikliği; bakiye ve durum doğru korunuyor) |
| Canlı serviste doğrulama | Doğrulandı (`docs/postman/BankAccount API.postman_test_run` — `HATA DOGRULAMA (canli) - H01..H11, H13` klasöründe yatırma ve çekim denemeleri doğru şekilde `422` ile reddedildi; ardından `GET /api/accounts/{no}/transactions` yanıtında aranan `DEPOSIT`/`FAILED` ve `WITHDRAWAL`/`FAILED` kayıt doğrulamalarının ikisi de kırmızı sonuçlandı). |

### H-14 — Eşzamanlı İşlemlerde Bakiye Güncellemelerinin Kaybolması (Lost Update)

| Alan | Değer |
|---|---|
| Açıklama | Aynı hesaba eşzamanlı gelen para yatırma ve transfer işlemleri birbirinin bakiye güncellemesinin üzerine yazmaktadır. İşlem `200 OK` ile onaylanıp `SUCCESS` kaydı oluşturulduğu hâlde tutar bakiyeye yansımamaktadır. |
| İhlal edilen gereksinim | `R-2.5` (`yeni bakiye = eski bakiye + amount`), `R-4.6`, `G-5` (`R-2.6` ve `R-4.7` ile oluşturulan işlem kayıtları bakiyeyle uyuşmuyor) |
| Yeniden üretme adımları | 1) `POST /api/accounts` `{"ownerName":"Eszamanlilik D","accountType":"STANDARD","initialBalance":10000}`<br>2) 50 istemci aynı anda, 20 tur boyunca `POST /api/accounts/{no}/deposit` `{"amount":10}` gönderir (toplam 1000 istek)<br>3) `GET /api/accounts/{no}` ve `GET /api/accounts/{no}/transactions`<br>Transfer için `10.000 TL`'lik `A` ve `B` hesapları açılır; 25 istemci `A → B`, 25 istemci `B → A` yönünde aynı anda 20'şer tur `{"amount":10}` transfer gönderir. Adımların tamamı `performans/BankAccount-04-Eszamanlilik.jmx` planında otomatikleştirilmiştir (`performans/kos-cli.bat` → 1). |
| Beklenen | 1000 başarılı yatırmadan sonra bakiyenin `10.000 + 1000 × 10 = 20.000 TL` olması ve işlem geçmişindeki her `DEPOSIT` kaydının farklı bir `balanceAfter` değeri taşıması. Transferde her hesabın bakiyesinin başarılı transferlerin net tutarı kadar değişmesi ve `A + B` toplamının `20.000 TL` kalması. |
| Gerçekleşen | Canlı serviste 3 koşumun hepsinde 1000 yatırma `200 OK` döndü ve 1000 `DEPOSIT`/`SUCCESS` kaydı oluştu. Ancak son bakiye `11.710` / `11.880` / `12.300 TL` oldu: yatırmaların %77–83'ü (`7.700–8.290 TL`) kayboldu. 763–827 kayıt, başka bir kayıtla aynı `balanceAfter` değerini taşıyordu. Transferlerin %9–12'si (90–121 istek) `500` ile reddedildi. Başarılı transferlerden sonra `A` ve `B` bakiyeleri beklenenden 30–140 TL saptı; `A + B` toplamı iki koşumda `20.110` ve `19.920 TL` oldu (Bölüm 7). **Neden:** `AccountService.deposit` ve `transfer` bakiyeyi kilitsiz okuyup (`getAccount`) hesaplanan yeni değeri geri yazıyor. `Account` varlığında iyimser kilit (`@Version`) ya da karamsar kilit (`SELECT … FOR UPDATE`) bulunmadığından aynı bakiyeyi okuyan işlemlerden sonra yazan, öncekinin güncellemesini siliyor. Yerel koşumda (`localhost`, H2) aynı tablo görüldü (752 yatırma kayboldu); transferlerdeki `500` yanıtlarının, ters sırada kilit isteyen transferlerde H2'nin bildirdiği `Deadlock detected` hatasından kaynaklandığı uygulama günlüğünde görüldü. |
| Yakalayan test | `performans/BankAccount-04-Eszamanlilik.jmx` — `99d Tutarlilik sonucu` (JSR223 doğrulaması); sonuçlar `performans/sonuclar/eszamanlilik-canli-20261216-174329/` |
| Hangi teknikle bulundu | Performans (JMeter eşzamanlılık senaryosu + bakiye tutarlılığı doğrulaması) |
| Etki seviyesi | Kritik (para kaybı ve yanlış bakiye) |
| Canlı serviste doğrulama | Doğrulandı (canlı serviste 3 koşumun 3'ünde de `TUTARSIZ`; yerel uygulamada da aynı davranış). |

**Canlı servis ve eşzamanlılık notu:** `H-01`–`H-13` önce yerel testlerle yakalanmış, `H-12` dışındakilerin tamamı ardından Postman koleksiyonunun `HATA DOGRULAMA (canli) - H01..H11, H13` klasörüyle canlı serviste aynı davranışla teyit edilmiştir (`docs/postman/BankAccount API.postman_test_run`). Zamana bağlı `H-12` canlıda kurulamadığından yalnızca yerel beyaz kutu testiyle doğrulanmıştır. `H-14` ise yalnızca eşzamanlılık altında ortaya çıkan bir hatadır ve JMeter eşzamanlılık senaryosuyla canlı serviste bulunup yerel uygulamada da yeniden üretilmiştir. Sonucu eşzamanlı yük gerektirdiğinden ve her koşumda kaybolan yatırma sayısı değiştiğinden JUnit `@hata` grubuna eklenmemiş; kanıtı JMeter planı ve `performans/sonuclar/` altındaki sonuç dosyalarıdır.

---

## 10. Sonuç ve Değerlendirme

Bu çalışmada BankAccount API sistemi; statik analiz (Checkstyle), kara kutu (**52** test: §6 işlem kaydı denemeleri, EP, BVA, transfer karar tablosu `K1`–`K7`, limit karar tablosu `L1`–`L8` ve Gereksinimler §4.2'nin **11** satırının tamamını kapsayan durum geçişi), beyaz kutu (**17** test), entegrasyon (**30** `MockMvc` testi ile **12** API ucu ve `200`, `201`, `400`, `404`, `406`, `409`, `422` HTTP durum kodları), BDD (**5** feature, **13** senaryo — **4** `Scenario Outline` — ve **22** örnek) ile TDD (sahibe göre arama özelliği için **3** test ve red/green/refactor commit'leri) teknikleriyle çok katmanlı biçimde test edilmiştir. API akışı **16** istekli ana Postman koleksiyonu ve `HATA DOGRULAMA (canli) - H01..H11, H13` klasörüyle canlı servis üzerinde doğrulanmış; performans davranışı ise JMeter altında yük (**50** kullanıcı; 60 sn tırmanış ve ~9 dk sabit yük), stres (**1000** kullanıcı; 300 sn tırmanış ve ~5,5 dk sabit yük), dayanıklılık/soak (**20** kullanıcı, **2** saat) ve eşzamanlılık (aynı hesaba **1000** eşzamanlı yatırma ile aynı iki hesap arasında **1000** eşzamanlı transfer, canlıda **3** tekrar) senaryolarıyla ölçülmüştür.

Yürütülen testler sonucunda gereksinimlerle çelişen toplam **14** hata (`H-01`–`H-14`) tespit edilmiştir. `H-01`–`H-13` `@Tag("hata")` / `@hata` etiketli **27** test/örnek ile, eşzamanlılığa bağlı `H-14` ise JMeter eşzamanlılık senaryosu (`BankAccount-04-Eszamanlilik.jmx`) ile kanıtlanmıştır. Etki dağılımı bakımından **Kritik** seviyede `H-03`, `H-07`, `H-08` ve `H-14`; **Yüksek** seviyede `H-04`, `H-05` ve `H-11`; **Orta** seviyede `H-01`, `H-02`, `H-06`, `H-09`, `H-10` ve `H-12`; **Düşük** seviyede ise `H-13` yer almaktadır. `H-12` dışındaki **13** hata hem yerelde hem de canlı serviste doğrulanmıştır (`H-01`–`H-11` ve `H-13` Postman ile, `H-14` JMeter ile); zamana bağlı `H-12` canlıda kurulamadığından yalnızca yerel beyaz kutu testiyle doğrulanmıştır.

- **Kapsama:** Tüm test gruplarının birleşimiyle `tr.edu.sakarya.bil002.service` paketinde **%98,2** dal kapsamı (**55/56**) ve **%100** komut kapsamı elde edilmiştir; kapsanmayan tek dal, TDD ile eklenen `searchByOwner` metodundaki erişilemez savunma amaçlı null kontrolüdür.
- **Statik analiz ve test durumu:** Checkstyle denetimi **0** ihlal ile tamamlanarak herhangi bir hata bulmamıştır; etiketsiz **99** testin tamamı yeşil geçerken `@hata` etiketli **27** test/örnek kasıtlı hataları yakalayarak beklenen biçimde kırmızı sonuç vermiştir.
- **CI:** `.github/workflows/ci.yml` iş akışı Checkstyle kontrolü, derleme, ana testlerin (`-DexcludedGroups=hata`) zorunlu yeşil koşumu, `@hata` testlerinin (`-Dgroups=hata`) `continue-on-error: true` ile çalıştırılıp Summary sayfasında özetlenmesi ve JaCoCo, Surefire ile Checkstyle artifact'larının yüklenmesi adımlarını otomatikleştirir.
- **Canlı servis ve performans:** Postman koleksiyonunun **16** istekli ana akışı **12/12** API ucunu canlıda sınamış, canlı hata doğrulama klasörüyle `H-12` ve `H-14` dışındaki **12** hatanın tamamı canlı serviste teyit edilmiştir (`docs/postman/BankAccount API.postman_test_run`). JMeter yük (**50** kullanıcı), stres (**1000** kullanıcı) ve soak (**20** kullanıcı, **2** saat) testlerinde HTTP hata oranı `%0.00`–`%0.02` aralığında kalmıştır. Sabit 50 kullanıcı yükünde ortalama yanıt süresi 116 ms iken, sabit 1000 kullanıcı yükünde 12,8 sn'ye çıkmış ve throughput ~300–400 eşzamanlı kullanıcının üzerinde düşmüştür (kapasite darboğazı). Eşzamanlılık testi ise HTTP düzeyinde başarılı görünen işlemlerin bakiyeye yansımadığını göstererek Kritik seviyedeki `H-14` hatasını ortaya çıkarmıştır.

### 10.1 Hangi teknik hangi tür hatayı buldu?

| Teknik | Bulduğu hatalar | Hata türü / örüntüsü |
|---|---|---|
| Kara Kutu — Denklik Sınıfı (EP) | `H-01`, `H-11`, `H-13` *(+ `H-08`)* | Geçersiz girdi sınıfları ve hesap durumu kontrollerinin eksikliği (`0` tutar, negatif başlangıç bakiyesi, `FROZEN` hesapta çekim) ile reddedilen denemelerin kayıt davranışındaki eksiklik (`FAILED` kaydı yok). |
| Kara Kutu — Sınır Değer Analizi (BVA) | `H-01`, `H-02`, `H-06` *(+ `H-08`)* | `H-01`, `H-02` ve `H-06`: `<`/`<=` ve `>`/`>=` karşılaştırma (*off-by-one*) sınır hataları. `H-08` ise bir karşılaştırma hatası değil, başlangıç bakiyesinin alt sınır kontrolünün (`initialBalance < 0`) tamamen eksik olmasıdır; alt sınırın hemen altındaki BVA değeri (`-0,01`) bu eksikliği ortaya çıkarmıştır. |
| Kara Kutu — Karar Tablosu | `H-04`, `H-05` | Birden fazla ön koşulun birlikte değerlendirildiği işlemlerde eksik koşul kombinasyonları (aynı hesaba transfer, hedef hesap durumu kontrolü). |
| Kara Kutu — Durum Geçişi | `H-03`, `H-10` | Durum makinesinde eksik *guard* koşulları (`bakiye == 0` kontrolsüz kapatma) ve geçersiz durum geçişi kontrolleri (`FROZEN` hesabı tekrar dondurma). |
| Beyaz Kutu | `H-07`, `H-08`, `H-12` | Hesaplama/aritmetik hataları (tam sayı bölmesi ile kuruş kaybı), kaynak kodda yer almayan eksik kontrol dalı (`initialBalance < 0`) ve zamana bağlı kuralda eksik tarih filtresi (önceki günlerin çekimleri). |
| API / Entegrasyon (MockMvc + Postman) | `H-09` *(+ `H-04`, `H-10`, `H-11` HTTP katmanında; Postman canlıda `H-01`–`H-11` ve `H-13`)* | Controller katmanındaki yanlış HTTP durum kodu eşlemesi (`404` yerine `200` + `null` gövde) ve servis kurallarının HTTP yanıtlarına yansıması. |
| BDD (Cucumber) | *(Doğrulama: `H-02`, `H-07` — §5.8 örnekleriyle, `H-10`, `H-11`)* | İş diliyle tanımlanan senaryo ve örnek tabloları (`Scenario Outline`) üzerinden servis katmanındaki iş kurallarının davranış odaklı doğrulanması; kural ihlalleri ve kuruş hassasiyetli sonuç sapmaları. |
| Statik Analiz (Checkstyle) | Yok | Stil/biçim denetimi **0** ihlal ile geçti; iş kuralı hatası bulmadı. |
| Performans Testi (JMeter) | `H-14` | Eşzamanlı yazma işlemlerinde kayıp güncelleme (*lost update*) ve ters sırada kilitlenen transferlerin `500` ile reddedilmesi; yalnızca bakiye tutarlılığını doğrulayan eşzamanlılık senaryosuyla bulundu. Yük ve stres testleri fonksiyonel hata değil, ~300–400 eşzamanlı kullanıcının üzerinde throughput düşüşü (kapasite darboğazı) ve tablo büyüdükçe artan yanıt süresi gösterdi. |

Tablo, her test tekniğinin farklı bir hata sınıfını sistematik biçimde hedeflediğini göstermektedir: BVA sınır karşılaştırma (*off-by-one*) hatalarını, karar tablosu eksik koşul kombinasyonlarını, durum geçişi eksik *guard* ve geçersiz geçişleri, beyaz kutu aritmetik ve eksik dal kusurlarını, API/entegrasyon testleri controller katmanındaki yanlış HTTP kodlarını, bakiye tutarlılığını doğrulayan eşzamanlılık testi ise yalnızca eşzamanlı yük altında ortaya çıkan kayıp güncelleme hatasını ortaya çıkarmıştır.

### 10.2 Hangi hatayı yalnızca belirli bir teknikle bulabildik?

- **`H-09` (yalnızca API / HTTP katmanı):** Servis katmanındaki `AccountService.getAccount` metodu mevcut olmayan hesap için doğru şekilde `AccountNotFoundException` fırlatmaktadır. Hata, `AccountController.getAccount` metodundaki `orElse(ResponseEntity.ok(null))` ifadesinden kaynaklandığı için servis katmanını doğrudan çağıran kara kutu ve beyaz kutu testleri bu hatayı göremez; `H-09` yalnızca HTTP katmanını sınayan `MockMvc` entegrasyon testi (`AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli`) ve canlı Postman testiyle bulunabilmiştir.
- **`H-07` (ilk bulan beyaz kutu; kara kutuda ancak §5.8 kuruşlu örneklerle):** `AccountService.calculateInterest` içindeki tam sayı bölmesini ilk bulan teknik beyaz kutu olmuştur; kaynak kod okunarak kesir kaybı doğrudan hedeflenmiştir (`AccountServiceWhiteBoxTest`). `AccountServiceBlackBoxTest` sınıfında faiz testi bulunmamaktadır; kaynak koda bakmadan yazılan BDD senaryolarında ise bu hata ancak Gereksinimler §5.8'deki kuruşlu örnek değerler `faiz.feature` içindeki `Scenario Outline` tablosuna alındığında üç `@hata` örneğiyle doğrulanabilmiştir. "Bakiye arttı mı" türündeki zayıf doğrulamalar hatayı gizlemiştir.
- **`H-12` (yalnızca beyaz kutu, kontrollü zaman verisiyle):** Günlük limitin gün değişince sıfırlanması kuralı, gerçek zamanda sunucunun gün değişimi beklenmeden kara kutu testleriyle ya da API ile sınanamaz; API geçmiş tarihli işlem oluşturmayı desteklemediğinden ve canlı serviste gece yarısını kapsayan bir koşum yapılmadığından canlıda da sınanmamıştır. Hata ancak kaynak kodda `getDailyWithdrawalTotal`'ın tarih filtresi uygulamadığı görülüp, dün tarihli bir çekim kaydı `TransactionRepository` ile doğrudan hazırlanarak bulunabilmiştir.
- **`H-10` (tam durum geçiş tablosu kapsamı):** Durum geçiş testlerinin ilk sürümünde Gereksinimler §4.2 tablosunun yalnızca **7** satırı test edildiği için `FROZEN` hesabı tekrar dondurma hatası kaçmıştır; tablodaki **11** satırın tamamı kapsama alındığında (`hesap_dondurulmusHesapTekrarDondurulamaz`) ortaya çıkmıştır.
- **`H-14` (yalnızca eşzamanlı yük altında, performans testiyle):** Tek bir para yatırma ya da transfer doğru çalıştığından kara kutu, beyaz kutu, entegrasyon, BDD ve Postman testleri istekleri sırayla gönderdikleri için bu hatayı göremez. Yük ve stres testleri de yalnızca HTTP hata oranına baktıklarından göremez, çünkü kaybolan yatırmalar da `200 OK` döner. Hata yalnızca aynı hesaba eşzamanlı istek gönderip sonucu bakiye ve işlem geçmişiyle karşılaştıran JMeter senaryosuyla bulunabilmiştir. Diğer 12 canlı doğrulama ise önce yerel testlerle bulunmuş, ardından canlı serviste aynı davranışla teyit edilmiştir.

### 10.3 Projeye yeniden başlasaydık neyi farklı yapardık?

- **§4.2 ve §4.3 tablolarını baştan eksiksiz test etmek:** Gereksinimler §4.2 (durum geçiş tablosu) ve §4.3 (durum × işlem matrisi) tablolarının tüm satır ve hücrelerini ilk aşamadan itibaren eksiksiz test listesine almak; bu sayede sonradan yakalanan `H-10` ve `H-11` ilk turda bulunurdu.
- **BVA testlerini baştan kuruş hassasiyetinde kurmak:** Tüm limit ve eşik testlerini en baştan kuruş hassasiyetinde (örneğin `10.000,01`) tasarlamak, sınır karşılaştırma hatalarının erken ve sistematik biçimde görülmesini sağlardı.
- **§6 işlem kaydı tablosunu ve zamana bağlı kuralları ilk turda test etmek:** Reddedilen denemelerin `FAILED` kaydı (`R-2.7`, `R-3.8`) ve günlük limitin yalnızca bugünün çekimlerini sayması (`G-6`) çalışmanın en sonunda test edilmiş ve `H-13` ile `H-12` ancak o zaman bulunmuştur. Yalnızca dönen sonucu değil, işlemin bıraktığı kaydı (işlem geçmişi) ve zamana bağlı davranışı da en baştan test listesine almak bu hataların erken bulunmasını sağlardı.
- **Performans testlerini baştan doğrulamalı ve ham kayıtlı tasarlamak:** İlk JMeter koşumlarında her sanal kullanıcı kendi hesabıyla çalışmış, yalnızca HTTP hata oranı ölçülmüş ve testler JMeter arayüzünde ham kayıt saklanmadan koşulmuştu. Yük testinin tırmanış süresi de test süresine eşit kalmıştı. Bu yüzden eşzamanlılık testi ve yük/stres testlerinin yeniden koşumu son aşamada yapılmış ve Kritik seviyedeki `H-14` ancak o zaman bulunmuştur. Yeniden başlansa performans testleri ilk turdan itibaren komut satırından ve ham kayıtla (`.jtl`) koşulur, sabit yük aralığı ayrı ölçülür ve aynı hesaba eşzamanlı işlem yapıp bakiye tutarlılığını doğrulayan senaryo ilk test listesine alınırdı. `R-1.5` benzersiz hesap numarası kuralı ise eşzamanlılık altında hâlâ ayrıca sınanmamıştır (bkz. sonraki madde).
- **Hesap numarası benzersizliğini kaynak kod düzeyinde de değerlendirmek:** Kaynak kod incelemesinde `AccountService.generateAccountNumber` metodunun numarayı rastgele (`java.util.Random`) ürettiği görülmüştür. `Account.accountNumber` sütununda benzersizlik kısıtı yoktur (`@Column(nullable = false, length = 10)`) ve üretim sırasında çakışma kontrolü yapılmamaktadır. `R-1.5` hiçbir koşulda iki hesabın aynı numarayı almamasını ister; bu yaklaşım çakışma olasılığını düşük tutar, ancak benzersizliği garanti etmez. Çakışma deneysel olarak gözlenmediğinden ayrı bir hata kaydı açılmamış, bulgu sınırlama olarak not edilmiştir. Yeniden başlansa bu risk ilk turda kayıt altına alınır ve çok sayıda hesap açan eşzamanlı bir senaryoyla sınanırdı.
- **Her yeni hatayı bulunduğu anda canlı serviste de doğrulamak:** `H-10`, `H-11` ve `H-13` yerel testlerle bulunduktan sonra Postman klasörüne eklenip ayrıca canlıda doğrulanmıştır; her bulguyu bulunduğu anda Postman canlı doğrulama klasörüne eklemek, yerel ve canlı kanıtın birlikte ilerlemesini sağlardı.
- **BDD doğrulamalarını tam değer üzerinden yazmak:** "Bakiye arttı" gibi gevşek kontroller yerine kuruş hassasiyetinde beklenen tam sonuç değerlerini doğrulayan adımlar yazmak, hesaplama sapmalarının gizlenmesini önlerdi.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

> Kısım 2 reposu: https://github.com/g0rkm/bil002-selenium-24010903082

## K2.1 Seçilen Uygulama

Projenin UI test otomasyonu çalışması için **Swag Labs** (`https://www.saucedemo.com`) web uygulaması seçilmiştir. Uygulama, Selenium WebDriver 4 + Cucumber-JVM 7 + JUnit 5 altyapısı kullanılarak uçtan uca test edilmiştir.

- **Seçim gerekçeleri:**
  - Uygulamanın doğrudan test otomasyonu pratikleri için tasarlanmış ve kararlı bir yapıya sahip olması, ayrıca demo hesap bilgilerinin giriş ekranında sunulması sayesinde ayrı bir kayıt süreci veya harici test verisi hazırlığı gerektirmemesi.
  - Arayüz bileşenlerinin `data-test` niteliğine sahip olması nedeniyle kırılgan olmayan, sağlam *locator* ifadelerinin tanımlanabilmesi.
  - Sayfalarda reklam veya test akışını bölen açılır pencere (popup) bulunmaması. Alternatif olarak değerlendirilen `automationexercise.com` sitesi, tam sayfa reklamların testleri kırılgan hâle getirme riski nedeniyle tercih edilmemiştir.
  - Giriş, ürün listeleme, ürün detayı, sepet ve çok adımlı ödeme süreçlerini barındırarak şartnamedeki en az **2** farklı sayfa/işlev koşulunu doğrudan karşılaması.
- **Veri seti:** Senaryolar için özgün bir veri seti ve ek senaryolar hazırlanmıştır. Kilitli hesap denemesinde uygulamadaki gerçek kilitli kullanıcı `locked_out_user`, yanlış parola denemesinde `sauce_secret` değeri kullanılmış; ek olarak kayıtlı olmayan hesap (`misafir_user`), boş şifre, her iki alanın boş bırakılması, menüden oturum kapatma ve giriş yapılmadan `/inventory.html` adresine doğrudan erişim senaryoları eklenmiştir. Testlerde yalnızca sitenin kendi demo hesapları kullanılmıştır.
- **Test edilen akışlar:**
  1. **Giriş ve Oturum Yönetimi (`giris.feature`):** Standart kullanıcı (`standard_user`) ile başarılı giriş, hatalı/eksik bilgilerle girişin hata mesajıyla reddedilmesi, menü üzerinden oturumun kapatılması ve kimlik doğrulaması olmadan ürünler sayfasına doğrudan erişimin engellenmesi.
  2. **Ürün Listeleme ve Detay (`urunler.feature`):** Ürün listesinin `Name (A to Z)`, `Name (Z to A)`, `Price (low to high)` ve `Price (high to low)` ölçütlerine göre sıralanması, ürün detay sayfasında ad ve fiyat doğrulaması (`Sauce Labs Bike Light` / `$9.99`) ve detay sayfasından ürün listesine geri dönülmesi.
  3. **Alışveriş Sepeti (`sepet.feature`):** Ürünlerin sepete eklenerek sepet rozeti ve sepet listesi üzerinden tam liste eşitliğiyle doğrulanması, sepet sayfasından ve ürünler sayfasından ürün çıkarılmasıyla sepet rozetinin güncellenmesi veya tamamen kaybolması.
  4. **Ödeme Süreci (`odeme.feature`):** Teslimat bilgileri formunda zorunlu alan (`ad`, `soyad`, `posta kodu`) doğrulamaları, geçerli bilgilerle (`Görkem`, `Mutlu`, `54050`) sipariş özetindeki ara toplam (`Item total: $29.99`), vergi (`Tax: $2.40`) ve genel toplam (`Total: $32.39`) değerlerinin doğrulanarak siparişin tamamlanması (`Thank you for your order!`) ile ödeme adımından vazgeçilip sepete dönülmesi.

## K2.2 Senaryo Tablosu

`src/test/resources/features/` dizini altında **4** `.feature` dosyasında toplam **22** çalıştırılan senaryo yer almaktadır (`Scenario Outline` yapısındaki her `Examples` satırı ayrı bir senaryo olarak sayılmaktadır). Tüm dosyalar `# language: tr` yönergesiyle Türkçe Gherkin anahtar kelimelerini (`Özellik:`, `Geçmiş:`, `Senaryo:`; `Scenario Outline` içeren üç dosyada ayrıca `Senaryo taslağı:` ve `Örnekler:`) ve her senaryo öncesinde ortak ön koşulları hazırlayan `Geçmiş:` (*Background*) bloğunu kullanmaktadır. Toplam **22** senaryonun **13**'ü pozitif, **9**'u negatiftir; **3** adet `Scenario Outline` (`giris.feature`: **5** örnek, `urunler.feature`: **4** örnek, `odeme.feature`: **3** örnek olmak üzere toplam **12** örnek) bulunmaktadır.

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|---|---:|---|---|---|
| `giris.feature` | **8** | **2** Pozitif / **6** Negatif | Evet (**1** adet, **5** örnek) | Geçerli giriş, hatalı/eksik giriş denemeleri (`locked_out_user`, yanlış şifre, kayıtlı olmayan hesap, boş şifre, iki alan boş), oturum kapatma ve girişsiz erişim engeli |
| `urunler.feature` | **6** | **6** Pozitif / **0** Negatif | Evet (**1** adet, **4** örnek) | Ürünlerin ad (A→Z, Z→A) ve fiyat (artan, azalan) ölçütlerine göre sıralanması, ürün detayında ad/fiyat kontrolü ve listeye dönüş |
| `sepet.feature` | **3** | **3** Pozitif / **0** Negatif | Hayır | Ürünlerin sepete eklenmesi, sepet sayfasında tam liste kontrolü, sepetten ve ürünler sayfasından ürün çıkarma ile sepet rozetinin güncellenmesi |
| `odeme.feature` | **5** | **2** Pozitif / **3** Negatif | Evet (**1** adet, **3** örnek) | Eksik teslimat bilgileriyle ödeme formunun reddedilmesi (ad, soyad, posta kodu), ara toplam/vergi/genel toplam doğrulamasıyla uçtan uca sipariş tamamlama ve vazgeçme |
| **Toplam** | **22** | **13 Pozitif / 9 Negatif** | **3 Outline (12 örnek)** | **4 feature dosyasında 13 senaryo tanımı, 22 çalıştırılan senaryo** |

Feature dosyaları içindeki her bir senaryonun ayrıntılı dökümü aşağıda verilmiştir:

| Feature | Senaryo adı | Pozitif/Negatif | Outline? | Örnek sayısı |
|---|---|---|---|---:|
| `giris.feature` | Standart kullanıcı geçerli bilgilerle giriş yapar | Pozitif | Hayır | 1 |
| `giris.feature` | Hatalı veya eksik bilgiyle giriş reddedilir | Negatif | Evet | 5 |
| `giris.feature` | Giriş yapmış kullanıcı oturumunu kapatır | Pozitif | Hayır | 1 |
| `giris.feature` | Giriş yapmadan ürünler sayfasına erişilemez | Negatif | Hayır | 1 |
| `urunler.feature` | Ürünler seçilen ölçüte göre sıralanır | Pozitif | Evet | 4 |
| `urunler.feature` | Ürün detay sayfasında doğru ad ve fiyat görünür | Pozitif | Hayır | 1 |
| `urunler.feature` | Ürün detayından ürün listesine dönülür | Pozitif | Hayır | 1 |
| `sepet.feature` | Sepete eklenen ürünler sepet sayfasında listelenir | Pozitif | Hayır | 1 |
| `sepet.feature` | Sepet sayfasında bir ürün çıkarılır | Pozitif | Hayır | 1 |
| `sepet.feature` | Sepetteki tek ürün ürünler sayfasından çıkarılınca sepet boşalır | Pozitif | Hayır | 1 |
| `odeme.feature` | Eksik teslimat bilgisiyle ödemeye devam edilemez | Negatif | Evet | 3 |
| `odeme.feature` | Geçerli bilgilerle sipariş uçtan uca tamamlanır | Pozitif | Hayır | 1 |
| `odeme.feature` | Ödeme bilgileri adımından vazgeçilince sepete dönülür | Pozitif | Hayır | 1 |

## K2.3 Page Object Model Yapısı

Test otomasyonu, sayfa öğeleri ile test adımlarını birbirinden ayırmak amacıyla **Page Object Model (POM)** mimarisiyle tasarlanmıştır. Tüm sayfa ve bileşen sınıfları `tr.edu.sakarya.bil002.selenium.pages` paketi altında konumlandırılmış; bir soyut taban sınıf (`BasePage`), yedi sayfa sınıfı ve bir ortak bileşen sınıfı (`HeaderComponent`) olmak üzere toplam **9** sınıf oluşturulmuştur.

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|---|---|
| `BasePage` | Tüm sayfa ve bileşen sınıflarının soyut (`abstract`) taban sınıfıdır. `BASE_URL` (`https://www.saucedemo.com/`), `WebDriver` ve 10 saniyelik `WebDriverWait` yapılandırmasını barındırır; ortak locator yardımcılarını (`dataTest`, `productName`, `productButton`) ve açık bekleme temelli etkileşim metotlarını (`waitVisible`, `waitInvisible`, `click`, `type`, `textOf`, `textsOf`, `waitForText`, `waitForUrlContaining`) sağlar. |
| `LoginPage` | Giriş sayfası (`https://www.saucedemo.com/`): kullanıcı adı (`username`), şifre (`password`), giriş düğmesi (`login-button`) ve hata kutusu (`error`) öğelerini yönetir. `open()`, `loginAs(String, String)`, `getErrorMessage()` ve `isOpen()` metotlarını sunar. |
| `InventoryPage` | Ürünler (envanter) sayfası (`/inventory.html`): sayfa başlığı (`title`), ürün listesi (`inventory-list`), sıralama açılır listesi (`product-sort-container`), etkin sıralama etiketi (`active-option`), ürün adları (`inventory-item-name`), ürün fiyatları (`inventory-item-price`) ve ürün kartlarındaki sepete ekleme/çıkarma düğmelerini yönetir. `openDirectly()`, `isLoaded()`, `getTitle()`, `sortBy(String)`, `getProductNames()`, `getProductPrices()` (`BigDecimal` listesi), `addToCart(String)`, `removeFromCart(String)`, `getCartButtonText(String)` ve `openProduct(String)` metotlarını sunar. |
| `ProductDetailPage` | Ürün detay sayfası (`/inventory-item.html`): ürün adı (`inventory-item-name`), ürün fiyatı (`inventory-item-price`) ve ürün listesine dönüş düğmesini (`back-to-products`) yönetir. `isLoaded()`, `getName()`, `getPrice()` ve `backToProducts()` metotlarını sunar. |
| `HeaderComponent` | Giriş sonrasında tüm sayfalarda ortak olan üst bölüm (bileşen nesnesi): sepet bağlantısı (`shopping-cart-link`), sepet ürün sayısı rozeti (`shopping-cart-badge`), yan menü düğmesi (`react-burger-menu-btn`) ve oturum kapatma bağlantısını (`logout-sidebar-link`) yönetir. `getCartBadgeText()`, `isCartBadgeGone()`, `openCart()` ve `logout()` metotlarını sunar. |
| `CartPage` | Sepet sayfası (`/cart.html`): sayfa başlığı (`title`), sepetteki ürün adları (`inventory-item-name`), ürün satırlarındaki çıkarma düğmeleri ve ödeme düğmesini (`checkout`) yönetir. `isLoaded()`, `getItemNames()`, `remove(String)` ve `checkout()` metotlarını sunar. |
| `CheckoutInformationPage` | Ödeme 1. adım — teslimat bilgileri formu (`/checkout-step-one.html`): ad (`firstName`), soyad (`lastName`), posta kodu (`postalCode`), devam (`continue`), vazgeç (`cancel`) ve hata kutusu (`error`) öğelerini yönetir. `isOpen()`, `fillAndContinue(String, String, String)`, `getErrorMessage()` ve `cancel()` metotlarını sunar. |
| `CheckoutOverviewPage` | Ödeme 2. adım — sipariş özeti sayfası (`/checkout-step-two.html`): ara toplam (`subtotal-label`), vergi (`tax-label`), genel toplam (`total-label`) ve tamamlama düğmesini (`finish`) yönetir. `isLoaded()`, `getSubtotal()`, `getTax()`, `getTotal()` ve `finish()` metotlarını sunar. |
| `CheckoutCompletePage` | Ödeme 3. adım — sipariş onay sayfası (`/checkout-complete.html`): sipariş onay başlığı (`complete-header`) öğesini yönetir. `isLoaded()` ve `getConfirmationHeader()` metotlarını sunar. |

### Tasarım Kararları

- **`BasePage` sınıfının rolü:** Bekleme yapılandırması (`WebDriverWait`), ortak locator üretimi ve ortak bekleme/etkileşim yardımcıları (`click`, `type`, `textOf`, `waitVisible` vb.) tek bir soyut taban sınıfta toplanmıştır. Alt sayfa sınıfları kendi locator tanımlarını ve iş düzeyindeki metotlarını içerir; yalnızca sayfaya özgü birkaç işlem doğrudan WebDriver üzerinden yapılır (`LoginPage` ve `InventoryPage` içinde `driver.get(...)` ile sayfa açma, `LoginPage.isOpen()` içinde `driver.getCurrentUrl()`, `InventoryPage.sortBy` içinde `waitVisible` ile beklenen öğe üzerinde `new Select(...)`). Böylece kod ve bekleme tekrarı büyük ölçüde ortadan kaldırılmıştır.
- **`data-test` tabanlı locator stratejisi:** Uygulama öğelerinde test otomasyonu için kararlı `data-test` özniteliği bulunduğundan, CSS sınıf adlarına veya sayfa konumuna bağımlı seçiciler yerine `BasePage.dataTest(String)` metoduyla `[data-test='...']` biçiminde CSS seçicileri üretilmiştir. Tek istisna yan menü düğmesidir; bu öğe `HeaderComponent` içinde `By.id("react-burger-menu-btn")` ile bulunmuştur.
- **Ürün adından düğmeye XPath yaklaşımı:** Ürün satırlarındaki ekleme/çıkarma düğmelerinin `data-test` değeri ürün adından türetilmekte (`add-to-cart-sauce-labs-backpack`) ve sepete ekleme sonrasında değişmektedir (`remove-...`). Bu değişimden bağımsız çalışmak için `BasePage.productButton(String)` metodunda ürün adından yukarı çıkıp düğme içeren en yakın kapsayıcı `div` altındaki düğmeye ulaşan `//*[@data-test='inventory-item-name' and normalize-space()='<ad>']/ancestor::div[.//button][1]//button` XPath ifadesi kullanılmıştır. Aynı yaklaşım hem `InventoryPage` hem de `CartPage` üzerinde değişiklik gerektirmeden çalışmaktadır; ürün adıyla öğe seçimi de bu iki sayfada ortak `BasePage.productName(String)` metoduyla yapılmaktadır. `ProductDetailPage` ise ürün adını `dataTest("inventory-item-name")` seçicisi ve `textOf` ile okumaktadır.
- **`HeaderComponent` ayrımı:** Sepet simgesi, sepet rozeti ve oturum kapatma menüsü giriş sonrası tüm sayfalarda ortak olduğundan, bu öğelerin her sayfa sınıfında tekrarlanması yerine `BasePage` sınıfından türeyen ayrı bir bileşen nesnesi (`HeaderComponent`) olarak modellenmesi tercih edilmiştir.
- **Ödeme akışının üç sınıfa bölünmesi:** Ödeme süreci farklı URL ve sorumluluklara sahip üç ayrı ekrandan oluştuğundan tek bir ödeme sınıfı yerine "her sayfa bir sınıf" ilkesi uygulanarak `CheckoutInformationPage` (`/checkout-step-one.html`), `CheckoutOverviewPage` (`/checkout-step-two.html`) ve `CheckoutCompletePage` (`/checkout-complete.html`) sınıflarına ayrılmıştır.
- **Adım tanımlarının locator içermemesi ve `Hooks.getDriver()` kullanımı:** `tr.edu.sakarya.bil002.selenium.stepdefs` paketindeki dört adım tanımı sınıfında (`GirisSteps`, `UrunSteps`, `SepetSteps`, `OdemeSteps`) hiçbir çıplak locator (`By` veya `driver.findElement`) yer almamaktadır. Adım metotları yalnızca `Hooks.getDriver()` üzerinden ilgili sayfa veya bileşen nesnesini oluşturarak iş düzeyindeki metotları çağırmakta ve JUnit 5 doğrulamalarını (`assertEquals`, `assertTrue`, `fail`) yürütmektedir.
- **`Hooks` sınıfının `stepdefs` paketinde konumlandırılması:** `CucumberTestRunner` içinde `GLUE_PROPERTY_NAME` parametresi `tr.edu.sakarya.bil002.selenium.stepdefs` olarak tanımlanmıştır. Cucumber'ın `@Before` (`tarayiciyiBaslat`) ve `@After` (`tarayiciyiKapat`) kancalarını bulabilmesi için glue paketi içinde yer alması gerektiğinden ve şartnamedeki proje yapısında ayrı bir `support/` dizini bulunmadığından `Hooks` sınıfı `stepdefs` paketine yerleştirilmiştir. `Hooks.chromeOptions()` içinde Chrome'un parola yöneticisi ve sızıntı uyarısı (`credentials_enable_service`, `profile.password_manager_enabled`, `profile.password_manager_leak_detection`) kapatılmıştır. Böylece demo parolası `secret_sauce` için Chrome'un açabileceği "Parolanızı değiştirin" penceresinin görünür modda tıklamaları engellemesi önceden önlenmiştir.

## K2.4 Bekleme (Wait) Stratejisi

Projede zamanlama kaynaklı kararsızlıkları önlemek amacıyla yalnızca **açık bekleme (explicit wait)** yaklaşımı benimsenmiştir. `BasePage` kurucusunda her sayfa ve bileşen nesnesi için `TIMEOUT = Duration.ofSeconds(10)` (**10 saniye**) zaman aşımı süresiyle bir `WebDriverWait` nesnesi oluşturulmaktadır. Tüm öğe erişimleri ve durum doğrulamaları `BasePage` içindeki `ExpectedConditions` tabanlı yardımcı metotlar üzerinden yürütülmekte; kaynak kodda hiçbir yerde `Thread.sleep`, örtük bekleme (`implicitlyWait`) veya doğrudan `driver.findElement` çağrısı kullanılmamaktadır.

| `ExpectedConditions` Koşulu | `BasePage` Metodu | Kullanıldığı Sayfa / Senaryo Durumları | Kullanım Gerekçesi |
|---|---|---|---|
| `visibilityOfElementLocated` | `waitVisible(By)` (ayrıca `type(By, String)` ve `textOf(By)` içinden) | `LoginPage` (`open`, `loginAs`, `getErrorMessage`, `isOpen`), `InventoryPage` (`isLoaded`, `getTitle`, `sortBy` içinde `Select` öğesi, `getCartButtonText`), `ProductDetailPage` (`isLoaded`, `getName`, `getPrice`), `HeaderComponent` (`getCartBadgeText`), `CartPage` (`isLoaded`), `CheckoutInformationPage` (`isOpen`, `fillAndContinue`, `getErrorMessage`), `CheckoutOverviewPage` (`isLoaded`, `getSubtotal`, `getTax`, `getTotal`), `CheckoutCompletePage` (`isLoaded`, `getConfirmationHeader`) | Veri girişi, metin okuma veya sayfa yüklenme kontrolü öncesinde öğenin DOM'da bulunmasını ve görünür duruma gelmesini garanti altına alır. |
| `elementToBeClickable` | `click(By)` | `LoginPage.loginAs`, `InventoryPage` (`addToCart`, `removeFromCart`, `openProduct`), `ProductDetailPage.backToProducts`, `HeaderComponent` (`openCart`, `logout`), `CartPage` (`remove`, `checkout`), `CheckoutInformationPage` (`fillAndContinue`, `cancel`), `CheckoutOverviewPage.finish` | Tıklama öncesinde öğenin yalnızca görünür değil etkileşime hazır olmasını bekler; özellikle `HeaderComponent.logout()` akışında yan menü kayarak açıldığı için `LOGOUT_LINK` bağlantısı tıklanabilir olmadan işlem yapılmasını önler. |
| `visibilityOfAllElementsLocatedBy` | `textsOf(By)` | `InventoryPage.getProductNames`, `InventoryPage.getProductPrices`, `CartPage.getItemNames` | Ürün sıralama ve sepet içeriği doğrulamalarında, seçiciyle eşleşen öğelerin tamamı görünür hâle gelmeden okuma yapılmasını önler. Koşul beklenen öğe sayısını denetlemez; yalnızca o anda eşleşen öğelerin görünür olmasını bekler. Sepet içeriğinin eksiksiz olduğu, adım tanımında okunan listenin beklenen listeyle (`assertEquals`) karşılaştırılmasıyla doğrulanır; sıralama senaryolarında ise okunan listenin sıralı olduğu kontrol edilir. |
| `textToBe` | `waitForText(By, String)` | `InventoryPage.sortBy` (`ACTIVE_SORT` metninin seçilen sıralama seçeneğine eşitlenmesi), `InventoryPage.addToCart` (ürün düğmesinin `"Remove"` olması), `InventoryPage.removeFromCart` (ürün düğmesinin `"Add to cart"` olması) | Bir etkileşim sonrasında yalnızca tıklama/seçim işleminin gönderilmesini değil, beklenen arayüz durum değişiminin DOM'a yansımasını doğrulayarak sonraki adıma erken geçilmesini önler. |
| `invisibilityOfElementLocated` | `waitInvisible(By)` | `HeaderComponent.isCartBadgeGone` (sepet boşaldığında `CART_BADGE` rozetinin görünmez olması), `CartPage.remove` (sepetten çıkarılan ürün adının görünmez olması) | Bir öğenin kaldırılmasıyla sonuçlanan işlemlerde, kaybolma tamamlanmadan yapılan kontrollerin eski DOM durumunu okumasını önler. Koşul, öğe DOM'dan kaldırıldığında da yalnızca gizlendiğinde de sağlanır; yani öğenin DOM'dan silindiğini değil, artık görünmediğini doğrular. |
| `urlContains` | `waitForUrlContaining(String)` | `InventoryPage.isLoaded` (`/inventory.html`), `ProductDetailPage.isLoaded` (`/inventory-item.html`), `CartPage.isLoaded` (`/cart.html`), `CheckoutInformationPage.isOpen` (`/checkout-step-one.html`), `CheckoutOverviewPage.isLoaded` (`/checkout-step-two.html`), `CheckoutCompletePage.isLoaded` (`/checkout-complete.html`) | Sayfa geçişi sonrasında önce hedef URL parçasına ulaşıldığını doğrular; ardından her metodun ikinci aşamasında sayfaya özgü bir öğenin görünürlüğü (`waitVisible`) beklenerek sayfanın etkileşime hazır olduğu teyit edilir. |

Sayfa açılışı ve geçiş doğrulamalarında bu koşullar bir arada kullanılmaktadır: `LoginPage.open()` metodu `BASE_URL` adresine gittikten sonra kullanıcı adı alanının görünür olmasını beklemekte; alt sayfalardaki `isLoaded()` ve `CheckoutInformationPage.isOpen()` metotları önce `waitForUrlContaining` ile hedef adresi, ardından sayfaya özgü öğenin görünürlüğünü (`waitVisible`) doğrulamaktadır. Kök adresi kontrol eden `LoginPage.isOpen()` metodu ise giriş düğmesinin görünürlüğünü (`waitVisible`) bekledikten sonra mevcut URL'nin `BASE_URL` ile birebir eşitliğini kontrol etmektedir. Tüm kaynak dosyalar incelenmiş ve hiçbir test ya da sayfa sınıfında `Thread.sleep` çağrısının bulunmadığı doğrulanmıştır.

## K2.5 Karşılaşılan Sorunlar ve Çözümler

### K2.5.1 Türkçe Gherkin Anahtar Kelimelerinin Yanlış Kullanımı

- **Sorun:** Şartname örneğinde yer alan `Eğer` ve `Senaryo Taslağı` ifadeleri, Cucumber Gherkin ayrıştırıcısının (`gherkin 28.0.0`, `GherkinDialects`) Türkçe (`tr`) dil tanımıyla uyuşmamaktadır.
- **Tespit ve Kanıt:** `GherkinDialects` Türkçe sözlüğünde `when` karşılığı `Eğer ki`, `scenarioOutline` karşılığı ise küçük `t` ile `Senaryo taslağı` olarak tanımlanmıştır. Proje testlerine dokunulmadan şartname örneği hem bütün olarak hem de blok blok doğrudan Gherkin ayrıştırıcısına verilmiş ve aşağıdaki sonuçlar gözlenmiştir:

| Yazım | Ayrıştırıcı Sonucu |
|---|---|
| `Eğer "standard_user" / ...` (örneğin tamamı) | **Parse hatası:** `(6:5): expected: #EOF, #TableRow, #DocStringSeparator, #StepLine, ... got 'Eğer "standard_user" / "secret_sauce" bilgileriyle giriş yaparsam'` — test çalıştırılmamakta ve hata hemen görülmektedir. |
| `Senaryo Taslağı:` (büyük `T`), şartname örneğindeki konumunda (geçerli `Senaryo` bloğundan sonra; `Eğer` → `Eğer ki` düzeltilmiş) | **Parse hatası:** `(8:3): expected: #EOF, #TableRow, #DocStringSeparator, #StepLine, #TagLine, #ExamplesLine, #ScenarioLine, ... got 'Senaryo Taslağı: Geçersiz bilgiler reddedilir'` — hata hemen görülmektedir. |
| `Senaryo Taslağı:` (büyük `T`), tek başına (`Özellik:` satırının hemen ardından) | **Hata yok, senaryo da yok:** Satır anahtar kelime olarak tanınmamış; başlık, adımlar ve `Örnekler` tablosu özellik açıklaması (`description`) olarak okunarak **0** senaryo üretilmiştir. |
| `Eğer ki ...` (ilk `Senaryo` bloğu) | **Sorunsuz:** 1 senaryo, 3 adım olarak ayrıştırılmıştır. |

  Deney, `Eğer` yazımının derhal ayrıştırma hatası verdiğini; `Senaryo Taslağı` yazımının etkisinin ise bloğun konumuna bağlı olduğunu göstermiştir. Yanlış başlık geçerli bir senaryodan veya `Geçmiş:` bloğundan sonra geldiğinde ayrıştırıcı bunu kabul etmemekte ve hata vermektedir. Yalnızca `Özellik:` satırının hemen ardından gelen ilk blok olduğunda hata üretmeden özellik açıklamasına karışmakta ve **sessiz bir kayba** yol açmaktadır. Bu durumda dosyadaki sonraki geçerli senaryolar çalışacağından `mvn test` yeşil sonuç verebilir, ancak `Scenario Outline` örnekleri hiç çalıştırılmamış olur. Projedeki dört `.feature` dosyasının tamamı `Geçmiş:` bloğuyla başladığından, bu projenin dosya düzeninde yanlış yazım görünür bir ayrıştırma hatasına yol açardı.
- **Çözüm:** Tüm `.feature` dosyalarında `# language: tr` başlığı ile birlikte Gherkin `tr` tanımına uygun `Eğer ki` ve `Senaryo taslağı` anahtar kelimeleri kullanılmıştır. Sessiz kaybı yakalamak için her `Scenario Outline` eklendiğinde feature dosyası çalıştırılmadan önce Gherkin ayrıştırıcısından geçirilmiş ve üretilen senaryo sayısı beklenen sayıyla karşılaştırılmıştır (ör. `Scenario Outline`'ın eklendiği `d7acbc2` sürümündeki `giris.feature` beklenen **8** senaryoyu üretmektedir).
- **Sonuç:** Gherkin ayrıştırıcısı ve Cucumber `dry-run` kontrolü 4 `.feature` dosyası için beklenen toplam **22** senaryonun tamamını (3 `Scenario Outline` / 12 örnek dâhil) eksiksiz algılamıştır.

### K2.5.2 Selenium CDP Sürüm Uyumsuzluğu Uyarısı

- **Sorun:** İlk test koşumlarında Chrome `159.0.8154.58` sürümüyle yapılan çalıştırmada her senaryo başlangıcında `WARNING: Unable to find CDP implementation matching 159` ve `Unable to find version of CDP to use for 159.0.8154.58` uyarıları üretilmiştir.
- **Tespit ve Kanıt:** Başlangıçta `pom.xml` dosyasında tanımlı olan Selenium `4.27.0` sürümü Chrome `159` için DevTools (CDP) protokolü paketini içermemektedir. Testler CDP yerine yalnızca WebDriver kullandığından senaryo sonuçları etkilenmemiştir; ancak `Hooks` her senaryoda yeni bir Chrome oturumu başlattığı için uyarı çıktı üzerinde **22 kez** tekrarlanmıştır.
- **Çözüm:** Uyarıyı günlük (log) seviyesiyle gizlemek yerine kök neden giderilmiştir. Maven Central üzerinde yapılan incelemede `selenium-devtools-v159` bağımlılığının yalnızca **`4.55.0`** sürümünde bulunduğu belirlenmiş ve `pom.xml` dosyasındaki `selenium.version` özelliği `4.27.0` değerinden **`4.55.0`** sürümüne yükseltilmiştir.
- **Sonuç:** Güncelleme sonrası headless Chrome `159` ile yapılan tam çalıştırmada CDP uyarı sayısı **0**'a inmiş ve **22/22** senaryo başarılı biçimde tamamlanmıştır. Selenium sürümünün tarayıcı sürümünü takip etmesi gerektiği ve Chrome güncellendikçe benzer uyarının yeniden ortaya çıkabileceği not edilmiştir.

### K2.5.3 Ekran Görüntüsü Kancasında Türkçe Karakter ve Üzerine Yazma Sorunu

- **Sorun:** Başarısız senaryolarda ekran görüntüsü alan `Hooks` kancasında üretilen dosya adlarında iki kusur saptanmıştır:
  1. Türkçe karakterler `_` karakterine dönüştüğünden dosya adları okunaksız hâle gelmekteydi (ör. `Standart_kullan_c_ge_erli_bilgilerle_giri_yapar.png`).
  2. `Scenario Outline` altındaki tüm örnekler aynı senaryo adını taşıdığı için, birden çok örnek başarısız olduğunda üretilen ekran görüntüleri **aynı dosya adıyla birbirinin üzerine yazılmaktaydı**.
- **Tespit ve Kanıt:** Kanca işleyişini doğrulamak amacıyla ilk senaryonun beklenen sayfa başlığı geçici olarak `"Urunler"` biçiminde değiştirilip kırılmıştır (`expected: <Urunler> but was: <Products>`). Ekran görüntüsünün alınarak HTML rapora (`image/png`) eklendiği ve görüntüde ürünler sayfasıyla `"Products"` başlığının görüldüğü doğrulanmıştır; dosya adı incelemesinde ise yukarıdaki iki sorun tespit edilmiştir.
- **Çözüm:** `Hooks.java` içine `dosyaAdi` ve `asciiYap` metotları eklenerek dosya adı biçimi `<feature>-L<satır>-<senaryo adı>.png` olarak belirlenmiştir. `asciiYap` metodu Türkçe `ı`/`İ` karakterlerini `i`/`I` olarak dönüştürüp `Normalizer.Form.NFD` ile aksanları temizledikten sonra harf, rakam, `_` ve `-` dışındaki karakter dizilerini `_` ile değiştirmektedir; satır numarası (`L<satır>`) ise aynı `Scenario Outline` içindeki farklı örnekleri ayırt etmektedir.
- **Sonuç:** `giris.feature` içindeki `Scenario Outline` bloğunun iki örneği geçici olarak kırıldığında `Failures: 2` elde edilmiş ve birbirinin üzerine yazılmadan iki ayrı dosya üretilmiştir (`giris-L27-Hatali_veya_eksik_bilgiyle_giris_reddedilir.png` ve `giris-L28-Hatali_veya_eksik_bilgiyle_giris_reddedilir.png`). Denemelerin ardından geçici değişiklikler `git checkout` ile geri alınmıştır.

## K2.6 Çalıştırma Sonucu

### Çalıştırma Ortamı ve Komutlar

- **Çalıştırma Ortamı:** Maven `3.9.9`, Java `17.0.21.1` (Eclipse Temurin `17.0.21.1+2`), Chrome `159.0.8154.58` (16.12.2026'daki son koşumda `159.0.8154.59`), Selenium `4.27.0` (sonrasında `4.55.0`), Cucumber-JVM `7.18.1`, JUnit `5.11.3`, Maven Surefire `3.5.2`.
- **Çalıştırma Komutları:**
  - Varsayılan (headless) koşum: `mvn test`
  - Görünür tarayıcı ile koşum: `mvn test -Dheadless=false`

### Selenium 4.55.0 ile İlk Tam Çalıştırmanın Çıktısı (Headless Chrome 159)

```text
[INFO]  T E S T S
[INFO] Running tr.edu.sakarya.bil002.selenium.runner.CucumberTestRunner
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 54.62 s -- in tr.edu.sakarya.bil002.selenium.runner.CucumberTestRunner
[INFO] Results:
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time:  01:07 min
[INFO] Finished at: 2026-12-13T23:52:35+03:00
```

### Doğrulama Koşumları Özeti

| Koşum | Mod | Sonuç | Süre |
|---|---|---|---|
| İlk senaryo doğrulaması (`mvn test`, Selenium 4.27.0) | Headless Chrome 159 | 1/1 geçti (`Failures: 0, Errors: 0, Skipped: 0`) | 6,2 sn (test) |
| Cucumber `dry-run` (`-Dcucumber.execution.dry-run=true`) | Tarayıcı açılmadan (`Hooks` çalışmadı) | 22 senaryonun tüm adımları bir Java metoduna bağlandı (`Failures: 0`) | 0,7 sn (test) |
| İlk tam çalıştırma (`mvn -B test`, Selenium 4.27.0) | Headless Chrome 159 | 22/22 geçti (22 CDP uyarısı) | 43,6 sn (test) / 46,6 sn (Maven toplam) |
| Görünür mod doğrulaması (`mvn test -Dheadless=false`, Selenium 4.27.0) | Görünür Chrome 159 | 22/22 geçti | 44,1 sn (Maven toplam) |
| Selenium 4.55.0 ile ilk tam çalıştırma (`mvn test`) | Headless Chrome 159 | 22/22 geçti (0 CDP uyarısı) | 54,62 sn (test) / 01:07 dk (Maven toplam, ilk bağımlılık indirmesi dâhil) |
| Tam çalıştırma (`mvn test`, Selenium 4.55.0, 14.12.2026) | Headless Chrome 159 | 22/22 geçti | 39,21 sn (test) |
| Teslim öncesi son tam çalıştırma (`mvn test`, Selenium 4.55.0, 16.12.2026; sepet rozeti adımları ve ödeme test verisi güncellendikten sonra) | Headless Chrome 159 (`159.0.8154.59`) | 22/22 geçti (0 CDP uyarısı) | 35,44 sn (test) / 38,35 sn (Maven toplam) |

İlk tam çalıştırmada beklenen metinler (hata mesajları, `Tax: $2.40`, `Total: $32.39`, sipariş onay metni) ve locator tanımları sitedeki gerçek değerlerle ilk denemede uyuşmuş; her senaryoda yeni Chrome oturumu açılması nedeniyle senaryo başına ortalama süre ~2 sn olarak gözlenmiştir. Tüm senaryolar geçtiği için başarısızlık ekran görüntüsü kancası bu normal koşumlarda tetiklenmemiş, kancanın çalışması ayrıca geçici olarak kırılan senaryolarla doğrulanmıştır (bkz. K2.5.3).

### Cucumber HTML Raporu

`CucumberTestRunner` (`html:target/cucumber-reports/cucumber.html` eklentisi) tarafından üretilen HTML test raporu `target/cucumber-reports/cucumber.html` konumunda oluşturulmaktadır. Aşağıdaki görüntü, Selenium 4.55.0 ile yapılan ilk tam çalıştırmanın raporuna aittir: **22** senaryonun tamamı geçmiş (%100), süre **54 saniye**, 4 feature dosyası.

![Cucumber HTML Raporu](img/k2-cucumber-rapor.png)

### GitHub Actions (Sürekli Entegrasyon)

Testler `.github/workflows/ci.yml` iş akışıyla (**Selenium UI Testleri**) GitHub Actions üzerinde de otomatik olarak çalıştırılmaktadır. İş akışı `main` ve `develop` dallarına yapılan her `push`'ta, `main` dalına açılan `pull_request`'lerde ve elle (`workflow_dispatch`) tetiklenebilmektedir. `ubuntu-latest` ortamındaki adımlar şunlardır:

1. **Kodu çek (checkout)** (`actions/checkout`).
2. **Java 17 kurulumu (Temurin) + Maven önbelleği** (`actions/setup-java`, `cache: maven`).
3. **Tarayıcı sürümü** (`google-chrome --version`; imajda hazır kurulu olan Chrome kullanılır, ChromeDriver'ı Selenium Manager indirir).
4. **Cucumber senaryolarını çalıştır (headless Chrome)** (`mvn -B test -Dheadless=true`).
5. **Test özeti** (`if: always()`): Surefire sonucu çalışmanın Summary sayfasına (`GITHUB_STEP_SUMMARY`) yazılır; HTML raporu oluşmuşsa indirme notu, oluşmamışsa artifact'ın yüklenmeyeceği bilgisi eklenir.
6. **Cucumber HTML raporunu yükle** (`if: always()`): Adım her çalışmada yürütülür; rapor oluşturulmuşsa `cucumber-raporu` artifact'ı olarak yüklenir. Derleme veya tarayıcı başlatma hatası nedeniyle rapor oluşmazsa `if-no-files-found: ignore` ayarı gereği yükleme yapılmaz.
7. **Başarısız senaryo ekran görüntülerini yükle:** `if: failure()` koşuluyla, iş akışında bir adım başarısız olduğunda çalışır ve varsa `target/screenshots/` altındaki görüntüleri `hata-ekran-goruntuleri` artifact'ı olarak yükler.

`main` dalındaki `6c9c4b6` commit'i için tetiklenen **#1** numaralı çalışma **başarılı** tamamlanmıştır. İş toplam **1 dk 7 sn**, senaryoları çalıştırma adımı ise **58 sn** sürmüştür. Hiçbir senaryo başarısız olmadığı için ekran görüntüsü yükleme adımı atlanmıştır. Bu çalışmada iş akışı action'ların `@v4` sürümleriyle koşmuştur. Ardından `c7d926b` commit'inde action sürümleri güncellenmiş (`actions/checkout@v7`, `actions/setup-java@v6`, `actions/upload-artifact@v7`), `c13b4b9` commit'inde ise **Test özeti** adımındaki HTML raporu notu koşullu hâle getirilmiştir. Adım adları değişmediğinden görüntüdeki adım listesi güncel iş akışıyla aynıdır.

![GitHub Actions — Selenium UI Testleri](img/k2-github-actions.png)
