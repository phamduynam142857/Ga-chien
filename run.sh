#!/bin/sh
# Biên dịch và chạy game (Linux/macOS). Chạy từ thư mục gốc dự án (nơi có thư mục res/).
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src tools -name "*.java")
exec java -Dfile.encoding=UTF-8 -Dgachien.dev=true -cp out userinterface.GameFrame
