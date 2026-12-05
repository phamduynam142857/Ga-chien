#!/bin/sh
# Kiểm tra sức khỏe dự án (không mở cửa sổ): nạp dữ liệu, vũ khí, kỹ năng, lưu game. Xuất out/devscene.png.
set -e
mkdir -p out
javac -encoding UTF-8 -d out $(find src tools -name "*.java")
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Djava.awt.headless=true -Dgachien.audio=off -Dstderr.encoding=UTF-8 -cp out tools.HealthCheck
