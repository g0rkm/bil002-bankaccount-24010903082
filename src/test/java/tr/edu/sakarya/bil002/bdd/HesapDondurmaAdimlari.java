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
 * Adım tanımları: src/test/resources/features/hesap_dondurma.feature
 */
public class HesapDondurmaAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("dondurma için aktif bir hesap")
    public void dondurmaIcinAktifHesap() {
        hesap = accountService.createAccount("Dondurma Müşteri", "STANDARD", 500.0);
    }

    @Given("hesap dondurulmuş durumda")
    public void hesapDondurulmusDurumda() {
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesap dondurulur")
    public void hesapDondurulur() {
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesap çözülür")
    public void hesapCozulur() {
        accountService.unfreezeAccount(hesap.getAccountNumber());
    }

    @When("dondurulmuş hesaba {int} TL yatırılmaya çalışılır")
    public void dondurulmusHesabaYatirilmayaCalisilir(int tutar) {
        try {
            accountService.deposit(hesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("hesap durumu {word} olmalı")
    public void hesapDurumuOlmali(String beklenenDurum) {
        String gercek = accountService.getAccount(hesap.getAccountNumber()).getStatus().name();
        assertEquals(beklenenDurum, gercek);
    }

    @Then("dondurma işlemi reddedilmeli")
    public void dondurmaIslemiReddedilmeli() {
        assertNotNull(yakalananHata, "İşlemin reddedilmesi bekleniyordu ama başarılı oldu");
    }
}
