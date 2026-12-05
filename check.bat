@echo off
chcp 65001 >nul
REM Kiem tra suc khoe du an (khong mo cua so). Xuat out\devscene.png
if not exist out mkdir out
dir /s /b src\*.java tools\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
java -Dfile.encoding=UTF-8 -Djava.awt.headless=true -cp out tools.HealthCheck
