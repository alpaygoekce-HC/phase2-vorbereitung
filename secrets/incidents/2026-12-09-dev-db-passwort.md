# Vorfall: dev-DB-Passwort in Slack gepostet (Übung)
- **Was:** DATABASE_PASSWORD (onlineshop-dev) im Klartext in Slack
- **Entdeckt / behoben:** 2026-12-09 hh:mm / hh:mm
- **Maßnahmen:** Passwort in Postgres per ALTER USER rotiert, neues SealedSecret, App neu gestartet
- **Geprüft:** Postgres-Logs auf fehlgeschlagene/fremde Logins
- **Ursache:** Passwort manuell kopiert
- **Prävention:** Passwörter nie manuell kopieren; Secret-Scanning (siehe 4b)