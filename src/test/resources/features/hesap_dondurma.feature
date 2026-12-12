# Hesap dondurma / çözme senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/HesapDondurmaAdimlari.java

Feature: Hesap Dondurma ve Çözme
  Hesap dondurulup tekrar aktifleştirilebilir, dondurulmuşken işlem yapılamaz

  Scenario: Aktif hesabı dondurma
    Given dondurma için aktif bir hesap
    When hesap dondurulur
    Then hesap durumu FROZEN olmalı

  Scenario: Dondurulmuş hesabı tekrar aktifleştirme
    Given dondurma için aktif bir hesap
    And hesap dondurulmuş durumda
    When hesap çözülür
    Then hesap durumu ACTIVE olmalı

  Scenario: Dondurulmuş hesaba para yatırma reddi
    Given dondurma için aktif bir hesap
    And hesap dondurulmuş durumda
    When dondurulmuş hesaba 100 TL yatırılmaya çalışılır
    Then dondurma işlemi reddedilmeli
