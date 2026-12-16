# ============================================================
#  JMeter planlarini GUI'siz (komut satiri) calistirir; her kosum icin
#  sonuclar/<senaryo>-<hedef>-<zaman>/ klasorune .jtl, HTML rapor ve ozet yazar.
#
#  Token bu dosyada YOK: canli adres (-Jprotocol/-Jhost/-Jport/-JbasePath),
#  .gitignore'daki calistir-canli.bat dosyasindan okunur.
#
#  Kullanim (cift tiklama icin kos-cli.bat):
#    .\kos-cli.ps1                              -> menu
#    .\kos-cli.ps1 eszamanlilik canli -Tekrar 3
#    .\kos-cli.ps1 yuk canli
#    .\kos-cli.ps1 stres canli
#    .\kos-cli.ps1 yuk yerel -Ek '-Jthreads=5','-Jramp=5','-Jduration=30'   (deneme)
# ============================================================
param(
    [ValidateSet('eszamanlilik', 'yuk', 'stres')] [string]$Senaryo,
    [ValidateSet('canli', 'yerel')] [string]$Hedef = 'canli',
    [int]$Tekrar = 0,
    [string[]]$Ek = @()
)
$ErrorActionPreference = 'Stop'
$perf = $PSScriptRoot

if (-not $Senaryo) {
    Write-Host ''
    Write-Host '  1) Eszamanlilik deneyi  - ayni hesaba yatirma + A/B transfer, 3 tekrar (~3 dk)'
    Write-Host '  2) Yuk testi            - 50 kullanici, 60 sn ramp, 600 sn (~11 dk)'
    Write-Host '  3) Stres testi          - 1000 kullanici, 300 sn ramp + 300 sn sabit (~11 dk)'
    Write-Host ''
    $secim = Read-Host '  Secim (1/2/3)'
    $Senaryo = @{ '1' = 'eszamanlilik'; '2' = 'yuk'; '3' = 'stres' }[$secim]
    if (-not $Senaryo) { throw "Gecersiz secim: $secim" }
}

# ---- JMeter ----
$jmeter = $env:JMETER_BAT
if (-not $jmeter) { $jmeter = Join-Path $env:LOCALAPPDATA 'Programs\JMeter\bin\jmeter.bat' }
if (-not (Test-Path $jmeter)) {
    $cmd = Get-Command jmeter.bat -ErrorAction SilentlyContinue
    if ($cmd) { $jmeter = $cmd.Source } else { throw "jmeter.bat bulunamadi. JMETER_BAT ortam degiskenini ayarla." }
}

# ---- Hedef adres ----
if ($Hedef -eq 'canli') {
    $ayar = Join-Path $perf 'calistir-canli.bat'
    if (-not (Test-Path $ayar)) { throw "calistir-canli.bat yok; canli adres (token) oradan okunur." }
    $hedefArg = @([regex]::Matches((Get-Content $ayar -Raw), '-J(protocol|host|port|basePath)=\S+') | ForEach-Object { $_.Value })
    if (-not ($hedefArg -match '^-JbasePath=')) { throw "calistir-canli.bat icinde -JbasePath bulunamadi." }
} else {
    $hedefArg = @('-Jprotocol=http', '-Jhost=localhost', '-Jport=8080')
}

# ---- Senaryo ----
switch ($Senaryo) {
    'eszamanlilik' { $plan = 'BankAccount-04-Eszamanlilik.jmx'; $param = @('-Jthreads=50', '-Jloops=20', '-Jamount=10', '-JinitialBalance=10000'); if ($Tekrar -le 0) { $Tekrar = 3 } }
    'yuk'          { $plan = 'bankaccount-yuk-testi.jmx';     $param = @('-Jthreads=50', '-Jramp=60', '-Jduration=600');  $Tekrar = 1 }
    'stres'        { $plan = 'BankAccount-02-Stress.jmx';     $param = @('-Jthreads=1000', '-Jramp=300', '-Jduration=600'); $Tekrar = 1 }
}
$kayitAyari = @('-Jjmeter.save.saveservice.output_format=csv', '-Jjmeter.save.saveservice.url=false',
                '-Jjmeter.save.saveservice.thread_counts=true', '-Jjmeter.save.saveservice.response_message=true')

$ana = Join-Path $perf ("sonuclar\{0}-{1}-{2}" -f $Senaryo, $Hedef, (Get-Date -Format 'yyyyMMdd-HHmmss'))
New-Item -ItemType Directory -Force $ana | Out-Null
Write-Host "Sonuc klasoru: $ana"

for ($i = 1; $i -le $Tekrar; $i++) {
    $out = if ($Tekrar -gt 1) { Join-Path $ana "kosum-$i" } else { $ana }
    New-Item -ItemType Directory -Force $out | Out-Null
    $extra = @()
    if ($Senaryo -eq 'eszamanlilik') {
        $extra = @("-JsonucKlasoru=$out", "-JozetDosyasi=$(Join-Path $ana 'eszamanlilik-ozet.csv')")
    }
    Write-Host ''
    Write-Host "=== $Senaryo ($Hedef) kosum $i/$Tekrar basliyor: $(Get-Date -Format 'HH:mm:ss') ==="
    $jargs = @('-n', '-t', (Join-Path $perf $plan)) + $hedefArg + $param + $kayitAyari + $extra + $Ek +
             @('-l', (Join-Path $out 'sonuc.jtl'), '-j', (Join-Path $out 'jmeter.log'), '-e', '-o', (Join-Path $out 'html-rapor'))
    & $jmeter @jargs
    if ($LASTEXITCODE -ne 0) { Write-Warning "JMeter cikis kodu: $LASTEXITCODE (jmeter.log'a bak)" }

    if ($Senaryo -eq 'eszamanlilik') {
        $txt = Join-Path $out 'eszamanlilik-sonuc.txt'
        if (Test-Path $txt) { Get-Content $txt -Encoding UTF8 | Write-Host } else { Write-Warning 'eszamanlilik-sonuc.txt olusmadi; jmeter.log dosyasina bak.' }
    } else {
        $py = Get-Command python -ErrorAction SilentlyContinue
        if ($py) {
            & $py.Source (Join-Path $perf 'sabit_yuk_analizi.py') (Join-Path $out 'sonuc.jtl')
        } else {
            Write-Warning 'python bulunamadi; analiz icin sonra calistir: python sabit_yuk_analizi.py <klasor>\sonuc.jtl'
        }
    }
}
Write-Host ''
Write-Host "Bitti: $(Get-Date -Format 'HH:mm:ss'). Sonuclar: $ana"
Write-Host 'Not: jmeter.log canli adresi (token) icerir; *.log .gitignore kapsaminda, commit edilmez.'
