# FrameShift Command: Routenplaner und Flottenträger

Der **Routenplaner** folgt einer Neutronen- oder Flottenträger-Route, die du auf [Spansh](https://spansh.co.uk)
geplottet hast, Stopp für Stopp, während du ankommst. Die Seite **Flottenträger** zeigt deinen eigenen Träger: wo er
ist, seinen nächsten Sprung und seine Dienste, mit einem Countdown-Fenster, das über dem Spiel bleibt. Beides
funktioniert offline, aus dem Spieljournal.

---

## Routenplaner

Öffne im Menü **Navigation** (unter **EINSÄTZE**). Die Seite trägt die Überschrift **Routenplaner**. FrameShift
Command plottet selbst keine Routen und plottet nie eine im Spiel: Es importiert eine fertige Route von Spansh und
verfolgt sie.

### Eine Route von Spansh holen

1. Plotte auf spansh.co.uk eine Route mit dem **Neutron Plotter** oder dem Planer **Fleet Carrier**.
2. Lade die fertige Route als **JSON** herunter. Das ist das Format, das du nehmen solltest.

Eine CSV-Datei funktioniert in FrameShift Command auch, aber nur mit englischen Spaltenüberschriften, und sie enthält
keine Systemadressen. Ohne die kann Elite Intel keine Route fliegen; eine aus CSV importierte Route lässt sich hier
also verfolgen, aber nicht per Stimme fliegen. Routen aus dem Galaxy Plotter und Listen von Himmelskörpern für die
Erkundung werden abgelehnt: Nutze einen Export aus dem Neutron Plotter oder dem Fleet Carrier-Planer.

### Importieren

1. Klicke auf **Spansh-Datei importieren** und wähle die Datei. Sie wird auf deinem Computer gelesen; nichts geht
   online. Die Datei darf bis zu 2 MB groß sein, mit 2 bis 2.000 Systemen.
2. Die Vorschau **Route importieren** zeigt die Zahl der Stopps, Start und Ende und ob es sich um
   **Flottenträger-Sprünge** oder **Schiffswegpunkte** handelt. Prüfe die Liste **Routenstopps**.
3. Ändere auf Wunsch den **Routenname**. Er beginnt als Dateiname.
4. Öffne **Dateidetails**, um Warnungen zu lesen, zum Beispiel dass eine CSV-Datei keine Systemadressen hat oder dass
   die Datei keine Tritiumschätzungen enthält.
5. Klicke auf **Speichern & verfolgen**, um ihr jetzt zu folgen, oder auf **Für später speichern**, um die Route zu
   behalten, der du gerade folgst. **Import abbrechen** verwirft sie.

![Routenplaner verfolgt eine Flottenträger-Route](images/fsc-guide-route-planner.png)

### Gespeicherte Routen

Die Liste **Gespeicherte Routen** behält bis zu 20 Routen (sie zeigt **N / 20**), jede markiert als
**Wird verfolgt**, **Pausiert**, **Abgeschlossen** oder **Gespeichert**. Klicke auf eine Route, um sie anzusehen. Das
ändert nicht die Route, der du folgst: **Verfolgte Route anzeigen** bringt dich zu ihr zurück. Um der angesehenen Route
zu folgen, klicke auf **Route verfolgen** (oder **Route fortsetzen**, wenn sie pausiert ist, **Route neu starten**,
wenn sie fertig ist).

Unter **Routenaktionen** kannst du eine Route **Umbenennen**, als Datei **Exportieren** oder **Löschen**. Die Route,
die du gerade verfolgst, kannst du nicht löschen.

### Einer Route folgen

Der Tracker zeigt das **NÄCHSTE SYSTEM** in großer Schrift, wie viele Stopps du erreicht hast und die verbleibenden
Lichtjahre. Der Fortschritt rückt jedes Mal von selbst weiter, wenn du im nächsten System ankommst.

- **Nächstes System kopieren** legt den Namen des nächsten Systems in die Zwischenablage, bereit zum Einfügen in die
  Galaxiekarte. Jede Zeile in **Routenstopps** hat ihren eigenen Kopierknopf.
- **Pause** hält die Verfolgung an. Die Route behält ihre Position.
- **Als erreicht markieren** zählt den nächsten Stopp als erreicht. Nutze das nur, wenn eine Ankunft verpasst wurde.
- Unter **Routenaktionen** während der Verfolgung: **Vorheriger Stopp** geht einen Stopp zurück, und
  **Nächsten Stopp korrigieren** mit **Nächsten Stopp festlegen** setzt dich auf einen beliebigen Stopp der Liste.

Eine Route ist an das Schiff oder den Träger gebunden, für das bzw. den sie geplant wurde. Wechselst du, sagt die
Seite das: Wechsle zurück, um die Verfolgung fortzusetzen. Neutronenrouten listen Wegpunkte, nicht jeden Sprung, und
die Tritiumwerte in einer Trägerroute sind die Schätzungen aus der Datei, nicht dein Tank.

### Navigations-HUD (nur Windows)

Der Zahnrad-Knopf neben **Spansh-Datei importieren** öffnet die Einstellungen des **Navigations-HUD**. Das
Navigations-HUD ist ein kleines Fenster, das über dem Spiel bleibt und das nächste System und deinen Fortschritt
zeigt. Es funktioniert nur unter Windows. Unter Linux sind seine Bedienelemente ausgegraut.

- **HUD anzeigen** schaltet es ein. **Position und Größe sperren** und **Durchklicken** lassen deine Maus zum Spiel
  durch. **HUD wiederherstellen / entsperren** holt es in die Bildschirmmitte zurück, wenn du es verloren hast.
- **Modus**: **Minimal navigation**, **Neutron / ship navigation** (zusätzlich Boost, FSA-Zustand, Tank- und
  Neutronenstopps) oder **Fleet Carrier navigation** (zusätzlich Abflug-Countdown und Tritiumschätzung).
- Schieberegler stellen Deckkraft, Skalierung, Schriftgröße und Fenstergröße ein.
- **Optionale globale Tastenkürzel**: Schalte **Globale Tastenkürzel aktivieren** ein, um es mit Strg+Alt+N aus- und
  einzublenden und das nächste System mit Strg+Alt+C zu kopieren. Du kannst andere Strg+Alt-Tasten wählen.

Spiele im randlosen Modus oder im Fenstermodus: Exklusives Vollbild kann es verdecken.

---

## Flottenträger

Die Seite **Flottenträger** zeigt den Träger, der dir gehört, so wie das Spieljournal ihn zuletzt verzeichnet hat.
Steht dort **Kein eigener Flottenträger erfasst**, öffne im Spiel einmal die Trägerverwaltung. Staffelträger und
Träger, an denen du nur angedockt hast, werden nicht gezeigt.

- **Übersicht**: Name, Rufzeichen und Standort des Trägers, der **Geplante Sprung** mit Live-Countdown und
  **Ziel kopieren**, dann **Tritium**, **Freie Kapazität**, **Andockzugang** und die wichtigsten Dienste.
- **Dienstleistungen**: jeder Trägerdienst, jeweils **Aktiv**, **Ausgesetzt** oder **Nicht installiert**.
- **Sprungverlauf**: deine letzten 50 Sprünge, jeweils **Angefordert**, **Abgebrochen** oder **Bestätigt**.

Alles hier ist der zuletzt erfasste Zustand. Der Countdown läuft weiter, wenn das Spiel geschlossen wird, aber ein
Countdown auf null heißt nicht, dass der Träger gesprungen ist: Die Seite wartet darauf, dass das Spiel den Sprung
meldet. Änderungen, die du vorgenommen hast, während FrameShift Command nicht lief, erscheinen, sobald das Spiel sie
schreibt, zum Beispiel wenn du die Trägerverwaltung das nächste Mal öffnest.

### Das Sprung-Countdown-Overlay

Setze unten auf der Seite den Haken bei **Sprung-Overlay anzeigen**. Ein kleines Fenster zeigt **SPRUNG IN** mit dem
Countdown, das Ziel und die Abflugzeit. Es bleibt im Vordergrund, ob das Spiel läuft oder nicht. Es funktioniert
unter Windows und Linux, auch wenn der Hinweis auf der Seite nur Windows nennt.

![Sprung-Countdown-Overlay des Trägers über dem Spiel](images/fsc-guide-carrier-overlay.png)

Zieh an seiner Kopfzeile, um es zu verschieben. Klicke auf der Seite auf **Overlay-Einstellungen** für:

- **Position sperren** und **Zum Spiel durchklicken** (die Knöpfe des Overlays funktionieren nicht, solange das an
  ist).
- **Dienstleistungen anzeigen**: fügt Kacheln für Reparatur, Auftanken, Aufmunitionieren und Markt hinzu.
- **Breite**, **Textgröße** und **Hintergrund-Deckkraft**.
- **Oben rechts** / **Unten rechts**: rastet es in dieser Ecke seines Bildschirms ein.
- **Overlay entsperren und zentrieren**: holt es zurück, wenn es verloren oder gesperrt ist.

Das × auf dem Overlay blendet es aus. Spiele im randlosen Modus oder im Fenstermodus: Exklusives Vollbild kann es
verdecken.

---

## Mit Elite Intel

Elite Intel listet die Träger- und Neutronenrouten, die du im Routenplaner gespeichert hast, und fliegt die, die du
wählst, während FrameShift Command sie verfolgt. Siehe [Gespeicherte Routen](FrameShift-Saved-Routes).
