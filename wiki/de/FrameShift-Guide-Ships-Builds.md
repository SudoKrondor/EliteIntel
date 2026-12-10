# FrameShift Command: Schiffe und Builds

**Schiffe & Builds** in [FrameShift Command](FrameShift-Command) zeigt die Schiffe und eingelagerten Module, die dein
Spieljournal verzeichnet hat, und lässt dich Schiffs-Builds planen und speichern. Alles funktioniert offline und
ändert nichts im Spiel: Ein Build ist ein Plan, nicht dein Schiff.

Die Seite hat vier Reiter: **Meine Flotte**, **Eingelagerte Module**, **Build-Planer** und **Gespeicherte Builds**.

---

## Meine Flotte

Deine Schiffe, wie das Journal sie zuletzt gesehen hat. Wähle eines, um seinen Namen zu sehen, wo es zuletzt erfasst
wurde, seinen Rückkaufpreis, seine Sprungreichweite und wie aktuell die Ausstattung ist. Ein Schiff, das du länger
nicht geflogen bist, zeigt seine letzte bekannte Ausstattung.

- **Ausstattung ansehen** listet jeden Steckplatz: Modul, Klasse und Bewertung, Engineering und Wert.
- **Aus erfasster Ausstattung erstellen** beginnt im **Build-Planer** einen Entwurf mit dem Schiff, wie es
  ausgerüstet ist. Das ist der schnellste Weg, Änderungen an einem Schiff zu planen, das du besitzt.
- **Leeren Entwurf erstellen** beginnt einen Entwurf auf diesem Rumpf ohne eingebaute Module.

### Schiffsmodell-Ansicht

**Schiffmodell ansehen** zeigt die Rumpf-Illustration (**Rumpf**) oder ein Foto (**Foto**). Unter
**3D-Modell & Ansichtssteuerung** kannst du dein eigenes 3D-Modell hinzufügen: **3D-Mesh importieren** nimmt eine
GLB- oder STL-Datei unter 25 MB mit weniger als 400.000 Dreiecken (eine GLB-Datei muss ihre Texturen enthalten). Das
Modell wird für diesen Rumpf gespeichert. Zieh, um es zu drehen, scrolle zum Zoomen; **Automatisch drehen** und
**Ansicht zurücksetzen** erledigen den Rest. **Mesh ersetzen** und **Mesh entfernen** tauschen es aus oder werfen es
weg.

---

## Eingelagerte Module

Jedes Modul, das das Journal im Lager verzeichnet hat, mit der Zahl der modifizierten und ihrem Lagerort. Filtere nach
**Modultyp**, **Größe**, **Lagerort** und **Engineering-Status**, oder suche nach Namen.

- **Transfer planen** zeigt, was ein Transfer bedeutet. Den Transfer selbst veranlasst du im Spiel.
- **Grundausstattung im Build-Entwurf verwenden** setzt dasselbe Modul in einen passenden Steckplatz deines Entwurfs.
  Kopiert wird nur das Grundmodul, nicht sein Engineering.

---

## Build-Planer

![FrameShift Command, Build-Planer, Modulkonfiguration](images/fsc-guide-build-planner.png)

### Einen Build planen, Schritt für Schritt

1. Wähle einen **Rumpf** und gib einen **Build-Name** ein. Eine **Startausstattung** (zum Beispiel **Erkundung** oder
   **Kernabbau**) setzt eine sinnvolle Ausstattung als Ausgangspunkt; **Benutzerdefiniert** beginnt bei null. Ein
   Wechsel des Rumpfs beginnt einen neuen Entwurf.
2. Öffne unter **Build-Layout** eine der Gruppen **Kernmodule**, **Optionale Module**, **Waffenhalterungen** oder
   **Werkzeughalterungen** und klicke auf einen Steckplatz.
3. Wähle in der **Modulkonfiguration** unter **Kompatibles Modul** ein Modul, oder
   **Erfasstes eingelagertes Modul wiederverwenden (nur Grundausstattung)**. Stelle seine **Energiepriorität** ein.
4. Für Engineering wähle **Engineering-Bauplan**, **Zielstufe**, **Verbleibende Durchläufe auf Zielstufe** und
   **Experimenteller Effekt (nur Materialien)**. Der Dialog zeigt **Benötigte Materialien** und
   **Verfügbare Ingenieure für diesen Bauplan & diese Stufe**, mit **In Engineering öffnen**.
