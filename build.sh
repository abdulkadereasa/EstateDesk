#!/bin/sh
set -eu
DRIVER=lib/sqlite-jdbc-3.50.3.0.jar
mkdir -p lib
if [ ! -f "$DRIVER" ]; then
  echo "Downloading SQLite JDBC driver..."
  curl -L --fail -o "$DRIVER" "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.50.3.0/sqlite-jdbc-3.50.3.0.jar"
fi
rm -rf build dist
mkdir -p build/classes dist
javac -encoding UTF-8 -d build/classes src/project/*.java
cp "$DRIVER" dist/sqlite-jdbc.jar
printf 'Manifest-Version: 1.0\nMain-Class: project.MainGuiLauncher\nClass-Path: sqlite-jdbc.jar\n\n' > build/MANIFEST.MF
jar --create --file dist/EstateDesk.jar --manifest build/MANIFEST.MF -C build/classes .
echo "Built dist/EstateDesk.jar with SQLite support"
