# JMeter Performans Test Sonuçları

Hedef: canlı servis (lab.mykucukkara.com, `/s/<token>/` önekli). Her sanal kullanıcı döngüsü:
hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET).

> JMeter Summary + Aggregate Report ekran görüntüleri bu klasörde (`yuk-*.png`, `stres-*.png`, `soak-*.png`) ve rapor için `docs/img/` altında bulunur. Sayısal özet: [`ozet-sonuclar.csv`](ozet-sonuclar.csv) (JMeter Aggregate Report değerlerinden derlenmiştir).

## 1. Yük Testi (Load) — 50 kullanıcı, 10 dk
| Metrik | Değer |
|--------|-------|
| Toplam istek | 135.158 |
| Throughput | 170.5 istek/sn |
| Ortalama | 113 ms |
| Medyan | 109 ms |
| 90% Line | 131 ms |
| 95% Line | 141 ms |
| 99% Line | 165 ms |
| Maksimum | 1219 ms |
| Hata oranı | %0.00 |

**Yorum:** Servis 50 eşzamanlı kullanıcıyı rahat kaldırıyor; ort. 113ms, %99 < 165ms, 135 bin istekte sıfır hata.

## 2. Stres Testi — 1000 kullanıcıya tırmanış
| Metrik | Değer |
|--------|-------|
| Toplam istek | 154.590 |
| Throughput | 266 istek/sn (tavan) |
| Ortalama | 2695 ms |
| Medyan | 1339 ms |
| 90% Line | 8548 ms |
| 99% Line | 11991 ms |
| Maksimum | 18916 ms |
| Hata oranı | %0.02 |

**Yorum:** Servis ÇÖKMEDİ (hata ~%0) ama ciddi yavaşladı. Throughput tavanı ≈266 istek/sn; bu kapasitenin
üstünde yük gelince istekler kuyruğa girip yanıt süreleri saniyelere fırlıyor (graceful degradation).
Kullanılabilirlik açısından kırılma: %10 dilim 8.5 sn, en kötü 19 sn.

## 3. Dayanıklılık Testi (Soak) — 20 kullanıcı, 2 saat
| Metrik | Değer |
|--------|-------|
| Toplam istek | 287.896 |
| Throughput | 40 istek/sn |
| Ortalama | 498 ms |
| Medyan | 331 ms |
| 90% Line | 1034 ms |
| 99% Line | 2160 ms |
| Maksimum | 16554 ms |
| Hata oranı | %0.01 |

**Yorum:** 2 saat kesintisiz yük altında servis çökmedi, hata biriktirmedi (287 bin istekte %0.01).
Dayanıklılık/bellek sızıntısı sorunu yok — uzun süreli çalışmada stabil.

## Özet Karşılaştırma
| Metrik | Yük (50) | Stres (1000) | Soak (20, 2sa) |
|--------|:--------:|:------------:|:--------------:|
| İstek | 135.158 | 154.590 | 287.896 |
| Throughput | 170.5/sn | 266/sn | 40/sn |
| Ortalama | 113 ms | 2695 ms | 498 ms |
| 99% Line | 165 ms | 11991 ms | 2160 ms |
| Max | 1219 ms | 18916 ms | 16554 ms |
| Hata | %0.00 | %0.02 | %0.01 |

**Genel sonuç:** Normal yükte hızlı (113ms), aşırı yükte çökmeden yavaşlıyor (tavan ~266/sn,
latency saniyelere çıkıyor), uzun sürede stabil (2 saat, ~%0 hata).
