# FrameShift Command: Dashboard

Das Dashboard ist die Schiffsinformationskonsole von FrameShift Command: dein Kommandant und dein Schiff, das System,
in dem du bist, die Station, an der du liegst, und was du bei diesem Besuch in diesem System gefunden hast. Es stammt
aus deinem Spieljournal und funktioniert deshalb offline.

![Dashboard von FrameShift Command](images/fsc-guide-dashboard.png)

---

## Die Felder

Fahre mit der Maus über einen Wert, um zu sehen, woher er stammt und von wann er ist. Ein Wert, den das Journal
FrameShift Command noch nicht mitgeteilt hat, steht als **Nicht verfügbar** oder unbekannt da; FrameShift Command
rät nicht.

### KOMMANDANT / SCHIFF

Dein Name, Rang, **Zugehörigkeit der Macht**, **Staffel**, **Kontostand** und **Lokaler Ruf**, dazu das Schiff, das
du fliegst, mit **Sprungreichweite**, **Frachtkapazität**, **Treibstoffkapazität**, **Rumpfintegrität**,
**Schildstärke**, **Rückkaufkosten** und **DPS (Burst)**. Eine mit **max.** markierte Sprungreichweite ist das
Maximum laut Spiel, kein Wert für deine aktuelle Beladung. **Aktuelle Ausstattung** öffnet das Schiff unter
[Schiffe und Konfigurationen](FrameShift-Guide-Ships-Builds).

### AKTUELLES SYSTEM

**Zugehörigkeit**, **Regierung**, **Sicherheit**, **Wirtschaft**, **Bevölkerung** und **Kontrollierende Fraktion**
des Systems, seine Koordinaten und wie viele Himmelskörper, Körper mit Ringen und Stationen du dort beobachtet hast.
Die Zahlen sind das, was dein Journal gesehen hat, keine vollständige Erfassung. Der Stern neben dem Namen markiert
das System als Favorit. **Systemdetails anzeigen** öffnet es in der [Systemsuche](FrameShift-Guide-System-Search).

Das Radarbild ist Dekoration, und die Grafik von System und Station ist eine Illustration, nicht der echte Ort.

### Das Stationsfeld

Sein Titel sagt, wo du bist: **ANGEDOCKT AN STATION**, **AKTUELLER ORT – NICHT ANGEDOCKT** oder
**AKTUELLER ORT – ZU FUSS**. Angedockt zeigt es Typ der Station, Entfernung vom Ankunftsstern, Fraktion,
**Landeplätze** und **Stationszustand**, dann die Kacheln **Stationsdienstleistungen**. Auch eine Station kannst du
mit dem Stern als Favorit markieren.

Die Kacheln zeigen die Dienste, die die Station aufgeführt hat. Eine leuchtende Kachel, die du anklicken kannst,
öffnet die passende Seite:

