package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Entegrasyon testleri: HTTP katmanından veritabanına kadar tüm akışı test edin.
 * Endpoint ve durum kodları için docs/API.md belgesine bakın.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Test
    @Tag("hata")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // R-10.2 + §7: Olmayan hesap sorgusu => 404 Not Found olmalı.
        // Integration: GET isteği Controller -> Service -> Repository zincirini çalıştırır.
        // HATA H-09: AccountController.getAccount, findAccount(...).orElse(ResponseEntity.ok(null))
        //   kullanıyor => hesap yoksa 404 yerine "200 OK + null gövde" dönüyor.
        //   Beklenen 404 gerçekleşmediği için test KIRMIZI => hatayı kanıtlar.

        // Act + Assert: sistemde olmayan numarayı sorgula, 404 bekle
        mockMvc.perform(get("/api/accounts/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        // R-1.5/1.6 + API.md: Geçerli istekle hesap açma => 201 Created + hesap nesnesi.
        // Integration: POST + JSON gövde -> Controller createAccount -> 201.
        // jsonPath ile yanıt gövdesini de doğrularız (balance, status, accountNumber).

        String istekGovdesi = "{\"ownerName\":\"Gorkem\",\"accountType\":\"STANDARD\",\"initialBalance\":1000.0}";

        // Act + Assert: hesap aç, 201 ve gövdedeki alanları doğrula
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(istekGovdesi))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(1000.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"))      // R-1.6: ACTIVE doğar
                .andExpect(jsonPath("$.accountNumber").isNotEmpty()); // R-1.5: numara üretilir
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        // R-2.5 + API.md: ACTIVE hesaba geçerli yatırma => 200 OK + güncel hesap.
        // Kolay yol: hesabı servisle aç (numarayı doğrudan al), deposit'i HTTP ile test et.

        // Arrange: ACTIVE STANDARD hesap, bakiye 1000
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);

        // Act + Assert: 500 yatır, 200 ve yeni bakiye 1500 bekle
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":500.0}"))
                .andExpect(status().isOk())                       // 200
                .andExpect(jsonPath("$.balance").value(1500.0));  // 1000 + 500
    }

    @Test
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))                    
                .andExpect(status().isConflict());
    }

    @Test
    void deposit_limitAsimi_422Donmeli() throws Exception {
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":10001.0}")) // R-2.4: 10k yatırma limiti aşıldı
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli () throws Exception {
        Account hesap = accountService.createAccount("Gorkem", "STANDARD",500.0);
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":1500.0}")) // R-3.4: yetersiz bakiye (500 < 1500)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void transfer_gecerli_200Donmeli() throws Exception {
        // R-4.6 + API.md: Geçerli transfer => 200 OK. Endpoint: POST /api/transactions/transfer.
        // Gövde: {"fromAccount","toAccount","amount"}. Yanıt: {message, fromAccount, toAccount, amount} (balance YOK).
        Account gonderen = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        Account alici = accountService.createAccount("Mutlu", "STANDARD", 500.0);

        String transferGovdesi = String.format(
                "{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":300.0}",
                gonderen.getAccountNumber(), alici.getAccountNumber());

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferGovdesi))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(300.0));
    }

    // ===================== EK TESTLER — durum kodları & dokunulmamış endpoint'ler =====================

    @Test
    void createAccount_gecersizTur_400Donmeli() throws Exception {
        // R-1.2 + §7: Geçersiz accountType => 400 Bad Request.
        // Endpoint: POST /api/accounts. Gövde: accountType "GOLD" gibi geçersiz bir değer.
        // Beklenen: 🟢 status().isBadRequest(). Not: geçersiz türü SERVİSLE değil, doğrudan
        //   HTTP gövdesinde gönderiyoruz (servisle açsaydık kurulumda exception atardı).
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"Gorkem\",\"accountType\":\"PLATINUM\",\"initialBalance\":1000.0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAccount_bozukJson_400Donmeli() throws Exception {
        // §7: Bozuk/eksik JSON gövde => 400 Bad Request (HttpMessageNotReadable).
        // Endpoint: POST /api/accounts. Gövde: geçersiz JSON (örn. "{bozuk").
        // Beklenen: 🟢 status().isBadRequest(). İpucu: .content("{bozuk") gönder.
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bozuk"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void freeze_sonra_unfreeze_200Donmeli() throws Exception {
        // R-5.2 + R-6.2 + API.md: freeze (200) ardından unfreeze (200).
        // Endpoint'ler: POST .../freeze ve POST .../unfreeze (gövde YOK).
        // Beklenen: 🟢 iki istek de status().isOk(). İpucu: hesabı servisle aç, sırayla iki POST at.
        //   Son unfreeze yanıtında jsonPath("$.status").value("ACTIVE") doğrulanabilir (bonus).
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/freeze"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/unfreeze"))
                .andExpect(status().isOk());
    }

    @Test
    void interest_aktifHesap_200Donmeli() throws Exception {
        // R-8.4 + API.md: ACTIVE hesaba faiz uygulama => 200 OK + faiz eklenmiş hesap.
        // Endpoint: POST .../interest (gövde YOK).
        // Beklenen: 🟢 status().isOk(). İpucu: hesabı servisle aç (bakiye > 0), interest POST at.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        // Integration amacı: endpoint 200 dönüyor mu? Faizin DOĞRU hesaplanması white-box H-07
        //   testinde ayrıca belgeli (kod yanlış hesaplıyor), bu yüzden burada değeri assert ETMİYORUZ.
        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/interest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @Tag("hata")
    void transfer_ayniHesap_400Donmeli() throws Exception {
        // R-4.4 + §7: Aynı hesaba transfer (fromAccount == toAccount) => 400 Bad Request olmalı.
        // Endpoint: POST /api/transactions/transfer. Gövde'de from ve to AYNI numara.
        // HATA H-04 (HTTP karşılığı): kod aynı-hesap kontrolü yapmadığından 400 yerine 200 dönüyor
        //   => beklenen 400 gerçekleşmez => test KIRMIZI.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        String transferGovdesi = String.format(
                "{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":100.0}",
                hesap.getAccountNumber(), hesap.getAccountNumber());

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferGovdesi))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTransactions_200Donmeli() throws Exception {
        // R-9.x + API.md: İşlem geçmişi => 200 OK + dizi.
        // Endpoint: GET /api/accounts/{accountNumber}/transactions.
        // Beklenen: 🟢 status().isOk(). İpucu: hesabı aç, (istersen 1 deposit at), sonra GET ile geçmişi iste.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        mockMvc.perform(get("/api/accounts/" + hesap.getAccountNumber() + "/transactions"))
                .andExpect(status().isOk());
    }

    // ===================== HAPPY-PATH tamamlama — dokunulmamış uçlar =====================

    @Test
    void getAccount_mevcut_200Donmeli() throws Exception {
        // R-10.1 + API.md: Mevcut hesabı sorgulama => 200 OK + hesap nesnesi.
        // Endpoint: GET /api/accounts/{accountNumber}.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);

        mockMvc.perform(get("/api/accounts/" + hesap.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000.0))
                .andExpect(jsonPath("$.accountNumber").value(hesap.getAccountNumber()));
    }

    @Test
    void getAllAccounts_200Donmeli() throws Exception {
        // API.md: Tüm hesapları listele => 200 OK + dizi.
        // Endpoint: GET /api/accounts.
        accountService.createAccount("Gorkem", "STANDARD", 1000.0);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getAllAccounts_desteklenmeyenFormat_406Donmeli() throws Exception {
        // API.md bu uç için iş kuralı hatası tanımlamaz; controller yalnızca JSON üretir
        // (produces = application/json). XML yanıt istemek hatalı istektir => 406 Not Acceptable.
        // İstemci JSON kabul etmediğinden §7 JSON hata gövdesi yazılamaz; durum kodu ve boş gövde doğrulanır.
        // Endpoint: GET /api/accounts.
        mockMvc.perform(get("/api/accounts").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(""));
    }

    @Test
    void withdraw_basarili_200Donmeli() throws Exception {
        // R-3.6 + API.md: Geçerli çekim => 200 OK + güncel hesap.
        // Endpoint: POST /api/accounts/{n}/withdraw. 300 < 1000 (yeterli) ve < günlük limit.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":300.0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700.0)); // 1000 - 300
    }

    @Test
    void close_bakiyeSifir_200Donmeli() throws Exception {
        // R-7.3 + API.md: Bakiyesi 0 hesabı kapatma => 200 OK + status CLOSED.
        // Endpoint: POST /api/accounts/{n}/close (gövde YOK).
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 0.0);

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void transactions_alternatifYol_200Donmeli() throws Exception {
        // API.md: İşlem geçmişi (alternatif yol) => 200 OK + dizi.
        // Endpoint: GET /api/transactions/{accountNumber} (TransactionController).
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);

        mockMvc.perform(get("/api/transactions/" + hesap.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ===================== Hatalı istek testleri (her endpoint için en az bir tane) =====================

    @Test
    void freeze_olmayanHesap_404Donmeli() throws Exception {
        // API.md freeze hataları: 404. §7 hata formatı: status + message alanları.
        mockMvc.perform(post("/api/accounts/9999999999/freeze"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void freeze_kapaliHesap_409Donmeli() throws Exception {
        // R-5.1 + §7: CLOSED hesap dondurulamaz => 409 Conflict.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/freeze"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @Tag("hata")
    void freeze_dondurulmusHesap_409Donmeli() throws Exception {
        // R-5.1 + §4.2 + §7: Zaten FROZEN olan hesap tekrar dondurulamaz => 409 Conflict.
        // HATA H-10: istek 200 OK ile kabul ediliyor => KIRMIZI.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 100.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/freeze"))
                .andExpect(status().isConflict());
    }

    @Test
    void unfreeze_aktifHesap_409Donmeli() throws Exception {
        // R-6.1 + API.md: FROZEN olmayan (ACTIVE) hesabın dondurması kaldırılamaz => 409 Conflict.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 100.0);

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/unfreeze"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.path").value("/api/accounts/" + hesap.getAccountNumber() + "/unfreeze"));
    }

    @Test
    void close_zatenKapali_409Donmeli() throws Exception {
        // R-7.1 + API.md: Zaten kapalı hesap tekrar kapatılamaz => 409 Conflict.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/close"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void close_olmayanHesap_404Donmeli() throws Exception {
        // API.md close hataları: 404.
        mockMvc.perform(post("/api/accounts/9999999999/close"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void interest_dondurulmusHesap_409Donmeli() throws Exception {
        // R-8.1 + API.md: ACTIVE olmayan hesaba faiz uygulanmaz => 409 Conflict; bakiye korunur.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/interest"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        mockMvc.perform(get("/api/accounts/" + hesap.getAccountNumber()))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    @Test
    @Tag("hata")
    void withdraw_dondurulmusHesap_409Donmeli() throws Exception {
        // R-3.3 + API.md withdraw hataları: FROZEN hesaptan çekim => 409 Conflict.
        // HATA H-11: çekim 200 OK ile gerçekleşiyor => KIRMIZI.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);
        accountService.freezeAccount(hesap.getAccountNumber());

        mockMvc.perform(post("/api/accounts/" + hesap.getAccountNumber() + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100.0}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getTransactions_olmayanHesap_404Donmeli() throws Exception {
        // R-9.1 + API.md: Olmayan hesabın işlem geçmişi => 404 Not Found.
        mockMvc.perform(get("/api/accounts/9999999999/transactions"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void transactionsAlternatifYol_olmayanHesap_404Donmeli() throws Exception {
        // R-9.1 + API.md: Alternatif yol da aynı davranmalı => 404 Not Found.
        mockMvc.perform(get("/api/transactions/9999999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void transfer_eksikAlan_400Donmeli() throws Exception {
        // API.md transfer hataları: eksik alan => 400 Bad Request.
        Account hesap = accountService.createAccount("Gorkem", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\":\"" + hesap.getAccountNumber() + "\",\"amount\":100.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
