# StarVizion: Formen, Text und Ton

Ein **Engram** ist das, was gezeichnet wird: eine Form, ein Text, ein Raster, oder ein Ton, der abgespielt wird. Drücke
**+ Engram**, um eines anzulegen. Es kann direkt an das Vizlet oder an eine [Synapse](StarVizion-Synapses), wenn etwas es
verändern soll.

![Der Knoten eines Engrams mit geöffneten Gruppen](images/sv-engram-node.png)

---

## Auf dem Knoten

- **Visible** (sichtbar) zeigt oder verbirgt es.
- **WHAT IT DRAWS** (was es zeichnet) enthält die Form und ihre Maße.
- **LOOK** (Aussehen) enthält Füllung und Umriss. Beide haben eine Farbe und einen Grad der Durchsichtigkeit. Ein Umriss
  kann **Inside** (innen), **Centre** (mittig) oder **Outside** (außen) liegen und **Solid** (durchgezogen), **Dashed**
  (gestrichelt) oder **Dotted** (gepunktet) sein.
- **STARCALC** ist für [Formeln](StarVizion-Formulas).
- **Edit** (bearbeiten) öffnet den [Engram-Editor](#der-engram-editor).

Die Kette neben **Width** (Breite) und **Height** (Höhe) hält das Verhältnis der beiden fest.

Der Schalter **In Synapse** neben einer Einstellung entscheidet, ob eine Synapse dafür eine Zeile zeigt. Schalte ihn für
das ein, was dein Stick oder ein Button ändern soll.

---

## Die Formen

| Gruppe | Formen |
|---|---|
| Rund | Circle (Kreis), Ellipse, Half circle (Halbkreis), Ring, Pie wedge (Tortenstück), Arc (Bogen), Arc band (Bogenband) |
| Gerade | Square (Quadrat), Rectangle (Rechteck), Rounded rectangle (abgerundetes Rechteck), Capsule (Kapsel), Bar (Balken), Diamond (Raute), Hexagon (Sechseck), Polygon (Vieleck), Trapezoid (Trapez), Parallelogram |
| Dreiecke und Sterne | Triangle (Dreieck), Equal-sided triangle (gleichseitiges Dreieck), Right triangle (rechtwinkliges Dreieck), Star (Stern), Heart (Herz) |
| Linien | Line (Linie), Dashed line (gestrichelte Linie), Curve (Kurve), Polyline (Linienzug), Path (Pfad), Closed outline (geschlossener Umriss) |
| Für Instrumente | Arrow (Pfeil), Chevron (Winkel), Cross (Kreuz), X, Crosshair (Fadenkreuz), Tick marks (Teilstriche), Bracket corners (Eckwinkel) |
| Raster | Grid (Gitter), Dot grid (Punktraster), Polar grid (Polargitter), Radar |
| Text | Text box (Textfeld), Text canvas (Textfläche) |
| Mehr | Custom formula (eigene Formel), Audio |

Jede ist ein Ausgangspunkt. Ein **Bar** ist ein Rechteck mit anderen Zahlen, du kannst also vom einen zum anderen
kommen. **Bitmap** ist da, aber grau: Bilder kommen später.

---

## Der Engram-Editor

Drücke **Edit** auf dem Knoten. Der Editor öffnet sich in einem eigenen Tab.

![Der Engram-Editor mit den Formkacheln und einem Path in der Vorschau](images/sv-engram-editor.png)

Links wählst du eine Form, in der Mitte stehen ihre Einstellungen, und die Vorschau zeigt sie groß.

**Eine Line oder einen Path zeichnen,** in der Vorschau:

| Ziel | So geht es |
|---|---|
| Einen Punkt am Ende hinzufügen | Klicken |
| Einen Punkt dazwischen hinzufügen | **Strg**+Klick auf die Linie |
| Einen Punkt verschieben | Ziehen |
| Ein Stück biegen | Die Raute in seiner Mitte ziehen |
| Einen Punkt entfernen | Rechtsklick darauf |

**Back to …** (zurück zu …) stellt die Form so wieder her, wie sie war, als du sie gewählt hast.

---

## Text

Es gibt zwei Arten:

- **Text box** ist für Wörter, die du tippst, etwa eine Beschriftung.
- **Text canvas** ist für Wörter, die von woanders kommen, etwa aus deinem Chat. Häng sie an eine Synapse und schließe
  dort [YouTube oder Twitch](StarVizion-Live-Chat) an.

| Einstellung | Was sie tut |
|---|---|
| **Font**, **Font size** | Schriftart und Schriftgröße. StarVizion bietet die Schriften deines Computers an. |
| **Direction** | In welche Richtung der Text läuft: waagerecht, auf dem Kopf, nach oben, nach unten oder aufrechte Buchstaben untereinander. |
| **Lines align** | Ausrichtung der Zeilen: links, mittig oder rechts. |
| **Lines grow** | Wohin neue Zeilen kommen. **Up** (nach oben) hält die letzte Zeile unten, wie in einem Chat. |
| **Wrap width** | Wo eine Zeile umbricht. Bei 0 bricht sie am Rand des Fensters um. |

Für Text über einem Spiel schalte den Umriss ein und mach ihn schwarz. Weiße Buchstaben mit dunklem Rand sind auf allem
lesbar.

---

## Ton

Wähle **Audio**, drücke **Choose file** (Datei wählen) und dann **Listen** (anhören). StarVizion nimmt WAV-, MP3-,
Ogg-Vorbis- und FLAC-Dateien bis 10 MB. Es legt eine eigene Kopie an, du kannst deine Datei also verschieben oder löschen.

Ein Audio spielt **einmal, wenn in deinem Stream etwas passiert**, etwa ein Follow oder ein Super Chat. Häng es an eine
Synapse und lass das Ereignis auf **WHEN PRESSED** (wenn gedrückt) fallen. Siehe
[Alerts](StarVizion-Live-Chat#einen-alert-bauen).

**Ein Button deines Controllers spielt keinen Ton ab.** Auf dem Knoten steht „stays silent“ (bleibt stumm), wenn dort nur
der Button eines Controllers hängt.

Jedes Audio hat eine eigene Lautstärke, **Volume**. Die für alles steht in den **Settings** (Einstellungen), und der
Lautsprecher in der oberen Leiste schaltet alle stumm.
