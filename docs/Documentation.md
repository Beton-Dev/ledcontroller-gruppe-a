## 1. Sprint
### Planning

  Gruppen erstellt: Gruppe 1 (@s57532, @s57081-DominikSuppan, @Beton-Dev), Gruppe 2 (@s57846, @wilschermarco)

  3 Issues erstellt, in den Gruppen abgeschätzt, für jeden Sprint einen Milestone erstellt und die Issues verlinkt
		
### Implementation
 #### Tasks Story 1.1
- [x] `getLight(int id)` in ApiService
- [x] ApiService refactored um beides auf einem Endpoint legen 
- [x] PR erstellen, Review durch anderes Paar
 #### Tasks Story 1.2
- [x] Test mit gemocktem ApiService (test-first)
- [x] `getGroupLeds()` in LedController/LedControllerImpl
- [x] PR erstellen, Review durch anderes Paar
 #### Tasks Story 1.3
- [x] Main um groupstatus erweitern, zeigt den Status aller Gruppen-LEDs über getGroupLeds()
- [x] Main um status erweitern, fragt die LED-ID ab und zeigt den Status dieser LED über getLight(id)
- [x] PR erstellen, Review durch anderes Paar

### Dailys
#### 1. Daily

Story 1.1 - (Dominik, Martin & Paul)
- Erledigt: Test für getLight(id) mit Fake-Connection, rot
- Heute: getLight(id) implementieren, gemeinsamen Code in sendGetRequest() auslagern
- Blocker: Endpoint für einzelne LED unklar

Story 1.2 - (Sebastian & Marco)
- Erledigt: Test mit gemocktem ApiService (rot), dann getGroupLeds() implementiert, 3/3 grün
- Heute: Commit, Push, PR öffnen
- Blocker: keine
- Offen: Annahmen bestätigen (Gruppe "A", Rückgabe JSONObject)

Abhängigkeiten
- 1.1 und 1.2 betreffen verschiedene Dateien, kaum Konfliktgefahr
- 1.3 braucht getLight(id), deshalb 1.1 zuerst mergen
#### 2. Daily

Story 1.1 - (Dominik, Martin & Paul)
- Erledigt: getLight(id) und Refactoring, reviewt und gemergt
- Blocker: keine

Story 1.2 – (Sebastian & Marco)
- Erledigt: getGroupLeds() mit Mock-Tests, reviewt und gemergt
- Heute: 1.3 beim Testen unterstützen, Sprint-Plan aktualisieren
- Blocker: keine

Story 1.3 - (Dominik, Martin & Paul)
- Erledigt:
  - Auf den aktuellen main rebased, getLight(id) und getGroupLeds() sind jetzt verfügbar
  - groupstatus in Main nutzt getGroupLeds()
  - status in Main fragt die ID ab und nutzt getLight(id)
  - Ausgabe: LED 13 is currently on. Color: #fff.
- Heute: Tests für die Ausgabe-Formatierung mit gemocktem ApiService, danach PR öffnen
- Blocker: keine
- Offen: Verhalten bei ungültiger oder nicht-numerischer ID

Abhängigkeiten
- keine
### Retro
Was lief gut
- Test-First umgesetzt: erst Test (rot), dann Implementierung (grün)
- Tests mit gemocktem ApiService, keine echten API-Calls
- Stories betrafen getrennte Dateien, kaum Merge-Konflikte
- Merge-Reihenfolge (1.1 und 1.2 vor 1.3) hat funktioniert, 1.3 war schnell nicht mehr blockiert
- Reviews durch das jeweils andere Paar haben gut geklappt
- Gemeinsamer Code in sendGetRequest(), keine Duplikation

Was lief nicht so gut
- Zuständigkeiten unklar: Ein Paar hat zuerst an der falschen Story gearbeitet, dadurch ging Zeit verloren
- Endpoint für eine einzelne LED stand nicht in der Angabe, das zu klären kostete Zeit
- Der Group-Key stand lange auf "Todo"
- Lokales Setup uneinheitlich: mvn/Java nicht im PATH, Tests nur über IntelliJ
- Logik in Main (Ausgabe, Eingabe der ID) ist schwer testbar
- Sprint-Plan im docs-Ordner kam spät, und anfangs war unklar, wer ihn anlegt
    
## 2. Sprint
### Planning
  5 Issues erstellt, in den Gruppen abgeschätzt, die Issues zum Milestone 2 verlinkt
  Issue 1 muss als erstes erledigt werden, alle anderen Issues hängen davon ab, Issue 3 hängt von 1 und 2 ab

