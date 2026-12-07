# VLOTRIT Android

## Automatische Android-releases

De GitHub Actions-workflow bouwt bij wijzigingen aan de app een release voor `versionName` uit `app/build.gradle.kts`. Voor een nieuwe release moet `versionCode` ook met minimaal 1 worden verhoogd. De APK wordt steeds als `Vlotrit.apk` aan de GitHub-release toegevoegd; bestaande tags worden overgeslagen.

Eenmalig vereist: voeg de bestaande APK-ondertekeningssleutel als Actions-secret `VLOTRIT_KEYSTORE_BASE64` toe via **Settings → Secrets and variables → Actions**. De waarde is de Base64-tekst van de bestaande `debug.keystore`. Zonder dezelfde sleutel kan Android de app niet als update installeren. De workflow stopt als de sleutel ontbreekt.

Na het bijwerken van versiecode en bronbestanden push je naar `main`; GitHub bouwt en publiceert de release automatisch.

## Bericht aan VLOTRIT-gebruikers

Pas `bericht.txt` op de branch `main` aan. Gebruik taalblokken zoals `[nl]`, `[en]`, `[de]` en `[fr]`, elk gevolgd door het bericht op de volgende regels. De app toont de gekozen taal en valt terug op Engels als die ontbreekt. Info haalt de tekst op wanneer gebruikers de pagina openen en ververst zolang die openstaat. Dit tekstbericht maakt nooit een melding. Meldingen komen uitsluitend uit `announcement.json` en worden volgens de bestaande periodieke synchronisatie gecontroleerd; Android kan die controle uitstellen.

## Geluidseffecten aanpassen

Vervang of voeg MP3-bestanden toe in `sounds/` op de branch `main`. Gebruik deze vaste bestandsnamen: `trip_start.mp3`, `trip_stop.mp3`, `workday_start.mp3`, `workday_stop.mp3`, `fuel_saved.mp3`, `charge_saved.mp3`, `horn.mp3`, `fanfare.mp3` en `easter_egg.mp3`. De app haalt het bestand bij het afspelen rechtstreeks op van GitHub en bewaart de laatste versie lokaal voor offline gebruik. Een nieuw bestand wordt bij een volgend geluidseffect gebruikt. Houd bestanden kort en klein (maximaal 1,5 MB).

