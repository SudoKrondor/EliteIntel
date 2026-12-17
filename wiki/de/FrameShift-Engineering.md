# FrameShift Command: Engineering

[FrameShift Command](FrameShift-Command) kennt die Baupläne, die Ingenieure, wo sie arbeiten, welche du freigeschaltet
hast und welche Materialien du besitzt. Frag per Stimme, und VEGA macht daraus eine Reise: welcher Ingenieur zuerst,
was dort zu modifizieren ist und welche Materialien dir noch fehlen.

---

## Einen gespeicherten Build modifizieren

Der Schritt nach dem [Kauf der Teile](FrameShift-Ship-Builds): Dein Build verlangt Modifikationen, die deine Module
noch nicht haben.

| Sag | Was passiert |
|---|---|
| *„Modifiziere Build 2“*, *„Ingenieure für Build 2“* | Der Modifikationsplan für Build 2 aus deiner [Build-Liste](FrameShift-Ship-Builds#einen-build-wählen). |
| *„Welche Modifikationen fehlen diesem Schiff?“*, *„modifiziere dieses Schiff mit FrameShift“* | Der Plan für den Build, der aus dem Schiff entstand, das du gerade fliegst. Gibt es mehrere Builds für diesen Rumpf, kommen sie auf die nummerierte Karte, damit du wählst. |
| *„Finde einen Materialhändler für die Modifikationen“* | Plottet zum nächsten Materialhändler für die Tauschgeschäfte, die der Plan vorschlägt. |
| *„Leere den Modifikationsplan“* | Verwirft den Plan. |

FrameShift Command öffnet seinen **Engineering-Planer**, während es antwortet. Es liest nur: Es heftet keinen
Bauplan an und ändert nichts.

### Was FrameShift Command ausrechnet

Es vergleicht den Build mit dem Schiff, aus dem er entstand, oder mit dem Schiff, das du gerade fliegst. Ein Modul
fällt weg, wenn dasselbe Modul in diesem Slot den Bauplan schon hat, im verlangten Grad oder höher, mit dem
experimentellen Effekt, falls der Build einen verlangt. Für jedes übrige Modul wählt es den Ingenieur: einen, der
dieses Modul in diesem Grad anbietet, die freigeschalteten zuerst, dann die nächsten.

### Was du hörst und siehst

VEGA sagt, wie viele Module Arbeit brauchen, bei wie vielen Ingenieuren, und den ersten Halt: den nächsten
freigeschalteten Ingenieur, der Arbeit für dich hat, mit der Zahl der Module dort. Dann, wo es zutrifft:

- dass Ingenieure, die der Plan braucht, noch gesperrt sind, und dass **Engineering → Freischaltbaum** in FrameShift
  Command zeigt, wie du sie freischaltest (*„öffne den Freischaltbaum in FrameShift“*);
- ein Modul, das kein Ingenieur auf den Grad bringt, den der Build verlangt;
- wie viele Materialien dir fehlen und wie viele davon ein Tausch abdeckt.

Sie plottet die Route zum ersten Halt und setzt dort eine Erinnerung mit den Bauplänen und Graden, die zu
modifizieren sind.

Der Plan kommt als **BUILD-ENGINEERING** ins Overlay: eine Überschrift für jeden Ingenieur mit seinem System, die
Module, die dort zu modifizieren sind, mit Bauplan und Grad, dann die Module, die kein Ingenieur schafft, die
Materialien, die dir fehlen, mit deinem Bestand, und die Tauschgeschäfte. Wie die Einkaufsliste erscheint er, solange
du zu einem seiner Ingenieure unterwegs bist oder in dessen System, damit er deine anderen Karten den Rest der Zeit
nicht verdeckt.

![Modifikationsplan im Overlay](images/ei-overlay-build-engineering.png)

**Modifiziere ein Modul auf seinen Grad, und es verschwindet aus dem Plan.** Du musst nichts sagen.

### Fehlende Materialien

FrameShift Command schlägt Tauschgeschäfte aus Materialien vor, von denen du mehr als genug hast und die der Plan
nicht braucht, höchstens eines für jedes fehlende Material. Sag *„finde einen Materialhändler für die
Modifikationen“*, und VEGA plottet zum nächsten Materialhändler der richtigen Art (roh, hergestellt oder kodiert),
mit den Tauschgeschäften in der Ankunftserinnerung.

---

## Einen Ingenieur für ein Modul finden

- *„Wer kann mein FSD auf Grad 5 modifizieren?“*
- *„Nächster Ingenieur für meine Schilde.“*
- *„Finde einen Ingenieur für meine Schubdüsen.“*
- *„Welche Ingenieure bearbeiten Energieverteiler?“*

VEGA erkennt an dem, was dein Schiff eingebaut hat, welches Modul du meinst. Kurznamen funktionieren: FSD, AFMU, SCB,
HRP, MRP, DSS. *„Schilde“* ist der Schildgenerator, nicht die Schildzellenbank. Nennst du keinen Grad, bekommst du
jeden Ingenieur, der daran arbeitet.

FrameShift Command antwortet mit den Ingenieuren, die es anbieten, die freigeschalteten zuerst, dann die nächsten,
bis zu zwölf. VEGA sagt, wie viele es sind und welcher freigeschaltete am nächsten ist, und legt sie als
**INGENIEURE** ins Overlay, nummeriert: jeder mit dem Grad, den er anbietet, seinem System und seiner Entfernung, und
**GESPERRT** bei einem, den du noch nicht freigeschaltet hast.

| Sag | Was passiert |
|---|---|
| *„Navigiere zu Ingenieur 2“* oder *„navigiere zu Nummer 2“* | Plottet die Route und setzt an der Basis des Ingenieurs eine Erinnerung mit Modul und Grad. |
| *„Nächste Seite“*, *„vorherige Seite“* | Blättert die Karte um. |
| *„Schließe die Ingenieursliste“* | Legt die Karte weg. Die Nummern funktionieren weiter. |

Kann es nur ein Ingenieur, plottet VEGA sofort. Ist ein Ingenieur gesperrt, sagt sie das beim Plotten.

Für ein Modul, das du nicht eingebaut hast, sieh stattdessen auf der Seite **Engineering** von FrameShift Command
nach.

---

## Wenn es nicht funktioniert

| Du hörst | Was zu tun ist |
|---|---|
| An [Build] ist nichts mehr zu modifizieren | Jedes Modul ist so modifiziert, wie der Build es verlangt. |
| Kein Ingenieur bietet [Modul] mit Grad [5] an | Frag nach einem niedrigeren Grad oder prüfe den Bauplan in FrameShift Command. |
| Kein Ingenieur bearbeitet [Modul] | Dieses Modul lässt sich nicht modifizieren. |
| Auf diesem Schiff ist [Modul] nicht eingebaut | Nenn ein Modul, das du eingebaut hast. |
| Ich kenne die Module dieses Schiffs noch nicht | Öffne die Ausrüstung oder lade das Spiel neu, damit das Journal die Ausstattung aufzeichnet. |
| FrameShift folgt einem anderen Commander | Lade in beiden Apps denselben Kommandanten. |
| FrameShift hat nicht geantwortet oder ist nicht verbunden | Siehe [Mit Elite Intel](FrameShift-Elite-Intel#wenn-es-nicht-funktioniert). |

Experimentelle Effekte werden auf Englisch genannt, egal in welcher Sprache: Für sie gibt es noch keine Übersetzung.
