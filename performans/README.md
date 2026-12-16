# JMeter Performans Testleri — BankAccount API

Üç test planı. Hedef adresi (protocol/host/port/basePath) **dışarıdan parametreyle** verilir;
token hiçbir `.jmx` dosyasına yazılmaz.

| Dosya | Tür | Kullanıcı | Ramp | Süre |
|-------|-----|:---------:|:----:|:----:|
| `bankaccount-yuk-testi.jmx` | Yük (load) | 50 | 600 sn | 600 sn (10 dk) |
| `BankAccount-02-Stress.jmx` | Stres | 1000'e tırmanır | 300 sn | 1200 sn (20 dk) |
| `BankAccount-03-Soak.jmx` | Dayanıklılık (soak) | 20 | 60 sn | 7200 sn (2 saat) |

Her sanal kullanıcı döngüsü: **hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET)**.

## Hedef adresi nasıl veriyoruz? (token dosyaya girmez)
`.jmx` içindeki adres parametrelerle gelir:
- `protocol` (varsayılan http) → canlıda **https**
- `host` (varsayılan localhost) → **lab.mykucukkara.com**
- `port` (varsayılan 8080) → **443**
- `basePath` (varsayılan boş) → **/s/SENIN_TOKENIN** (yolun başındaki önek)

## 1. Canlı servise GUI ile çalıştır
JMeter'i **parametrelerle başlat** (token sadece burada, dosyada değil):

```bash
jmeter -Jprotocol=https -Jhost=lab.mykucukkara.com -Jport=443 -JbasePath=/s/SENIN_TOKENIN
```
Sonra: **File → Open** → `.jmx` seç → **Start (▶)** → **Summary Report** / **Aggregate Report**'tan sonucu izle → ekran görüntüsü al.

## 2. Komut satırından (GUI'siz, önerilen — daha az kaynak)
```bash
jmeter -n -t bankaccount-yuk-testi.jmx -Jprotocol=https -Jhost=lab.mykucukkara.com -Jport=443 -JbasePath=/s/SENIN_TOKENIN -l sonuc-load.jtl -e -o rapor-load
```
- `-n` GUI'siz, `-l` ham sonuç (.jtl), `-e -o` HTML rapor klasörü (tarayıcıda aç).
- Süre/kullanıcı override: `-Jthreads=100 -Jramp=30 -Jduration=300`.

## 3. Rapora ne koyacağız
Her test için: **ortalama yanıt süresi (ms)**, **throughput (istek/sn)**, **hata oranı (%)**,
**90%/99% Line**. Stres'te **kırılma noktası** (hata/yavaşlama fırladığı an), soak'ta
**yanıt süresi zamanla sabit mi** (sızıntı var mı).

## ⚠️ Önemli uyarılar
- **Paylaşılan servise yük bindiriyoruz.** `/s/<token>/` muhtemelen sana ait izole bir örnek;
  yine de stres/soak hocanın sunucusunu zorlar. **"Çökene kadar" stres ve 2 saatlik soak için
  hocadan izin / uygun saat teyit etmek iyi olur** — paylaşılan altyapıysa başkalarını etkileyebilir.
- Testler gerçek veri üretir (her istek yeni hesap) → serviste çok sayıda hesap birikir.
- `.jmx` dosyalarında token/gizli bilgi YOK; adres hep parametreyle verilir.
