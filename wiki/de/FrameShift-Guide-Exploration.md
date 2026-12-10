# FrameShift Command: Erkundung und Exobiologie

Die Seite **Erkundung** von [FrameShift Command](FrameShift-Command) verfolgt deine Erkundung anhand des
Spieljournals: die Himmelskörper im aktuellen System, deine Route, die Arten, die du beprobst, und was deine noch
nicht verkauften Daten wert sind. Sie funktioniert offline. Zwei Online-Dienste, EDSM und Canonn, ergänzen sie, wenn
du sie einschaltest.

Die Seite hat vier Reiter: **Übersicht**, **Aktive Route**, **System & Himmelskörper** und **Exobiologie**. Der
Knopf **Verlauf & Entdeckungen** und das Zahnrad (Einstellungen) sitzen oben.

---

## Übersicht

![Übersicht der Erkundung](images/fsc-guide-explorer-overview.png)

- **Aktuelles System** listet die Himmelskörper, solche mit biologischen Signalen zuerst, mit Typ, Signalen, wie weit
  du sie untersucht hast, Entfernung vom Ankunftspunkt und geschätztem Wert. **Alle Himmelskörper ansehen** zeigt den
  Rest. Die Markierung oben sagt, ob der Systemscan vollständig ist. Klicke auf einen Himmelskörper für seine
  Details.
- **Route** zeigt deine geplottete Route und wie viele Systeme noch übrig sind. **Routenplaner öffnen** öffnet den
  Reiter **Aktive Route**.
- **Exobiologie-Funde** listet die Arten auf den Himmelskörpern des aktuellen Systems, wie sicher sich FrameShift
  Command bei jeder ist (von **Identifiziert** bis hinunter zu **Vorhergesagt** und reinen Signalen), deine Proben und
  den Basiswert.

### Einnahmenschätzungen

Der Streifen oben in **Übersicht** und **Exobiologie** zeigt **Kartografie (geschätzt)** und
**Exobiologie (geschätzt)**: was die Daten wert sind, die du noch nicht verkauft hast, seit deinem letzten Verkauf
oder deinem letzten Tod. Jeder Eintrag hat zwei Zahlen:

- **Basis**: der Wert ohne Boni.
- **Mit Erstbonus***: der Wert, wenn jede Analyse eine Erstprotokollierung ist, das Fünffache der Basis. Das ist der
  beste Fall, kein Versprechen.

Das sind Schätzungen. Die Credits bekommst du erst, wenn du die Daten verkaufst, und Teilverkäufe oder fehlende
Journale können sie verfälschen.

---

## Aktive Route

**Aktive Route** folgt jeweils einer Route. Wähle sie unter **Routenmodus**:

| **Routenmodus** | Die Route |
|---|---|
| **Route im Spiel** | Die im Spiel geplottete Route. FrameShift Command liest sie nur: Plotte oder lösche sie im Spiel. |
| **Importierte CSV** | Eine Route aus einer Spansh-`.csv`-Datei. Klicke auf **CSV importieren** und wähle die Datei. |
| **Gespeicherte Ziele** | Deine eigene Liste. Gib einen **Systemname** ein und klicke auf **Ziel hinzufügen**. |

- **Routenstopps** listet jedes System, markiert als aktuell, besucht oder nicht besucht, mit einem Kopierknopf.
- **Routenübersicht** zeigt den nächsten Wegpunkt, die verbleibenden Sprünge und die Entfernung sowie das Endziel.
- Klicke auf einen Stopp, um ihn unter **Ausgewählter Wegpunkt** zu sehen: seinen Stern, seine Entfernung von dir, ob
  du ihn besucht hast und ob er schon vor dir entdeckt wurde.
- **Route exportieren** speichert die Route als CSV-Datei.

Gespeicherte Ziele und importierte Routen ändern nie die Route im Spiel: Plotte sie dort selbst. Diese Route ist auch
getrennt vom Routenplaner der Seite **Navigation**: siehe
[Routenplaner und Flottenträger](FrameShift-Guide-Navigation-Carrier).

Bei eingeschaltetem EDSM hat ein Zielname in warmem Rot keinen EDSM-Eintrag, einer in Grau ist EDSM bekannt. Kein
EDSM-Eintrag beweist nicht, dass noch niemand dort war.

---

## System & Himmelskörper

Wähle unter **Erfasstes System** ein beliebiges System, das du erfasst hast (das aktuelle ist mit
**Live-Position** markiert). Die Tabelle **Himmelskörper im System** listet jeden Himmelskörper mit Typ, Entfernung
vom Ankunftspunkt, Scanzustand (kartiert, gescannt oder nur Signal), biologischen Signalen, Atmosphäre und
Schwerkraft sowie geschätztem Wert. **Himmelskörper suchen** und **Himmelskörper-Kategorie** grenzen die Liste ein.
**Details** öffnet einen Himmelskörper, und der Blatt-Knopf öffnet ihn im Reiter **Exobiologie**.

---

## Exobiologie

![Reiter Exobiologie mit einer verfolgten Art](images/fsc-guide-exobiology.png)

### Eine Art beproben

