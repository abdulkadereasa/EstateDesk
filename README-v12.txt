EstateDesk v12 Release Candidate

Run:
  java -jar dist/RealEstateManager.jar

Default administrator (new installs):
  username: admin
  password: admin123

Security update:
- New and changed passwords require at least 8 characters.
- Passwords are stored using salted PBKDF2-HMAC-SHA256 hashes.
- Existing v8-v11 accounts migrate automatically after their next successful sign-in.

Before distributing the app, sign in as admin and change the default admin password.
Use Backup regularly from the admin interface.
