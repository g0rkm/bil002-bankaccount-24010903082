@echo off
REM ============================================================
REM  JMeter testlerini GUI'siz calistirir (menu acilir).
REM  Token bu dosyada YOK; canli adres calistir-canli.bat'tan okunur.
REM  KULLANIM: Bu dosyaya CIFT TIKLA, 1/2/3 sec.
REM ============================================================
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0kos-cli.ps1" %*
pause
