package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Adım tanımları: src/test/resources/features/faiz.feature
 */
public class FaizAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Exception yakalananHata;

    @Given("faiz için bakiyesi {int} TL olan aktif bir hesap")
    public void faizIcinHesap(int bakiye) {
        hesap = accountService.createAccount("Faiz Müşteri", "STANDARD", (double) bakiye);
    }

    @Given("faiz hesabı dondurulmuş durumda")
    public void faizHesabiDondurulmusDurumda() {
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesaba faiz uygulanır")
    public void hesabaFaizUygulanir() {
        accountService.calculateInterest(hesap.getAccountNumber());
    }

    @When("dondurulmuş hesaba faiz uygulanmaya çalışılır")
    public void dondurulmusHesabaFaizUygulanmayaCalisilir() {
        try {
            accountService.calculateInterest(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @Then("faiz sonrası bakiye {int} TL'den büyük olmalı")
    public void faizSonrasiBakiyeBuyukOlmali(int taban) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertTrue(gercek > taban, "Faiz sonrası bakiye " + taban + " TL'den büyük olmalıydı, gerçek: " + gercek);
    }

    @Then("faiz işlemi reddedilmeli")
    public void faizIslemiReddedilmeli() {
        assertNotNull(yakalananHata, "Faiz işleminin reddedilmesi bekleniyordu ama başarılı oldu");
    }
}
