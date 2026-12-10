# FrameShift Command: Einstellungen, Stimme und Datenschutz

FrameShift Command arbeitet mit deinem Spieljournal, auf deinem Computer. Alles, was online geht, und alles, was es
laut ausspricht, schaltest du hier ein. Diese Seite geht durch die **Einstellungen**, die Sprachansagen, die Seite
KI-Suche und was wann deinen Computer verlässt.

---

## Die Bereiche der Einstellungen

| Bereich | Was darin ist |
|---|---|
| **Journalverbindung** | Der Journal-Ordner: **Durchsuchen**, **Importieren & überwachen**, **Trennen**. Siehe [Erste Schritte](FrameShift-Guide-Getting-Started#spieljournal-verbinden). |
| **Anzeige und Wiedergabe** | **Textgröße**, **Navigationslayout**, **Kompakte Oberfläche**, **Immer im Vordergrund (diese Sitzung)** und die simulierte Wiedergabe. |
| **Benachrichtigungen und Overlay** | Wo Entdeckungs-Popups erscheinen, wie lange und welche Arten. Siehe unten. |
| **Taktisches HUD — experimentell** | Das HUD, das über dein Cockpit gelegt wird. Siehe [Taktisches HUD](FrameShift-Guide-Tactical-HUD). |
| **Sprache & Stimme** | Anwendungssprache und Sprache der Sprachausgabe. Siehe [Erste Schritte](FrameShift-Guide-Getting-Started#sprache). |
| **Sprachansagen** | Die Sprach-Engine, die Stimmen und was ausgesprochen wird. Siehe unten. |
| **Anbieter und Datenschutz** | Jeder Online-Dienst, mit eigenem Schalter. Siehe unten. |
| **Integrationen** | Die Verbindung zu Elite Intel. Siehe das Ende dieser Seite. |
| **Daten und Updates** | **SQLite-Sicherung exportieren**, **Diagnose lesen** und Updates. Siehe [Erste Schritte](FrameShift-Guide-Getting-Started#deine-daten). |

**Immer im Vordergrund (diese Sitzung)** hält FrameShift Command über anderen Fenstern, bis du es schließt; die
Einstellung wird nicht gespeichert.

---

## Benachrichtigungen und Overlay

Diese Einstellungen bestimmen, wie Entdeckungs- und Ankunftsmeldungen aufpoppen. Mit ausgeschalteten Popups landen
die Meldungen trotzdem in Entdeckungen im aktuellen System auf dem
[Dashboard](FrameShift-Guide-Dashboard#entdeckungen-im-aktuellen-system).

**Popup-Anzeige**
- **Benachrichtigungsziel:** **Nur FrameShift Command** (Standard), **Nur Elite Dangerous-Spiel-Overlay**,
  **App und Spiel-Overlay** oder **Popup-Benachrichtigungen deaktiviert**.
- **Popup-Dauer:** 3, 5 oder 10 Sekunden. **Einen Benachrichtigungston abspielen:** standardmäßig aus.

**Entdeckungswarnungen**
- **Benachrichtigungskategorien:** **Exobiologie**, **Abbau**, **HGE**, **Powerplay**, **Kampf**, **Navigation**.
  Schaltest du eine aus, gibt es keine neuen Meldungen dieser Art mehr, weder Popups noch Verlaufseinträge.
- **Karten zur Probenentnahme anzeigen:** eine Karte für jede genetische Probe, mit Fortschritt und geschätztem Wert.

**Spiel-Overlay** (nur Windows)
- Zeigt die Karten über dem Spiel. Wähle zuerst ein Ziel, das das Spiel-Overlay einschließt; stelle dann **Monitor**
  (**Automatisch – Spielclient** findet den Bildschirm, auf dem das Spiel läuft), **Position**, **Popup-Größe** und
  **Deckkraft** ein.
- Die Statuszeile sagt dir, ob FrameShift Command das Spiel sieht. Karten erscheinen nur, solange das Spiel im
  Vordergrund ist. **Overlay testen** schickt eine Testkarte: Wechsle innerhalb von 30 Sekunden zurück ins Spiel, um
  sie zu sehen.
- Spiele im randlosen Modus oder im Fenstermodus. Exklusives Vollbild kann die Karten verdecken.

Unter Linux sind die Optionen für das Spiel-Overlay ausgegraut, und Meldungen erscheinen nur in FrameShift Command.

---

## Sprachansagen

FrameShift Command kann seine Meldungen aussprechen: HGEs, Exobiologie, Abbau-Hotspots und mehr. Es nutzt
Supertonic, dieselben 45 Stimmen wie Elite Intel, erzeugt auf deinem eigenen Computer. Zum Sprechen wird nichts
online verschickt.

### Die Sprach-Engine installieren

Die Sprach-Engine ist nicht im Installer enthalten. Installiere sie einmal unter **Einstellungen → Sprachansagen**:

1. Unter Linux zeigt die Seite nur **Sprach-Engine installieren**, bis du das erledigt hast; danach erscheinen die
   Spracheinstellungen. Unter Windows öffne den Reiter **Stimmenbibliothek**.
2. Drücke **Supertonic herunterladen & installieren** (etwa 155 MB). Die Dateien werden heruntergeladen, geprüft und
   entpackt.
3. Steht im Feld **Überprüft und installiert**, bist du fertig. Ab dann funktioniert es offline.

Kein Internet auf dem Spiele-PC? **Originalarchive importieren** nimmt stattdessen die beiden ursprünglichen
Download-Dateien.

### Die Reiter

- **Allgemein:** **Sprachansagen aktivieren** (aus, bis du es einschaltest). **Ansagestufe** wählt zwischen
  **Wichtige Entdeckungen und Proben** (Standard) und **Alle aktivierten Kategorien**. Außerdem
  **Gesamtlautstärke der Sprache**, **Globales Sprechtempo**,
  **Wiederholte Ansagen während dieses Systembesuchs unterdrücken** und **Testansage**.
- **Stimmenzuordnung:** vier Kategorien, jede mit eigener Stimme, Lautstärke, eigenem Tempo und eigenen Schaltern:
  - **HGE:** **Bestätigte HGEs**, **Vorhergesagte HGE-Gelegenheiten**, **Ablaufende bestätigte Signale**.
  - **Exobiologie:** **Biologische Signale**, **Genetische Proben**, **Abgeschlossene Analyse**, **Wertvolle Funde**.
  - **Bergbau:** **Bestätigte Hotspots**, **Bestätigte unberührte Reserven**,
    **Von der Community gemeldete Vorkommen**.
  - **Sonstige:** Powerplay-Ereignisse, Warnungen des Kampf-Cockpits und Navigationshinweise. Standardmäßig aus.
- **Stimmenbibliothek:** die 45 Stimmen durchstöbern, mit **Hörprobe abspielen** eine anhören und sie einer
  Kategorie zuordnen.
- **Erweitert:** CPU-Threads, der Audio-Cache und **Speicherordner für Modelle wählen**, um die Stimmen woanders
  abzulegen.

**Wiedergabe stoppen** oben bringt sie sofort zum Schweigen. Die **Benachrichtigungskategorien** von oben gelten
weiterhin: Eine Art, die du dort ausgeschaltet hast, wird auch nicht gesprochen.

### Wohin der Ton geht

- **Windows:** **Ausgabegerät für Sprache** wählt die Ausgabe, oder **Windows-Standardausgabe**. Verschwindet das
  gewählte Gerät, verstummt die Sprache, bis du ein anderes wählst.
- **Linux:** Die Sprache läuft über die Standardausgabe deines Systems, über PipeWire oder PulseAudio (oder ALSA, wo
  der Lautstärkeregler keine Wirkung hat). Leite sie in deinen Toneinstellungen um.

Ist Elite Intel verbunden, kann Vega diese Zeilen stattdessen sprechen: siehe [Mit Elite Intel](#mit-elite-intel).

---

## Anbieter und Datenschutz

Jeder Online-Dienst hat unter **Einstellungen → Anbieter und Datenschutz** seinen eigenen Schalter, und jeder davon
ist anfangs aus. Während der simulierten Wiedergabe läuft keiner von ihnen. Community-Daten können veraltet sein:
FrameShift Command zeigt, wann jeder Bericht erstellt wurde.

- **EDSM:** **EDSM-Systemabfragen erlauben**. Stations- und Systemdetails von EDSM, genutzt von Systemsuche,
  HGE-Suche, Missionen, Erkundung und Dashboard.
- **Spansh:** **Spansh-Suchen in der Nähe erlauben**. Suchen rund um ein System: Stationen, Dienste, Märkte,
  HGE-Kandidaten und Abbau-Hotspots.
- **Powerplay-Aufklärung:** **EliteHub-Community-Daten aktivieren** ergänzt die Seite Powerplay um die
  Powerplay-Daten von EliteHub. Ein EliteHub-Schlüssel ist optional.
- **Exobiologie-Aufklärung:** **Schreibgeschützte Canonn-Systemabfragen erlauben** ergänzt die Community-Sichtungen
  von Leben aus Canonn.
- **OpenAI-Assistent:** für die KI-Suche, siehe unten.
- **EDData** steht nicht hier: Sein Schalter, **EDData-Abfragen erlauben (System und Filter)**, ist auf der Seite
  [Handelswaren](FrameShift-Guide-Trade).

---

## KI-Suche

Die KI-Suche beantwortet Fragen zu deinen eigenen Daten: deinen Schiffen, Materialien, Ingenieuren, Missionen und
gespeicherten Builds. Sie kann auch einen Schiffs-Build für dich entwerfen. Sie nutzt OpenAI mit deinem eigenen
Schlüssel, und du bezahlst OpenAI für das, was du nutzt. Alles andere in FrameShift Command funktioniert ohne sie.

### Einrichten

1. Hol dir einen API-Schlüssel bei OpenAI.
2. Öffne **Einstellungen → Anbieter und Datenschutz → OpenAI-Assistent**.
3. Schalte **Bedarfsweise Weitergabe des Kommandantenkontexts an die KI erlauben** ein.
4. Füge den Schlüssel in **API-Schlüssel** ein und drücke **Schlüssel sicher aufbewahren**. Der Status wechselt zu
   **Schlüssel konfiguriert**.
5. Wähle ein **Modell**. **Schlüssel entfernen** löscht den Schlüssel wieder.

### Fragen

Öffne **KI-Suche** im Menü oder tippe in das Feld auf dem Dashboard. Gib eine Frage ein und drücke den Pfeil. Die
Antworten entstehen aus dem, was dein Journal aufgezeichnet hat, plus Community-Berichten, die von eingeschalteten
Diensten schon gespeichert wurden. Die KI-Suche schlägt nichts live nach, prüfe Preise und Bestände also im Spiel. Das
Gespräch wird nicht gespeichert: Es wird geleert, wenn du den Kommandanten wechselst.

### Einen Build entwerfen

Frag nach einem Schiff für eine Aufgabe, etwa Erkundung oder Kernabbau. Eine Antwort kann bis zu drei Karten
**Startentwurf** enthalten, mit Kosten, Sprungreichweite, Fracht und Energie. **Entwurf in den Planer übernehmen**
öffnet den Entwurf unter [Schiffe und Konfigurationen](FrameShift-Guide-Ships-Builds), wo der Planer die echten Werte
berechnet. Gespeichert wird erst, wenn du speicherst. Prüfe Ingenieure und Bestände, bevor du kaufst.

### Was gesendet wird

Nur wenn du auf Senden drückst: deine Frage und die Daten, die die KI bei FrameShift Command anfragt, etwa dein
aktuelles System, Materialien, Schiffe, Ingenieure, Missionen und zuletzt gespeicherte Builds. Dein Benutzername wird
aus Dateipfaden entfernt. OpenAI wird angewiesen, die Anfrage nicht zu speichern. Keine Anfrage wird je wegen etwas
gesendet, das im Spiel passiert ist.

---

## Was deinen Computer verlässt

Aus deinem Journal wird nichts hochgeladen: nicht das Journal, nicht der Name deines Kommandanten, nicht deine
Historie. Es gibt keinen Upload zu Inara oder EDDN.

| Schalter | Was gesendet wird | Wann |
|---|---|---|
| **Automatisch nach Updates suchen** (von Anfang an an) | Eine Anfrage an die GitHub-Release-Seite; keine Kommandantendaten | Beim Start und alle sechs Stunden; der Download nur, wenn du **Jetzt aktualisieren** drückst |
| **EDSM-Systemabfragen erlauben** | Namen der Systeme, die du nachschlägst | Wenn du suchst; wenn du in einem System ankommst; im Hintergrund für die Systeme einer geplotteten Route |
| **Spansh-Suchen in der Nähe erlauben** | Das System, um das herum du suchst, die Reichweite und deine Filter | Wenn du suchst; außerdem nach jedem Sprung, für HGE-Kandidaten und Abbau-Hotspots in deiner Nähe |
| **EliteHub-Community-Daten aktivieren** | Systemnamen, die gewählte Macht und der gewählte Zustand | Wenn du suchst, und bei **Powerplay automatisch aktualisieren**, das Ergebnisse zehn Minuten lang wiederverwendet |
| **Schreibgeschützte Canonn-Systemabfragen erlauben** | Der Name des Systems, in dem du bist | Bei der Ankunft oder wenn du **Community-Daten aktualisieren** drückst |
| **EDData-Abfragen erlauben** (Seite Handelswaren) | Ein Systemname, die Ware und die Reichweite | Wenn du mit EDData nach Märkten suchst |
| **Bedarfsweise Weitergabe des Kommandantenkontexts an die KI erlauben** | Deine Frage und die Daten, die die KI anfragt | Nur wenn du eine Frage abschickst |
| **Supertonic herunterladen & installieren** | Ein normaler Download von GitHub | Nur wenn du darauf drückst |
| **Elite Intel-Verbindung aktivieren** | Seitenbefehle und Sprachzeilen, nur innerhalb deines eigenen Computers | Solange verbunden |

---

## Mit Elite Intel

**Einstellungen → Integrationen → Elite Intel** verbindet FrameShift Command mit Elite Intel auf demselben Computer.
Schalte **Elite Intel-Verbindung aktivieren** ein, dann kann Vega die Seiten von FrameShift Command öffnen, sein
taktisches HUD ein- und ausschalten und deine gespeicherten Builds, Routen und Powerplay-Ziele nutzen. Sind die
Sprachansagen an und ist **Über Elite Intel sprechen** an, spricht Vega die Ansagen von FrameShift Command mit der
Stimme deines Schiffs, sodass die beiden Apps nie gleichzeitig reden. Siehe
[FrameShift Command mit Elite Intel](FrameShift-Elite-Intel) und [Sprachsteuerung](FrameShift-Voice-Control).
