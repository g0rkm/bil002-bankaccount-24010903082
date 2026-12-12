# Faiz uygulama senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/FaizAdimlari.java

Feature: Faiz Uygulama
  Aktif hesaba aylık faiz uygulanır, dondurulmuş hesaba uygulanmaz

  Scenario: Aktif hesaba faiz uygulama bakiyeyi artırır
    Given faiz için bakiyesi 1000 TL olan aktif bir hesap
    When hesaba faiz uygulanır
    Then faiz sonrası bakiye 1000 TL'den büyük olmalı

  Scenario: Dondurulmuş hesaba faiz uygulama reddi
    Given faiz için bakiyesi 1000 TL olan aktif bir hesap
    And faiz hesabı dondurulmuş durumda
    When dondurulmuş hesaba faiz uygulanmaya çalışılır
    Then faiz işlemi reddedilmeli
