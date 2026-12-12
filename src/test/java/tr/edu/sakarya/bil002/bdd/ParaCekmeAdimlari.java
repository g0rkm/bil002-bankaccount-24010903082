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
 * Adım tanımları: src/test/resources/features/para_cekme.feature
 * Her senaryo kendi 'hesap' durumunu bu sınıfın alanlarında taşır.
 */
public class ParaCekmeAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private double oncekiBakiye;
    private Exception yakalananHata;

    // --- Given: senaryonun başlangıç durumu ---
    @Given("bakiyesi {int} TL olan aktif bir hesap")
    public void bakiyesiOlanAktifHesap(int bakiye) {
        hesap = accountService.createAccount("Çekim Müşteri", "STANDARD", (double) bakiye);
    }

    // --- When: gerçekleşen eylem (başarılı çekim) ---
    @When("hesaptan {int} TL çekilir")
    public void hesaptanCekilir(int tutar) {
        accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
    }

    // --- When: başarısız olması beklenen eylem (hatayı yakalarız) ---
    @When("hesaptan {int} TL çekilmeye çalışılır")
    public void hesaptanCekilmeyeCalisilir(int tutar) {
        oncekiBakiye = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        try {
            accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    // --- Then: beklenen sonuçların doğrulanması ---
    @Then("çekim sonrası bakiye {int} TL olmalı")
    public void cekimSonrasiBakiyeOlmali(int beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("çekim sonrası geçmişte {word} kaydı olmalı")
    public void cekimSonrasiGecmisKaydiOlmali(String tip) {
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(hesap.getAccountNumber()).stream()
                .anyMatch(t -> t.getType() == beklenenTip);
        assertTrue(varMi, "Geçmişte " + tip + " kaydı bulunamadı");
    }

    @Then("çekim reddedilmeli")
    public void cekimReddedilmeli() {
        assertNotNull(yakalananHata, "Çekimin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("çekim sonrası bakiye değişmemeli")
    public void cekimSonrasiBakiyeDegismemeli() {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(oncekiBakiye, gercek, 0.001);
    }
}
