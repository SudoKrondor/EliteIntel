# StarVizion: Formeln

Du kannst viel bauen, ohne eine einzige Formel zu schreiben. Willst du mehr, hat jede Zeile einer Synapse ein **ƒ**, das
eine öffnet. Die Sprache heißt **StarCalc** und liest sich wie die Formeln einer Tabellenkalkulation.

![Eine geöffnete Formel auf der Zeile einer Synapse](images/sv-formula.png)

---

## Fang mit dem an, was da ist

Nimm eine Form, die 300 Pixel breit ist. Schalte neben ihrer **Width** (Breite) **In Synapse** ein, lass deinen
Schubregler in der Synapse auf diese Zeile fallen und drücke **ƒ**. StarVizion hat die Formel schon für dich geschrieben:

```text
(Axis1 + 1) / 2 * 300
```

**`Axis1` ist nur ein Beispiel.** Bei jedem Controller heißen die Achsen `Axis1`, `Axis2` und so weiter, die Buttons
`Button1`, `Button2`. Um deine zu finden, beweg sie und sieh auf dem Geräteknoten, welcher Balken sich bewegt.

Eine Achse läuft von −1 bis 1. Plus 1 und halbiert läuft sie von 0 bis 1. Mal 300 läuft sie von 0 bis 300 Pixel. Ändere
die 300 und sieh, was passiert.

Lösche die ganze Formel, um die erste zurückzubekommen. Solange eine Formel einen Fehler hat, ist **ƒ** rot, eine Meldung
sagt, was nicht stimmt, und die Zeichnung bleibt, wie sie war.

## Größe oder Position?

Die Formel oben ist für eine **Größe**. Bei **Left/right** (links/rechts) und **Up/down** (hoch/runter) passt sie nicht: Eine
winzige Bewegung wirft die Zeichnung aus dem Fenster. Dort ist in **Fit** 1 schon der Rand des Fensters, 0 die Mitte und −1 der
andere Rand, genau wie bei der Achse.

| Bei Left/right oder Up/down, in Fit | Schreib |
|---|---|
| Von Rand zu Rand | `Axis1` |
| Fast bis zu den Rändern | `Axis1 * 0.8` |
| Von der Mitte zu einem Rand | `(Axis1 + 1) / 2` |
| Andersherum | `-Axis1` |

In **Pixels** (Pixel) ist 1 ein Pixel von der Mitte, dort multiplizierst du also: `Axis1 * 100`.

---

## Rezepte

| Du willst | Schreib |
|---|---|
| Einen Balken, so hoch wie das Fenster | `(Axis1 + 1) / 2 * VizletHeight` |
| Einen langsamen, trägen Zeiger | `smooth(Axis3, 3) * 90` |
| Einen Stick ignorieren, der nicht ganz mittig steht | `deadzone(Axis1, 0.05)` |
| Weiterdrehen, solange der Stick gehalten wird | `spin(Axis3, 180)` |
| Ständig drehen | `time * 90` |
| An- und abschwellen | `20 + sin(time * 3) * 5` |
| Grün in Ruhe, Rot bei vollem Schub | `lerp(#00FF00, #FF0000, (Axis1 + 1) / 2)` |
| Rot, solange ein Button gedrückt ist | `Button1 ? #FF0000 : #FFFFFF` |
| Den Schub in Prozent, als Text | `format((Axis1 + 1) * 50, 0) + "%"` |
| Zwei Texte hintereinander | `YouTubeChatAuthor + ": " + YouTubeChatMessage` |
| Wie weit der Stick von der Mitte entfernt ist | `length(Axis1, Axis2)` |

Benutze die Namen auf deinen eigenen Teilen. Wenn du [einer Achse selbst einen Namen gibst](StarVizion-Controllers), ändern sich deine Formeln mit.

---

## Die Regeln

- **Groß- und Kleinschreibung zählt.** `Axis1` und `axis1` sind zwei verschiedene Namen.
- **`a ? b : c`** heißt: Wenn `a` an ist, dann `b`, sonst `c`.
- **Text** steht in geraden doppelten Anführungszeichen. Verbinde Texte mit `+`. `\n` beginnt eine neue Zeile.
- **Eine Zahl in einem Text** braucht `format(number, decimals)`.
- **Farben** sind `#RRGGBB`, oder `#RRGGBBAA`: `00` am Ende ist unsichtbar, `FF` deckend.
- **Dezimalzahlen** haben einen Punkt, kein Komma: `0.5`, nicht `0,5`. Das Komma trennt die Werte einer Funktion.
- **Zeichen:** `+ - * / %` und `^` für Potenzen. `== != < <= > >=` vergleichen. `&&` ist und, `||` ist oder, `!` ist nicht.
- **Die Namen von Auswahlwerten** stehen ohne Anführungszeichen: `OutlineStyle = Button1 ? Dashed : Solid`.

