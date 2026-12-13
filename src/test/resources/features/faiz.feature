# Faiz uygulama senaryoları (BDD - Cucumber)
# Adım tanımları: src/test/java/tr/edu/sakarya/bil002/bdd/FaizAdimlari.java
# Örnek değerler Gereksinimler §5.8 "Örnekler" tablosundan alınmıştır.

Feature: Faiz Uygulama
  Aktif hesaba aylık faiz kuruşa yuvarlanarak eklenir, dondurulmuş hesaba uygulanmaz

  Scenario Outline: Aylık faiz kuruşa yuvarlanarak bakiyeye eklenir
    Given faiz için bakiyesi <bakiye> TL olan aktif bir <tur> hesap
    When hesaba faiz uygulanır
    Then faiz sonrası bakiye <yeniBakiye> TL olmalı

    Examples: Faiz tutarı tam liraya denk gelen hesaplar
      | tur      | bakiye   | yeniBakiye |
      | STANDARD | 12000.00 | 12030.00   |
      | STANDARD | 0.00     | 0.00       |

    @hata
    Examples: Faiz tutarı kuruşlu olan hesaplar (R-8.3, H-07)
      | tur      | bakiye  | yeniBakiye |
      | STANDARD | 1000.00 | 1002.50    |
      | PREMIUM  | 1000.00 | 1004.17    |
      | PREMIUM  | 2500.50 | 2510.92    |

  Scenario: Dondurulmuş hesaba faiz uygulama reddi
    Given faiz için bakiyesi 1000 TL olan aktif bir hesap
    And faiz hesabı dondurulmuş durumda
    When dondurulmuş hesaba faiz uygulanmaya çalışılır
    Then faiz işlemi reddedilmeli
