# VLOTRIT Android

## Automatische Android-releases

De GitHub Actions-workflow bouwt bij wijzigingen aan de app een release voor `versionName` uit `app/build.gradle.kts`. Voor een nieuwe release moet `versionCode` ook met minimaal 1 worden verhoogd. De APK wordt steeds als `Vlotrit.apk` aan de GitHub-release toegevoegd; bestaande tags worden overgeslagen.

Eenmalig vereist: voeg de bestaande APK-ondertekeningssleutel als Actions-secret `VLOTRIT_KEYSTORE_BASE64` toe via **Settings → Secrets and variables → Actions**. De waarde is de Base64-tekst van de bestaande `debug.keystore`. Zonder dezelfde sleutel kan Android de app niet als update installeren. De workflow stopt als de sleutel ontbreekt.

Na het bijwerken van versiecode en bronbestanden push je naar `main`; GitHub bouwt en publiceert de release automatisch.

## Bericht aan VLOTRIT-gebruikers

Pas `bericht.txt` op de branch `main` aan: verwijder de commentaarregels en zet je bericht erin. Zodra gebruikers **Info** openen, haalt de app het bericht op en toont het bovenaan; als Info al openstaat, wordt opnieuw gecontroleerd. De app hoeft voor nieuwe berichten niet opnieuw geïnstalleerd of bijgewerkt te worden. De melding op telefoons wordt via periodieke Android-synchronisatie opgehaald. Android bepaalt wanneer die achtergrondtaak draait; dit is geen directe push op het moment dat je opslaat.

### Directe push via Firebase Cloud Messaging

De Android-code en de GitHub Actions-workflow ondersteunen FCM. Een Firebase-project moet nog worden aangemaakt en geconfigureerd voordat direct verzenden actief is:

1. Maak een Firebase-project aan. Registreer daarin twee Android-apps met exact deze ID's: `nl.ritbon.app` (GitHub) en `com.vlotrit` (Play Store). Download voor elke app de eigen `google-services.json`.
2. Sla Base64 van de GitHub-appconfiguratie op als Actions-secret `FIREBASE_ANDROID_CONFIG_GITHUB_BASE64`. Bewaar de Play-configuratie lokaal als `app/src/play/google-services.json` om de Play AAB te bouwen. Geen van beide bestanden hoort in deze openbare repository.
3. Maak in Firebase/Google Cloud een serviceaccount met de rol **Firebase Cloud Messaging API Admin** en sla de volledige JSON-sleutel als Actions-secret `FIREBASE_SERVICE_ACCOUNT_JSON` op. Stel repository variable `FIREBASE_PROJECT_ID` in.
4. Controleer dat de Firebase Cloud Messaging API is ingeschakeld. Publiceer daarna een nieuwe app-release zodat GitHub-builds Firebase-config bevatten en gebruikers zich op de `vlotrit_users`-pushgroep kunnen abonneren.

Daarna stuurt GitHub bij iedere wijziging van `bericht.txt` een FCM-bericht. Zonder bovenstaande Firebase-configuratie blijft alleen de periodieke synchronisatie actief. Bewaar de serviceaccountsleutel uitsluitend in GitHub Secrets en deel die nooit in een issue, commit of chat.

Volg [FIREBASE_SETUP.md](FIREBASE_SETUP.md) voor de concrete Firebase Console-, PowerShell- en GitHub-instellingen.
