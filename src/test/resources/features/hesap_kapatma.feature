# Hesap kapatma senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/HesapKapatmaAdimlari.java

Feature: Hesap Kapatma
  Bakiyesi sıfır olan hesap kapatılabilir, kapalı hesap tekrar kapatılamaz

  Scenario: Bakiyesi sıfır hesabı kapatma
    Given kapatma için bakiyesi 0 TL olan aktif bir hesap
    When hesap kapatılır
    Then kapatma sonrası hesap durumu CLOSED olmalı

  Scenario: Zaten kapalı hesabı tekrar kapatma girişimi
    Given kapatma için bakiyesi 0 TL olan aktif bir hesap
    And hesap kapatılmış durumda
    When hesap tekrar kapatılmaya çalışılır
    Then kapatma reddedilmeli