| Kachel | Öffnet |
|---|---|
| **Ausrüstung** | Die Modulsuche in der [Systemsuche](FrameShift-Guide-System-Search#den-nächsten-händler-für-ein-modul-finden) |
| **Werft** | [Schiffe und Konfigurationen](FrameShift-Guide-Ships-Builds) |
| **Warenmarkt** | [Handelswaren](FrameShift-Guide-Trade#handelswaren) |
| **Missionstafel** | [Missionen](FrameShift-Guide-Trade#missionen) |
| **Händler** | Materialhändler und Technologiehändler in der [Systemsuche](FrameShift-Guide-System-Search) |

FrameShift Command leitet die Dienste einer Station nie aus ihrem Typ ab. Hat das Journal keine Dienstliste, steht
dort **Keine bestätigte Dienstleistungsliste verfügbar.** Ist EDSM eingeschaltet (**Einstellungen → Anbieter und
Datenschutz → EDSM**), prüft es zusätzlich den Community-Bericht von EDSM zur Station und markiert diese Daten mit
**Von der Community gemeldet**. Journaldaten sind mit **Journal bestätigt** markiert.

### KI-SUCHE / ASSISTENT

Ein Feld für eine Frage, etwa „nächster Materialhändler“. Ein Druck auf den Pfeil öffnet die **KI-Suche** mit deiner
Frage schon eingetragen; abgeschickt wird sie erst, wenn du das tust. Sie braucht deinen eigenen OpenAI-Schlüssel und
deine Zustimmung. Bis dahin steht dort **Optional · in den Einstellungen konfigurieren**. Siehe
[KI-Suche](FrameShift-Guide-Settings#ki-suche).

### Routenknopf

Ist auf der Galaxiekarte eine Route geplottet, zeigt die Werkzeugleiste **Erkundungsroute · N Wegpunkte**. Der Knopf
öffnet die Route unter [Erkundung](FrameShift-Guide-Exploration).

---

## Entdeckungen im aktuellen System

Unten sammelt **Entdeckungen im aktuellen System**, was FrameShift Command bei diesem Besuch in diesem System bemerkt
hat, in drei Feldern:

- **Abbau:** Hotspots und unberührte Ringe. **Rohstoffabbau öffnen** führt zu
  [Rohstoffabbau](FrameShift-Guide-Mining-Combat).
- **HGE:** bestätigte und vorhergesagte High Grade Emissions. **HGE-Suche öffnen** führt zur
  [HGE-Suche](FrameShift-Guide-System-Search#hge-suche).
- **Exobiologie:** eine Übersichtskarte, wenn hier Leben möglich ist. **Erkundung öffnen** zeigt die Einzelheiten.

Markiere einen Eintrag als gelesen oder verwirf ihn. Das X oben in einem Feld leert dieses Feld für diesen Besuch.
Zieh am unteren Rand, um das Fenster höher oder niedriger zu machen; der Zurücksetzen-Knopf stellt wieder die
automatische Höhe ein.

---

## Ankunftsmeldungen

Wenn du in ein System springst, sagt dir FrameShift Command, was dort wissenswert ist:

| Meldung | Wann |
|---|---|
| **Hochwertige Emissionen bestätigt** | Dein Journal zeigt in diesem System eine HGE, die noch nicht abgelaufen ist. Die verbleibende Zeit wird angezeigt. |
| **Mögliche HGE-Materialien** | Fraktionszustand und Zugehörigkeit des Systems passen zu den Regeln für ein HGE-Material. Das ist eine Vorhersage, kein Signal. |
| **Abbau-Hotspot mit unberührten Reserven erkannt** / **Abbau-Hotspot erkannt** | Du hast hier einen Ring mit Hotspots kartiert, oder Spansh hat bei eingeschaltetem Spansh Berichte darüber für dieses System. |

Eine Meldung erscheint für ein paar Sekunden als kleine Karte. **Details öffnen** bringt dich an die richtige Stelle:
eine bestätigte HGE zu **Bestätigt im aktuellen System** in der HGE-Suche, eine vorhergesagte zu
**Kandidatensysteme finden** mit schon eingetragenem Material, eine Bergbaumeldung zu Rohstoffabbau. Mehrere
Ankünfte reihen sich ein. Jede Meldung landet außerdem in Entdeckungen im aktuellen System, sodass du sie später
lesen kannst.

Meldungen kommen nur aus dem laufenden Spiel. Sie erscheinen nicht für deine Journal-Historie, nicht in der
simulierten Wiedergabe und nicht für das System, in dem du beim Start von FrameShift Command bist: Du brauchst
zuerst einen Sprung.

Vorhergesagte HGEs hängen von Fraktionszuständen ab, die sich ändern, und Spansh-Berichte können veraltet sein.

### Popup-Einstellungen

Unter **Einstellungen → Benachrichtigungen und Overlay**:

- **Benachrichtigungsziel:** **Nur FrameShift Command** (Standard), **Nur Elite Dangerous-Spiel-Overlay**,
  **App und Spiel-Overlay** oder **Popup-Benachrichtigungen deaktiviert**. Mit ausgeschalteten Popups landen die
  Meldungen trotzdem in Entdeckungen im aktuellen System.
- **Popup-Dauer:** 3, 5 oder 10 Sekunden. **Einen Benachrichtigungston abspielen** fügt einen Ton hinzu.
- **Benachrichtigungskategorien:** Schalte **HGE** oder **Abbau** aus, um diese Meldungen ganz abzustellen.

Die Spiel-Overlay-Optionen zeigen die Karten über dem Spiel selbst. Sie gibt es **nur unter Windows**: Unter Linux
erscheinen Meldungen nur in FrameShift Command. Monitor, Position und Größe findest du unter
[Einstellungen](FrameShift-Guide-Settings#benachrichtigungen-und-overlay). FrameShift Command kann HGE- und
Bergbaumeldungen auch aussprechen, sobald du die [Sprachansagen](FrameShift-Guide-Settings#sprachansagen)
einschaltest.

---

## MATERIALIEN GESAMMELT

Sammelst du beim Spielen Materialien ein, erscheint oben im Dashboard die Meldung **MATERIALIEN GESAMMELT**. Sie
listet deine letzten Funde mit deinem Bestand im Verhältnis zum Limit und zeigt, wie viel **Platz frei** du noch
hast. Nach 30 Sekunden verschwindet sie, oder du schließt sie mit ihrem X.

---

## Anpassen

**Anpassen** in der Werkzeugleiste öffnet die Einstellungen des Dashboards. Mit **Fertig** schließt du sie.

- **Abstände:** **Kompakt** oder **Komfortabel**.
- **Nicht aufgeführte Stationsdienste anzeigen:** zeigt auch die Dienste, die eine Station nicht aufgeführt hat,
  ausgegraut und als **Nicht aufgeführt** markiert.
- **Layout speichern**, **Gespeichertes laden** und **Standard wiederherstellen** bewahren dein Dashboard-Layout auf
  und stellen es wieder her. Layouts liegen im Fensterspeicher der App, nicht in der Datenbank; eine
  Datenbanksicherung enthält sie also nicht.

---

## Mit Elite Intel

Sag *„Öffne das Dashboard in FrameShift“*, und Vega holt FrameShift Command auf diese Seite. Sind die Sprachansagen
an und ist **Über Elite Intel sprechen** an, spricht Vega die Ankunftsmeldungen mit der Stimme deines Schiffs.
Siehe [Sprachsteuerung](FrameShift-Voice-Control) und [FrameShift Command mit Elite Intel](FrameShift-Elite-Intel).
