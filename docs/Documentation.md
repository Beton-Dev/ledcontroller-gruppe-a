## 1. Sprint
### Planning
- Gruppen: Gruppe 1 (@s57532, @s57081-DominikSuppan, @Beton-Dev), Gruppe 2 (@s57846, @wilschermarco)
- 3 Issues erstellt, in den Gruppen abgeschätzt, je Sprint ein Milestone, Issues verlinkt
- Abhängigkeit: 1.3 braucht getLight(id) aus 1.1
### Implementation
 #### Tasks Story 1.1
- [x] `getLight(int id)` in ApiService, gemeinsamer Code in `sendGetRequest()`
- [x] PR erstellen, Review durch anderes Paar
 #### Tasks Story 1.2
- [x] Test mit gemocktem ApiService (test-first), `getGroupLeds()` in LedController
- [x] PR erstellen, Review durch anderes Paar
 #### Tasks Story 1.3
- [x] Main um groupstatus (über `getGroupLeds()`) und status (ID abfragen, `getLight(id)`) erweitert
- [x] PR erstellen, Review durch anderes Paar
### Dailys
#### 1. Daily
- 1.1 (Dominik, Martin & Paul): Test mit Fake-Connection rot. Blocker: Endpoint für einzelne LED unklar
- 1.2 (Sebastian & Marco): Test rot, dann `getGroupLeds()` grün (3/3). Offen: Annahmen Gruppe "A", Rückgabe JSONObject
- Abhängigkeiten: 1.1 und 1.2 in getrennten Dateien, 1.1 vor 1.3 mergen
#### 2. Daily
- 1.1 und 1.2: reviewt und gemergt
- 1.3 (Dominik, Martin & Paul): auf main rebased, groupstatus und status umgesetzt. Heute: Tests für die Ausgabe, PR. Offen: ungültige oder nicht-numerische ID
- Abhängigkeiten: keine
### Retro
Was lief gut
- Test-First (rot → grün), Tests mit gemocktem ApiService ohne echte API-Calls
- Getrennte Dateien und klare Merge-Reihenfolge, kaum Konflikte
- Schnelle Reviews, keine Duplikation dank sendGetRequest()

Was lief nicht so gut
- Zuständigkeiten unklar, ein Paar arbeitete zuerst an der falschen Story
- Endpoint für einzelne LED fehlte in der Angabe, Group-Key lange offen
- Lokales Setup uneinheitlich (mvn/Java nicht im PATH), Logik in Main schwer testbar
- Sprint-Plan im docs-Ordner kam spät, Verantwortung unklar
## 2. Sprint
### Planning
- 5 Issues erstellt, abgeschätzt und mit Milestone 2 verlinkt
- Issue 1 zuerst, alle anderen hängen davon ab, Issue 3 hängt zusätzlich von Issue 2 ab
### Implementation
#### Tasks Story 2.1
- [x] setLight(id, color, state) über gemeinsame request()-Methode, Key aus LED_GROUP_KEY
- [x] End-to-End-Test: eigene LED (Gruppe A) setzen und Status abfragen
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.2
- [x] turnOffAllLeds(): Gruppen-LEDs per getGroupLeds() ermitteln, jede mit setLight(id, color, false) ausschalten
- [x] Tests mit gemocktem ApiService, End-to-End-Test, ManualTurnOnAllLedsTest
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.3
- [x] spinningLed(color, turns), Wartezeit in pause() gekapselt, damit Tests nicht warten
- [x] Tests mit gemocktem ApiService, End-to-End-Test
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.4
- [x] Main um spinningled erweitert, ungültige Eingaben, Serverfehler und Unterbrechung beenden das Programm nicht
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.5
- [x] setLed(id, color) im LedController (setzt Farbe, schaltet ein), Main um setled erweitert
- [x] PR erstellen, Review durch anderes Paar
### Dailys
#### 1. Daily
- 2.1 (Dominik, Martin & Paul): setLight (PUT, JSON-Body) mit E2E-Test gemergt, Fix: Group-Key zusätzlich aus .env. Heute: Fix mergen, 2.5 starten
- 2.2 (Sebastian & Marco): Test rot, dann turnOffAllLeds() grün. Entscheidung: kein statisches ID-Array, sondern getGroupLeds(). Live getestet (LED 1–8), E2E- und manueller Test nur mit -De2e / -Dmanual. Heute: PR, dann 2.3
- 2.3 (Sebastian & Marco): Heute: Test-First, Reihenfolge der setLight-Aufrufe prüfen. Offen: 1 s Wartezeit im Test umgehen
- Abhängigkeiten: 2.3 braucht 2.2, 2.4 braucht 2.3, Live-Tests brauchen den .env-Fix
#### 2. Daily
- 2.1 inkl. .env-Fix gemergt, 2.5 (setled) reviewt und gemergt
- 2.2: PR offen, heute Review und Merge
- 2.3: spinningLed grün, pause() gekapselt, live getestet. Durch Abnahmegespräch verzögert. Problem: .env enthielt kurz den Key von Gruppe G (403), behoben
- 2.4: wartet auf 2.3 (Blocker)
- Abhängigkeiten: Merge-Reihenfolge 2.2 → 2.3 → 2.4, 2.4 ist kritischer Pfad
### Retro
Was lief gut
- Alle Stories 2.1–2.5 umgesetzt, reviewt und gemergt
- request()-Methode: setLight war nur eine Zeile, keine Duplikation
- Group-Key aus .env, nicht im öffentlichen Repo
- Unit-Tests mit Mock, echte API-Calls nur im E2E-Test
 
