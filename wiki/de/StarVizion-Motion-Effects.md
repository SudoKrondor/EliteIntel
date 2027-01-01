# StarVizion: Bewegung und Effekte

Zwei Knoten machen eine Zeichnung lebendig. Eine **Kinesis** sagt, wo sie ist und wie sie sich bewegt. Eine **Glia** lässt
sie leuchten, verschwimmen und verblassen. Drücke **+ Kinesis** oder **+ Glia** und lass den Knoten auf eine
[Synapse](StarVizion-Synapses) fallen. Einer davon kann mehreren Synapsen dienen.

**0 bedeutet aus.** Jeder Effekt beginnt bei 0 und wirkt, sobald du ihm eine Zahl gibst.

---

## Kinesis: Position und Bewegung

![Der Knoten einer Kinesis](images/sv-kinesis-node.png)

### Position (Place)

| Einstellung | Was sie tut |
|---|---|
| **Position X**, **Position Y** | Wo die Zeichnung ist. Bei **Fit** (einpassen) sind 100 % der Rand des Fensters. |
| **Rotation** | Dreht sie im Uhrzeigersinn, in Grad. |
| **Scale X**, **Scale Y** | Wie groß sie ist. Unter 0 ist sie gespiegelt. |
| **Pivot X**, **Pivot Y** | Der Punkt, an dem sie platziert wird, um den sie sich dreht und von dem aus sie wächst. |

**Den Pivot (Drehpunkt) zu kennen lohnt sich.** Ein Balken, der nach oben wachsen soll, braucht seinen Pivot an der
Unterkante, ein Zeiger an seinem Fuß. Bleibt er in der Mitte, wächst ein Balken in beide Richtungen, und ein Zeiger
dreht sich wie ein Propeller.

### Übergänge (Transitions)

Sie laufen ab, wenn eine Zeichnung oder ein Text kommt, etwa der nächste Super Chat.

| Einstellung | Was sie tut |
|---|---|
| **Typewriter** | Schreibmaschine: tippt einen Text, mit so vielen Buchstaben pro Sekunde. |
| **Fade in** | Wie viele Sekunden das Einblenden dauert. |
| **Slide in**, **Slide from** | Wie viele Sekunden das Hereingleiten dauert und von welcher Seite es kommt. |
| **Leave same way** | Sie geht so hinaus, wie sie hereinkam. |

### Animationen (Animations)

Sie laufen die ganze Zeit.

| Einstellung | Was sie tut |
|---|---|
| **Wave**, **Wave speed** | Welle und ihr Tempo: wippt auf und ab. In einem Text tut das jeder Buchstabe. |
| **Shake** | Zittert umher. |
| **Scroll long** | Eine Zeile, die zu lang für das Fenster ist, läuft durch wie ein Newsticker. |

---

## Glia: Leuchten, Unschärfe und Farbe

![Der Knoten einer Glia und was sie mit einer Form macht](images/sv-glia-node.png)

| Gruppe | Was sie tut |
|---|---|
| **Opacity and blending** | Wie deckend sie ist und wie sie sich mit dem mischt, was im selben Vizlet dahinter liegt: **Normal**, **Add** (addieren), **Screen** (negativ multiplizieren) oder **Multiply** (multiplizieren). |
| **Outer glow** | Licht um sie herum. |
| **Inner glow** | Licht innerhalb ihres Randes. |
| **Drop shadow** | Ein Schatten dahinter. |
| **Blur** | Macht sie unscharf. |
| **Gradient** | Farbverlauf von einer Farbe zur anderen, in einer Linie oder von der Mitte aus. |
| **Edge fade** | Lässt sie zu den Rändern hin verblassen. |
| **Colour tint** | Färbt alles ein. |
| **Pulse and flicker** | Lässt das Licht an- und abschwellen oder flackern wie eine kaputte Lampe. |

Klicke auf die Leiste von **Gradient**, um eine Farbe hinzuzufügen, zieh eine, um sie zu verschieben, und zieh sie nach
unten aus der Leiste, um sie zu entfernen.

> **Flackern und lichtempfindliche Epilepsie.** Schnelles Flackern kann bei manchen Menschen Anfälle auslösen, auch unter
> deinen Zuschauern. Halte es langsam und klein, oder lass es aus.

---

## Lass deinen Controller steuern

Alles hier kann einer Achse oder einem Button folgen. Schalte neben der Einstellung **In Synapse** ein, und die Synapse
bekommt eine Zeile dafür. Lass deinen Schubregler auf **Outer glow** fallen, und je weiter du ihn schiebst, desto heller
leuchtet es.