5. **Bezugsquelle finden** öffnet die
   [Ausrüstungssuche](FrameShift-Guide-System-Search#den-nächsten-händler-für-ein-modul-finden), um den nächsten
   Verkäufer zu finden (dafür muss Spansh unter **Einstellungen → Anbieter und Datenschutz** eingeschaltet sein).
6. Drücke **In Entwurf übernehmen**. Wiederhole das für jeden Steckplatz.
7. Behalte die Werte oben im Blick: **Schildschätzung**, **Modell der Rumpfintegrität**, **Leermasse**,
   **Energieverbrauch**, **Geschätzte Einzelsprungweite** und **Grundkaufpreis**. Unter
   **Build-Prüfung & Materialplan** stellst du **Frachtladung (t)** und **Treibstoffladung (t)** ein und prüfst,
   welche Module mit Energie versorgt bleiben.
8. Notiere auf Wunsch eine **Rolle (lokale Bezeichnung)** und **Notizen** unter **Build-Notizen & Rolle**.
9. Drücke **Speichern**. Gibt es schon einen Build mit diesem Namen, bestätige
   **Gespeicherte Konfiguration ersetzen?**

Dein Entwurf übersteht Seitenwechsel und Neustarts, gespeichert ist er aber erst, wenn du **Speichern** drückst.

> **Nur gespeicherte Builds zählen.** Elite Intel, die Engineering-Ziele und der Materialbedarf auf der Seite
> Materialien lesen deine gespeicherten Builds. Einen nicht gespeicherten Entwurf sehen sie nicht.

### Eine Sprung-Ausstattung finden

**Eingeschränkte Suche nach Sprung-Ausstattung** sucht die beste Sprungreichweite, indem sie nur den
Frameshift-Antrieb und das Kraftwerk ändert. Gib **Maximale Ausstattungskosten (Cr)** und
**Mindestfrachtkapazität (t)** ein, drücke **Sprung-Ausstattung finden**, dann
**Kandidaten in den Entwurf übernehmen** oder **Kandidaten verwerfen**.

### Was berechnet wird und was nicht

- Kosten sind die Grundpreise aus dem Katalog.
- Engineering ändert in den Werten Masse, Energie und Sprungreichweite. Resistenzen, Schaden pro Sekunde,
  Geschwindigkeit, Wärme und die Werte-Effekte von Experimentaleffekten sind **NICHT MODELLIERT**.
- **Schildschätzung** ist die volle Stärke des Schilds, nicht sein aktueller Zustand.
- Schiffs- und Moduldaten kommen mit der App, aus den veröffentlichten Daten von Coriolis. Coriolis selbst wird nicht
  verwendet.

---

## Gespeicherte Builds

![FrameShift Command, Gespeicherte Builds, Build-Vergleich](images/fsc-guide-saved-builds.png)

Die **Bibliothek gespeicherter Builds** listet deine Builds. Durchsuche sie, filtere nach Schiff und sortiere nach
**Letzte Aktualisierung** oder **Name (A–Z)**. Für den ausgewählten Build:

- **Build laden** öffnet ihn im Build-Planer, um ihn zu ändern.
- **Duplizieren** legt eine Kopie an, um eine Variante auszuprobieren.
- **Fehlende Engineering-Materialien** listet die Materialien, die dir für sein Engineering fehlen.
- **Vergleichen mit** wählt einen zweiten Build. **Vergleich der wichtigsten Werte** zeigt die Unterschiede
  nebeneinander.
- **Löschen** entfernt ihn, nachdem du bestätigt hast.

### Import und Export

FrameShift Command liest und schreibt zwei Formate: **FrameShift-JSON** und **SLEF**, das Ausstattungsformat, das
viele Elite-Tools gemeinsam nutzen (Dateien bis 500 KB). Nutze **FrameShift-JSON exportieren** oder
**SLEF exportieren** bei einem Build und **FrameShift-JSON / SLEF importieren**, um einen hereinzuholen. Enthält eine
SLEF-Datei mehrere Ausstattungen, wählst du eine aus. Ein Import wird zu einem nicht gespeicherten Entwurf: Lies die
Warnungen und drücke dann **Speichern**, um ihn zu behalten. Einen Import oder Export für Coriolis oder EDSY gibt es
nicht.

Builds liegen in der eigenen Datenbank von FrameShift Command, ein Satz pro Kommandant.

---

## Mit Elite Intel

Wähle einen gespeicherten Build per Nummer, und Vega findet, wo du die fehlenden Teile kaufen kannst, plottet die
Route und führt eine Einkaufsliste auf dem Overlay: siehe [Schiffs-Builds](FrameShift-Ship-Builds). Frag dann, welche
Ingenieure der Build braucht: siehe [Engineering](FrameShift-Engineering).
