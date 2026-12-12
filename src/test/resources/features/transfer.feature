# Transfer Senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/TransferAdimlari.java

Feature: Para Transferi İşlemi
  Müşteri banka hesabından başka bir hesaba para transfer etmek istiyor

  Scenario: Geçerli miktarda para transferi
    Given gönderen hesabın bakiyesi 1000 TL
    And alıcı hesabın bakiyesi 500 TL
    When hesaptan 300 TL transfer edilir
    Then transfer sonrası gönderen hesabın bakiyesi 700 TL olmalı
    And transfer sonrası alıcı hesabın bakiyesi 800 TL olmalı
    And transfer sonrası geçmişte TRANSFER kaydı olmalı

  Scenario: Bakiyeden fazla para transferi girişimi
    Given gönderen hesabın bakiyesi 1000 TL
    And alıcı hesabın bakiyesi 500 TL
    When hesaptan 1500 TL transfer edilmeye çalışılır
    Then transfer reddedilmeli
    And gönderen hesabın bakiyesi değişmemeli
    And alıcı hesabın bakiyesi değişmemeli