### Implementation
#### Tasks Story 2.1
- [x] ApiService um setLight(id, color, state) erweitern, Aufruf über die gemeinsame request()-Methode, Key aus LED_GROUP_KEY
- [x] End-to-End-Test hinzufügen, der eine eigene LED (Gruppe A) setzt und danach ihren Status abfragt
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.2
- [x] LedController um turnOffAllLeds() erweitert: ermittelt die Gruppen-LEDs per API (getGroupLeds) und schaltet jede mit setLight(id, color, false) aus Tests mit gemocktem ApiService (keine echten API-Calls)
- [x] Tests mit gemocktem ApiService, End-to-End-Test für turnOffAllLeds, ManualTurnOnAllLedsTest (schaltet alle Gruppen-LEDs ein und wieder aus)
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.3
- [x] LedController um spinningLed(color, turns) erweitert, Wartezeit (Thread.sleep) in pause() gekapselt, damit Tests nicht warten
- [x] Tests mit gemocktem ApiService, End-to-End-Test für das Lauflicht
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.4
- [x] Main um den Befehl spinningled erweitert
- [x] Ungültige Rundenzahl, Serverfehler und Unterbrechung beenden das Programm nicht
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 2.5
- [x] LedController um setLed(id, color) erweitern, setzt die Farbe und schaltet die LED automatisch ein 
- [x] Main um setled erweitern, fragt LED-ID und Farbe ab und zeigt danach den Status der LED
- [x] PR erstellen, Review durch anderes Paar

### Dailys
#### 1. Daily
Story 2.1 - (Dominik, Martin & Paul)
- Erledigt: setLight(id, color, state) in ApiService (PUT, JSON-Body), End-to-End-Test, reviewt und gemergt
- Erledigt: Fix-Branch fix-group-key-from-env-file, Group-Key wird zusätzlich aus .env gelesen
- Heute: PR für den Fix mergen, Story 2.5 (setled-Command) starten
- Blocker: keine
 
Story 2.2 - (Sebastian & Marco)
- Erledigt: Test mit gemocktem ApiService (rot), dann turnOffAllLeds() implementiert, grün
- Entscheidung: kein statisches ID-Array, Gruppen-LEDs werden per API über getGroupLeds() ermittelt
- Erledigt:
	- live am echten Server getestet, alle 8 Gruppen-LEDs (ID 1-8) ein- und wieder ausgeschaltet
	- End-to-End-Test für turnOffAllLeds und manueller Einschalt-Test (nur mit -De2e / -Dmanual)
- Heute: PR öffnen, Review durch anderes Paar, danach Story 2.3 (Lauflicht) starten
- Blocker: keine
 
Story 2.3 - (Sebastian & Marco)
- Erledigt: -
- Heute: Test mit gemocktem ApiService (test-first), Reihenfolge der setLight-Aufrufe prüfen
- Offen: Wartezeit (1s) im Test umgehen, damit der Test nicht wirklich wartet
 
Abhängigkeiten
- 2.3 nutzt turnOffAllLeds() aus 2.2, deshalb 2.2 zuerst mergen
- Tests gegen den echten Server brauchen den .env-Fix in main (sonst Key als Umgebungsvariable setzen)
- 2.4 (spinningled) braucht 2.3
#### 2. Daily
Story 2.1 - (Dominik, Martin & Paul)
- Erledigt: setLight(id, color, state) reviewt und gemergt, .env-Fix für den Group-Key gemergt
- Blocker: keine
 
Story 2.2 - (Sebastian & Marco)
- Erledigt: turnOffAllLeds() mit Mock-Tests und End-to-End-Test, live getestet (LED 1-8), PR offen
- Heute: Review durch anderes Paar, mergen
- Blocker: keine
 
Story 2.3 - (Sebastian & Marco)
- Erledigt:
	- Test mit gemocktem ApiService (rot), dann spinningLed(color, turns) implementiert, grün
	- Wartezeit in pause() gekapselt, Tests warten nicht wirklich
	- End-to-End-Test, Lauflicht live am Beamer getestet (grün über LED 1-8, danach alle aus)
- Verzögerung: durch Abnahmegespräch aufgehalten, dadurch später fertig als geplant
- Heute: PR öffnen, nach Merge von 2.2 auf main rebasen
- Blocker: keine
- Problem gestern: .env enthielt kurzzeitig den Key von Gruppe G, dadurch 403 bei allen Gruppen-LEDs, wieder behoben
 
Story 2.4 - (Dominik, Martin & Paul)
- Verspätet: wartet auf spinningLed() aus 2.3
- Heute: nach Merge von 2.3 spinningled-Command in Main umsetzen (Farbe und Anzahl Umdrehungen abfragen)
- Blocker: 2.3 noch nicht gemergt
 
Story 2.5 - (Dominik, Martin & Paul)
- Erledigt: setled-Command in Main (LED-ID und Farbe abfragen, LED einschalten, Ausgabe: LED color set!), reviewt und gemergt
- Blocker: keine
 
Abhängigkeiten
- Merge-Reihenfolge: 2.2 → 2.3 → 2.4
- 2.4 ist der kritische Pfad, 2.2 und 2.3 heute zügig reviewen und mergen
### Retro
Was lief gut
- Story 2.1, 2.2, 2.3, 2.4 und 2.5 umgesetzt und nach Review gemergt
- Gemeinsame request()-Methode in ApiServiceImpl: setLight war nur eine Zeile, keine Duplikation
- Group-Key kommt aus der .env und steht nicht im öffentlichen Repo
- Unit-Tests weiterhin mit gemocktem ApiService, echte API-Calls nur im End-to-End-Test
- Spätere Stories (2.2, 2.5) konnten direkt auf setLight aus 2.1 aufbauen
- Reviews durch das jeweils andere Paar kamen schnell
 
