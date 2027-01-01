# StarVizion: Library

Der Tab **LIBRARY** (Bibliothek) zeigt alles, was du gebaut hast, in drei Spalten: deine **Vizlets**, deine
**HoloFrames** und die **Library** mit den Vorlagen und den Teilen, die du gespeichert hast.

![Der Tab LIBRARY mit eingeschalteten, ausgeschalteten und verborgenen Vizlets](images/sv-library.png)

---

## Deine Vizlets

Jedes Vizlet hat eine Karte mit Bild und Namen.

| Auf der Karte | Was es tut |
|---|---|
| **▶** | Schaltet das Vizlet ein oder aus. Ist es an, liegt sein Fenster auf deinem Desktop. |
| **OFF**, **ON**, **ON, hidden** | Was es gerade tut: aus, an, oder an und verborgen. Ein verborgenes Vizlet läuft, ist aber nicht zu sehen. |
| Doppelklick | Öffnet es im [Editor](StarVizion-Editor). |
| **···** | Rename… (umbenennen), Duplicate (duplizieren), Save to Library (in der Library speichern), Export… (exportieren), Delete… (löschen) |

![Eine Vizlet-Karte mit geöffnetem Menü](images/sv-vizlet-card.png)

- **+ New Vizlet** legt ein leeres an und öffnet es im Editor.
- **Import…** holt eine Datei herein, die dir jemand gegeben hat. Siehe
  [Teilen und Backups](StarVizion-Sharing-Backups).
- Zwei Vizlets können nicht denselben Namen haben. OBS findet ein Fenster über seinen Namen, also braucht jedes einen
  eigenen.
- Ein Vizlet, das beim Schließen von StarVizion an war, ist beim nächsten Mal wieder an, außer du schaltest
  **Open when StarVizion starts** (beim Start öffnen) in seinen
  [Fenstereinstellungen](StarVizion-On-Screen#das-fenster-des-vizlets) aus.

**Delete…** ist endgültig, sobald du StarVizion schließt. Bis dahin holt **Undo** (rückgängig) das Vizlet zurück.

---

## Die Spalte Library

Filtere sie nach **Vizlets**, **Nodes** (Knoten) oder **Cortexes** und nach **Template** (unsere Vorlagen) oder
**User** (deine eigenen), oder suche nach dem Namen.

Um etwas zu benutzen, drücke sein **+**, doppelklicke darauf oder zieh es dorthin, wo du es haben willst. Du bekommst
immer **eine Kopie**: Änderst du sie, ändert sich das Original in der Library nie.

Um etwas Eigenes hier aufzuheben, nimm **Save to Library**. Du findest es im Menü **···** eines Vizlets und im Editor
im Rechtsklickmenü eines Knotens oder Cortex.

---

## Die Vorlagen

| Vorlage | Was sie zeigt | Was sie braucht |
|---|---|---|
| **Stick Radar** | Einen Punkt, der deinem Stick über Ringen folgt. | Einen Stick |
| **Throttle Gauge** | Eine Markierung, die an einem Balken entlangläuft. Mach das Fenster breiter als hoch, und der Balken legt sich quer. | Einen Schubregler |
| **Throttle Bar** | Einen Balken, der sich mit dem Schub füllt. | Einen Schubregler |
| **Button Lights** | Acht Lampen, eine für jeden Button. | Einen beliebigen Controller mit Buttons |
| **YouTube Chat** | Deinen Live-Chat auf YouTube. | [YouTube](StarVizion-Live-Chat#youtube) |
| **Twitch Chat** | Deinen Live-Chat auf Twitch. | [Twitch](StarVizion-Live-Chat#twitch) |
| **Streaming Chat** | Beide Chats in einem, in der Reihenfolge, in der die Zeilen kamen. | YouTube, Twitch oder beide |
| **Super Chat on Top** | Super Chats nacheinander, über deinem YouTube-Chat. | YouTube |
| **Range Rings** | Ringe und Speichen, die das Fenster füllen. | Nichts |
| **Dot Grid** | Punkte, die das Fenster füllen. | Nichts |

Dazu kommen zwei HoloFrame-Vorlagen: **Flight Deck** (Stick Radar, Throttle Bar und Button Lights) und **Streaming**
(Streaming Chat, Stick Radar und Button Lights).

![Die Liste von + New Vizlet from template](images/sv-templates.png)

Eine Vorlage mit Controller zeigt **missing** (fehlt), bis du auf ihrem Knoten
[dein eigenes Gerät wählst](StarVizion-Controllers#ein-anderes-gerät-wählen).

---

## HoloFrames

Ein **HoloFrame** ist eine Gruppe von Vizlets, die du gemeinsam ein- und ausschaltest oder verbirgst: einer zum
Fliegen, einer zum Streamen. Ein Vizlet kann in beliebig vielen stecken.

- **+ New HoloFrame** legt einen leeren an. Oder lass ein Vizlet darauf fallen, dann ist es gleich darin.
- Zieh weitere Vizlets auf seine Karte.
- **▶** auf der Karte schaltet alle seine Vizlets ein oder aus.
- **Hide** (verbergen) nimmt sie aus dem Blick, ohne sie zu schließen, und **Show** (zeigen) holt sie zurück. Die
  Fenster bleiben offen, also verliert OBS sie nicht. Auch ihre Töne blenden aus.

![Eine HoloFrame-Karte mit drei Vizlets](images/sv-holoframe-card.png)

Schaltest du einen HoloFrame aus, schließt er nur die Vizlets, die er selbst eingeschaltet hat. Was ein anderer
eingeschalteter HoloFrame noch braucht, bleibt offen. Ein Vizlet in zwei HoloFrames verschwindet erst, wenn beide
verborgen sind.

### Der HoloFrame-Editor

Doppelklicke auf die Karte eines HoloFrames oder wähle **Edit** (bearbeiten) in seinem Menü. Im Graphen siehst du den
HoloFrame und einen Knoten für jedes Vizlet darin. Zieh Vizlets von links herein oder nimm eines mit **×** heraus.
Gelöscht wird es dadurch nicht.

Du kannst auch **YouTube** oder **Twitch** hereinziehen und dann auf dem Knoten des HoloFrames wählen:

- **Show while** connected (zeigen, solange verbunden): Der ganze Satz erscheint, wenn du live gehst.
- **Hide while** connected (verbergen, solange verbunden): Er verschwindet, wenn du live gehst.

![Der HoloFrame-Editor, mit YouTube auf „Show while connected“](images/sv-holoframe-editor.png)
