# VLOTRIT geluidseffecten

Plaats hier MP3-bestanden met deze namen. De app haalt elk geluid rechtstreeks op van de `main`-branch wanneer het effect wordt afgespeeld. Als er geen bestand is, gebruikt VLOTRIT een korte ingebouwde toon.

- `trip_start.mp3` — rit starten
- `trip_stop.mp3` — rit stoppen
- `workday_start.mp3` — werkdag starten
- `workday_stop.mp3` — werkdag stoppen
- `fuel_saved.mp3` — tankbeurt opslaan
- `charge_saved.mp3` — laadbeurt opslaan
- `horn.mp3` — toetergeluid
- `fanfare.mp3` — aankomstfanfare
- `easter_egg.mp3` — overige verrassingseffecten
- `route_ready.mp3` — routeberekening klaar
- `favorite_saved.mp3` — routefavoriet opgeslagen
- `vehicle_saved.mp3` — voertuigprofiel opgeslagen
- `reminder_saved.mp3` — onderhoudsherinnering opgeslagen
- `receipt_shared.mp3` — ritbon gedeeld
- `export_ready.mp3` — CSV-, PDF- of rittenexport gestart
- `medal_unlocked.mp3` — een nieuwe medaille verdiend
- `planner_opened.mp3` — planner geopend
- `route_favorite_selected.mp3` — opgeslagen routefavoriet gekozen
- `destination_reached.mp3` — rit beëindigd / bestemming bereikt
- `station_selected.mp3` — tankstation gekozen
- `charger_selected.mp3` — laadstation gekozen
- `reminder_soon.mp3` — onderhoudsherinnering komt eraan
- `report_ready.mp3` — maandgrafiek of kostenoverzicht klaar
- `trips_imported.mp3` — ritten geïmporteerd
- `odometer_updated.mp3` — kilometerstand aangepast
- `workday_saved.mp3` — zakelijke werkdag opgeslagen
- `button_click.mp3` — kort, zacht tikgeluid voor knoppen

Vervang een bestand door een nieuw MP3-bestand met exact dezelfde naam en commit dit naar `main`. De app controleert GitHub wanneer dat effect wordt afgespeeld; een opgehaalde versie wordt ook lokaal bewaard voor offline gebruik. Bestanden moeten korter zijn dan 1,5 MB. Begin bij voorkeur met korte geluiden van minder dan twee seconden en gebruik geen muziek of audio waar je geen gebruiksrecht voor hebt.

De effecten worden bij de betreffende actie afgespeeld. Als een nieuw MP3-bestand nog niet op GitHub staat, gebruikt de app een ingebouwde korte toon. `button_click.mp3` wordt alleen afgespeeld bij duidelijke hoofdacties en navigatieknoppen; invoervelden en scrollbewegingen maken geen geluid.



