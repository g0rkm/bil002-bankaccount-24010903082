package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Adım tanımları: src/test/resources/features/hesap_kapatma.feature
 */
public class HesapKapatmaAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("kapatma için bakiyesi {int} TL olan aktif bir hesap")
    public void kapatmaIcinHesap(int bakiye) {
        hesap = accountService.createAccount("Kapatma Müşteri", "STANDARD", (double) bakiye);
    }

    @Given("hesap kapatılmış durumda")
    public void hesapKapatilmisDurumda() {
        accountService.closeAccount(hesap.getAccountNumber());
    }

    @When("hesap kapatılır")
    public void hesapKapatilir() {
        accountService.closeAccount(hesap.getAccountNumber());
    }

    @When("hesap tekrar kapatılmaya çalışılır")
    public void hesapTekrarKapatilmayaCalisilir() {
        try {
            accountService.closeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("kapatma sonrası hesap durumu {word} olmalı")
    public void kapatmaSonrasiHesapDurumu(String beklenenDurum) {
        String gercek = accountService.getAccount(hesap.getAccountNumber()).getStatus().name();
        assertEquals(beklenenDurum, gercek);
    }

    @Then("kapatma reddedilmeli")
    public void kapatmaReddedilmeli() {
        assertNotNull(yakalananHata, "Kapatmanın reddedilmesi bekleniyordu ama başarılı oldu");
    }
}
