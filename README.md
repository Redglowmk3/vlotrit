# VLOTRIT Android

## Automatische Android-releases

De GitHub Actions-workflow bouwt bij wijzigingen aan de app een release voor `versionName` uit `app/build.gradle.kts`. Voor een nieuwe release moet `versionCode` ook met minimaal 1 worden verhoogd. De APK wordt steeds als `Vlotrit.apk` aan de GitHub-release toegevoegd; bestaande tags worden overgeslagen.

Eenmalig vereist: voeg de bestaande APK-ondertekeningssleutel als Actions-secret `VLOTRIT_KEYSTORE_BASE64` toe via **Settings → Secrets and variables → Actions**. De waarde is de Base64-tekst van de bestaande `debug.keystore`. Zonder dezelfde sleutel kan Android de app niet als update installeren. De workflow stopt als de sleutel ontbreekt.

Na het bijwerken van versiecode en bronbestanden push je naar `main`; GitHub bouwt en publiceert de release automatisch.

## Bericht aan VLOTRIT-gebruikers

Pas `bericht.txt` op de branch `main` aan: verwijder de commentaarregels en zet je bericht erin. Zodra gebruikers **Info** openen, haalt de app het bericht op en toont het bovenaan; als Info al openstaat, wordt opnieuw gecontroleerd. De app hoeft voor nieuwe berichten niet opnieuw geïnstalleerd of bijgewerkt te worden. De melding op telefoons wordt via periodieke Android-synchronisatie opgehaald. Android bepaalt wanneer die achtergrondtaak draait; dit is geen directe push op het moment dat je opslaat.
