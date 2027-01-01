# StarVizion: Der Editor

Im Tab **EDITOR** baust du. Jedes Vizlet öffnet sich mit seinem Graphen in einem eigenen Tab, und sein echtes Fenster
auf deinem Desktop ändert sich, während du arbeitest. Es gibt kein OK und kein Übernehmen.

![Der Editor mit seinen drei Bereichen](images/sv-editor.png)

---

## Die Bereiche des Bildschirms

**Links: Input sources (Eingabequellen).** Alles, was Live-Daten hereinbringt. **DEVICES** sind deine Controller,
**PLUGINS** sind YouTube, Twitch und Streaming. Zieh ein Symbol auf den Graphen, um es zu benutzen. Das Suchfeld findet
ein Gerät, eine Achse, einen Button oder ein Element nach seinem Namen.

**Mitte: der Graph.** Ein Tab für jedes offene Vizlet und jeden offenen HoloFrame. Zieh einen Tab an einen Rand, um zwei
nebeneinander zu sehen, oder aus der Leiste heraus, damit er frei schwebt. Ein Doppelklick darauf benennt das Vizlet um.

**Rechts: der Bereich, der anfangs eingeklappt ist.** Er hat drei Tabs:

- **Library** (Bibliothek) enthält die Vorlagen und die Teile, die du gespeichert hast. Zieh eines auf den Graphen.
- **Selected Node** (ausgewählter Knoten) zeigt jede Einstellung des Knotens, den du angeklickt hast.
- **Vizlet Window** zeigt die Einstellungen des [Fensters](StarVizion-On-Screen#das-fenster-des-vizlets).

**Die Werkzeugleiste** hat **+ New Vizlet**, **+ New Vizlet from template** (neues Vizlet aus Vorlage), dann
**+ Engram**, **+ Synapse**, **+ Glia** und **+ Kinesis** sowie **Make Cortex** (Cortex erstellen).

---

## Sich bewegen

| Ziel | So geht es |
|---|---|
| Graphen verschieben | Mausrad, oder den leeren Graphen ziehen |
| Zoomen | **Strg** (Ctrl) + Mausrad, oder die Schaltflächen unten rechts |
| Alles sehen | **Fit all** (alles einpassen) |
| Einen Knoten finden | **Strg+F**, einen Teil des Namens tippen, **Enter** für den nächsten |
| Einen Knoten verkleinern | Doppelklick auf seine Titelleiste |
| Einen Knoten verbreitern | An seinem Rand ziehen |

---

## Verbinden

- **Zieh ein Teil** an seinem Namen auf einen Steckplatz oder auf eine Zeile, auf der **drop here** (hier ablegen)
  steht.
- Ein Teil kann in beliebig viele Steckplätze.
- **Abnehmen** kannst du es, indem du es von seinem Steckplatz wegziehst, oder mit dem **×** daneben.
- Passt ein Teil irgendwo nicht hin, ändert sich nichts, und eine Zeile über dem Graphen sagt warum.
- **Klicke auf den Namen eines Teils**, um umzubenennen, wofür es steht. Formeln, die den Namen benutzen, ändern sich
  mit.

---

## Auswählen, kopieren und löschen

| Ziel | So geht es |
|---|---|
| Mehrere Knoten auswählen | **Strg**+Klick, oder **Strg** halten und einen Rahmen ziehen. **Umschalt** geht auch. |
| Duplizieren, mit denselben Verbindungen | **Strg+D** |
| In dieses oder ein anderes Vizlet kopieren | **Strg+C**, dann **Strg+V** im anderen Graphen |
| Löschen | **Entf** oder **Rücktaste** |
| Rückgängig und wiederholen | **Strg+Z**, und **Strg+Y** oder **Strg+Umschalt+Z** |
| Alles andere | Rechtsklick auf den Knoten |

Rückgängig reicht bis zu 500 Schritte zurück, bis du StarVizion schließt.

---

## Zahlenfelder

Zieh eine Zahl nach links oder rechts, um sie zu ändern, drücke die Pfeiltasten, oder klicke darauf und tippe. Halte
**Umschalt** für größere und **Alt** für feinere Schritte.

---

## Cortexes: einen Teil wegfalten

Wird ein Graph groß, pack einen Teil davon in einen **Cortex**, einen Rahmen mit Namen.

1. Wähle die Knoten aus.
2. Drücke **Make Cortex** und tippe einen Namen.
3. **Collapse** (einklappen) macht daraus einen kleinen Knoten, und **Expand** (ausklappen) öffnet ihn wieder.

![Ein Cortex, ausgeklappt und eingeklappt](images/sv-cortex.png)

Alles darin arbeitet weiter. **Ungroup** (Gruppierung aufheben) entfernt den Rahmen und lässt die Knoten stehen. Einen
ganzen Cortex kannst du in ein anderes Vizlet kopieren, in der Library speichern oder
[exportieren](StarVizion-Sharing-Backups#teilen-was-du-gebaut-hast). Der Vizlet-Knoten kann nicht in einen Cortex, und
ein anderer Cortex auch nicht.

---

## Wenn etwas nicht stimmt

**Problems** in der unteren Leiste zeigt, wie viele Dinge zu beheben sind: eine Formel mit einem Fehler oder ein
Controller, der nicht eingesteckt ist. **Show in graph** (im Graphen zeigen) öffnet das richtige Vizlet und wählt den
Knoten aus. Bis du eine Formel berichtigst, bleibt die Zeichnung so, wie sie war, als die Formel zuletzt funktionierte.
