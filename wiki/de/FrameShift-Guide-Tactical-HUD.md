# FrameShift Command: Taktisches HUD und Overlays

Das **Taktische HUD** legt Felder über dein Cockpit: was du für Bergbau, Exobiologie oder Kampf brauchst, und
Live-Warnkarten, gelesen aus dem Spieljournal. Es ist experimentell. FrameShift Command hat außerdem ein paar
kleinere Fenster, die über dem Spiel bleiben; sie stehen am Ende dieser Seite.

---

## Was das HUD zeigt

Das HUD hat ein Layout pro Aktivität. Jedes hat oben einen Streifen, der den Modus nennt, Felder links und rechts,
einen Streifen unten und die Warnkarten.

| Layout | Links | Rechts | Unten |
|---|---|---|---|
| **Abbau** | Dein letzter Prospektor-Scan | Die Abbausitzung: Fracht, Drohnen, Raffiniertes, Kerne | Die Abbautour |
| **Exobiologie** | Probenverfolgung: Art, Fortschritt | Oberflächenerkundung: Position, Kurs, Flughöhe | Die Expedition |
| **Kampf** | Zielaufklärung | Dein Verteidigungsstatus | Kampfmissionen und Sitzung |
| **Benachrichtigungen** | Schiffsanzeige: Schilde, Rumpf, Treibstoff, Fracht | Navigation | Dein Standort |