Was lief nicht so gut
- Zusatz-Fix nötig: Main startete in IntelliJ nicht (Maven nicht eingebunden, Key nur als Umgebungsvariable)
- Endpoint zum Setzen fehlte in der Angabe, E2E-Test wurde in IntelliJ ohne -De2e=true übersprungen
- 2.2 und 2.5 änderten dieselben Dateien, Merge-Konflikt
- Setup erst durch README-Abschnitt vereinheitlicht, 2.3 durch Abnahmegespräch verzögert
## 3. Sprint
### Planning
- 3 Issues erstellt, abgeschätzt und mit Milestone 3 verlinkt
- Issue 1 (Secrets) zuerst, betrifft das Auslesen des Group-Keys in ApiServiceImpl
- Issue 1 und 2 parallel, Issue 3 hängt von Issue 2 ab
### Implementation
#### Tasks Story 3.1
- [x] secret.txt in .gitignore, Datei neben README.md mit Gruppenschlüssel in einer Zeile
- [x] Schlüssel aus secret.txt lesen (GroupKey), bei Schreibzugriffen im Header X-LED-Group-Key senden
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 3.2
- [x] spinningWheel(steps): Gruppen-LEDs rücken jede Sekunde einen Platz im Uhrzeigersinn weiter
- [x] Tests mit gemocktem ApiService (Beispiel rot-grün-gelb, fremde Gruppe unberührt)
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 3.3
- [x] Main um spinningwheel erweitert, Logik in spinningWheelCommand() ausgelagert, Fehler beenden das Programm nicht
- [x] MainTest: 4 Tests mit gemocktem LedController
- [x] PR erstellen, Review durch anderes Paar
### Dailys
#### 1. Daily
- 3.1 (Dominik, Martin & Paul): secret.txt fehlt in .gitignore. Heute: Eintrag zuerst mergen, dann Key aus Datei lesen (test-first). Offen: Git-Historie auf Key prüfen
- 3.2 (Dominik, Martin & Paul): Heute: Branch, Test rot, Signatur spinningWheel(steps) mit 3.3 abstimmen
- 3.3 (Sebastian & Marco): spinningled aus 2.4 als Vorlage analysiert. Blocker: spinningWheel() fehlt noch
- Abhängigkeiten: 3.3 braucht 3.2, .gitignore-Eintrag vor dem Anlegen von secret.txt (Fork öffentlich)
#### 2. Daily
- 3.1: gemergt. Offen: .env steht nicht mehr in der .gitignore, lokale .env-Dateien mit Key löschen
- 3.2: spinningWheel(steps) test-first, gemergt
- 3.3: auf main inkl. 3.2, Tests rot (Abfrage, Ausgabe, ungültige Eingabe, Serverfehler). Heute: implementieren, live testen, PR
- Abhängigkeiten: keine mehr
### Retro
Was lief gut
- Test-First weiter konsequent, erstmals Tests für Main (Logik in spinningWheelCommand(), gemockter LedController)
- Unit-Tests ohne echte API-Calls, Key in secret.txt und nie in der Git-History
- Signatur spinningWheel(int steps) klar definiert, Ausgaben laut Angabe live am Beamer geprüft
- Lichtershows (Flagge, Ping-Pong, Knight Rider) zeigten stabile Grundfunktionen

