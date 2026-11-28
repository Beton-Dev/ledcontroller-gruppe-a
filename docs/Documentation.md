## 1. Sprint
### Planning

  Gruppen erstellt: Gruppe 1 (@s57532, @s57081-DominikSuppan, @Beton-Dev), Gruppe 2 (@s57846, @wilschermarco)

  3 Issues erstellt, in den Gruppen abgeschätzt, für jeden Sprint einen Milestone erstellt und die Issues verlinkt
		
### Implementation
 #### Tasks Story 1.1
- [x] `getLight(int id)` in ApiService
- [x] ApiService refactored um beides auf einem endpoint legeen 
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

### Dailys
  
### Retro
    
## 3. Sprint
### Planning
    
### Implementation
    
### Retro

### Dailys
  
