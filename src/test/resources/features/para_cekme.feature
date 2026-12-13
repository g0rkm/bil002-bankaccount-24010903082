# Para çekme senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/ParaCekmeAdimlari.java

Feature: Para Çekme İşlemi
  Müşteri banka hesabından para çekmek istiyor

  Scenario: Geçerli miktarda para çekme
    Given bakiyesi 1000 TL olan aktif bir hesap
    When hesaptan 300 TL çekilir
    Then çekim sonrası bakiye 700 TL olmalı
    And çekim sonrası geçmişte WITHDRAWAL kaydı olmalı

  Scenario Outline: Bakiye ve günlük limit dahilinde farklı tutarlarda para çekme
    Given bakiyesi <bakiye> TL olan aktif bir hesap
    When hesaptan <tutar> TL çekilir
    Then çekim sonrası bakiye <kalan> TL olmalı

    Examples: Bakiyenin altında kalan çekimler
      | bakiye | tutar | kalan |
      | 1000   | 1     | 999   |
      | 6000   | 5000  | 1000  |

    @hata
    Examples: Bakiyenin tamamı çekilebilir (R-3.4, H-02)
      | bakiye | tutar | kalan |
      | 1000   | 1000  | 0     |

  Scenario Outline: Kurala aykırı para çekme girişimi reddedilir
    Given bakiyesi <bakiye> TL olan aktif bir hesap
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then çekim reddedilmeli
    And çekim sonrası bakiye değişmemeli

    Examples:
      | bakiye | tutar | neden              |
      | 1000   | 1500  | bakiyeden fazla    |
      | 10000  | 5001  | günlük limit aşımı |
      | 1000   | 0     | sıfır tutar        |
