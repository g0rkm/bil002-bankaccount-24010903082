# JMeter Performans Test Sonuçları

Hedef: canlı servis (lab.mykucukkara.com, `/s/<token>/` önekli).

- **Yük / stres / soak:** Her sanal kullanıcı döngüsü kendi hesabıyla: hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET).
- **Eşzamanlılık:** Tüm sanal kullanıcılar aynı hesaba yatırır / aynı iki hesap arasında transfer eder; sonunda bakiye tutarlılığı doğrulanır.

Yük, stres ve eşzamanlılık testleri 16 Aralık 2026'da `kos-cli.bat` ile (GUI'siz) koşuldu. Her koşumun klasöründe:
`sonuc.jtl.gz` (ham kayıt, URL sütunu yok), `sabit-yuk-ozet.csv` + `zaman-serisi.csv` (`sabit_yuk_analizi.py` çıktısı)
veya `eszamanlilik-sonuc.txt` + `eszamanlilik-ozet.csv`. HTML panoları (`html-rapor/`) Git'e eklenmez;
`jmeter -g sonuc.jtl -o html-rapor` ile yeniden üretilebilir. Sayısal özet: [`ozet-sonuclar.csv`](ozet-sonuclar.csv).

**Sabit yük aralığı:** aktif kullanıcı sayısının (`allThreads`) hedefe ulaştığı ilk örnekten hedefte kaldığı son örneğe kadar.
Yüzdelikler tüm örneklerden en yakın sıra (nearest-rank) yöntemiyle hesaplanır. (JMeter HTML panosunun istatistik tablosu
yüzdelikleri yalnızca son 20.000 örnekten hesapladığı için kullanılmadı.)

## 1. Yük Testi — 50 kullanıcı, 60 sn ramp, 600 sn (`yuk-canli-20261216-174519/`)
| Metrik | Sabit yük (541 sn, 50 kullanıcı) | Tüm koşum (600 sn) |
|--------|---------------------------------:|-------------------:|
| İstek | 233.108 | 247.536 |
| Throughput | 430.6 istek/sn | 412.5 istek/sn |
| Ortalama | 116 ms | 115 ms |
| Medyan | 108 ms | 107 ms |
| 90% / 95% / 99% | 138 / 152 / 204 ms | 137 / 151 / 202 ms |
| Maksimum | 27.483 ms | 27.483 ms |
| Hata oranı | %0.02 | %0.02 |

**Hatalar (52):** ~240. sn'de 35 × `502 Bad Gateway` (ağ geçidi), ardından hesabı açılamayan kullanıcıların 17 yatırma isteği `404`.

**Yorum:** 50 kullanıcıda darboğaz yok. Ancak kullanıcı sayısı sabitken throughput ~480 → ~375 istek/sn düştü, yatırma ve sorgulama ortalaması 100 → 146 ms çıktı.
Hesap açma ise ~101–112 ms'de sabit kaldı. Yavaşlayan istekler hesabı numarasıyla arayanlar (`findByAccountNumber`); her döngü yeni hesap açtığından tablo büyür
ve `accountNumber` sütununda dizin yoktur. Olası açıklama budur (sunucu tarafı ölçülmedi). Grafikler: `yuk-zaman-yanit.png`, `yuk-zaman-tps.png`.

## 2. Stres Testi — 1000 kullanıcı, 300 sn ramp + 300 sn sabit (`stres-canli-20261216-175545/`)
| Metrik | Sabit yük (335 sn, 1000 kullanıcı) | Tüm koşum (613 sn) |
|--------|-----------------------------------:|-------------------:|
| İstek | 25.040 | 82.603 |
| Throughput | 74.8 istek/sn | 134.7 istek/sn |
| Ortalama | 12.751 ms | 5.535 ms |
| Medyan | 12.356 ms | 2.571 ms |
| 90% / 95% / 99% | 16.320 / 17.459 / 20.015 ms | 13.698 / 15.392 / 18.524 ms |
| Maksimum | 69.757 ms | 69.757 ms |
| Hata oranı | %0.00 | %0.00 |

**Yorum:** Throughput ~100–300 kullanıcıda 335–359 istek/sn ile tepe yaptı, sonra düştü (~400 kullanıcı: 314, ~535: ~162, ~900: ~100, sabit 1000: 74.8 istek/sn).
Servis çökmedi (hata %0), ancak ~300–400 eşzamanlı kullanıcının üzerinde doygun: istekler kuyrukta bekliyor (1000 / 12,75 sn ≈ 78 istek/sn, Little yasası).
Sabit 1000 kullanıcıda da 5 dk içinde throughput 92.5 → 71.5 istek/sn, ortalama 10,8 → 14,0 sn (yük testindeki büyüyen tablo etkisiyle tutarlı).
Grafikler: `stres-zaman-yanit.png`, `stres-zaman-tps.png`.

