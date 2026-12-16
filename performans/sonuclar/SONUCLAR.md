# JMeter Performans Test Sonuçları

Hedef: canlı servis (lab.mykucukkara.com, `/s/<token>/` önekli). Her sanal kullanıcı döngüsü:
hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET).

> JMeter Summary + Aggregate Report ekran görüntüleri bu klasörde (`yuk-*.png`, `stres-*.png`, `soak-*.png`) ve rapor için `docs/img/` altında bulunur. Sayısal özet: [`ozet-sonuclar.csv`](ozet-sonuclar.csv) (JMeter Aggregate Report değerlerinden derlenmiştir).

## 1. Yük Testi (Load) — 50 kullanıcıya kademeli artış, 10 dk
| Metrik | Değer |
|--------|-------|
| Toplam istek | 135.158 |
| Throughput | 170.5 istek/sn (JMeter değeri; açıklama aşağıda) |
| Ortalama | 113 ms |
| Medyan | 109 ms |
| 90% Line | 131 ms |
| 95% Line | 141 ms |
| 99% Line | 165 ms |
| Maksimum | 1219 ms |
| Hata oranı | %0.00 (yuvarlanmış; para yatırmada %0.01) |

**Not:** Ramp-up süresi test süresine eşit (600 sn) olduğundan kullanıcı sayısı 10 dakika boyunca kademeli olarak 50'ye çıkmıştır. JMeter dinleyicileri koşumlar arasında temizlenmediğinden değerler asıl koşumdan (21:45:40–21:55:40) önceki iki kısa ön denemenin örneklerini de içerir; throughput ~792 sn'lik aralık üzerinden hesaplandığından olduğundan düşüktür (asıl koşum için yaklaşık 135.158 / 600 sn ≈ 225 istek/sn, üst tahmin).

**Yorum:** Servis bu yükü rahat kaldırıyor; ort. 113ms, %99 < 165ms.

## 2. Stres Testi — 1000 kullanıcıya tırmanış (09:41 ara ölçümü)
| Metrik | Değer |
|--------|-------|
| Toplam istek | 154.590 |
| Throughput | 266.1 istek/sn |
| Ortalama | 2756 ms |
| Medyan | 1339 ms |
| 90% Line | 8548 ms |
| 99% Line | 11991 ms |
| Maksimum | 18916 ms |
| Hata oranı | %0.02 |

**Not:** Değerler, testin 09:41'inde (581. sn) alınan Aggregate Report ara ölçümüdür. Kullanıcı sayısı 300 sn'lik ramp-up ile 1000'e ulaştığından ölçüm anında 1000 kullanıcının tamamı ~281 sn'dir aktiftir. Aggregate Report değerleri test başlangıcından itibaren kümülatiftir: 266.1 istek/sn, tırmanış dâhil 581 sn'lik ortalamadır (154.590 / 581 ≈ 266,1); ortalama ve yüzdelik yanıt süreleri de tırmanış dönemindeki düşük yüklü örnekleri içerir. Sabit 1000 kullanıcı yükü altındaki throughput ayrıca ölçülmemiştir. Test planlanan 20 dk dolmadan ~11 dk 50 sn'de elle durdurulmuştur. Summary Report görüntüsü 09:28'de alındığından değerleri biraz farklıdır (153.279 istek, ort. 2695 ms).

**Yorum:** Servis ÇÖKMEDİ (hata ~%0) ama ciddi yavaşladı. Tırmanış dâhil kümülatif throughput ≈266 istek/sn olurken yanıt süreleri saniyelere çıktı (graceful degradation);
bu bir kapasite darboğazına işaret ediyor, ancak ham .jtl kaydı ve zaman serisi olmadığından kaynağı kesin belirlenemiyor.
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

**Yorum:** 2 saat kesintisiz yük altında servis çökmedi (287 bin istekte %0.01 hata). Toplam değerler belirgin bir hata birikimi
göstermiyor; zaman serisi kaydedilmediğinden yanıt sürelerinin zaman içindeki eğilimi ayrıca incelenemedi.

## Özet Karşılaştırma
| Metrik | Yük (50) | Stres (1000) | Soak (20, 2sa) |
|--------|:--------:|:------------:|:--------------:|
| İstek | 135.158 | 154.590 | 287.896 |
| Throughput | 170.5/sn | 266.1/sn | 40/sn |
| Ortalama | 113 ms | 2756 ms | 498 ms |
| 99% Line | 165 ms | 11991 ms | 2160 ms |
| Max | 1219 ms | 18916 ms | 16554 ms |
| Hata | %0.00 | %0.02 | %0.01 |

**Genel sonuç:** Normal yükte hızlı (113ms), aşırı yükte çökmeden yavaşlıyor (tırmanış dâhil kümülatif throughput ~266/sn iken
latency saniyelere çıkıyor), 2 saatlik soak testinde hata oranı ~%0.