Das Layout Abbau hat außerdem einen **Erzsuche-Hinweis**. Das HUD wählt das Layout danach, was du gerade tust (siehe
[Adaptives HUD](#adaptives-hud-und-virtuelle-realität)).

![Taktisches HUD über dem Cockpit beim Bergbau](images/fsc-guide-tactical-hud.png)

---

## Einschalten

1. Stelle sicher, dass das Journal verbunden ist (**Einstellungen → Journalverbindung**).
2. Stelle das Spiel auf randlosen Modus oder Fenstermodus.
3. Öffne **Einstellungen → Taktisches HUD — experimentell** und schalte **Taktisches HUD aktivieren** ein.

Das HUD startet sofort mit deinen Live-Journaldaten und danach bei jedem Start von FrameShift Command, bis du es
ausschaltest. Ausschalten beendet das HUD und behält deine Layouts. Der Reiter **Übersicht** hat **Start**, **Stopp**
und **Neu starten**, falls du sie brauchst.

### Mit Demodaten ausprobieren

Klicke unter **Übersicht** auf **Prototyp-Testmodus starten**. Das HUD zeigt Vorführdaten, markiert mit
**DEMODATEN**, sodass du es ohne Flug ansehen kannst. **Desktop-Testmonitor** wählt den Bildschirm, den es in diesem
Modus nutzt (−1 ist dein Hauptbildschirm). Klicke auf **Start**, um zu den Live-Daten zurückzukehren.

---

## Anordnen

Die **Cockpit-Vorschau** links in den Einstellungen zeigt das HUD so, wie es aussehen wird. Wähle darüber **Abbau**,
**Exobiologie**, **Kampf** oder **Benachrichtigungen**, um das Layout zu wählen, das du bearbeitest. Zieh ein Feld in
der Vorschau, um es zu verschieben, oder wähle es aus und nutze die Pfeiltasten.

Im Reiter **Layout-Editor**:

- **Zu bearbeitendes Panel**: das linke oder rechte Feld, der obere oder untere Streifen oder der
  **Erzsuche-Hinweis** (nur Abbau). Jedes lässt sich mit seinem Anzeigeschalter ausblenden.
- **Panel-Skalierung**, **Panel-Deckkraft**, **Horizontal %** und **Vertikal %**. Die seitlichen Felder haben
  außerdem **Drehung (Y-Achse)** und **Neigung**, passend zum Winkel deines Cockpits.
- **Design**: **HUD-Akzentfarbe** (standardmäßig Orange), **HUD-Deckkraft**, **Hintergrund-Deckkraft**,
  **Schriftgröße bei 1080p**, **Rahmenstärke** und **Leuchtintensität**.
- **Dieses Layout wiederherstellen** setzt das Layout zurück, das du bearbeitest.
  **HUD-Standardwerte wiederherstellen** unten auf der Seite setzt alles zurück.

**Layoutprofile** bewahren ganze Sätze von Layouts auf, zum Beispiel einen pro Monitor. Gib einen **Profilname** ein
und klicke auf **Aktuelle Layouts speichern**. Wähle ein **Gespeichertes Profil** und klicke auf **Layouts laden**, um
zurückzuwechseln.

---

## Benachrichtigungen

Der Reiter **Benachrichtigungen** stellt die Warnkarten des HUD ein. Sie sind getrennt von den eigenen Popups von
FrameShift Command.

- **Benachrichtigungs-Voreinstellung**: **Ausgewogen** (Standard), **Minimal**, **Nur kritisch** oder eine, die auf
  **Abbau**, **Exobiologie**, **Kampf** oder **Erkundung** abgestimmt ist. Änderst du selbst eine Regel, wird daraus
  **Benutzerdefiniert**.
- **Live-Benachrichtigungen anzeigen**, **Kompakte Benachrichtigungen** und **Verpasste Warnungen zusammenfassen**
  (eine Zahl der Warnungen, die du verpasst hast, während das HUD ausgeblendet war).
- **Streamer-Datenschutz**, standardmäßig an, blendet die Einzelheiten von Kommunikation und Geschwadermeldungen aus.
- **Passende Benachrichtigungen vorlesen** liest Warnungen laut vor. Dafür muss die Kategorie **Sonstige** unter
  **Einstellungen → Sprachansagen** eingeschaltet sein.
- **Kategorieregeln**: Wähle eine **Benachrichtigungskategorie** (Schiffssicherheit, Bergbau, Kampf, Missionen und so
  weiter) und schalte sie ein oder aus, stelle ihre **Mindestpriorität** und eine **Abklingzeit der Kategorie** ein
  und lege fest, wie lange ihre Karten stehen bleiben.
- **Verlauf der Live-Benachrichtigungen** listet frühere Warnungen, mit Suche und Filtern. Er wird geleert, wenn
  FrameShift Command sich schließt, es sei denn, du schaltest **Verlauf über Neustarts hinweg behalten** ein.

---

## Sichtbarkeit

Das HUD blendet sich in Menüs und Karten selbst aus, sodass es nie die Galaxiekarte, die Stationsdienste, den FSS und
so weiter verdeckt. Der Reiter **Sichtbarkeit** listet diese als Schalter, alle standardmäßig an, dazu
**Ausblenden, wenn das Spiel den Fokus verliert**. Es blendet sich auch aus, wenn das Spiel minimiert ist.

Manche Bildschirme geben kein Signal, das das HUD lesen kann, etwa das Escape-Menü und externe Kameras. Für diese
stellst du ein **Tastenkürzel für Notfall-Ausblenden** ein: Anfangs steht es auf **Nicht zugewiesen**; wähle eines
von Strg+Umschalt+F1 bis Strg+Umschalt+F12. Belegt ein anderes Programm diese Taste, sagt die Seite das; wähle dann
eine andere. Das Tastenkürzel oder der Knopf **Notfall-Ausblenden** blendet das HUD sofort aus. Es bleibt
ausgeblendet, bis du auf **Fortsetzen, sobald möglich** klickst.

---

## Adaptives HUD und Virtuelle Realität

**Adaptives HUD** wählt das Layout danach, was du gerade tust: Bergbau, Exobiologie, Kampf, Reisen, Handel. Setze
**Angeforderter HUD-Modus** auf **Automatisch** oder lege ein Layout fest. Eine **Adaptive Voreinstellung**
(**Intelligent ausgewogen**, **Kampforientiert**, **Erkundungsorientiert** und andere) legt fest, worauf es achtet und
wie bereitwillig der Kampf übernimmt.

**Virtuelle Realität** zeigt die Felder über SteamVR in deinem Headset. Starte SteamVR und setze dann das
**Anzeigeziel** auf **Nur VR**, **Desktop und VR** oder **Automatisch** (Standard ist **Nur Desktop**). Unter
**Räumliches Layout** platzierst du jedes Feld um dich herum; die Mitte deines Blickfelds bleibt frei.

---

## Plattformen

- **Windows**: Spiele im randlosen Modus oder im Fenstermodus.
- **Linux**: braucht eine X11-Sitzung mit Compositor oder XWayland auf einem Wayland-Desktop, wobei das Spiel
  (Proton) im selben XWayland läuft. Eine native Wayland-Sitzung ohne XWayland wird abgelehnt.
- Exklusives Vollbild wird auf keinem der beiden Systeme unterstützt.

Geht etwas schief, hat der Reiter **Diagnose** Tipps. Unter **Supportbericht prüfen** speichert
**Supportbericht herunterladen** einen Bericht, den du an den Autor von FrameShift Command schicken kannst.

---

## Weitere Overlays

| Fenster | Was es ist | Einschalten | Plattformen |
|---|---|---|---|
| Taktisches HUD | Die Cockpit-Felder auf dieser Seite | **Einstellungen → Taktisches HUD — experimentell → Taktisches HUD aktivieren** | Windows, Linux |
| Sprung-Overlay des Trägers | Der Sprung-Countdown deines Trägers, immer im Vordergrund | Seite Flottenträger → **Sprung-Overlay anzeigen** | Windows, Linux |
| Navigations-HUD | Das nächste System der verfolgten Route | Seite Navigation → Zahnrad → **HUD anzeigen** | Nur Windows |
| Entdeckungs-Popups im Spiel | Die Warnungen von FrameShift Command über dem Spiel | **Einstellungen → Benachrichtigungen und Overlay → Popup-Anzeige → Benachrichtigungsziel** | Nur Windows |
| Oberflächen-Tracker / Exobiologie-Tracker | Ein Kompass zu einer Materialfundstelle oder einem Organismus, in einem eigenen Fenster | Materialien → **Tracker**; Erkundung → **Tracker abdocken** | Windows, Linux |

Keines davon greift ins Spiel selbst ein. Alle brauchen den randlosen Modus oder den Fenstermodus. Siehe
[Routenplaner und Flottenträger](FrameShift-Guide-Navigation-Carrier) für das Träger-Overlay und das
Navigations-HUD, [Einstellungen](FrameShift-Guide-Settings) für die Popups sowie
[Erkundung](FrameShift-Guide-Exploration) und [Materialien und Engineering](FrameShift-Guide-Materials-Engineering)
für die Tracker.

---

## Mit Elite Intel

Sag *„Schalte das FrameShift HUD aus“* oder *„Blende das taktische HUD ein“*: siehe
[Sprachsteuerung](FrameShift-Voice-Control#das-taktische-hud-ein--oder-ausschalten). Ist Elite Intel verbunden, kommen die gesprochenen Warnungen des HUD mit
Vegas Stimme: siehe [Eine Stimme für beide Apps](FrameShift-Elite-Intel#eine-stimme-für-beide-apps).
