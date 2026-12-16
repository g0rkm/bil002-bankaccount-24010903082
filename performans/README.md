# JMeter Performans Testleri — BankAccount API

Dört test planı. Hedef adresi (protocol/host/port/basePath) **dışarıdan parametreyle** verilir;
token hiçbir `.jmx` dosyasına yazılmaz.

| Dosya | Tür | Kullanıcı | Ramp | Süre |
|-------|-----|:---------:|:----:|:----:|
| `bankaccount-yuk-testi.jmx` | Yük (load) | 50 | 60 sn | 600 sn (10 dk) |
| `BankAccount-02-Stress.jmx` | Stres | 1000'e tırmanır | 300 sn | 1200 sn (20 dk) |
| `BankAccount-03-Soak.jmx` | Dayanıklılık (soak) | 20 | 60 sn | 7200 sn (2 saat) |
| `BankAccount-04-Eszamanlilik.jmx` | Eşzamanlılık + bakiye tutarlılığı | 50 | 0 (eşzamanlı) | 2 × 1000 istek |

Yük/stres/soak planlarında her sanal kullanıcı döngüsü: **hesap aç (POST) → para yatır (POST) → hesabı sorgula (GET)**.
Kullanıcı sayısı, ramp ve süre `-Jthreads`, `-Jramp`, `-Jduration` ile değiştirilebilir.

### Eşzamanlılık planı (`BankAccount-04-Eszamanlilik.jmx`)
- **setUp:** D (yatırma), A ve B (transfer) hesapları `initialBalance` (10.000 TL) ile açılır.
- **01:** 50 thread × 20 tur, hepsi **aynı D hesabına** 10 TL yatırır (Synchronizing Timer ile her turda aynı anda).
- **02:** 50 thread × 20 tur, çift thread'ler **A→B**, tek thread'ler **B→A** 10 TL transfer eder.
- **tearDown:** Son bakiyeler ve işlem geçmişleri okunur; `99d Tutarlilik sonucu` örneği şunları karşılaştırır:
  D'nin beklenen bakiyesi (`başlangıç + 10 × HTTP 200 sayısı`), işlem geçmişindeki `DEPOSIT` kayıtları,
  aynı `balanceAfter` değerini taşıyan kayıtlar (sıralı yürütmede 0 olmalı), A ve B'nin beklenen bakiyeleri
  ve A+B toplamının korunması. Tutarsızlıkta örnek başarısız olur; sonuç `eszamanlilik-sonuc.txt` ve
  `eszamanlilik-ozet.csv` dosyalarına yazılır.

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

## 3. Hazır çalıştırıcı: `kos-cli.bat` (önerilen)
Çift tıkla, menüden seç: **1** eşzamanlılık (3 tekrar), **2** yük (50 kullanıcı, 60 sn ramp, 600 sn),
**3** stres (1000 kullanıcı, 300 sn ramp + 300 sn sabit yük). Canlı adres `calistir-canli.bat`'tan okunur,
token hiçbir sonuç dosyasına yazılmaz (`.jtl` URL sütunu kapalı; yalnızca `jmeter.log` içerir, o da `.gitignore`'da).
Her koşum `sonuclar/<senaryo>-<hedef>-<zaman>/` altına `sonuc.jtl`, `html-rapor/` ve şu özetleri yazar:
- yük/stres: `sabit-yuk-ozet.csv` (tüm koşum ve **sabit yük aralığı** ayrı), `zaman-serisi.csv` (30 sn dilimler)
  — `sabit_yuk_analizi.py` ile; sabit yük aralığı, aktif kullanıcı sayısının hedefe ulaştığı aralıktır.
- eşzamanlılık: her koşumda `eszamanlilik-sonuc.txt`, tüm tekrarlar için `eszamanlilik-ozet.csv`.

Yerel deneme: `powershell -File kos-cli.ps1 eszamanlilik yerel -Tekrar 1` (uygulama `localhost:8080`'de açık olmalı).

## 4. Rapora ne koyacağız
Her test için: **ortalama yanıt süresi (ms)**, **throughput (istek/sn)**, **hata oranı (%)**,
**90%/99% Line**. Stres'te **kırılma noktası** (hata/yavaşlama fırladığı an), soak'ta
**yanıt süresi zamanla sabit mi** (sızıntı var mı).

## ⚠️ Önemli uyarılar
- **Paylaşılan servise yük bindiriyoruz.** `/s/<token>/` muhtemelen sana ait izole bir örnek;
  yine de stres/soak hocanın sunucusunu zorlar. **"Çökene kadar" stres ve 2 saatlik soak için
  hocadan izin / uygun saat teyit etmek iyi olur** — paylaşılan altyapıysa başkalarını etkileyebilir.
- Testler gerçek veri üretir (her istek yeni hesap) → serviste çok sayıda hesap birikir.
- `.jmx` dosyalarında token/gizli bilgi YOK; adres hep parametreyle verilir.
