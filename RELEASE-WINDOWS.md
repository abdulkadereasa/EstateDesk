# EstateDesk Windows release

EstateDesk can be packaged as a self-contained Windows application with the JDK `jpackage` tool. The generated application includes a Java runtime, so end users do not need to install Java separately.

## Build on Windows

1. Install JDK 17 or newer.
2. Open Command Prompt in this project folder.
3. Run `build-windows.bat`.
4. The result is `release\EstateDesk\EstateDesk.exe`.

The current build creates an application folder (`app-image`), which is the most reliable no-extra-tools distribution. Zip the `release\EstateDesk` folder and users can extract it and run `EstateDesk.exe`.

For a single `.exe` installer, Windows `jpackage --type exe` additionally requires WiX Toolset. Once WiX is installed, the app-image command in `build-windows.bat` can be changed to `--type exe`.
