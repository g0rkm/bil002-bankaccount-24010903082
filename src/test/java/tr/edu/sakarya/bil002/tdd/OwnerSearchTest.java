package tr.edu.sakarya.bil002.tdd;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD özelliği: Hesap sahibine göre arama (GET /api/accounts?owner=...).
 * Kırmızı -> Yeşil -> Refactor döngüsüyle geliştirildi.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class OwnerSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Test
    void ownerAramasi_sadeceEslesenHesaplariDondurur() throws Exception {
        // Arrange: benzersiz sahip adlarıyla iki hesap (diğer testlerin verisinden etkilenmemek için)
        accountService.createAccount("ZZArananSahip", "STANDARD", 100.0);
        accountService.createAccount("ZZBaskaSahip", "STANDARD", 100.0);

        // Act + Assert: owner=ZZArananSahip ile SADECE o hesap dönmeli
        mockMvc.perform(get("/api/accounts").param("owner", "ZZArananSahip"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ownerName").value("ZZArananSahip"));
    }

    @Test
    void ownerAramasi_buyukKucukHarfDuyarsiz() throws Exception {
        // Arrange
        accountService.createAccount("ZZKaraMustafa", "STANDARD", 100.0);

        // Act + Assert: küçük harfle arasak da bulmalı
        mockMvc.perform(get("/api/accounts").param("owner", "zzkaramustafa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].ownerName").value("ZZKaraMustafa"));
    }

    @Test
    void ownerAramasi_bosOwner_tumHesaplariDondurur() throws Exception {
        // Arrange: en az bir hesap olsun
        accountService.createAccount("ZZBosOwnerTest", "STANDARD", 100.0);

        // Act + Assert: owner="" (boş) ise filtre uygulanmaz, tüm hesaplar (dizi) döner.
        // Bu test searchByOwner'daki isBlank() TRUE dalını kapsar.
        mockMvc.perform(get("/api/accounts").param("owner", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