---

## Was du auslesen kannst

| Name | Was es ist |
|---|---|
| Der Name auf einem Teil | Eine Achse (−1 bis 1), ein Button (an oder aus) oder ein Element eines Plugins |
| `VizletWidth`, `VizletHeight` | Die Größe des Fensters in Pixeln |
| `SynapseWidth`, `SynapseHeight`, `SynapseX`, `SynapseY` | Der Teil des Fensters, in dem die Synapse zeichnet |
| `time`, `deltaTime` | Sekunden seit dem Start des Vizlets und seit dem letzten Bild |
| `engram.Width`, `kinesis.Rotation`, `glia.Opacity` | Was auf dem Knoten selbst eingestellt ist |
| `pi`, `e` | Die beiden Konstanten |

Die Liste neben der Formel in den Editoren enthält alle. Zieh einen Namen in die Formel oder doppelklicke darauf.

**Variablen:** Unter **STARCALC** im Synapse-Editor gibt eine Zeile mit einem neuen Namen, etwa
`Speed = (Axis1 + 1) / 2`, einer Berechnung einen Namen. Jede Zeile dieser Synapse kann ihn benutzen.

---

## Alle Funktionen

| Funktion | Was sie liefert |
|---|---|
| `abs(x)`, `sign(x)` | Die Zahl ohne Minuszeichen; −1, 0 oder 1 |
| `round(x)`, `floor(x)`, `ceiling(x)` | Gerundet, abgerundet, aufgerundet |
| `min(a, b)`, `max(a, b)` | Den kleinsten, den größten Wert. Auch mit mehr als zweien. |
| `clamp(value, min, max)` | Den Wert, aber nie unter oder über diesen Grenzen |
| `map(value, from min, from max, to min, to max)` | Von einem Bereich in einen anderen: `map(Axis1, -1, 1, 0, 300)` |
| `lerp(a, b, how far)` | Einen Wert zwischen zwei Zahlen oder zwei Farben. 0 ist die erste, 1 die zweite. |
| `smooth(value, speed)` | Folgt langsam. 0 ist sofort, 10 ist sehr langsam. |
| `deadzone(value, size)` | 0 nahe der Mitte. Voller Ausschlag bleibt voll. |
| `spin(value, speed)` | Einen Winkel, der sich weiterdreht, mit so vielen Grad pro Sekunde |
| `rising(on/off)` | An, aber nur in dem Moment, in dem etwas eingeschaltet wird |
| `format(number, decimals)` | Eine Zahl als Text |
| `rgba(red, green, blue, alpha)` | Eine Farbe aus vier Zahlen von 0 bis 1 |
| `dark(colour, amount)` | Einen dunkleren Ton. 1 ist Schwarz. |
| `length(x, y)` | Den Abstand von der Mitte |
| `sin`, `cos`, `tan`, `atan2(y, x)` | In Radiant. `rad()` und `deg()` rechnen Grad in Radiant um und zurück. |
| `sqrt`, `exp`, `ln`, `log10` | Quadratwurzel, Exponentialfunktion und Logarithmen |
| `pick(which, first, second)` | Den Wert an dieser Stelle, gezählt ab 1 |
| `spread(which, how many, distance)` | Gleichmäßige Abstände, für [Kopien](StarVizion-Synapses#kopien) |
| `walkx(how far, x1, y1, x2, y2)`, `walky(…)` | Eine Stelle auf dem Weg entlang dieser Punkte |

---

## Eine Form aus einer Formel

Die Form **Custom formula** (eigene Formel) zeichnet, was du berechnest. `t` läuft am Umriss entlang von 0 bis 1, und `x`
und `y` sagen, wo er ist. Das hier ist eine Blume:

```text
Size = 60
r = Size * (1 + 0.3 * sin(t * 5 * 2 * pi))
x = cos(t * 2 * pi) * r
y = sin(t * 2 * pi) * r
```

![Eine Blume, gezeichnet mit einer Custom formula](images/sv-custom-formula.png)

Die Formel einer Form kann weder deinen Controller noch die Zeit lesen. Soll sich die Form bewegen, häng sie an eine
Synapse.
