"""JMeter .jtl (CSV) sonucundan tum kosum ve SABIT YUK araligi istatistiklerini cikarir.

Sabit yuk araligi: aktif kullanici sayisinin (allThreads) hedef kullanici sayisina ulastigi
ilk ornek ile hedefte kaldigi son ornek arasi. Boylece tirmanis (ramp-up) ve kapanis
donemindeki dusuk yuklu ornekler ayri tutulur.

Kullanim:
    python sabit_yuk_analizi.py sonuc.jtl [--kullanici 1000] [--dilim 30]

Ciktilar (.jtl ile ayni klasore):
    sabit-yuk-ozet.csv  : tum kosum ve sabit yuk araligi icin istek bazinda ve toplam istatistik
    zaman-serisi.csv    : --dilim saniyelik dilimlerde aktif kullanici, throughput, ort., 90p, hata %

Yuzdelikler en yakin sira (nearest-rank) yontemiyle hesaplanir. Throughput, JMeter'deki gibi
ilk ornegin baslangicindan son ornegin bitisine kadar gecen sure uzerinden hesaplanir.
Yalnizca Python standart kutuphanesini kullanir.
"""
import argparse
import csv
import math
import os
import sys
from collections import OrderedDict


def yuzdelik(sirali, p):
    if not sirali:
        return 0
    return sirali[max(0, math.ceil(p / 100.0 * len(sirali)) - 1)]


def istatistik(satirlar):
    if not satirlar:
        return None
    sureler = sorted(s["elapsed"] for s in satirlar)
    bas = min(s["ts"] for s in satirlar)
    son = max(s["ts"] + s["elapsed"] for s in satirlar)
    saniye = max((son - bas) / 1000.0, 0.001)
    hata = sum(1 for s in satirlar if not s["success"])
    return OrderedDict([
        ("istek", len(satirlar)),
        ("sure_sn", round(saniye, 1)),
        ("throughput_istek_sn", round(len(satirlar) / saniye, 1)),
        ("ortalama_ms", round(sum(sureler) / len(sureler))),
        ("medyan_ms", yuzdelik(sureler, 50)),
        ("p90_ms", yuzdelik(sureler, 90)),
        ("p95_ms", yuzdelik(sureler, 95)),
        ("p99_ms", yuzdelik(sureler, 99)),
        ("min_ms", sureler[0]),
        ("maks_ms", sureler[-1]),
        ("hata_yuzde", round(100.0 * hata / len(satirlar), 2)),
    ])


def oku(yol):
    satirlar = []
    with open(yol, newline="", encoding="utf-8") as f:
        for r in csv.DictReader(f):
            try:
                satirlar.append({
                    "ts": int(r["timeStamp"]),
                    "elapsed": int(r["elapsed"]),
                    "label": r["label"],
                    "success": r["success"].strip().lower() == "true",
                    "all": int(r.get("allThreads") or 0),
                })
            except (KeyError, ValueError):
                continue
    if not satirlar:
        sys.exit("HATA: .jtl dosyasinda okunabilir ornek yok: " + yol)
    if not any(s["all"] for s in satirlar):
        sys.exit("HATA: .jtl dosyasinda allThreads sutunu yok (jmeter.save.saveservice.thread_counts=true olmali).")
    satirlar.sort(key=lambda s: s["ts"])
    return satirlar


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("jtl")
    ap.add_argument("--kullanici", type=int, default=0,
                    help="Hedef kullanici sayisi (varsayilan: .jtl'deki en yuksek allThreads)")
    ap.add_argument("--dilim", type=int, default=30, help="Zaman serisi dilimi (sn), varsayilan 30")
    a = ap.parse_args()

    satirlar = oku(a.jtl)
    hedef = a.kullanici or max(s["all"] for s in satirlar)
    dolu = [s for s in satirlar if s["all"] >= hedef]
    if not dolu:
        sys.exit("HATA: aktif kullanici sayisi hicbir ornekte %d'e ulasmadi." % hedef)
    p_bas, p_son = dolu[0]["ts"], dolu[-1]["ts"]
    sabit = [s for s in satirlar if p_bas <= s["ts"] <= p_son]
    t0 = satirlar[0]["ts"]

    etiketler = list(OrderedDict.fromkeys(s["label"] for s in satirlar))
    kayitlar = []
    for kapsam, kume in (("tum_kosum", satirlar), ("sabit_yuk", sabit)):
        for etiket in etiketler + ["TOPLAM"]:
            alt = kume if etiket == "TOPLAM" else [s for s in kume if s["label"] == etiket]
            ist = istatistik(alt)
            if ist:
                kayitlar.append(OrderedDict([("kapsam", kapsam), ("istek_adi", etiket)] + list(ist.items())))

    klasor = os.path.dirname(os.path.abspath(a.jtl))
    ozet_yolu = os.path.join(klasor, "sabit-yuk-ozet.csv")
    with open(ozet_yolu, "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, fieldnames=list(kayitlar[0].keys()))
        w.writeheader()
        w.writerows(kayitlar)

    dilimler = OrderedDict()
    for s in satirlar:
        dilimler.setdefault((s["ts"] - t0) // (a.dilim * 1000), []).append(s)
    seri_yolu = os.path.join(klasor, "zaman-serisi.csv")
    with open(seri_yolu, "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f)
        w.writerow(["baslangic_sn", "aktif_kullanici_maks", "istek", "throughput_istek_sn",
                    "ortalama_ms", "p90_ms", "hata_yuzde"])
        for d, kume in dilimler.items():
            sureler = sorted(s["elapsed"] for s in kume)
            w.writerow([d * a.dilim, max(s["all"] for s in kume), len(kume), round(len(kume) / float(a.dilim), 1),
                        round(sum(sureler) / len(sureler)), yuzdelik(sureler, 90),
                        round(100.0 * sum(1 for s in kume if not s["success"]) / len(kume), 2)])

    print("Hedef kullanici: %d | sabit yuk araligi: %.0f. sn - %.0f. sn (%.0f sn)"
          % (hedef, (p_bas - t0) / 1000.0, (p_son - t0) / 1000.0, (p_son - p_bas) / 1000.0))
    print()
    print("| Kapsam | Istek | Sayi | Throughput (/sn) | Ort. | Medyan | 90p | 99p | Maks | Hata % |")
    print("|---|---|---:|---:|---:|---:|---:|---:|---:|---:|")
    for k in kayitlar:
        print("| %s | %s | %d | %.1f | %d | %d | %d | %d | %d | %.2f |" % (
            k["kapsam"], k["istek_adi"], k["istek"], k["throughput_istek_sn"], k["ortalama_ms"],
            k["medyan_ms"], k["p90_ms"], k["p99_ms"], k["maks_ms"], k["hata_yuzde"]))
    print()
    print("Yazildi: " + ozet_yolu)
    print("Yazildi: " + seri_yolu)


if __name__ == "__main__":
    main()
