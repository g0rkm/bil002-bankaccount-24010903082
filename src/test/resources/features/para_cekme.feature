# Para çekme senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/ParaCekmeAdimlari.java

Feature: Para Çekme İşlemi
  Müşteri banka hesabından para çekmek istiyor

  Scenario: Geçerli miktarda para çekme
    Given bakiyesi 1000 TL olan aktif bir hesap
    When hesaptan 300 TL çekilir
    Then çekim sonrası bakiye 700 TL olmalı
    And çekim sonrası geçmişte WITHDRAWAL kaydı olmalı

  Scenario: Bakiyeden fazla para çekme girişimi
    Given bakiyesi 1000 TL olan aktif bir hesap
    When hesaptan 1500 TL çekilmeye çalışılır
    Then çekim reddedilmeli
    And çekim sonrası bakiye değişmemeli
