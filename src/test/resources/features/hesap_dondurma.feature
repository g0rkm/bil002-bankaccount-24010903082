# Hesap dondurma / çözme senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/HesapDondurmaAdimlari.java

Feature: Hesap Dondurma ve Çözme
  Hesap dondurulup tekrar aktifleştirilebilir, dondurulmuşken para hareketi yapılamaz

  Scenario: Aktif hesabı dondurma
    Given dondurma için aktif bir hesap
    When hesap dondurulur
    Then hesap durumu FROZEN olmalı

  Scenario: Dondurulmuş hesabı tekrar aktifleştirme
    Given dondurma için aktif bir hesap
    And hesap dondurulmuş durumda
    When hesap çözülür
    Then hesap durumu ACTIVE olmalı

  Scenario Outline: Dondurulmuş hesapta para hareketi reddedilir ve bakiye korunur
    Given dondurma için aktif bir hesap
    And hesap dondurulmuş durumda
    When dondurulmuş hesapta <tutar> TL tutarında <islem> denenir
    Then dondurma işlemi reddedilmeli
    And dondurulmuş hesabın bakiyesi korunmalı

    Examples: Para yatırma
      | islem   | tutar |
      | yatırma | 100   |

    @hata
    Examples: Para çekme (R-3.3, H-11)
      | islem | tutar |
      | çekim | 100   |

  @hata
  Scenario: Zaten dondurulmuş hesap tekrar dondurulamaz
    Given dondurma için aktif bir hesap
    And hesap dondurulmuş durumda
    When hesap tekrar dondurulmaya çalışılır
    Then dondurma işlemi reddedilmeli
    And hesap durumu FROZEN olmalı
