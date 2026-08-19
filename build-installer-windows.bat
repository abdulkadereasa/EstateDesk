@echo off
setlocal
call build-windows.bat || exit /b 1
where candle >nul 2>nul || (
  echo.
  echo Windows installer packaging requires WiX Toolset 3.x on PATH.
  echo Install WiX Toolset, reopen the terminal, then run this script again.
  exit /b 1
)
if exist installer rmdir /s /q installer
mkdir installer
jpackage --type exe --name EstateDesk --input dist --main-jar EstateDesk.jar --main-class project.MainGuiLauncher --dest installer --vendor "EstateDesk" --description "Desktop real estate listing and inquiry manager" --win-menu --win-shortcut --win-dir-chooser --win-per-user-install --app-version 1.0.0 || exit /b 1
echo Built installer\EstateDesk-1.0.0.exe
endlocal
