# Firebase Cloud Messaging instellen voor VLOTRIT

De Android-client en GitHub Actions-workflow zijn voorbereid. Voor de eerste echte push is een Firebase-project onder het Google-account van de eigenaar nodig.

## 1. Maak het Firebase-project en registreer beide app-ID's

1. Open [Firebase Console](https://console.firebase.google.com/) en maak een project voor VLOTRIT.
2. Voeg twee Android-apps toe aan hetzelfde project:
   - GitHub APK: `nl.ritbon.app`
   - Play Store: `com.vlotrit`
3. Download voor elke app de eigen `google-services.json`.
4. Bewaar ze lokaal als `app/src/github/google-services.json` en `app/src/play/google-services.json`. `.gitignore` houdt ze uit de openbare repository.

## 2. Configureer GitHub Actions

Open de repository-instellingen op GitHub: **Settings → Secrets and variables → Actions**.

Voeg deze repository secrets toe:

- `FIREBASE_ANDROID_CONFIG_GITHUB_BASE64`: Base64-inhoud van de GitHub-appconfiguratie. In PowerShell:

  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes('C:\pad\naar\google-services.json')) | Set-Clipboard
  ```

- `FIREBASE_SERVICE_ACCOUNT_JSON`: de volledige JSON-sleutel van een afzonderlijk serviceaccount met alleen de rol **Firebase Cloud Messaging API Admin**.

Voeg onder **Variables** deze repository variable toe:

- `FIREBASE_PROJECT_ID`: de project-ID die Firebase toont in **Project settings → General**.

Schakel de Firebase Cloud Messaging API in voor het project. Plaats de serviceaccountsleutel nooit in `bericht.txt`, een commit, issue of gewone chat. De Play-configuratie blijft lokaal; gebruik die wanneer je zelf de Play AAB bouwt.

## 3. Publiceer de FCM-appversie

Na het toevoegen van Firebase-configuratie moet een nieuwe appversie worden gebouwd en gepubliceerd. Gebruikers moeten die versie installeren zodat hun app zich kan aanmelden bij het FCM-onderwerp `vlotrit_users`. Daarna stuurt GitHub bij elke commit die `bericht.txt` wijzigt een push naar dat onderwerp.

De Firebase Console-, Android-configuratie- en serviceaccountbestanden zijn project/accountgebonden. Ze kunnen daarom niet vooraf vanuit deze werkruimte worden aangemaakt.
