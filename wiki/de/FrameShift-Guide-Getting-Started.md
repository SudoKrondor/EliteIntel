# FrameShift Command: Erste Schritte

Diese Seite führt dich vom Download zu einem einsatzbereiten [FrameShift Command](FrameShift-Command): installieren,
mit deinem Spieljournal verbinden, im Menü zurechtfinden, aktuell halten und deine Daten sichern.

[[youtube:36dxfPQ5I5Y]]

---

## Installieren

Lade FrameShift Command von Dominiks Release-Seite herunter:
**[github.com/Domo1702/frameshift-command](https://github.com/Domo1702/frameshift-command/releases/latest)**

- **Windows:** Führe die Setup-`.exe` aus. FrameShift Command braucht Microsoft Edge WebView2, das die meisten PCs
  haben; fehlt es bei dir, lädt der Installer es herunter, also bleib online. Der Installer ist nicht signiert, daher
  warnt Windows dich eventuell, bevor er startet.
- **Linux (x86-64):** Installiere das `.deb` oder `.rpm` mit deinem Paketmanager, oder mach das AppImage ausführbar
  und starte es (manche Distributionen brauchen FUSE für AppImages). FrameShift Command braucht WebKitGTK 4.1 und
  GTK 3; DEB und RPM bringen beides mit.

**Video-Anleitungen:** Dominik macht auf seinem YouTube-Kanal eine Anleitungsreihe zu FrameShift Command: **[youtube.com/@Hajdek-M8](https://www.youtube.com/@Hajdek-M8)**.

---

## Spieljournal verbinden

Elite Dangerous schreibt ein Journal über alles, was du tust. FrameShift Command liest es und verändert es nie. Es
lädt es auch nie hoch.

### Wo das Journal liegt

| Umgebung | Wo FrameShift Command sucht |
|---|---|
| Windows | `Saved Games\Frontier Developments\Elite Dangerous` in deinem Benutzerordner |
| Linux, Steam mit Proton (auch Flatpak-Steam) | Im Proton-Präfix des Spiels, unter `steamapps/compatdata/359320`, in jeder deiner Steam-Bibliotheken |
| Linux, andere Launcher (Lutris, Heroic und andere) | Wird nicht von selbst gefunden: nutze **Durchsuchen** |

### Erster Start

1. Starte FrameShift Command. Solange noch kein Kommandant geladen ist, zeigt das Dashboard
   **WILLKOMMEN, KOMMANDANT**.
2. Hat es deinen Journal-Ordner gefunden, steht dort **Journal-Ordner auf diesem Computer gefunden.** Drücke
   **Gefundene Journale importieren**.
3. Falls nicht, drücke **Journale verbinden**. Damit öffnet sich **Einstellungen → Journalverbindung**. Drücke
   **Durchsuchen**, wähle den Ordner und drücke dann **Importieren & überwachen**.

FrameShift Command importiert zuerst deine gesamte Journal-Historie. Bei Jahren an Spielzeit kann das einen Moment
dauern. Danach achtet es beim Spielen laufend auf neue Zeilen. Es merkt sich den Ordner und verbindet sich beim
nächsten Start von selbst wieder.

**Trennen** auf derselben Einstellungsseite beendet die Überwachung. Was schon importiert ist, bleibt erhalten.

![Willkommenskarte von FrameShift Command](images/fsc-guide-welcome.png)

### Kommandanten wählen

Die Auswahlliste oben im Fenster bestimmt, wessen Daten du siehst. **Aktivem Kommandanten folgen** zeigt den
Kommandanten, mit dem du gerade spielst. Jeder Kommandant steht mit seinem Spielmodus in der Liste: **Live**,
**Live Odyssey** oder **Legacy**. Legacy hat eigene Daten; Live und Live Odyssey teilen sich einen Datensatz.

Daneben siehst du deine Credits, dein Schiff und dein System. Zwischen zwei Spielstarts sind die Credits eine
Schätzung: Bei jedem Laden des Spiels werden sie abgeglichen.

### Ist es verbunden?

Die Leiste oben auf jeder Seite zeigt den Zustand der Journalverbindung, **Letzte Synchronisierung** und die
**Datenquellen**, die du eingeschaltet hast.

| Zustand | Bedeutung |
|---|---|
| **Journalüberwachung aktiv** | Verbunden. Neue Ereignisse erscheinen, während du spielst. |
| **Import läuft** | Deine Journal-Historie wird gelesen. |
| **Getrennt** | Kein Journal-Ordner verbunden. |
| **Simuliert** | Du siehst die simulierte Wiedergabe, nicht deine eigenen Daten. |
| **Verbindungsfehler** | Etwas ist schiefgegangen. Prüfe den Ordner unter **Einstellungen → Journalverbindung**. |

### Ausprobieren ohne das Spiel

**Simulierte Wiedergabe ausprobieren** auf der Willkommenskarte lädt einen erfundenen Kommandanten, damit du dich
umsehen kannst. Ein Banner zeigt **SIMULIERTE WIEDERGABE · Alle hier angezeigten Kommandantendaten sind simuliert.**,
und **Wiedergabe fortsetzen** spielt sie Schritt für Schritt weiter. Die Wiedergabe rührt deine echten Daten nie an
und macht keine Online-Abfragen.

Um sie zu verlassen, verbinde deinen Journal-Ordner erneut: **Einstellungen → Journalverbindung → Importieren &
überwachen**.

---

## Das Hauptmenü

Das Menü links hat oben das Dashboard, darunter drei Gruppen. Unter **Einstellungen → Anzeige und Wiedergabe →
Oberfläche** wechselt **Navigationslayout** zwischen **Volle Seitenleiste**, **Symbolleiste** und **Automatisch**.

| Seite | Wofür sie da ist | Anleitung |
|---|---|---|
| **Dashboard** | Dein Schiff, dein System und deine Station auf einen Blick, dazu die Entdeckungen dieses Besuchs. | [Dashboard](FrameShift-Guide-Dashboard) |
| **GALAKTISCHE AUFKLÄRUNG** | | |
| **Systemsuche** | Systeme, Stationen und Dienste in deiner Nähe finden. | [Systemsuche](FrameShift-Guide-System-Search) |
| **HGE-Suche** | Wo du High Grade Emissions für ein Material findest. | [Systemsuche](FrameShift-Guide-System-Search#hge-suche) |
| **Missionen** | Deine angenommenen Missionen, ihr Fortschritt und eine vorgeschlagene Reihenfolge der Stopps. | [Handel](FrameShift-Guide-Trade#missionen) |
| **Materialien** | Deine Materialien und wo du mehr davon bekommst. | [Materialien und Engineering](FrameShift-Guide-Materials-Engineering#materialien) |
| **Handelswaren** | Wo kaufen und verkaufen, Handelsrouten und deine Fracht. | [Handel](FrameShift-Guide-Trade#handelswaren) |
| **EINSÄTZE** | | |
| **Engineering** | Ingenieure, Baupläne und Engineering-Pläne. | [Materialien und Engineering](FrameShift-Guide-Materials-Engineering#engineering) |
| **Schiffe und Konfigurationen** | Deine Flotte, eingelagerte Module und gespeicherte Builds. | [Schiffe und Builds](FrameShift-Guide-Ships-Builds) |
| **Rohstoffabbau** | Ein Live-Cockpit für den Bergbau und eine Suche nach Hotspots. | [Bergbau und Kampf](FrameShift-Guide-Mining-Combat#rohstoffabbau) |
| **Kampfeinsätze** | Ein Live-Cockpit für den Kampf: dein Schiff, dein Ziel, Kopfgelder und Kampfanleihen. | [Bergbau und Kampf](FrameShift-Guide-Mining-Combat#kampfeinsätze) |
| **Navigation** | Der Routenplaner: Spansh-Routen importieren und ihnen folgen. | [Navigation und Flottenträger](FrameShift-Guide-Navigation-Carrier#routenplaner) |
| **Erkundung** | Himmelskörper, Scans, deine geplottete Route, Exobiologie und noch nicht verkaufte Einnahmen. | [Erkundung](FrameShift-Guide-Exploration) |
| **Powerplay** | Deine Gefolgschaft, dein Rang und deine Verdienste, dazu Zielsysteme. | [Powerplay](FrameShift-Guide-Powerplay) |
| **Flottenträger** | Dein Träger, seine Dienste und Sprünge. | [Navigation und Flottenträger](FrameShift-Guide-Navigation-Carrier#flottenträger) |
| **WERKZEUGE** | | |
| **KI-Suche** | Fragen zu deinen Daten stellen, mit deinem eigenen OpenAI-Schlüssel. | [Einstellungen](FrameShift-Guide-Settings#ki-suche) |
| **Marktmeldungen** | Gespeicherte Marktsuchen, die erneut geprüft werden, solange FrameShift Command offen ist. | [Handel](FrameShift-Guide-Trade#marktmeldungen) |
| **Galaxiekarte** | Eine Liste der Systeme, die du besucht hast. | [Systemsuche](FrameShift-Guide-System-Search#galaxiekarte) |
| **Einstellungen** | Journal, Anzeige, Benachrichtigungen, Stimme, Datenschutz und Daten. | [Einstellungen](FrameShift-Guide-Settings) |

---

## Updates

**Windows.** FrameShift Command sucht beim Start und alle sechs Stunden nach einer neuen Version. Gibt es eine,
nennt ein Banner sie. Heruntergeladen wird erst, wenn du **Jetzt aktualisieren** drückst. Die App schließt sich dann,
installiert und öffnet sich wieder. Deine Einstellungen und Journaldaten bleiben erhalten. **Später erinnern**
blendet das Banner aus. Unter **Einstellungen → Daten und Updates → App-Updates** kannst du von Hand suchen oder die
automatische Prüfung ausschalten.

**Linux.** Unter Linux wird von Hand aktualisiert. Lade das neuere Paket von der Release-Seite herunter und
installiere es über das alte, so wie bei der ersten Installation. Deine Daten bleiben erhalten.

---

## Deine Daten

Alles, was FrameShift Command weiß, liegt in einer einzigen Datenbank auf deinem Computer, `frameshift.sqlite`:

- **Windows:** `%APPDATA%\com.frameshift.command\`
- **Linux:** `~/.local/share/com.frameshift.command/`

**Einstellungen → Daten und Updates → Datenbank & Diagnose → Diagnose lesen** zeigt den genauen Pfad.
API-Schlüssel (OpenAI, EliteHub) liegen nicht in der Datenbank: Sie kommen in den Anmeldedatenspeicher deines
Systems (Windows-Anmeldeinformationsverwaltung, unter Linux GNOME Keyring oder KWallet).

### Sichern

Drücke **Einstellungen → Daten und Updates → Datenbank & Diagnose → SQLite-Sicherung exportieren** und speichere
die Datei `frameshift-backup.sqlite`. Sie enthält deine privaten Journaldaten, also behalte sie für dich.
Gespeicherte Seitenlayouts sind nicht darin.

### Wiederherstellen

Es gibt keinen Knopf zum Wiederherstellen. So stellst du von Hand wieder her:

1. Schließe FrameShift Command.
2. Verschiebe die aktuelle `frameshift.sqlite` und die Dateien daneben, die auf `-wal` und `-shm` enden, an einen
   sicheren Ort.
3. Kopiere deine Sicherung in den Ordner und benenne sie in `frameshift.sqlite` um.
4. Starte FrameShift Command.

Deine Journale sind die eigentliche Aufzeichnung. Geht die Datenbank einmal verloren, baut das Beiseitelegen und ein
erneuter Import deiner Journale deinen Kommandanten wieder auf. Was es nur in FrameShift Command gibt, etwa
gespeicherte Builds und Routen, braucht die Sicherung.

---

## Sprache

**Einstellungen → Sprache & Stimme** hat zwei getrennte Einstellungen.

- **Anwendungssprache:** **Elite Dangerous folgen**, **Betriebssystem folgen** oder **Manuell auswählen**.
  FrameShift Command gibt es auf Englisch, Deutsch, Französisch, Spanisch, Russisch und brasilianischem Portugiesisch.
  Eine neue Installation folgt deinem Betriebssystem. Die Übersetzungen sind neu und werden noch von
  Muttersprachlern geprüft. Einige Beschriftungen bleiben auf Englisch.
- **Sprache der Sprachausgabe:** **Anwendungssprache verwenden** oder eine der sechs Sprachen. Du kannst zum Beispiel
  auf Deutsch lesen und auf Englisch hören. Die Sprachausgabe braucht die Sprach-Engine: siehe
  [Einstellungen, Stimme und Datenschutz](FrameShift-Guide-Settings#sprachansagen).

---

## Mit Elite Intel

Lass Elite Intel neben FrameShift Command laufen, dann kann Vega dessen Seiten per Stimme öffnen, seine Ansagen mit
der Stimme deines Schiffs sprechen und die Pläne fliegen, die du darin erstellst. Wie du die beiden Apps verbindest,
steht unter [FrameShift Command mit Elite Intel](FrameShift-Elite-Intel).
