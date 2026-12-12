package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Adım tanımları: src/test/resources/features/transfer.feature
 * İki hesap (gönderen + alıcı) durumunu bu sınıfın alanlarında taşır.
 */
public class TransferAdimlari {

    @Autowired
    private AccountService accountService;

    private Account gonderen;
    private Account alici;
    private double gonderenOnceki;
    private double aliciOnceki;
    private Exception yakalananHata;

    // --- Given: iki hesabı kur ---
    @Given("gönderen hesabın bakiyesi {int} TL")
    public void gonderenHesabinBakiyesi(int bakiye) {
        gonderen = accountService.createAccount("Gönderen", "STANDARD", (double) bakiye);
    }

    @Given("alıcı hesabın bakiyesi {int} TL")
    public void aliciHesabinBakiyesi(int bakiye) {
        alici = accountService.createAccount("Alıcı", "STANDARD", (double) bakiye);
    }

    // --- When: başarılı transfer ---
    @When("hesaptan {int} TL transfer edilir")
    public void transferEdilir(int tutar) {
        accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), (double) tutar);
    }

    // --- When: başarısız olması beklenen transfer (hatayı yakala) ---
    @When("hesaptan {int} TL transfer edilmeye çalışılır")
    public void transferEdilmeyeCalisilir(int tutar) {
        gonderenOnceki = accountService.getAccount(gonderen.getAccountNumber()).getBalance();
        aliciOnceki = accountService.getAccount(alici.getAccountNumber()).getBalance();
        try {
            accountService.transfer(gonderen.getAccountNumber(), alici.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    // --- Then: sonuçları doğrula ---
    @Then("transfer sonrası gönderen hesabın bakiyesi {int} TL olmalı")
    public void gonderenBakiyesiOlmali(int beklenen) {
        double gercek = accountService.getAccount(gonderen.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("transfer sonrası alıcı hesabın bakiyesi {int} TL olmalı")
    public void aliciBakiyesiOlmali(int beklenen) {
        double gercek = accountService.getAccount(alici.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("transfer sonrası geçmişte {word} kaydı olmalı")
    public void transferGecmisKaydiOlmali(String tip) {
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(gonderen.getAccountNumber()).stream()
                .anyMatch(t -> t.getType() == beklenenTip);
        assertTrue(varMi, "Geçmişte " + tip + " kaydı bulunamadı");
    }

    @Then("transfer reddedilmeli")
    public void transferReddedilmeli() {
        assertNotNull(yakalananHata, "Transferin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("gönderen hesabın bakiyesi değişmemeli")
    public void gonderenDegismemeli() {
        double gercek = accountService.getAccount(gonderen.getAccountNumber()).getBalance();
        assertEquals(gonderenOnceki, gercek, 0.001);
    }

    @Then("alıcı hesabın bakiyesi değişmemeli")
    public void aliciDegismemeli() {
        double gercek = accountService.getAccount(alici.getAccountNumber()).getBalance();
        assertEquals(aliciOnceki, gercek, 0.001);
    }
}
