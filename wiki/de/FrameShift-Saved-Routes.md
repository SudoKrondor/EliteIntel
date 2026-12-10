# FrameShift Command: Gespeicherte Routen

Plotte eine Flottenträger- oder Neutronenroute auf [Spansh](https://spansh.co.uk), importiere sie in den
**Routenplaner** von [FrameShift Command](FrameShift-Command), und es behält sie. FrameShift Command speichert bis zu
20 Routen, bis du sie löschst. Wähl eine per Stimme, und Elite Intel fliegt sie so, wie es seine eigenen Routen
fliegt, während FrameShift Command deinen Fortschritt verfolgt.

---

## Die Route importieren

1. Plotte die Route auf Spansh: **Fleet Carrier** oder **Neutron Plotter**.
2. Lade sie als **JSON** herunter. Einer CSV-Datei fehlen die Systemadressen und Koordinaten, die Elite Intel zum
   Fliegen braucht, und FrameShift Command warnt dich, wenn du eine importierst.
3. Öffne in FrameShift Command den **Routenplaner** und importiere die Datei.

![Routenplaner von FrameShift Command](images/fsc-route-planner.png)

---

## Wählen und fliegen

| Sag | Was passiert |
|---|---|
| *„Liste FrameShift-Routen“*, *„zeige meine gespeicherten Routen“* | Deine gespeicherten Routen im Overlay, nummeriert, jede als TRÄGER oder NEUTRONEN markiert, in der Reihenfolge, in der der Routenplaner sie auflistet. |
| *„Nutze FrameShift-Route 3“*, *„fliege Route 3“* | Lädt Route 3 und beginnt, sie zu fliegen. |
| *„Nächste Seite“*, *„vorherige Seite“* | Blättert die Karte um. |
| *„Schließe die Routenliste“* | Legt die Karte weg. Die Nummern funktionieren weiter. |

![FrameShift-Routen im Overlay](images/ei-overlay-fsc-routes.png)

Das Laden einer Route ersetzt die Träger- oder Neutronenroute, die Elite Intel vorher geplottet hatte. FrameShift
Command beginnt ebenfalls, sie zu verfolgen, als hättest du dort **Route verfolgen** gedrückt, und VEGA sagt das.
Verfolgt FrameShift Command sie nicht (die Route wurde für ein anderes Schiff oder einen anderen Träger geplant),
sagt VEGA dir, warum, und fliegt sie trotzdem.

Routen aus dem Galaxy Plotter werden nicht angeboten: Elite Intel kann eine solche Route nicht ins Spiel übertragen.

### Eine Trägerroute

Für deinen eigenen Flottenträger. Staffelträger werden nicht angeboten.

- **Dein Träger ist auf der Route:** VEGA beginnt dort, wo er ist.
- **Dein Träger ist woanders:** Sie plottet auf Spansh die Anfahrt vom Träger zum Start der Route, mit dem Tritium
  und der Ladung deines Trägers, und die Route schließt daran an. Liegt der Start mehr als 2.000 Lichtjahre vom
  Träger entfernt, sagt sie dir, wie weit es ist, und plottet nichts.
- **Dein Träger ist schon am Ende:** Es gibt nichts zu fliegen.

VEGA nennt das Ziel, die Zahl der Sprünge und das Tritium. Dann fliegst du sie wie gewohnt:
*„nächstes Carrier-Ziel eingeben“* in der Galaxiekarte des Trägers. Siehe [Navigation](Navigation-Assistance).

### Eine Neutronenroute

- **Du bist auf der Route:** VEGA beginnt dort, wo du bist.
- **Du bist woanders:** Der erste Plot bringt dich zum Start der Route.

VEGA nennt das Ziel und die Zahl der Wegpunkte. Dann fliegst du sie wie gewohnt:
*„Route zum nächsten Neutronenstern-Wegpunkt zeichnen“*.

---

## Wenn es nicht funktioniert

| Du hörst | Was zu tun ist |
|---|---|
| In FrameShift sind keine Träger- oder Neutronenrouten gespeichert | Importiere eine in den Routenplaner von FrameShift Command. |
| Diese Route hat keine Systemadressen | Sie wurde aus einer CSV-Datei importiert. Lade sie bei Spansh als JSON herunter und importiere sie erneut. |
| Diese Route ist in FrameShift nicht mehr gespeichert | Sie wurde in FrameShift Command gelöscht. Frag noch einmal nach der Liste. |
| Wir sind schon am Ende dieser Route | Es ist nichts mehr zu fliegen. |
| FrameShift folgt einem anderen Commander | Lade in beiden Apps denselben Kommandanten. |
| FrameShift hat nicht geantwortet oder ist nicht verbunden | Siehe [Mit Elite Intel](FrameShift-Elite-Intel#wenn-es-nicht-funktioniert). |
