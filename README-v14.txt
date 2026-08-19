EstateDesk v14 - SQLite Database Edition

DATABASE
EstateDesk now uses a real SQLite database instead of Java .dat files.
Live database location:
  Windows: C:\Users\<you>\.real-estate-manager\estatedesk.db
  macOS/Linux: ~/.real-estate-manager/estatedesk.db

Tables:
  properties, users, favorites, interests, inquiries, app_meta

MIGRATION
On first launch, if the SQLite database is empty, EstateDesk imports existing
properties.dat, users.dat, and inquiries.dat automatically. The old files are
left untouched as a safety backup.

BUILD
Windows: run build-windows.bat (JDK 17+). It downloads the Xerial SQLite JDBC
driver and creates release\EstateDesk\EstateDesk.exe.
macOS/Linux: run ./build.sh, then ./run.sh.

The SQLite JDBC dependency is downloaded during build and is not committed as
source code. Version used: org.xerial:sqlite-jdbc:3.50.3.0.