Was lief nicht so gut
- 3.3 bis zum Merge von 3.2 blockiert, Status von 3.2 fälschlich als gemergt gemeldet
- .env aus der .gitignore entfernt, lokaler Key wäre mit git add . im öffentlichen Fork gelandet
- Ältere Main-Commands (1.3, 2.4, 2.5) weiterhin ohne Tests, Docs hinkten hinterher
## 4. Sprint
### Planning
- 3 Issues erstellt, in den Gruppen abgeschätzt, die Issues zum Milestone 4 verlinkt
- Issue 1 (Uhrzeit) und Issue 2 (Löschen) können parallel umgesetzt werden, Issue 3 hängt von 1 und 2 ab
### Implementation
#### Tasks Story 4.1
- [x] LedController um showTime(LocalDateTime) erweitert
- [x] Uhrzeit als Parameter für deterministische Tests, LedControllerClockTest 6 Tests
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 4.2
- [x] ApiService um deleteLight(id) erweitern, DELETE-Aufruf über die gemeinsame request()-Methode
- [x] Group-Key bei jedem Schreibzugriff (PUT und DELETE) mitsenden, leere Antworten (204) abfangen
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 4.3
- [x] Main um clock erweitern, zeigt die aktuelle Uhrzeit auf den Gruppen-LEDs und aktualisiert sie alle 5 Sekunden (Enter beendet)
- [x] Main um delete erweitern, fragt die LED-ID ab und löscht die LED über deleteLed(id)
- [x] PR erstellen, Review durch anderes Paar
### Dailys
#### 1. Daily
- 4.1 - (Sebastian & Marco): Uhrzeit als Parameter, Tests mit gemocktem ApiService (test-first) für Positionen, Rundung und Farbmischung, danach Implementierung
- 4.2 - (Dominik, Martin & Paul): DELETE-API-Call im ApiService, Endpoint und Antwort des DELETE-Calls klären 
- 4.3 - (Dominik, Martin & Paul): wartet auf 4.1 und 4.2, Blocker: clock braucht 4.1
- Abhängigkeiten: 4.1 und 4.2 laufen parallel, 4.3 erst nach Merge beider Stories
#### 2. Daily
- 4.1 (Sebastian & Marco): showTime test-first fertig, live getestet, 401 durch Key-Erneuerung behoben, heute PR, keine Blocker
- 4.2 (Dominik, Martin & Paul): DELETE-Call test-first fertig, heute PR, keine Blocker
- 4.3 (Dominik, Martin & Paul): clock- und delete-Command, wartet auf Merge von 4.1 und 4.2
- Abhängigkeiten: keine
### Retro
Was lief gut
- Test-First durchgehend, Uhrzeit als Parameter macht Tests deterministisch
- 4.1/4.2 parallel, 4.3 direkt darauf aufgebaut, clock live geprüft (5s-Takt stimmt)
- Uhr rechnet mit der aktuellen LED-Anzahl, auch bei Änderungen zwischen zwei Updates
- Code-Review über alle Epics, Absturz bei 0 LEDs gefunden und test-first behoben
 
Was lief nicht so gut
- Key mehrfach ungültig bzw. fremde Keys in secret.txt, Live-Tests blockiert, bis "geheimer" Key herausgefunden wurde
- delete ist endgültig, ohne Rückfrage im Command, die API hat keine Route zum Wiederherstellen
- E2E-Test hart auf LED 1, 5s-Intervall von clock ohne Unit-Test
- Exception bei clock command wenn keine LEDs vorhanden sind