1. Wähle den Himmelskörper unter **Erfassten Himmelskörper wählen**. **Aktueller Himmelskörper** zeigt Atmosphäre,
   Schwerkraft, Temperatur und biologische Signale.
2. **Exobiologie-Assistent** listet die Arten, die dort wachsen könnten, jede mit ihren Belegen. Ein Gattungssignal
   allein sagt nicht, welche Art es ist: Vorhersagen aus den Bedingungen des Himmelskörpers sind Möglichkeiten, keine
   Funde.
3. Klicke bei der Art, die du beprobst, auf **Art verfolgen**. **Verfolgte Arten** zeigt deine Proben (von 3) und
   ihren Basiswert.
4. **Biologische Untersuchung** listet jede Art auf dem Himmelskörper mit ihren Proben und ihrem Status.

### Der Tracker

**Oberflächen-Tracker** (umschalten mit **Vorhersagen zeigen**) zeigt deinen Kurs, deine Position, die nächste
Probe, die du genommen hast, und den Abstand, den du davon brauchst, bevor die nächste Probe zählt. Er arbeitet nur
mit deinen erfassten Proben.

**Tracker abdocken** öffnet dieselbe Führung in einem kleinen eigenen Fenster, sodass du sie neben dem Spiel behalten
kannst. Dafür brauchst du die Desktop-App (Windows oder Linux), nicht den Browser.

---

## Verlauf & Entdeckungen

**Verlauf & Entdeckungen** öffnet **Erkundungsverlauf & Entdeckungen** mit drei Reitern: **Verlauf** (was du
beobachtet hast), **Checkliste** (die Organismen, die du erfasst hast) und **Verkäufe**. Suche nach System,
Himmelskörper oder Art, filtere nach **Erfassungsdatum** und Kategorie und nutze **Gefilterte CSV exportieren**. Das
ist nur dein eigenes Journal: Neu für deinen Kommandanten heißt nicht neu für die Galaxie.

---

## Benachrichtigungen der Erkundung

Das Zahnrad öffnet **Benachrichtigungen der Erkundung** mit drei Teilen.

**Exobiologie-Aufklärung** (auch unter **Einstellungen → Anbieter und Datenschutz**, für jeden Kommandanten):

- **Exobiologie-Auswertung aktivieren**: der Hauptschalter für die Exobiologie-Funktionen.
- **Community-Berichte einbeziehen** und **Community-Daten bei Ankunft automatisch aktualisieren**: nutzen die
  Sichtungen von Canonn.
- **Vorhersagen aus Umgebungsdaten**: schlägt Arten anhand der Bedingungen des Himmelskörpers vor.
- **Mindestbasiswert für Exobiologie-Benachrichtigungen (Cr)**: anfangs 10.000.000. Kleinere Funde lösen keine
  Meldung aus.
- **Schreibgeschützte Canonn-Systemabfragen erlauben**: die Zustimmung für Canonn, aus, bis du sie einschaltest.

**Entdeckungswarnungen**: **Bestätigte biologische Signale**, **Genetische Analyse abgeschlossen** und
**Genetische Probe erfasst** sind an; **Codex-Eintrag erfasst** und **Wertvoller gescannter Himmelskörper** sind
aus. Warnungen kommen nur aus neuen Ereignissen beim Spielen: Routenänderungen, Ankünfte, importierte Historie und
Wiedergabe bleiben stumm.

**Wo Pop-ups erscheinen**: dieselben Anzeigeeinstellungen wie unter **Einstellungen → Benachrichtigungen und
Overlay**. **Benachrichtigungsziel** schickt sie an FrameShift Command, über das Spiel, an beides oder nirgendwohin.
Pop-ups über dem Spiel gibt es nur unter Windows: Unter Linux erscheinen sie in FrameShift Command. Siehe
[Einstellungen, Stimme und Datenschutz](FrameShift-Guide-Settings).

---

## Online-Dienste

Beide sind aus, bis du sie einschaltest, und keiner von beiden bekommt dein Journal oder deinen Kommandantennamen.

- **EDSM** (**Einstellungen → Anbieter und Datenschutz → EDSM**, **EDSM-Systemabfragen erlauben**): schickt die
  Systemnamen deiner Route an EDSM, um die Ziele einzufärben, die EDSM kennt. Ergebnisse werden sechs Stunden lang
  behalten.
- **Canonn** (**Schreibgeschützte Canonn-Systemabfragen erlauben**, im Zahnrad der Erkundung oder in den
  Einstellungen): schickt das aktuelle System an Canonn, um Community-Sichtungen von Arten zu bekommen. Ergebnisse
  werden sechs Stunden lang behalten.

Community-Sichtungen können unvollständig oder veraltet sein. Himmelskörper, Scans, Proben, Routenfortschritt, Werte
und Verlauf kommen alle aus deinem Journal und funktionieren ohne sie.

---

## Mit Elite Intel

Elite Intel kann die Erkundung und jeden ihrer Reiter per Stimme öffnen: siehe
[Sprachsteuerung](FrameShift-Voice-Control). Ist **Über Elite Intel sprechen** an, spricht Vega die
Entdeckungsansagen von FrameShift Command: siehe
[Eine Stimme für beide Apps](FrameShift-Elite-Intel#eine-stimme-für-beide-apps).