Was lief nicht so gut
- Zusätzlicher Fix nötig: Main ließ sich in IntelliJ nicht starten (Maven-Projekt nicht eingebunden, Key nur als Umgebungsvariable)
- Endpoint zum Setzen einer LED stand nicht in der Angabe und musste angenommen werden
- End-to-End-Test lief anfangs nur mit Schalter (-De2e=true), dadurch wurde er in IntelliJ übersprungen
- Story 2.2 und 2.5 haben dieselben Dateien erweitert, dadurch ein Merge-Konflikt
- Lokales Setup weiterhin uneinheitlich, erst durch den Setup-Abschnitt im README geklärt
- Verzögerung von 2.3 durch Abnahmegespräch von Sebastian
## 3. Sprint
### Planning
3 Issues erstellt, in den Gruppen abgeschätzt, die Issues zum Milestone 3 verlinkt

Issue 1 (Secrets) zuerst erledigen, betrifft das Auslesen des Group-Keys im ApiServiceImpl

Issue 2 und Issue 1 können parallel umgesetzt werden, Issue 3 hängt von Issue 2 ab

### Implementation
#### Tasks Story 3.1
- [x] secret.txt in .gitignore ergänzen und neben der README.md mit dem Gruppenschlüssel in einer Zeile anlegen
- [x] Schlüssel im Java-Client aus secret.txt lesen (GroupKey) und bei Schreibzugriffen im Header X-LED-Group-Key senden
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 3.2
- [x] LedController um spinningWheel(steps) erweitern, alle Gruppen-LEDs rücken jede Sekunde um einen Platz im Uhrzeigersinn weiter
- [x] Tests mit gemocktem ApiService (Beispiel rot-grün-gelb, fremde Gruppe unberührt)
- [x] PR erstellen, Review durch anderes Paar
#### Tasks Story 3.3
- [x] Main um spinningwheel erweitert, Command-Logik in spinningWheelCommand() ausgelagert, ungültige Eingaben und Serverfehler werden ausgegeben und beenden das Programm nicht
- [x] MainTest: 4 Tests mit gemocktem LedController (keine echten API-Calls) um spinningwheel zu testen
- [x] PR erstellen, Review durch anderes Paar
### Dailys
#### 1. Daily
Story 3.1 - (Dominik, Martin & Paul)
- Erledigt: geprüft, secret.txt steht noch nicht in der .gitignore
- Heute: secret.txt in .gitignore eintragen und zuerst mergen, danach Key im ApiServiceImpl aus secret.txt lesen (test-first)
- Offen: git history prüfen, ob der Key schon einmal eingecheckt wurde
- Blocker: keine
 
Story 3.2 - (Dominik, Martin & Paul)
- Erledigt: -
- Heute: Branch anlegen, Test mit gemocktem ApiService (rot), Signatur spinningWheel(steps) mit Paar 3.3 abstimmen und pushen
- Blocker: keine
 
Story 3.3 - (Sebastian & Marco)
- Erledigt: Main und den spinningled-Command aus 2.4 als Vorlage analysiert
- Heute: warten auf 3.2, danach spinningwheel-Command test-first umsetzen
- Blocker: spinningWheel() aus 3.2 existiert noch nicht
 
Abhängigkeiten
- 3.3 braucht spinningWheel() aus 3.2, deshalb 3.2 zuerst pushen bzw. mergen
- secret.txt muss in der .gitignore stehen, bevor jemand die Datei anlegt (Fork ist öffentlich)
#### 2. Daily
Story 3.1 - (Dominik, Martin & Paul)
- Erledigt: secret.txt in .gitignore, Key wird aus secret.txt gelesen (GroupKey), reviewt und gemergt
- Offen: .env steht nicht mehr in der .gitignore, lokale .env-Dateien mit Key löschen
- Blocker: keine
 
Story 3.2 - (Dominik, Martin & Paul)
- Erledigt: spinningWheel(steps) mit gemocktem ApiService (test-first), reviewt und gemergt
- Blocker: keine
 
Story 3.3 - (Sebastian & Marco)
- Erledigt:
	- Branch auf aktuellem main (inkl. 3.2) angelegt, Main und spinningled-Command aus 2.4 als Vorlage analysiert
	- Tests mit gemocktem LedController geschrieben (rot): Abfrage der Schritte, Ausgabe laut Angabe, ungültige Eingabe, Serverfehler
- Heute: spinningwheel-Command in Main implementieren, Logik in eigene Methode auslagern, damit sie testbar ist
- Danach: live am Beamer testen, PR öffnen
- Blocker: keine
 
Abhängigkeiten
- keine mehr, 3.2 ist gemergt
### Retro
