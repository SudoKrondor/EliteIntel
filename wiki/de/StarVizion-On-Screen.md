# StarVizion: OBS, Spiele und VR

Jedes Vizlet ist ein eigenes, durchsichtiges Fenster. Diese Seite zeigt, wie du es dorthin bringst, wo du und deine
Zuschauer es sehen sollen.

| Wo | Wie | Windows | Linux |
|---|---|---|---|
| [OBS](#in-obs) | Fensteraufnahme | Ja | Ja, mit eingeschaltetem **Capture window** |
| [Über einem Spiel](#über-deinem-spiel) | Spiel im randlosen oder im Fenstermodus | Ja | Ja |
| [Zweiter Monitor](#auf-einem-zweiten-monitor) | Dorthin ziehen | Ja | Ja |
| [VR](#in-vr) | Desktop+ in SteamVR | Ja | Noch nicht |

---

## Das Fenster des Vizlets

Öffne ein Vizlet im Editor, klappe den Bereich rechts auf und wähle **Vizlet Window** (Vizlet-Fenster). Die meistgenutzten
Schalter findest du auch auf dem Knoten des Vizlets im Graphen.

![Der Bereich Vizlet Window](images/sv-vizlet-window.png)

| Einstellung | Was sie tut |
|---|---|
| **Width**, **Height**, **X**, **Y** | Breite, Höhe und Position. Du kannst das Fenster auch auf dem Desktop ziehen. |
| **Always on top** | Hält es über anderen Fenstern. |
| **Click-through** | Klicks gehen an das Spiel dahinter. Solange das an ist, kannst du das Fenster weder ziehen noch rechtsklicken. |
| **Locked** | Gesperrt: Es lässt sich nicht versehentlich verschieben. |
| **Open when StarVizion starts** | Holt es beim nächsten Start zurück, wenn es an war. |
| **Show outline** | Eine dünne Linie um das Fenster, damit du ein neues findest. OBS und das Headset zeigen sie auch, also **schalte sie aus, wenn alles an seinem Platz ist**. |
| **When to show** | Wann es zu sehen ist: **Always** (immer) oder **Show while** (zeigen, solange) bzw. **Hide while** (verbergen, solange) YouTube oder Twitch verbunden ist. |
| **Showing and hiding** | Wie es erscheint und verschwindet: **None** (ohne Effekt), **Fade** (überblenden) oder **Slide** (von einer Seite hereingleiten), und wie viele Sekunden das dauert. **Try** spielt es ab. |
| **Capture window** | Siehe [In OBS](#in-obs). |
| **Member of** | Die [HoloFrames](StarVizion-Library#holoframes), in denen es steckt. |

Ein Rechtsklick auf das Fenster des Vizlets selbst bietet **Edit** (bearbeiten), **Lock** (sperren) und **Close**
(schließen).

---

## In OBS

### Windows

1. Schalte das Vizlet ein.
2. Füge in OBS eine Quelle hinzu: **+ → Fensteraufnahme** (Window Capture).
3. Wähle unter **Fenster** (Window) das mit dem Namen deines Vizlets.
4. Wähle unter **Aufnahmemethode** (Capture Method) den Eintrag **Windows 10 (1903 and up)**. Damit bleibt der
   Hintergrund durchsichtig.
5. Schalte **Capture Cursor** (Mauszeiger aufnehmen) aus.

### Linux

Ein gewöhnliches Vizlet liegt über allem, und Programme wie OBS sehen es nicht in ihrer Fensterliste. Mach also zuerst
eines daraus, das sie sehen:

1. Schalte in **Vizlet Window** den Schalter **Capture window** (Aufnahmefenster) ein.
2. Füge in OBS **Fensteraufnahme (Xcomposite)** (Window Capture) hinzu und wähle das Fenster mit dem Namen deines
   Vizlets. Die Fenster von StarVizion laufen über XWayland, also klappt das auch auf einem Wayland-Desktop.

![OBS mit einem Vizlet als Fensteraufnahme über einem Spiel](images/sv-obs-window-capture.png)

> **Unter Linux verdeckt ein bildschirmfüllendes Spiel ein Aufnahmefenster**, selbst wenn **Always on top** an ist.
> Willst du dasselbe Bild über deinem Spiel und in OBS, mach zwei daraus: Dupliziere das Vizlet mit **Duplicate** und
> schalte **Capture window** nur bei einem der beiden ein.

### Wenn der Hintergrund nicht durchsichtig ist

Unter Windows brauchst du **Capture window** nur hierfür: Schalte es zuerst ein.
Stelle unter **Capture window** den **Background** (Hintergrund) auf **Colour** (Farbe) und wähle eine, die dein Vizlet
nicht benutzt. Gib der Quelle in OBS dann einen Filter **Color Key** mit derselben Farbe.

### Während du streamst

- Nimm **Hide** (verbergen) und **Show** (zeigen) an einem HoloFrame, nicht Aus und Ein. Ein verborgenes Fenster bleibt
  offen, und OBS behält es.
- Benennst du ein Vizlet um, heißt auch sein Fenster anders, und du musst OBS eventuell neu sagen, welches es aufnehmen
  soll.

---

## Über deinem Spiel

1. Stell das Spiel auf **randlos** (borderless) oder **Fenstermodus** (windowed).
2. Lass **Always on top** an.
3. Zieh das Vizlet an seinen Platz.
4. Schalte **Click-through** ein, damit die Maus das Spiel erreicht.

![Vizlets über dem Cockpit eines Spiels](images/sv-over-game.png)

Im **exklusiven Vollbild** gehört dem Spiel der ganze Bildschirm, und ein Vizlet lässt sich nicht darüber zeichnen. Nimm
den randlosen Modus oder einen zweiten Monitor.

---

## Auf einem zweiten Monitor

Zieh das Fenster dorthin. Das geht mit jedem Spielmodus, auch mit exklusivem Vollbild. Wird ein Monitor abgesteckt, gib
bei **X** und **Y** neue Zahlen ein, um das Fenster zurückzuholen.

---

## In VR

Nimm unter **Windows** [Desktop+](https://store.steampowered.com/app/1494460/Desktop/), ein kostenloses Programm für
SteamVR:

1. Schalte das Vizlet ein und starte SteamVR und Desktop+.
2. Füge in Desktop+ ein **Window Overlay** (Fenster-Overlay) hinzu und wähle das Fenster mit dem Namen deines Vizlets.
3. Platziere es in deinem Cockpit und stelle Größe und Abstand ein.

![Ein Vizlet neben dem Stick in einem VR-Cockpit](images/sv-vr-desktop-plus.png)

Unter **Linux** geht das noch nicht.

---

## Hinweise zum Linux-Desktop

- Auf einem Wayland-Desktop laufen die Fenster von StarVizion über **XWayland**. Ohne XWayland können sie nicht im
  Vordergrund bleiben, nicht gezogen werden und nicht an ihren alten Platz zurückkehren.
- Getestet ist es auf KDE Plasma. GNOME sollte funktionieren, ist aber nicht so gründlich getestet.
- Bei gebrochener Skalierung kann ein Fenster etwas unscharf wirken. Unter KDE erlaubt
  **System Settings → Display → Legacy Applications** (Systemeinstellungen, Anzeige, ältere Programme) den Programmen,
  sich selbst zu skalieren.
