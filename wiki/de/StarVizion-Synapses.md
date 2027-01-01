# StarVizion: Synapsen

In einer **Synapse** treffen deine Daten auf deine Zeichnung. Häng eine Form daran, lass eine Achse oder einen Button
darauf fallen, und die Form bewegt sich, wächst, dreht sich oder leuchtet auf.

![Der Knoten einer Synapse mit seinen Teilen](images/sv-synapse-node.png)

---

## Dinge anhängen

Alles kommt auf **drop here to attach** (zum Anhängen hier ablegen):

| Ablegen | Was passiert |
|---|---|
| Ein **Engram** | Es wird gezeichnet. Du kannst mehrere anhängen. |
| Eine **Achse** | Die erste bewegt die Zeichnung **Left/right** (links/rechts), die zweite **Up/down** (hoch/runter), und die dritte ist **Rotation** (Drehung). In der Liste auf der Zeile kannst du etwas anderes wählen. |
| Ein **Button** | Er kommt auf [WHEN PRESSED](#beim-drücken-when-pressed). |
| Eine **Kinesis** oder eine **Glia** | Es [bewegt sich](StarVizion-Motion-Effects#kinesis-position-und-bewegung) oder [leuchtet](StarVizion-Motion-Effects#glia-leuchten-unschärfe-und-farbe). Je eine. |
| Ein **Plugin** | Seine Elemente lassen sich in Texten und Formeln benutzen. |
| Eine andere **Synapse** | Ihre ganze Zeichnung wird zusammen mit dieser bewegt und verändert. |

Zieh dann das eigene Teil der Synapse auf den Vizlet-Knoten.

---

## Die Zeilen

Unter **WHEN PRESSED** steht eine Zeile für alles, was die Synapse ändern kann, geordnet nach dem Knoten, von dem es
kommt. Lass eine Achse auf eine Zeile fallen, und sie ändert genau das.

| Auf einer Zeile | Wofür es ist |
|---|---|
| Der kleine runde Knopf | Kehrt die Richtung um. |
| Das Feld mit **°** oder **px** | Wie weit ein voller Achsenausschlag reicht. |
| **Fit** und **Pixels** | Bei **Fit** (einpassen) reicht ein voller Ausschlag bis an den Rand des Fensters, egal wie groß es ist. Bei **Pixels** ist 1 ein Pixel. |
| Ein Feld mit **only here** (nur hier) | Du hast einen Wert nur in dieser Synapse geändert. Das **×** setzt ihn zurück. |
| **ƒ** | Öffnet die [Formel](StarVizion-Formulas). Rot bedeutet, dass sie einen Fehler hat. |

Die Zeile, die du brauchst, ist nicht da? Geh zum Engram, zur Kinesis oder zur Glia und schalte neben der Einstellung
**In Synapse** ein.

**Filled only** (nur belegte) blendet jede Zeile aus, die nicht benutzt wird.

---

## Beim Drücken (WHEN PRESSED)

Lass einen Button auf die Synapse fallen und wähle, was er tut. Du kannst mehrere Effekte zugleich einschalten.

| Effekt | Losgelassen | Gedrückt |
|---|---|---|
| **Fill in** | Ein Umriss | Gefüllt |
| **Change colour** | Die eigene Farbe | Die Farbe, die du wählst, anfangs Rot |
| **Light up** | Wie sie ist | Leuchtet |
| **Brighten** | Blass | Hell |
| **Grow** | Wie sie ist | 1,3-mal so groß |
| **Appear** | Nicht da | Da |

![WHEN PRESSED mit zwei eingeschalteten Effekten](images/sv-when-pressed.png)

Die Zeilen, die ein Effekt benutzt, bekommen zwei Felder, **Released** (losgelassen) und **Pressed** (gedrückt), in die du
eigene Werte einträgst. Ein grauer Effekt sagt dir den Grund, wenn du auf ihn zeigst.

Ein Ereignis aus deinem Stream, etwa ein Follow, funktioniert genau wie ein Button. Siehe
[Alerts](StarVizion-Live-Chat#einen-alert-bauen).

### Viele Buttons auf einmal

Zieh das Teil neben **BUTTONS** an einem Gerät oder neben einer Achtergruppe auf die Synapse. Die Form wird für jeden
Button einmal gezeichnet, und jede Kopie reagiert auf ihren eigenen.

Unter **Arrange** (anordnen) legst du sie als **Ring**, **Row** (Reihe), **Column** (Spalte) oder **Grid** (Raster) aus.

Soll jeder genau dort sitzen, wo er auf deinem echten Controller ist, drücke **Edit** (bearbeiten) an der Synapse und
wähle in der Vorschau **Place buttons** (Buttons platzieren).

![Buttons wie auf dem echten Controller platziert, einer gedrückt](images/sv-place-buttons.png)

---

## Größe und Platz der Zeichnung

Unter **DRAWING SIZE AND PLACE** gibst du der Synapse einen Teil des Fensters, etwa die linke Hälfte. Die neun Punkte
bestimmen, an welcher Ecke oder Kante sie sich festhält. Was außerhalb dieses Teils liegt, wird abgeschnitten.

---

## Kopien

**Copies** (Kopien) zeichnet dieselbe Form viele Male. Schalte es ein und schreib, wie viele:

| Du schreibst | Du bekommst |
|---|---|
| `Dot * 4` | Vier Punkte an derselben Stelle |
| `Dot * (5, 3)` | Fünf nebeneinander und drei untereinander |

Auf den Zeilen darunter legst du fest, worin sich die Kopien unterscheiden, mit den Wörtern `copy`, `copies`, `column`, `columns`, `row`
und `rows`:

```text
Dot * (5, 3)
  OffsetX = spread(column, columns, SynapseWidth)
  OffsetY = spread(row, rows, SynapseHeight)
```

Das verteilt fünfzehn Punkte gleichmäßig über die Zeichnung. Mehr als 100 Kopien sind nicht möglich.

---

## Der Synapse-Editor

Drücke **Edit** auf dem Knoten oder doppelklicke auf eine leere Stelle darin, wenn du mehr Platz brauchst.

![Der Synapse-Editor mit der Vorschau und TRY IT](images/sv-synapse-editor.png)

- **PREVIEW** (Vorschau) zeigt die Zeichnung **In the Vizlet window** (im Vizlet-Fenster) oder **Close up** (aus der
  Nähe). Zieh an ihrem Rahmen, um sie zu verschieben oder ihre Größe zu ändern.
- **TRY IT** (ausprobieren) spielt mit der Zeichnung, ohne dass du deinen Controller anfasst: Schieb eine Achse oder halte
  einen Button. **Back to real** (zurück zu den echten Werten) beendet es.
- Die Tabs enthalten alle Formeln an einem Ort und die Buttons.
