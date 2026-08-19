EstateDesk v15 - Database Stable

Changes from v14:
- Legacy account migration now converts recoverable plaintext legacy passwords to PBKDF2 before SQLite storage.
- Legacy accounts with no recoverable credentials are skipped instead of creating unusable logins.
- EstateDesk guarantees at least one administrator with usable credentials.
- Legacy migration state is recorded in SQLite app_meta and failed migrations can retry.
- Property and inquiry bulk saves now roll back on SQL failure.
- Backups checkpoint SQLite first and include the active estatedesk.db plus managed photos, excluding obsolete .dat migration files.
- Existing v14 SQLite databases remain compatible.

Live database location on Windows:
%USERPROFILE%\.real-estate-manager\estatedesk.db

Build on Windows:
build-windows.bat
