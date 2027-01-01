# StarVizion: Dein erstes Vizlet bauen

In zehn Minuten baust du einen Punkt, der deinem Stick folgt und aufleuchtet, wenn du den Trigger drückst. Dabei lernst
du jede Art von Baustein kennen, die StarVizion hat.

![Der Aufbau des ganzen Vizlets im Editor, vom leeren Fenster bis zum Punkt auf einem Radarraster](images/sv-tutorial-build.png "player")

Der ganze Aufbau, vom leeren Fenster bis zum fertigen Vizlet, dauert hier 80 Sekunden. Das Video hat keinen Ton. Öffne es im
Vollbild, um die Beschriftungen zu lesen; jeder Schritt wird unten erklärt.

---

## Wie alles zusammenhängt

Du baust, indem du **Knoten** (Nodes) verbindest, von links nach rechts:

| Knoten | In einem Satz |
|---|---|
| **Device** (Gerät) oder **Plugin** | Woher die Live-Daten kommen: dein Stick oder dein Stream. |
| **Engram** | *Was* gezeichnet wird: eine Form, ein Text oder ein Ton. |
| **Synapse** | Verbindet beides: *was sich ändert*, wenn sich die Daten ändern. |
| **Kinesis** | *Wo* es ist und wie es sich bewegt. |
| **Glia** | Wie es *leuchtet*, verschwimmt und verblasst. |
| **Vizlet** | Das Fenster, in dem alles landet. |

Jede Verbindung ist ein Puzzleteil. Was zusammenpasst, hat dieselbe Form, und wenn etwas nicht dorthin gehört, wo du es
fallen lässt, sagt eine Zeile über dem Graphen warum. Kaputt machen kannst du nichts: **Strg+Z** (Ctrl+Z) nimmt jeden
Schritt zurück.

---

## 1. Das Fenster anlegen

Öffne **EDITOR** und drücke **+ New Vizlet**. Oben rechts auf deinem Monitor geht ein leeres Fenster mit einem Rahmen
auf. Im Graphen liegt ein einziger Knoten, das Vizlet.

## 2. Einen Punkt machen

Drücke **+ Engram**. Im Graphen erscheint ein orangefarbener Kreis, dessen Name zum Tippen offen ist. Tippe `Dot` und
drücke **Enter**.

## 3. Die Synapse anlegen

1. Drücke **+ Synapse**, tippe `Follow Stick` und drücke **Enter**.
2. Zieh das Teil **Dot** oben rechts am Engram auf **drop here to attach** (zum Anhängen hier ablegen) an der Synapse.
3. Zieh das eigene Teil der Synapse auf **drop an Engram or Synapse here** (Engram oder Synapse hier ablegen) am
   Vizlet-Knoten.

Der Punkt sitzt jetzt in der Mitte deines Fensters.

![Der Punkt an der Synapse und die Synapse am Vizlet](images/sv-tutorial-dot.png)

## 4. Deinen Stick anschließen

1. Such links unter **DEVICES** (Geräte) deinen Stick und zieh sein Symbol auf den Graphen.
2. Bewege den Stick zur Seite und beobachte die Balken unter **AXES** (Achsen). Der Balken, der sich bewegt, ist der
   richtige.
3. Zieh diese Achse auf **drop here to attach** an der Synapse. Sie bekommt dort eine eigene Zeile, auf der
   **Left/right** (links/rechts) steht.
4. Mach dasselbe mit der Achse für vor und zurück. Sie wird zu **Up/down** (hoch/runter).

Bewege den Stick. Der Punkt folgt ihm bis an die Ränder des Fensters.

- **Er läuft verkehrt herum?** Drücke den kleinen runden Knopf neben **Left/right** oder **Up/down**.
- **Es ist überhaupt die falsche Richtung?** Öffne die Liste auf dieser Zeile und wähle eine andere.

Du hast keine **Kinesis** hinzugefügt, und doch ist jetzt eine da. StarVizion hat sie ergänzt, denn Bewegen ist die
Aufgabe einer Kinesis.

![Zwei Achsen eines Sticks an der Synapse, der Punkt außerhalb der Mitte](images/sv-tutorial-axes.png)

## 5. Mit dem Trigger aufleuchten lassen

1. Drücke deinen Trigger und beobachte die Lampen unter **BUTTONS**. Öffne die anderen Achtergruppen, falls du ihn nicht
   siehst.
2. Zieh diesen Button auf die Synapse. Er landet bei **WHEN PRESSED** (wenn gedrückt).
3. **Fill in** (füllen) ist schon an: Der Punkt ist jetzt ein Umriss und füllt sich, wenn du drückst. Klicke auch
   **Light up** (aufleuchten) und **Grow** (wachsen) an.

Die zwei kleinen Bilder zeigen den Punkt **Released** (losgelassen) und **Pressed** (gedrückt). Drücke den Trigger und
sieh es dir im Fenster an.

![WHEN PRESSED mit eingeschaltetem Fill in, Light up und Grow](images/sv-tutorial-when-pressed.png)

## 6. Ringe dahinter legen

1. Drücke noch einmal **+ Engram** und tippe `Rings`.
2. Öffne auf dem Knoten unter **WHAT IT DRAWS** (was es zeichnet) die Form und wähle **Radar**.
3. Zieh sein Teil direkt auf den Vizlet-Knoten. Was sich nicht bewegt, braucht keine Synapse.

Die Liste auf dem Vizlet-Knoten ist die Reihenfolge der Ebenen: **Die oberste Zeile liegt vorn**. Zieh eine Zeile hoch
oder runter, um das zu ändern.

![Das Engram Rings, direkt mit dem Vizlet-Knoten verbunden, unter Follow Stick](images/sv-tutorial-finished.png)

## 7. Fertigstellen

1. Doppelklicke auf den Tab und gib dem Vizlet einen Namen.
2. Zieh sein Fenster dorthin, wo es hingehört.
3. Schalte am Vizlet-Knoten **Show outline** (Rahmen zeigen) aus, und schalte **Click-through** (Klicks durchlassen) ein,
   wenn es über einem Spiel liegt.

---

## Ideen zum Weitermachen

- Lass eine dritte Achse auf die Synapse fallen, zum Beispiel dein Seitenruder: Sie dreht die Zeichnung.
- Drücke **+ Glia**, lass sie auf die Synapse fallen und probiere **Outer glow** (Leuchten nach außen).
- Zieh das Teil neben **BUTTONS** auf eine neue Synapse, an der ein Kreis hängt. Du bekommst eine Lampe für jeden Button
  und kannst sie [als Ring oder Raster anordnen](StarVizion-Synapses#viele-buttons-auf-einmal).
- Öffne eine [Vorlage](StarVizion-Library#die-vorlagen) und sieh dir an, wie sie gebaut ist.