## 3. Dayanıklılık Testi (Soak) — 20 kullanıcı, 2 saat (15 Aralık, JMeter GUI)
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

**Yorum:** 2 saat kesintisiz yük altında servis çökmedi (287 bin istekte %0.01 hata). Ham kayıt saklanmadığından zaman içindeki eğilim incelenemedi.
Ekran görüntüleri: `soak-summary.png`, `soak-aggregate.png`.

## 4. Eşzamanlılık ve Bakiye Tutarlılığı (`BankAccount-04-Eszamanlilik.jmx`)
50 thread × 20 tur: aynı `D` hesabına 10 TL yatırma (1000 istek), ardından `A ↔ B` arasında 10 TL transfer (1000 istek; çift thread A→B, tek thread B→A).
Hesaplar 10.000 TL ile açılır. Sonuçlar: `eszamanlilik-canli-20261216-174329/` (3 koşum), `eszamanlilik-yerel-20261216-174048/`.

| Koşum | Yatırma 200 | D beklenen / gerçek (TL) | Kaybolan yatırma | Aynı `balanceAfter` | Transfer 200 / 500 | A + B toplamı (TL) | Sonuç |
|---|---:|---:|---:|---:|---:|---:|---|
| Canlı 1 | 1000 | 20.000 / 11.710 | 829 | 827 | 879 / 121 | 20.000 → 20.000 (A, B ayrı ayrı 130 TL sapmış) | TUTARSIZ |
| Canlı 2 | 1000 | 20.000 / 11.880 | 812 | 812 | 895 / 105 | 20.000 → 20.110 | TUTARSIZ |
| Canlı 3 | 1000 | 20.000 / 12.300 | 770 | 763 | 910 / 90 | 20.000 → 19.920 | TUTARSIZ |
| Yerel (H2) | 1000 | 20.000 / 12.480 | 752 | 749 | 814 / 186 | 20.000 → 19.970 | TUTARSIZ |

**Yorum:** Eşzamanlılık hataya yol açıyor (rapordaki **H-14**, Kritik). Yatırmaların hepsi `200 OK` ve `SUCCESS` kaydı alıyor, ama %77–83'ü bakiyeye
yansımıyor (*lost update*: `AccountService` bakiyeyi kilitsiz okuyup yazıyor, `@Version` / `FOR UPDATE` yok). Ters yönlü transferlerin %9–12'si `500`
(yerelde H2 `Deadlock detected`). Yük/stres testlerindeki düşük HTTP hata oranı bu hatayı göstermez.

## Özet Karşılaştırma
| Metrik | Yük (50, sabit) | Stres (1000, sabit) | Soak (20, 2 sa) |
|--------|:---------------:|:-------------------:|:---------------:|
| İstek | 233.108 | 25.040 | 287.896 |
| Throughput | 430.6/sn | 74.8/sn | 40/sn |
| Ortalama | 116 ms | 12.751 ms | 498 ms |
| 90% Line | 138 ms | 16.320 ms | 1034 ms |
| 99% Line | 204 ms | 20.015 ms | 2160 ms |
| Hata | %0.02 | %0.00 | %0.01 |

**Genel sonuç:** Normal yükte hızlı (116 ms); ~300–400 eşzamanlı kullanıcının üzerinde throughput düşüyor ve yanıt süreleri saniyelere çıkıyor
(çökmeden yavaşlama); 2 saatlik soak testinde hata ~%0. Aynı hesaba eşzamanlı işlemlerde ise bakiye kaybı var (H-14).

---

## Arşiv: İlk koşumlar (14–15 Aralık, JMeter GUI)
Bu koşumlar yeniden yapıldı: yük testinde ramp süresi test süresine eşitti (600 sn; 50 kullanıcıya ancak sonda ulaşıldı),
stres testinde ara ölçüm tırmanışı da içeriyordu ve ham kayıt yoktu. Ekran görüntüleri: `yuk-summary.png`, `yuk-aggregate.png`,
`stres-summary.png`, `stres-aggregate.png`.

| Metrik | Yük (0 → 50, 600 sn ramp) | Stres (1000'e tırmanış, 581. sn ara ölçümü) |
|--------|:-------------------------:|:-------------------------------------------:|
| İstek | 135.158 | 154.590 |
| Throughput | 170.5/sn¹ | 266.1/sn (kümülatif) |
| Ortalama | 113 ms | 2756 ms |
| 90% Line | 131 ms | 8548 ms |
| 99% Line | 165 ms | 11991 ms |
| Max | 1219 ms | 18916 ms |
| Hata | %0.00 | %0.02 |

¹ Dinleyiciler temizlenmeden iki kısa ön deneme de dâhil edildiğinden ~792 sn üzerinden hesaplanmış; asıl koşum ≈ 225 istek/sn.
