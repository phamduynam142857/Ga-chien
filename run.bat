@echo off
chcp 65001 >nul
REM Bien dich va chay game (Windows). Chay tu thu muc goc du an (noi co thu muc res).
if not exist out mkdir out
dir /s /b src\*.java tools\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
java -Dfile.encoding=UTF-8 -Dgachien.dev=true -cp out userinterface.GameFrame
