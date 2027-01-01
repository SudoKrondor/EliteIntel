# StarVizion: Controller

StarVizion zeigt jeden Joystick, jeden Schubregler, alle Pedale, Lenkräder, Gamepads und Button-Boxen, die dein Computer
kennt. Es liest sie nur und kommt deshalb keinem Spiel und keinem anderen Programm in die Quere.

---

## Einen Controller in den Graphen holen

Zieh unter **Input sources → DEVICES** (Eingabequellen, Geräte) sein Symbol auf den Graphen. Ein grüner Punkt bedeutet,
dass er verbunden ist.

![Ein Geräteknoten mit Achsen und Buttons](images/sv-device-node.png)

- **AXES** (Achsen) hat einen Balken für jede Achse, der sich von der Mitte aus füllt. Bewege etwas und sieh, welcher
  Balken reagiert.
- **BUTTONS** hat eine Lampe für jeden Button, in Achtergruppen. Die vier Richtungen eines Hats sind die letzten Buttons.
- **In use only** (nur benutzte) blendet alles aus, was nicht verbunden ist.
- **DEVICE INFO** zeigt die Einzelheiten und lässt dich ein anderes Symbol wählen.

Doppelklicke auf den Titel, um dem Gerät einen eigenen Namen zu geben, etwa `Left stick`. Klicke auf den Namen einer
Achse oder eines Buttons, um auch diese zu benennen, etwa `Yaw` oder `Trigger`. Die Namen gelten in jedem Vizlet und in
[Formeln](StarVizion-Formulas).

---

## Was du mit einer Achse oder einem Button machst

Zieh sie auf eine [Synapse](StarVizion-Synapses):

- **Eine Achse** auf **drop here to attach** (zum Anhängen hier ablegen) bewegt oder dreht die Zeichnung. Auf einer der
  Zeilen, etwa **Width** (Breite), ändert sie genau das.
- **Ein Button** kommt auf **WHEN PRESSED** (wenn gedrückt), und du wählst, was passiert.
- **Das Teil neben BUTTONS** oder neben einer Achtergruppe bringt alle diese Buttons auf einmal mit.

Eine Achse läuft von −1 bis 1, mit 0 in der Mitte. Ein Schubregler steht meist an einem Ende auf −1 und am anderen auf 1.

---

## Ein anderes Gerät wählen

Du hast einen neuen Stick, oder eine Vorlage oder das Vizlet eines Freundes wurde mit einem anderen gebaut. Du musst
nichts neu bauen:

1. Öffne oben auf dem Knoten des Geräts die Auswahl und wähle deines. Oder lass das Symbol deines Geräts auf den Knoten
   fallen.
2. Sind die beiden nicht dasselbe Modell, öffnet sich **MATCH SIGNALS** (Signale zuordnen), mit einer Zeile für jede
   Achse und jeden Button in Benutzung.
3. Drücke **Move it** (bewegen) und bewege die Achse, oder **Press it** (drücken) und drücke den Button. Oder wähle aus
   der Liste. **Esc** bricht ab.

![MATCH SIGNALS, eine Achse ist noch zuzuordnen](images/sv-match-signals.png)

Das Fragezeichen am Titel des Knotens sagt, was los ist:

| Dort steht | Bedeutung |
|---|---|
| **unplugged** | Nicht eingesteckt: Das Gerät war schon einmal hier. Steck es ein, und alles läuft weiter. |
| **missing** | Fehlt: Das Vizlet wurde mit einem Gerät gebaut, das dieser Computer nie hatte. Wähle deines. |
| **2 to match** | Zwei Achsen oder Buttons brauchen noch einen Platz auf dem neuen Gerät. |

---

## Zweimal dasselbe Modell

Zwei gleiche Sticks werden an ihrer Seriennummer unterschieden. Haben deine keine, fragt StarVizion eventuell, welcher
welcher ist: Bewege einen, beobachte die kleinen Balken und antworte mit **Yes** (ja) oder **No** (nein).

---

## Linux: ein Controller, der nicht auftaucht

Linux hält nicht jedes Gerät für einen Joystick, zum Beispiel manche Handbremsen, Pedale und Button-Boxen. Erkennt
StarVizion so eines, steht sein Name unter den Symbolen in **Input sources**, zusammen mit einem Befehl:

1. Drücke **Copy** (kopieren).
2. Füge den Befehl in ein Terminal ein und führe ihn aus. Er fragt nach deinem Passwort. Das machst du nur einmal.
3. Das Gerät erscheint sofort, ohne Neustart.

![Der Befehl für einen Controller, den Linux verbirgt](images/sv-linux-hidden-controller.png)

StarVizion führt den Befehl nie selbst aus. Er gibt dir nur Zugriff auf genau dieses Modell.

---

## Noch nicht dabei

Tastatur und Maus sind in dieser Version keine Eingabequellen.
