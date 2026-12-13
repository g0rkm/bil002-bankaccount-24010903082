package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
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
    private double oncekiBakiye;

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

    @When("dondurulmuş hesapta {int} TL tutarında {word} denenir")
    public void dondurulmusHesaptaIslemDenenir(int tutar, String islem) {
        oncekiBakiye = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        try {
            if ("yatırma".equals(islem)) {
                accountService.deposit(hesap.getAccountNumber(), (double) tutar);
            } else if ("çekim".equals(islem)) {
                accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
            } else {
                throw new IllegalStateException("Tanımsız işlem: " + islem);
            }
        } catch (InvalidAccountStateException e) {
            yakalananHata = e;
        }
    }

    @When("hesap tekrar dondurulmaya çalışılır")
    public void hesapTekrarDondurulmayaCalisilir() {
        try {
            accountService.freezeAccount(hesap.getAccountNumber());
        } catch (InvalidAccountStateException e) {
            yakalananHata = e;
        }
    }

    @Then("dondurulmuş hesabın bakiyesi korunmalı")
    public void dondurulmusHesabinBakiyesiKorunmali() {
        // §4.3: FROZEN hesapta bakiye korunur; G-4: reddedilen işlem bakiyeyi değiştirmez
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(oncekiBakiye, gercek, 0.001);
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
