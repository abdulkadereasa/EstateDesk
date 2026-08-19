@echo off
setlocal
where javac >nul 2>nul || (echo A JDK 17+ is required.& exit /b 1)
where jpackage >nul 2>nul || (echo jpackage is required. Install JDK 17 or newer.& exit /b 1)
if not exist lib mkdir lib
if not exist lib\sqlite-jdbc-3.50.3.0.jar (
  echo Downloading SQLite JDBC driver...
  powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.50.3.0/sqlite-jdbc-3.50.3.0.jar' -OutFile 'lib\sqlite-jdbc-3.50.3.0.jar'" || exit /b 1
)
if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
if exist release rmdir /s /q release
mkdir build\classes
mkdir dist
javac -encoding UTF-8 -d build\classes src\project\*.java || exit /b 1
copy /y lib\sqlite-jdbc-3.50.3.0.jar dist\sqlite-jdbc.jar >nul
(echo Manifest-Version: 1.0& echo Main-Class: project.MainGuiLauncher& echo Class-Path: sqlite-jdbc.jar& echo.) > build\MANIFEST.MF
jar --create --file dist\EstateDesk.jar --manifest build\MANIFEST.MF -C build\classes . || exit /b 1
jpackage --type app-image --name EstateDesk --input dist --main-jar EstateDesk.jar --main-class project.MainGuiLauncher --dest release --vendor "EstateDesk" --description "Desktop real estate listing and inquiry manager" || exit /b 1
echo Built release\EstateDesk\EstateDesk.exe
endlocal
