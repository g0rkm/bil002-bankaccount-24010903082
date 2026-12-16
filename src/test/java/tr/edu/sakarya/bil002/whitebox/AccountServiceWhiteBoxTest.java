package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;

/**
 * Beyaz kutu testleri: kaynak kodu inceleyerek dal kapsama (branch coverage) hedefleyin.
 * Her if-else dalı için en az bir test olmalı. Kapsama raporu: mvn test → target/site/jacoco/index.html
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    @Tag("hata")
    void calculateInterest_standartHesap_dogruFaiz() {
        // R-8.2 + R-8.3: STANDARD yıllık oran %3. Aylık faiz = (bakiye × 0.03) / 12, kuruşa yuvarlanır.
        //   Şartname örnek tablosu: bakiye 1.000,00 => faiz 2,50 => yeni bakiye 1.002,50.
        // Beyaz kutu dalı: satır (C) + ternary'nin FALSE dalı (STANDARD => oran 3).
        // HATA H-07: kod faizi TAMSAYI aritmetiğiyle hesaplıyor:
        //   account.getBalance().longValue() * 3 / 100 / 12  =>  1000 * 3 = 3000, /100 = 30, /12 = 2 (long).
        //   Yani faiz 2,50 yerine 2,00 çıkıyor => yeni bakiye 1.002,00 => test KIRMIZI.
        //   Kök neden: .longValue() kuruşu kırpıyor VE / 100 / 12 tamsayı bölmesi ondalığı yok ediyor.

        // Arrange: ACTIVE STANDARD hesap, bakiye tam 1.000 TL (örnek tabloyla aynı)
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 1000.0);

        // Act: aylık faizi uygula
        accountService.calculateInterest(hesap.getAccountNumber());

        // Assert: şartnameye göre yeni bakiye 1002.50 olmalı (G-2: 0,001 tolerans)
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(1002.50, guncel.getBalance(), 0.001);
    }

    @Test
    @Tag("hata")
    void calculateInterest_premiumHesap_dogruFaiz() {
        // R-8.2 + R-8.3: PREMIUM yıllık oran %5. Şartname örneği: bakiye 1.000 => faiz 4,17 => 1.004,17.
        // Beyaz kutu dalı: ternary'nin TRUE dalı (PREMIUM => oran 5).
        // HATA H-07 (PREMIUM dalı): 1000 * 5 = 5000, /100 = 50, /12 = 4 (long) => faiz 4,00.
        //   Beklenen 1004.17, kod 1004.00 verir => test KIRMIZI.

        // Arrange: ACTIVE PREMIUM hesap, bakiye 1.000 TL
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 1000.0);

        // Act: aylık faizi uygula
        accountService.calculateInterest(hesap.getAccountNumber());

        // Assert: şartnameye göre yeni bakiye 1004.17 olmalı
        Account guncel = accountService.getAccount(hesap.getAccountNumber());
        assertEquals(1004.17, guncel.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        // R-3.5: STANDARD günlük çekim limiti 5.000 TL. Kümülatif: (bugünkü + yeni) > 5000 => red.
        // Beyaz kutu dalı: checkDailyWithdrawalLimit -> STANDARD 'total > 5000' dalı (doğru, '>').
        // Bakiye 10.000 => red SADECE günlük limit yüzünden olur (yetersiz bakiye değil).

        // Arrange: ACTIVE STANDARD hesap, bakiye 10.000
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 10000.0);

        // Act: 1. çekim başarılı (bugün toplam = 3.000)
        accountService.withdraw(hesap.getAccountNumber(), 3000.0);

        // Assert: 2. çekim toplamı 6.000 yapar (>5.000) => limit hatası
        assertThrows(LimitExceededException.class,
            () -> accountService.withdraw(hesap.getAccountNumber(), 3000.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        // R-3.5: PREMIUM günlük çekim limiti 20.000 TL. Kümülatif kontrol.
        // Beyaz kutu dalı: checkDailyWithdrawalLimit -> PREMIUM dalı.
        // NOT: toplam 21.000 (>20.000) => hem kod hem şartname reddeder => YEŞİL (coverage için).
        //   (Sınır noktası 20.000'deki H-06 ayrıca black-box tarafında belgelendi.)

        // Arrange: ACTIVE PREMIUM hesap, bakiye 30.000
        Account hesap = accountService.createAccount("Görkem", "PREMIUM", 30000.0);

        // Act: 1. çekim başarılı (bugün toplam = 15.000)
        accountService.withdraw(hesap.getAccountNumber(), 15000.0);

        // Assert: 2. çekim toplamı 21.000 yapar (>20.000) => limit hatası
        assertThrows(LimitExceededException.class,
            () -> accountService.withdraw(hesap.getAccountNumber(), 6000.0));
    }

    // ===================== BRANCH COVERAGE — createAccount & withdraw dalları =====================

    @Test
    void createAccount_bosAd_reddedilmeli() {
        // R-1.1: ownerName null/boş/yalnızca boşluk => reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: createAccount satır 46 (ownerName == null || ownerName.isBlank()) THROW dalı.
        // Beklenen: 🟢 (kod doğru). İpucu: assertThrows + geçersiz ad (örn. "" veya "   ").
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount("", "STANDARD", 1000.0));
    }

    @Test
    void createAccount_gecersizTur_reddedilmeli() {
        // R-1.2: accountType yalnızca "STANDARD"/"PREMIUM" olabilir; diğerleri reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: createAccount satır 49 (!STANDARD && !PREMIUM) THROW dalı.
        // Beklenen: 🟢. İpucu: assertThrows + geçersiz tür (örn. "GOLD").
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount("Görkem", "GOLD", 1000.0));}

    @Test
    void createAccount_nullBakiye_sifirKabul() {
        // R-1.3: initialBalance null ise bakiye 0.0 KABUL edilir (reddedilmez!).
        // Beyaz kutu dalı: createAccount satır 52 ternary'nin NULL dalı (initialBalance == null => 0.0).
        // Beklenen: 🟢 başarılı; dönen hesabın bakiyesi tam 0.0 olmalı.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", null);
        assertEquals(0.0, hesap.getBalance(), 0.001);
    }
    @Test
    @Tag("hata")
    void createAccount_negatifBakiye_reddedilmeli() {
        // R-1.4: initialBalance negatif ise reddedilir (0 ve pozitif kabul). §7: 400 => IllegalArgumentException.
        // Beyaz kutu: createAccount'ta negatif bakiye kontrolü (kodda YOK).
        // HATA H-08: createAccount negatif başlangıç bakiyesini reddetmiyor; -100 ile hesap açılabiliyor
        //   => beklenen red GERÇEKLEŞMEZ => test KIRMIZI => hatayı kanıtlar.
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount("Görkem", "STANDARD", -100.0));
    }
    @Test
    void withdraw_sifirTutar_reddedilmeli() {
        // R-3.2: withdraw amount <= 0 reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: withdraw satır 112 (amount == null || amount <= 0) THROW dalı.
        // Beklenen: 🟢. İpucu: ACTIVE hesap aç, assertThrows + 0.0 (veya negatif) ile çek.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.withdraw(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void withdraw_negatifTutar_reddedilmeli() {
        // R-3.2: withdraw amount <= 0 reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: withdraw satır 112 (amount == null || amount <= 0) THROW dalı.
        // Beklenen: 🟢. İpucu: ACTIVE hesap aç, assertThrows + 0.0 (veya negatif) ile çek.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.withdraw(hesap.getAccountNumber(), -100.0));
    }

    // ===================== BRANCH COVERAGE — kalan null/durum dalları =====================

    @Test
    void createAccount_nullAd_reddedilmeli() {
        // R-1.1: ownerName null => reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: satır 46 (ownerName == null) NULL alt-dalı — "" ile FARKLI daldır.
        // Beklenen: 🟢. İpucu: createAccount(null, "STANDARD", 100.0) ile assertThrows.
        assertThrows(IllegalArgumentException.class,
            () -> accountService.createAccount(null, "STANDARD", 1000.0));
    }

    @Test
    void deposit_nullTutar_reddedilmeli() {
        // R-2.2: amount null => reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: deposit satır 96 (amount == null) NULL alt-dalı.
        // Beklenen: 🟢. İpucu: ACTIVE hesap aç, deposit(hesapNo, null) ile assertThrows.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.deposit(hesap.getAccountNumber(), null));
    }

    @Test
    void withdraw_nullTutar_reddedilmeli() {
        // R-3.2: amount null => reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: withdraw satır 112 (amount == null) NULL alt-dalı.
        // Beklenen: 🟢. İpucu: ACTIVE hesap aç, withdraw(hesapNo, null) ile assertThrows.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.withdraw(hesap.getAccountNumber(), null));
    }

    @Test
    void transfer_nullTutar_reddedilmeli() {
        // R-4.1: amount null => reddedilir. §7: 400 => IllegalArgumentException.
        // Beyaz kutu dalı: transfer satır 127 (amount == null) NULL alt-dalı.
        // Beklenen: 🟢. İpucu: iki ACTIVE hesap aç, transfer(kaynak, hedef, null) ile assertThrows.
        Account gonderen = accountService.createAccount("Görkem", "STANDARD", 1000.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 500.0);
        assertThrows(IllegalArgumentException.class,
            () -> accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), null));
    }

    @Test
    void freeze_kapaliHesap_reddedilmeli() {
        // R-5.1: CLOSED hesap dondurulamaz. §7: geçersiz durum => 409 => InvalidAccountStateException.
        // Beyaz kutu dalı: freezeAccount satır 152 (status == CLOSED) THROW dalı.
        // Beklenen: 🟢. İpucu: bakiye 0 hesap aç -> closeAccount -> sonra freezeAccount'u assertThrows içinde dene.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.freezeAccount(hesap.getAccountNumber()));
    }

    @Test
    void close_zatenKapali_reddedilmeli() {
        // R-7.1: Zaten CLOSED hesap tekrar kapatılamaz. §7: geçersiz durum => 409 => InvalidAccountStateException.
        // Beyaz kutu dalı: closeAccount satır 174 (status == CLOSED) THROW dalı.
        // Beklenen: 🟢. İpucu: bakiye 0 hesap aç -> closeAccount -> ikinci closeAccount'u assertThrows içinde dene.
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
            () -> accountService.closeAccount(hesap.getAccountNumber()));
    }

    @Test
    @Tag("hata")
    void withdraw_gunlukLimit_oncekiGunCekimleriSayilmamali() {
        // Bölüm 3 + R-3.5 + G-6: Günlük limit hesaplanırken YALNIZCA o gün yapılmış SUCCESS
        //   WITHDRAWAL işlemleri toplanır; önceki günlerin çekimleri dahil edilmez, limit her gün sıfırlanır.
        // Beyaz kutu: TransactionService.getDailyWithdrawalTotal, findByAccountNumberAndTypeAndStatus ile
        //   hesabın TÜM başarılı çekimlerini topluyor; timestamp'e göre "bugün" filtresi yok.
        // Zaman kontrolü: testte bir gün bekleyemeyeceğimiz için dünkü çekim kaydını repository üzerinden
        //   timestamp'i bir gün geriye alınmış olarak doğrudan ekliyoruz (başlangıç verisini kontrol etmek).
        // HATA H-12: dünkü 5.000 TL çekim bugünün limitine sayılıyor; bugün 1.000 TL çekim reddediliyor => KIRMIZI.

        // Arrange: bakiyesi 10.000 TL STANDARD hesap + dün yapılmış 5.000 TL'lik başarılı çekim kaydı
        Account hesap = accountService.createAccount("Görkem", "STANDARD", 10000.0);
        Transaction dunkuCekim = new Transaction(hesap.getAccountNumber(), TransactionType.WITHDRAWAL, 5000.0,
                10000.0, "Dünkü para çekme", TransactionStatus.SUCCESS);
        dunkuCekim.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunkuCekim);

        // Act: bugün 1.000 TL çek — bugünkü toplam 1.000 <= 5.000 olduğundan kabul edilmeli
        accountService.withdraw(hesap.getAccountNumber(), 1000.0);

        // Assert: çekim gerçekleşmeli, bakiye 10.000 - 1.000 = 9.000
        assertEquals(9000.0, accountService.getAccount(hesap.getAccountNumber()).getBalance(), 0.001);
    }
}
