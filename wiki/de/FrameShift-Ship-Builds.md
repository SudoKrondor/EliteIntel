# FrameShift Command: Schiffs-Builds

Du planst ein Schiff unter **Schiffe und Konfigurationen** in [FrameShift Command](FrameShift-Command) und speicherst
es. Dann brauchst du die Teile. VEGA fragt FrameShift Command, was noch fehlt, findet, wo es zu kaufen ist, plottet
die Route und hält eine Einkaufsliste im Overlay, auf der sie Teile abhakt, sobald du sie kaufst.

![FrameShift Command, Schiffe und Konfigurationen, Gespeicherte Builds](images/fsc-ship-builds.png)

---

## Einen Build wählen

| Sag | Was passiert |
|---|---|
| *„Zeige meine Schiffs-Builds“* | Deine gespeicherten Builds im Overlay, nummeriert. Builds aus dem Schiff, das du gerade fliegst, kommen zuerst. |
| *„Besorge Teile für Build 2“*, *„kaufe Teile für Build 2“* | Händler für Build 2. |
| *„Teile für dieses Schiff“*, *„finde Teile für dieses Schiff in FrameShift“* | Händler für den Build, den du aus dem Schiff gemacht hast, das du gerade fliegst. Gibt es mehrere Builds für diesen Rumpf, kommen sie auf die nummerierte Karte, damit du wählst. |
| *„Nächste Seite“*, *„vorherige Seite“* | Blättert die Karte um. |
| *„Schließe die Build-Liste“* | Legt die Karte weg. Die Nummern funktionieren weiter. |

Builds werden per Nummer gewählt, nicht per Name. Zwei Builds für einen Rumpf sind normal („Anaconda Kernbergbau“,
„Anaconda Laserbergbau“), und eine Nummer wird nie falsch verstanden.

![Schiffs-Builds im Overlay](images/ei-overlay-ship-builds.png)

Nur Builds, die du **gespeichert** hast, zählen. Ein ungespeicherter Entwurf im **Build-Planer** bleibt unberührt.

---

## Was VEGA ausrechnet

FrameShift Command vergleicht den Build mit dem Schiff, aus dem er entstand, oder mit dem Schiff, das du gerade
fliegst, und ordnet jedes Teil einer von drei Gruppen zu:

- **Zu kaufen:** nicht eingebaut und nicht eingelagert.
- **Eingelagert:** Es gehört dir schon. VEGA sagt dir das und schickt dich dafür nicht einkaufen.
- **Nur Engineering:** eingebaut, aber noch nicht so modifiziert, wie der Build es verlangt. Siehe
  [Engineering](FrameShift-Engineering).

Dann findet VEGA die Händler, passend zu dem Schiff, das du jetzt fliegst: seinem Landeplatz und seiner
Sprungreichweite. Du musst nicht das Schiff fliegen, für das die Teile sind. Kauf ein Modul dort, wo es verkauft
wird, lagere es ein und lass es dann zu deinem Schiff oder deinem Träger überführen.

Sie plant bis zu drei Halte, in dieser Reihenfolge:

1. **Einer Macht verpflichtet?** Der nächste Stronghold Carrier dieser Macht, wenn er höchstens sechs Sprünge
   entfernt ist.
2. **Elite in einem beliebigen Rang?** Jameson Memorial in Shinrarta Dezhra, wenn es höchstens sechs Sprünge
   entfernt ist.
3. **Dann** die Stationen mit den meisten übrigen Teilen, im Umkreis von 500 Lichtjahren, die nächsten zuerst. Es
   zählen nur Stationen mit Ausrüstungsdaten aus den letzten sieben Tagen.

---

## Was du hörst und siehst

Eine Zusammenfassung: wie viele Teile, was sie insgesamt kosten (und dein Guthaben, wenn es nicht reicht), der erste
Halt und wie viele Teile es dort gibt, wie viele weitere Halte, und was kein Halt verkauft. Dann die Teile, die schon
eingelagert sind, die Module, die nur noch Engineering brauchen, und dass du zuerst den Rumpf brauchst, falls du
keinen besitzt.

VEGA plottet die Route zum ersten Halt und setzt dort eine Erinnerung für die Ausrüstung.

Die Einkaufsliste kommt ins Overlay: jeder Halt, die Teile, die du dort kaufst, dann die Teile, die kein Halt
verkauft. Sie erscheint, solange du zu einem Halt unterwegs bist oder im System eines Halts, damit sie deine anderen
Karten den Rest der Zeit nicht verdeckt.

![Einkaufsliste im Overlay](images/ei-overlay-build-parts.png)

**Kauf ein Teil, und es verschwindet von der Liste**, ob du es einbaust oder einlagerst, auch wenn die Karte gerade
verborgen ist. Du musst nichts sagen.

Um zu sehen, was noch fehlt, frag noch einmal nach den Teilen des Builds: Das erstellt auch eine frische Liste.
*„Leere die Einkaufsliste“* verwirft sie.

Dann modifizierst du ihn: *„modifiziere Build 2“*. Siehe [Engineering](FrameShift-Engineering).

---

## Guardian- und Powerplay-Module

- **Guardian**-Module müssen zuerst bei einem Guardian-Technologiehändler freigeschaltet werden. Danach werden sie
  bei Stronghold Carriern verkauft, im Jameson Memorial und an Stationen mit einem Guardian-Technologiehändler. Elite
  Intel kann nicht erkennen, ob du eines freigeschaltet hast, also erinnert VEGA dich daran.
- **Powerplay**-Module werden nur bei den Stronghold Carriern der jeweiligen Macht verkauft, an Kommandanten, die
  ihr verpflichtet sind und genug Verdienste haben. VEGA sagt, dass der Kauf von deinem Powerplay-Rang abhängt.

---

## Wenn es nicht funktioniert

| Du hörst | Was zu tun ist |
|---|---|
| FrameShift folgt einem anderen Commander | Lade in beiden Apps denselben Kommandanten. |
| In FrameShift gibt es keine gespeicherten Schiffs-Builds | Erstelle einen unter **Schiffe und Konfigurationen** und speichere ihn. |
| FrameShift hat keinen Build für dieses Schiff | FrameShift Command öffnet seinen **Build-Planer**, bereit für einen neuen. |
| FrameShift hat für dieses Schiff noch keine aufgezeichnete Ausstattung | Geh an Bord des Schiffs oder öffne seine Ausrüstung, damit das Journal sie aufzeichnet. |
| FrameShift kann diesen Build nicht lesen | Öffne ihn unter **Schiffe und Konfigurationen**: Etwas darin passt nicht mehr zum Katalog. |
| FrameShift hat das Journal noch nicht geladen | Warte, bis FrameShift Command deine Journale fertig gelesen hat. |
| FrameShift zeigt simulierte Daten | FrameShift Command läuft in seiner simulierten Wiedergabe. Verbinde dort wieder deinen Journal-Ordner. |
| Für [Build] ist nichts mehr zu kaufen | Du hast alle Teile. VEGA sagt dir trotzdem, was eingelagert ist und was Engineering braucht. |
| Sie besitzen diesen Rumpf noch nicht | Kauf das Schiff zuerst in einer Werft. Die Teile können eingelagert warten. |
| FrameShift hat nicht geantwortet oder ist nicht verbunden | Siehe [Mit Elite Intel](FrameShift-Elite-Intel#wenn-es-nicht-funktioniert). |
