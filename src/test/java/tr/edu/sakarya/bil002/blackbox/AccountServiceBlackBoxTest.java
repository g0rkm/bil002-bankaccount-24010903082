package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        // R-2.5: Başarılı yatırmada yeni bakiye = eski bakiye + amount.
        // Teknik: EP (geçerli denklik sınıfı) — 0 < tutar <= limit aralığından bir değer.

        // Arrange: ACTIVE STANDARD hesap, başlangıç bakiyesi 100 TL (R1.6: hesap ACTIVE doğar)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: geçerli tutar yatır (R-2.2: >0, R-2.4: 10.000 limitinin altında)
        accountService.deposit(hesap.getAccountNumber(), 500.0);

        // Assert: yeni bakiye 100 + 500 = 600 olmalı (G-2: 0,001 tolerans)
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(600.0, guncel.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void deposit_sifirMiktar_reddedilmeli() {
        // R-2.2: amount <= 0 (negatif dahil) reddedilir. 0 TL reddedilmeli.
        // Teknik: EP (geçersiz denklik sınıfı) — geçersiz sınıftan değer: 0

        // Arrange: ACTIVE STANDARD hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: 0 TL yatırma denemesi reddedilmeli (exception fırlatmalı)
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        // R-2.2: amount <= 0 (negatif dahil) reddedilir. Negatif değer reddedilmeli.
        // Teknik: EP (geçersiz denklik sınıfı) — negatif değer
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: negatif tutar yatırma denemesi reddedilmeli (exception fırlatmalı)
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), -50.0));
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        // R-2.3: Hesap ACTIVE olmalıdır. FROZEN hesaba yatırma reddedilir.
        // Teknik: EP (geçersiz denklik sınıfı — hesap durumu FROZEN)

        // Arrange: hesabı aç, sonra dondur (dönüş değerini geri ATAMIYORUZ ki
        // 'hesap' effectively final kalsın ve lambda içinde kullanılabilsin)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        // Act + Assert: FROZEN hesaba geçerli tutar (100) yatırma durum hatası vermeli
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 100.0));
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        // R-2.3: Hesap ACTIVE olmalıdır. CLOSED hesaba yatırma reddedilir.
        // Teknik: EP (geçersiz denklik sınıfı — hesap durumu CLOSED)

        // Arrange: bakiyesi 0 hesap aç ve kurallara uygun şekilde (R-7.2: bakiye = 0) kapat.
        // Böylece kurulum, bakiyeli hesabı kapatan H-03 hatasına bağımlı olmaz.
        // (Dönüş değerini geri ATAMIYORUZ ki 'hesap' effectively final kalsın ve lambda içinde kullanılabilsin)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());

        // Act + Assert: CLOSED hesaba geçerli tutar (100) yatırma durum hatası vermeli
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 100.0));
    }

    @Test
    void deposit_olmayanHesap_reddedilmeli() {
        // R-2.1: Hesap mevcut değilse "hesap bulunamadı" hatası döner. §7: 404 => AccountNotFoundException.
        // Teknik: EP (geçersiz denklik sınıfı — var olmayan hesap numarası).

        // Arrange: hiçbir hesap oluşturmuyoruz; sistemde olmayan bir numara kullanacağız.
        // Act + Assert: var olmayan hesaba yatırma hesap bulunamadı hatası vermeli
        assertThrows(AccountNotFoundException.class,
                () -> accountService.deposit("9999999999", 100.0));
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Test
    @Tag("hata")
    void deposit_sifirTL_sinirDegeri() {
        // R-2.2: amount <= 0 reddedilir. Geçerli yatırma aralığı (0 , 10.000].
        // Teknik: BVA (Sınır Değer Analizi) — alt sınır NOKTASI: 0.
        //   EP'de 0'ı "geçersiz sınıftan bir örnek" diye seçmiştik;
        //   burada ise 0'ı "aralığın tam sınırı" olduğu için test ediyoruz.
        // Beklenen: red (exception). Kod 0'ı kabul ettiği için KIRMIZI => H-01 ile aynı hatayı yakalar.

        // Arrange: ACTIVE STANDARD hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: tam sınırdaki 0 TL yatırma denemesi reddedilmeli
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        // R-2.2 + G-1: En küçük geçerli tutar 1 kuruş = 0,01 TL (amount > 0 sağlanır).
        // Teknik: BVA — alt sınırın (0) hemen ÜSTÜNDEKİ ilk geçerli değer: 0.01.
        // Beklenen: başarılı yatırma, bakiye 100 + 0.01 = 100.01 (yeşil).

        // Arrange: ACTIVE STANDARD hesap, başlangıç 100 TL
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: en küçük geçerli tutarı yatır
        accountService.deposit(hesap.getAccountNumber(), 0.01);

        // Assert: yeni bakiye 100.01 olmalı (G-2: 0,001 tolerans)
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(100.01, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        // R-2.4 + Bölüm 3: STANDARD tek seferlik maksimum yatırma = 10.000 TL (limit DAHİL).
        // Teknik: BVA — üst sınır NOKTASI: tam 10.000,00 TL (kabul edilmeli).
        // Beklenen: başarılı yatırma, bakiye 100 + 10000 = 10100 (yeşil).

        // Arrange: ACTIVE STANDARD hesap, başlangıç 100 TL
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: tam limitte (10.000) yatır
        accountService.deposit(hesap.getAccountNumber(), 10000.0);

        // Assert: limit dahil olduğu için işlem geçmeli, bakiye 10100 olmalı
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(10100.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10000_01TL() {
        // R-2.4 + Bölüm 3: STANDARD maksimum yatırma 10.000 TL; 10.000,01 TL reddedilir.
        // Teknik: BVA — üst sınırın hemen ÜSTÜNDEKİ geçersiz değer: 10.000,01 TL (1 kuruş fazlası, G-1).
        // Beklenen: red. Limit aşımı Bölüm 7'ye göre 422 => LimitExceededException
        //   (IllegalArgumentException DEĞİL; o amount<=0 gibi 400'lük girdi hataları içindir).

        // Arrange: ACTIVE STANDARD hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: limiti aşan yatırma limit hatası vermeli
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 10000.01));
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        // R-2.4 + Bölüm 3: PREMIUM tek seferlik maksimum yatırma = 50.000 TL (limit DAHİL).
        // Teknik: BVA — PREMIUM üst sınır NOKTASI: tam 50.000,00 TL (kabul edilmeli).

        // Arrange: ACTIVE PREMIUM hesap, başlangıç 100 TL
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 100.0);

        // Act: tam limitte (50.000) yatır
        accountService.deposit(hesap.getAccountNumber(), 50000.0);

        // Assert: limit dahil olduğu için geçmeli, bakiye 100 + 50000 = 50100
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(50100.0, guncel.getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        // R-2.4 + Bölüm 3: PREMIUM maksimum 50.000 TL; 50.000,01 TL reddedilir.
        // Teknik: BVA — PREMIUM üst sınırın hemen ÜSTÜNDEKİ değer: 50.000,01 TL (1 kuruş fazlası, G-1).
        // §7: yatırma limiti aşımı => 422 => LimitExceededException.

        // Arrange: ACTIVE PREMIUM hesap
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 100.0);

        // Act + Assert: PREMIUM limitini aşan yatırma limit hatası vermeli
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 50000.01));
    }

    @Test
    @Tag("hata")
    void withdraw_tamBakiye_cekilebilmeli() {
        // R-3.4: amount <= bakiye olmalı; bakiyenin TAMAMI çekilebilir (sonrası 0 olabilir).
        // Teknik: BVA — üst sınır NOKTASI: tam bakiye kadar çekim (100 TL).
        // Not: 100 TL, STANDARD günlük çekim limiti 5.000'in altında (R-3.5 ihlal edilmez).
        // Beklenen (şartnameye göre): başarılı çekim, bakiye 100 - 100 = 0.
        // HATA H-02: Kod 'amount >= bakiye' kontrolü kullanıyor (olması gereken '>').
        //   Bu yüzden tam bakiye çekimi yanlışlıkla reddediliyor => test KIRMIZI.

        // Arrange: ACTIVE STANDARD hesap, başlangıç 100 TL
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: bakiyenin tamamını çek
        accountService.withdraw(hesap.getAccountNumber(), 100.0);

        // Assert: bakiye tam olarak 0 olmalı (R-3.6: yeni bakiye = eski - amount)
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(0.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // R-3.4: Bakiyeden fazla çekim reddedilir. Bölüm 7: yetersiz bakiye => 422
        //   => InsufficientBalanceException.
        // Teknik: BVA — üst sınırın (bakiye=100) hemen ÜSTÜNDEKİ geçersiz değer: 1000 TL.
        // Beklenen: red (exception). Assert'siz test ŞARTNAMEYE AYKIRIDIR; assertThrows şart.

        // Arrange: ACTIVE STANDARD hesap, bakiye 100 TL
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: bakiyeden fazla (1000) çekim yetersiz bakiye hatası vermeli
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 1000.0));
    }

    @Test
    void withdraw_gunlukLimitTam_5000_cekilebilmeli() {
        // R-3.5 + Bölüm 3: STANDARD günlük çekim limiti 5.000 TL (DAHİL).
        // Teknik: BVA — günlük limit NOKTASI: tam 5.000 TL (tek çekimde, kabul edilmeli).
        // Bakiye 10.000 (>5000) => yetersiz bakiye kuralı tetiklenmez; sadece limit sınanır.

        // Arrange: ACTIVE STANDARD hesap, bakiye 10.000
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 10000.0);

        // Act: tam günlük limit kadar çek
        accountService.withdraw(hesap.getAccountNumber(), 5000.0);

        // Assert: limit dahil olduğu için geçmeli, bakiye 10000 - 5000 = 5000
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(5000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimitiAsan_5000_01_reddedilmeli() {
        // R-3.5 + Bölüm 3: STANDARD günlük limiti 5.000 TL; toplamı aşan çekim reddedilir.
        // Teknik: BVA — günlük limitin hemen ÜSTÜNDEKİ değer: 5.000,01 TL (1 kuruş fazlası, G-1).
        // §7: günlük çekim limiti aşımı => 422 => LimitExceededException.
        // Bakiye 10.000 (>5000,01) => red SADECE limit yüzünden olur, yetersiz bakiye yüzünden değil.

        // Arrange: ACTIVE STANDARD hesap, bakiye 10.000
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 10000.0);

        // Act + Assert: günlük limiti aşan çekim limit hatası vermeli
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 5000.01));
    }

    @Test
    @Tag("hata")
    void withdraw_premiumGunlukLimitTam_20000_cekilebilmeli() {
        // R-3.5 + Bölüm 3: PREMIUM günlük çekim limiti 20.000 TL (DAHİL).
        //   "bir gün içinde toplam tam 20.000,00 TL çekilebilir" => tam 20.000 KABUL edilmeli.
        // Teknik: BVA — PREMIUM günlük limit NOKTASI: tam 20.000 TL.
        // HATA H-06: checkDailyWithdrawalLimit PREMIUM için 'total >= 20000' kullanıyor (olması gereken '>').
        //   Bu yüzden tam 20.000 çekim yanlışlıkla reddediliyor => test KIRMIZI.

        // Arrange: ACTIVE PREMIUM hesap, bakiye 30.000 (>20000 => yetersiz bakiye tetiklenmez)
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 30000.0);

        // Act: tam günlük limit kadar çek (şartnameye göre izinli olmalı)
        accountService.withdraw(hesap.getAccountNumber(), 20000.0);

        // Assert: işlem geçmeli, bakiye 30000 - 20000 = 10000
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(10000.0, guncel.getBalance(), 0.001);
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // R-5.1 + R-5.2 + §4.2: ACTIVE hesapta freezeAccount olayı -> FROZEN (Başarılı).
        // Teknik: Durum Geçiş — geçerli geçiş: ACTIVE --freezeAccount--> FROZEN.
        // Durum geçiş testinde DEĞER değil, DURUM (status) doğrulanır.

        // Arrange: hesap ACTIVE doğar (R-1.6)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: dondurma olayını tetikle
        accountService.freezeAccount(hesap.getAccountNumber());

        // Assert: yeni durum FROZEN olmalı
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.FROZEN, guncel.getStatus());
    }

    @Test
    void hesap_donduruldutanAktife() {
        // R-6.1 + R-6.2 + §4.2: FROZEN hesapta unfreezeAccount olayı -> ACTIVE (Başarılı).
        // Teknik: Durum Geçiş — geçerli geçiş: FROZEN --unfreezeAccount--> ACTIVE.

        // Arrange: hesabı aç ve önce FROZEN durumuna getir (başlangıç durumu = FROZEN)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        // Act: dondurmayı kaldırma olayını tetikle
        accountService.unfreezeAccount(hesap.getAccountNumber());

        // Assert: yeni durum ACTIVE olmalı
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, guncel.getStatus());
    }

    @Test
    void hesap_aktiftenKapali() {
        // R-7.1 + R-7.2 + R-7.3 + §4.2: ACTIVE hesapta (bakiye=0) closeAccount -> CLOSED (Başarılı).
        // Teknik: Durum Geçiş — geçerli geçiş: ACTIVE --closeAccount[bakiye=0]--> CLOSED.
        // ÖNEMLİ: closeAccount yalnızca bakiye = 0 ise izinlidir (R-7.2), bu yüzden hesabı
        //   0.0 bakiye ile açıyoruz; aksi halde test asıl geçişi değil kurulumu test etmiş olur.

        // Arrange: bakiyesi 0 olan ACTIVE hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);

        // Act: kapatma olayını tetikle
        accountService.closeAccount(hesap.getAccountNumber());

        // Assert: yeni durum CLOSED olmalı
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, guncel.getStatus());
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // R-7.4 + §4.2: CLOSED hesapta unfreezeAccount olayı REDDEDİLİR (kapalı hesap tekrar açılamaz).
        // Teknik: Durum Geçiş — geçersiz geçiş: CLOSED --unfreezeAccount--> red (§7: 409).
        // Kurulum için hesabı önce kurallara uygun şekilde (bakiye=0) kapatıyoruz.

        // Arrange: bakiyesi 0 hesap aç ve CLOSED durumuna getir
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());

        // Act + Assert: kapalı hesabı yeniden açma denemesi durum hatası vermeli ve hesap CLOSED kalmalı
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(hesap.getAccountNumber()));
        assertEquals(AccountStatus.CLOSED, accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // R-7.1 + R-7.2 + §4.2: FROZEN hesap (bakiye=0) closeAccount -> CLOSED (Başarılı).
        //   R-7.1: hesap ACTIVE veya FROZEN olabilir; FROZEN hesap da kapatılabilir.
        // Teknik: Durum Geçiş — geçerli koşullu geçiş: FROZEN --closeAccount[bakiye=0]--> CLOSED.
        // DİKKAT: Bu BAŞARILI senaryodur => assertThrows DEĞİL, CLOSED durumu doğrulanır.

        // Arrange: bakiyesi 0 hesap aç ve FROZEN durumuna getir
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        // Act: FROZEN hesabı kapat (bakiye 0 olduğu için izinli)
        accountService.closeAccount(hesap.getAccountNumber());

        // Assert: yeni durum CLOSED olmalı
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, guncel.getStatus());
    }

    @Test
    @Tag("hata")
    void hesap_dondurulmusHesapKapatma_bakiyeVarsa() {
        // R-7.2 + §4.2: FROZEN hesap (bakiye != 0) closeAccount -> REDDEDİLİR (durum FROZEN kalır).
        //   §7: geçersiz durum => 409 => InvalidAccountStateException.
        // Teknik: Durum Geçiş — geçersiz koşullu geçiş (guard bakiye=0 sağlanmıyor).
        // HATA H-03'ün FROZEN varyantı: closeAccount bakiye kontrolü yapmadığından red GERÇEKLEŞMEZ => KIRMIZI.

        // Arrange: bakiyesi 100 TL hesap aç ve FROZEN durumuna getir
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        // Act + Assert: bakiyeli FROZEN hesabı kapatma denemesi durum hatası vermeli ve hesap FROZEN kalmalı.
        // assertAll iki doğrulamayı da çalıştırır; istisna fırlatılmasa bile gerçekleşen durum raporlanır.
        assertAll(
                () -> assertThrows(InvalidAccountStateException.class,
                        () -> accountService.closeAccount(hesap.getAccountNumber())),
                () -> assertEquals(AccountStatus.FROZEN,
                        accountService.getAccount(hesap.getAccountNumber()).getStatus()));
    }

    @Test
    @Tag("hata")
    void hesap_bakiyeliHesapKapatilamaz() {
        // R-7.2 + §4.2: Bakiyesi olan hesap kapatılamaz (ACTIVE + closeAccount[bakiye!=0] -> Reddedilir).
        //   "müşterinin parası kaybolmamalıdır". §7: geçersiz durum => 409 => InvalidAccountStateException.
        // Teknik: Durum Geçiş (koşullu geçiş — guard: bakiye=0).
        // HATA H-03: closeAccount bakiye kontrolü yapmıyor; bakiyeli hesabı kapatıyor.
        //   Beklenen red GERÇEKLEŞMEDİĞİ için test KIRMIZI => hatayı kanıtlar.

        // Arrange: bakiyesi 100 TL olan ACTIVE hesap (kapatılmaya UYGUN DEĞİL)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: bakiyeli hesabı kapatma denemesi durum hatası vermeli ve hesap ACTIVE kalmalı.
        // assertAll iki doğrulamayı da çalıştırır; istisna fırlatılmasa bile gerçekleşen durum raporlanır.
        assertAll(
                () -> assertThrows(InvalidAccountStateException.class,
                        () -> accountService.closeAccount(hesap.getAccountNumber())),
                () -> assertEquals(AccountStatus.ACTIVE,
                        accountService.getAccount(hesap.getAccountNumber()).getStatus()));
    }

    @Test
    void hesap_aktifHesapCozulemez() {
        // R-6.1 + §4.2 satır 2: ACTIVE hesapta unfreezeAccount REDDEDİLİR, durum ACTIVE kalır.
        // Teknik: Durum Geçiş — geçersiz geçiş: ACTIVE --unfreezeAccount--> red (§7: 409).

        // Arrange: ACTIVE hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act + Assert: aktif hesabı çözme denemesi durum hatası vermeli, durum değişmemeli (G-4)
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(hesap.getAccountNumber()));
        assertEquals(AccountStatus.ACTIVE, accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    @Test
    @Tag("hata")
    void hesap_dondurulmusHesapTekrarDondurulamaz() {
        // R-5.1 + §4.2 satır 5: FROZEN hesapta freezeAccount REDDEDİLİR ("zaten dondurulmuş"). §7: 409.
        // Teknik: Durum Geçiş — geçersiz geçiş: FROZEN --freezeAccount--> red.
        // HATA H-10: Dondurma işlemi zaten FROZEN olan hesabı reddetmiyor => beklenen red YOK => KIRMIZI.

        // Arrange: hesabı aç ve FROZEN durumuna getir
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        // Act + Assert: ikinci dondurma denemesi durum hatası vermeli; durum FROZEN ve bakiye 100.0 kalmalı.
        // assertAll üç doğrulamayı da çalıştırır; istisna fırlatılmasa bile gerçekleşen durum raporlanır.
        assertAll(
                () -> assertThrows(InvalidAccountStateException.class,
                        () -> accountService.freezeAccount(hesap.getAccountNumber())),
                () -> assertEquals(AccountStatus.FROZEN,
                        accountService.getAccount(hesap.getAccountNumber()).getStatus()),
                () -> assertEquals(100.0, accountService.getAccount(hesap.getAccountNumber()).getBalance()));
    }

    @Test
    void hesap_kapaliHesapDondurulamaz() {
        // R-5.1 + §4.2 satır 9: CLOSED hesapta freezeAccount REDDEDİLİR, durum CLOSED kalır. §7: 409.
        // Teknik: Durum Geçiş — geçersiz geçiş: CLOSED --freezeAccount--> red.

        // Arrange: bakiyesi 0 hesap aç ve kurallara uygun şekilde CLOSED durumuna getir
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());

        // Act + Assert: kapalı hesabı dondurma denemesi reddedilmeli, durum CLOSED kalmalı
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(hesap.getAccountNumber()));
        assertEquals(AccountStatus.CLOSED, accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_kapaliHesapTekrarKapatilamaz() {
        // R-7.1 + §4.2 satır 11: CLOSED hesapta closeAccount REDDEDİLİR ("zaten kapalı"). §7: 409.
        // Teknik: Durum Geçiş — geçersiz geçiş: CLOSED --closeAccount--> red.

        // Arrange: bakiyesi 0 hesap aç ve CLOSED durumuna getir
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());

        // Act + Assert: ikinci kapatma denemesi reddedilmeli, durum CLOSED kalmalı
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(hesap.getAccountNumber()));
        assertEquals(AccountStatus.CLOSED, accountService.getAccount(hesap.getAccountNumber()).getStatus());
    }

    // ===================== EP TESTLERİ — Hesap açma ve hesap türü =====================

    @Test
    void createAccount_gecerliStandart_basarili() {
        // R-1.2, R-1.5, R-1.6: Geçerli tür (STANDARD) ile hesap açılır; ACTIVE doğar,
        //   10 haneli, yalnızca rakamlı, ilk hanesi 0 olmayan hesap numarası alır (§2.1).
        // Teknik: EP (geçerli sınıf — accountType = "STANDARD").
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
        assertEquals("STANDARD", hesap.getAccountType());
        assertEquals(100.0, hesap.getBalance(), 0.001);
        assertTrue(hesap.getAccountNumber().matches("[1-9][0-9]{9}"),
                "Hesap numarası 10 haneli ve ilk hanesi 0 olmayan rakamlardan oluşmalı: " + hesap.getAccountNumber());
    }

    @Test
    void createAccount_gecerliPremium_basarili() {
        // R-1.2, R-1.6: Geçerli tür (PREMIUM) ile hesap ACTIVE olarak açılır.
        // Teknik: EP (geçerli sınıf — accountType = "PREMIUM").
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 2500.0);

        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
        assertEquals("PREMIUM", hesap.getAccountType());
        assertEquals(2500.0, hesap.getBalance(), 0.001);
    }

    @Test
    void createAccount_kucukHarfTur_reddedilmeli() {
        // R-1.2: Tür büyük harf ve birebir eşleşmeli; "standard" reddedilir. §7: 400.
        // Teknik: EP (geçersiz sınıf — büyük/küçük harf farkı olan tür).
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Görkem", "standard", 100.0));
    }

    @Test
    void createAccount_nullTur_reddedilmeli() {
        // R-1.2: accountType null ise reddedilir. §7: 400.
        // Teknik: EP (geçersiz sınıf — tür verilmemiş).
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Görkem", null, 100.0));
    }

    @Test
    void createAccount_bosluktanOlusanAd_reddedilmeli() {
        // R-1.1: ownerName yalnızca boşluklardan oluşuyorsa reddedilir. §7: 400.
        // Teknik: EP (geçersiz sınıf — boşluk karakterlerinden oluşan ad).
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 100.0));
    }

    @Test
    void createAccount_nullBaslangicBakiyesi_sifirKabul() {
        // R-1.3: initialBalance null ise bakiye 0.0 kabul edilir.
        // Teknik: EP (geçerli sınıf — başlangıç bakiyesi verilmemiş).
        Account hesap = accountService.createAccount("Görkem", "STANDARD", null);

        assertEquals(0.0, hesap.getBalance(), 0.001);
    }

    @Test
    void createAccount_sifirBaslangicBakiyesi_kabul() {
        // R-1.4: 0 ve pozitif değerler kabul edilir.
        // Teknik: BVA — başlangıç bakiyesinin alt sınır NOKTASI: 0 (kabul edilmeli).
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);

        assertEquals(0.0, hesap.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
    }

    @Test
    @Tag("hata")
    void createAccount_negatifBaslangicBakiyesi_reddedilmeli() {
        // R-1.4: initialBalance negatif ise reddedilir. §7: 400.
        // Teknik: EP (geçersiz sınıf — negatif başlangıç bakiyesi) / BVA (0'ın hemen altı: -0,01).
        // HATA H-08: negatif başlangıç bakiyesiyle hesap açılabiliyor => KIRMIZI.
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Görkem", "STANDARD", -0.01));
    }

    @Test
    @Tag("hata")
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // R-3.3 + §4.3: Hesap ACTIVE olmalı; FROZEN hesaptan çekim reddedilir. §7: 409.
        // Teknik: EP (geçersiz sınıf — hesap durumu FROZEN, para çekme işlemi).
        // HATA H-11: FROZEN hesaptan para çekilebiliyor => beklenen red YOK => KIRMIZI.

        // Arrange: bakiyesi 1000 TL hesap aç ve dondur
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        // Act + Assert: FROZEN hesaptan çekim durum hatası vermeli; bakiye korunmalı (§4.3)
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 100.0));
        assertEquals(1000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    // ===================== EP TESTLERİ — Reddedilen denemelerin işlem kaydı (§6) =====================

    @Test
    @Tag("hata")
    void deposit_reddedilenDeneme_FAILEDKaydiOlusmali() {
        // R-2.7 + §6: Var olan hesapta, sayısal tutarla yapılan ve iş kuralı nedeniyle reddedilen yatırma
        //   denemesi için DEPOSIT tipinde, FAILED durumunda kayıt oluşur; balanceAfter = değişmemiş bakiye.
        // Teknik: EP (geçersiz sınıf — limit aşımıyla reddedilen yatırma denemesinin kayıt davranışı).
        // HATA H-13: reddedilen denemeler için hiç FAILED kaydı oluşmuyor => KIRMIZI.

        // Arrange: bakiyesi 100 TL STANDARD hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: STANDARD limitini (10.000) aşan yatırma denemesi reddedilir (R-2.4, §7: 422)
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 20000.0));

        // Assert: geçmişte DEPOSIT/FAILED kaydı, tutar 20.000 ve balanceAfter 100 olmalı (§6)
        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        assertTrue(gecmis.stream().anyMatch(t -> t.getType() == TransactionType.DEPOSIT
                        && t.getStatus() == TransactionStatus.FAILED
                        && Math.abs(t.getAmount() - 20000.0) < 0.001
                        && Math.abs(t.getBalanceAfter() - 100.0) < 0.001),
                "Reddedilen yatırma için DEPOSIT/FAILED kaydı bekleniyordu, geçmişte " + gecmis.size() + " kayıt var");
    }

    @Test
    @Tag("hata")
    void withdraw_reddedilenDeneme_FAILEDKaydiOlusmali() {
        // R-3.8 + §6: Yetersiz bakiye nedeniyle reddedilen çekim denemesi için WITHDRAWAL tipinde,
        //   FAILED durumunda kayıt oluşur; balanceAfter = değişmemiş bakiye.
        // Teknik: EP (geçersiz sınıf — yetersiz bakiyeyle reddedilen çekim denemesinin kayıt davranışı).
        // HATA H-13: reddedilen çekim için de FAILED kaydı oluşmuyor => KIRMIZI.

        // Arrange: bakiyesi 100 TL STANDARD hesap
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        // Act: bakiyeden fazla çekim denemesi reddedilir (R-3.4, §7: 422)
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 500.0));

        // Assert: geçmişte WITHDRAWAL/FAILED kaydı, tutar 500 ve balanceAfter 100 olmalı (§6)
        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());
        assertTrue(gecmis.stream().anyMatch(t -> t.getType() == TransactionType.WITHDRAWAL
                        && t.getStatus() == TransactionStatus.FAILED
                        && Math.abs(t.getAmount() - 500.0) < 0.001
                        && Math.abs(t.getBalanceAfter() - 100.0) < 0.001),
                "Reddedilen çekim için WITHDRAWAL/FAILED kaydı bekleniyordu, geçmişte " + gecmis.size() + " kayıt var");
    }

    // ===================== KARAR TABLOSU — Limit kuralları (hesap türü × tutar) =====================

    @Test
    void limit_standartHesap_20000Yatirma_reddedilmeli() {
        // Limit Karar Tablosu L2: tür=STANDARD, tutar STANDARD limitinin (10.000) üstünde,
        //   PREMIUM limitinin (50.000) altında => red. R-2.4, Bölüm 3. §7: 422.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 100.0);

        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 20000.0));
        assertEquals(100.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void limit_premiumHesap_20000Yatirma_kabul() {
        // Limit Karar Tablosu L3: tür=PREMIUM, aynı tutar (20.000) PREMIUM limitinin altında => kabul.
        //   L2 ile aynı tutar; sonucu yalnızca hesap türü değiştirir. R-2.4, R-2.5.
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 100.0);

        accountService.deposit(hesap.getAccountNumber(), 20000.0);

        assertEquals(20100.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void limit_standartGunlukKumulatif_5000_kabul() {
        // Limit Karar Tablosu L5: tür=STANDARD, bugünkü toplam (3.000 + 2.000) = 5.000 <= limit => kabul.
        //   Bölüm 3: (bugünkü başarılı çekimler + yeni çekim) <= günlük limit. R-3.5.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 10000.0);

        accountService.withdraw(hesap.getAccountNumber(), 3000.0);
        accountService.withdraw(hesap.getAccountNumber(), 2000.0);

        assertEquals(5000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void limit_standartGunlukKumulatif_asim_reddedilmeli() {
        // Limit Karar Tablosu L6: tür=STANDARD, bugünkü toplam (3.000 + 2.000,01) > 5.000 => red. §7: 422.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 10000.0);
        accountService.withdraw(hesap.getAccountNumber(), 3000.0);

        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 2000.01));
        assertEquals(7000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void limit_premiumHesap_10000Cekim_kabul() {
        // Limit Karar Tablosu L7: tür=PREMIUM, tutar 10.000 (STANDARD limitini aşar ama
        //   PREMIUM limiti 20.000'in altında) => kabul. R-3.5, R-3.6.
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 30000.0);

        accountService.withdraw(hesap.getAccountNumber(), 10000.0);

        assertEquals(20000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void limit_premiumGunlukLimitiAsan_reddedilmeli() {
        // Limit Karar Tablosu L8: tür=PREMIUM, tutar 20.000,01 > 20.000 => red. §7: 422.
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 30000.0);

        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(hesap.getAccountNumber(), 20000.01));
        assertEquals(30000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // Karar Tablosu K1: C1..C6 koşullarının TAMAMI sağlanınca transfer başarılı.
        //   C1 amount>0, C2 iki hesap mevcut, C3 farklı hesap, C4 kaynak ACTIVE,
        //   C5 hedef ACTIVE, C6 yeterli bakiye => R-4.6: kaynak -= amount, hedef += amount.
        // Teknik: Karar Tablosu (tüm koşullar TRUE olan "pozitif" satır).

        // Arrange: iki ACTIVE STANDARD hesap (kaynak 500, hedef 100)
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 500.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 100.0);

        // Act: 200 TL transfer et
        accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), 200.0);

        // Assert: iki bakiye de doğrulanır (R-4.6). Kaynak 500-200=300, hedef 100+200=300.
        Account gonderenGuncel = accountService.getAccount(gonderen.getAccountNumber());
        Account aliciGuncel = accountService.getAccount(alici.getAccountNumber());
        assertEquals(300.0, gonderenGuncel.getBalance(), 0.001);
        assertEquals(300.0, aliciGuncel.getBalance(), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // Karar Tablosu K5: C4 (kaynak ACTIVE) FALSE => transfer reddedilir.
        //   R-4.3: her iki hesap da ACTIVE olmalı; kaynak FROZEN ise reddedilir.
        //   §7: geçersiz durum => 409 => InvalidAccountStateException.
        // Teknik: Karar Tablosu (yalnızca C4 bozulan "negatif" satır).
        // NOT: kaynak bakiyesi (500) > amount (200) => C6 sağlanır; test SADECE C4 yüzünden kırmızı olur.

        // Arrange: iki ACTIVE hesap, sonra KAYNAĞI dondur
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 500.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 100.0);
        accountService.freezeAccount(gonderen.getAccountNumber());

        // Act + Assert: FROZEN kaynaktan transfer durum hatası vermeli
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), 200.0));
    }

    @Test
    @Tag("hata")
    void transfer_hedefDondurulmus_reddedilmeli() {
        // Karar Tablosu K6: C5 (hedef ACTIVE) FALSE => transfer reddedilmeli.
        //   R-4.3: HER İKİ hesap da ACTIVE olmalı; hedef FROZEN ise reddedilir. §7: 409.
        // Teknik: Karar Tablosu (yalnızca C5 bozulan negatif satır).
        // HATA H-05: validateTransferParties yalnızca kaynağı kontrol ediyor, hedefi etmiyor.
        //   FROZEN hedefe transfer yine de gerçekleşiyor => beklenen red YOK => KIRMIZI.

        // Arrange: iki ACTIVE hesap, sonra HEDEFİ dondur (kaynak ACTIVE kalır)
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 500.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 100.0);
        accountService.freezeAccount(alici.getAccountNumber());

        // Act + Assert: FROZEN hedefe transfer durum hatası vermeli
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), 200.0));
    }

    @Test
    @Tag("hata")
    void transfer_ayniHesap_reddedilmeli() {
        // Karar Tablosu K4: C3 (fromAccount != toAccount) FALSE => transfer reddedilmeli.
        //   R-4.4: aynı hesaba transfer reddedilir. §7: aynı hesaba transfer => 400 => IllegalArgumentException.
        // Teknik: Karar Tablosu (yalnızca C3 bozulan negatif satır).
        // HATA H-04: transfer, fromAccount == toAccount kontrolü yapmıyor; aynı hesaba
        //   transfer sorunsuz geçiyor => beklenen red YOK => KIRMIZI.

        // Arrange: tek ACTIVE hesap
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 500.0);

        // Act + Assert: hesabın kendine transferi geçersiz girdi hatası vermeli
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(gonderen.getAccountNumber(), gonderen.getAccountNumber(), 200.0));
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        // Karar Tablosu K2: C1 (amount > 0) FALSE => transfer reddedilir.
        //   R-4.1: amount kesinlikle sıfırdan büyük olmalı. §7: amount<=0 => 400 => IllegalArgumentException.
        // Teknik: Karar Tablosu (C1 bozulan negatif satır).

        // Arrange: iki ACTIVE hesap
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 500.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 100.0);

        // Act + Assert: 0 TL transfer geçersiz girdi hatası vermeli
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), 0.0));
    }

    @Test
    void transfer_olmayanHedefHesap_reddedilmeli() {
        // Karar Tablosu K3: C2 (her iki hesap mevcut) FALSE => transfer reddedilir.
        //   R-4.2: hesaplardan biri yoksa "hesap bulunamadı". §7: 404 => AccountNotFoundException.
        // Teknik: Karar Tablosu (C2 bozulan negatif satır).

        // Arrange: yalnızca kaynak hesap mevcut; hedef numara sistemde yok
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 500.0);

        // Act + Assert: var olmayan hedefe transfer hesap bulunamadı hatası vermeli
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(gonderen.getAccountNumber(), "9999999999", 200.0));
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        // Karar Tablosu K7: C6 (kaynak bakiye >= amount) FALSE => transfer reddedilir.
        //   R-4.5: kaynak bakiyesi yeterli olmalı. §7: yetersiz bakiye => 422 => InsufficientBalanceException.
        // Teknik: Karar Tablosu (C6 bozulan negatif satır).

        // Arrange: iki ACTIVE hesap; kaynak bakiyesi (100) transfer tutarından (200) az
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 100.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 100.0);

        // Act + Assert: bakiyeden fazla transfer yetersiz bakiye hatası vermeli
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), 200.0));
    }
}
