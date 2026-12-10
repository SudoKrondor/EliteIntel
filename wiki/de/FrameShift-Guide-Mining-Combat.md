# FrameShift Command: Bergbau und Kampf

[FrameShift Command](FrameShift-Command) hat für beides ein Live-Cockpit: **Rohstoffabbau** verfolgt deinen
Prospektor, deine Raffinerie und deine Fracht, und **Kampfeinsätze** verfolgt dein Schiff, dein Ziel und deine
Kopfgelder. Beide arbeiten beim Spielen mit dem Spieljournal. Rohstoffabbau kann außerdem nach Abbauorten suchen.

---

## Rohstoffabbau

Die Seite **Rohstoffabbau** hat zwei Ansichten: **Abbau live** und **Orte & Suchen**. Hast du vor Kurzem prospektiert,
öffnet sie sich auf Abbau live, und sie merkt sich die zuletzt genutzte Ansicht.

### Abbau live

![Cockpit Abbau live während einer Sitzung](images/fsc-guide-live-mining.png)

Das Abzeichen neben der Überschrift zeigt, ob die Werte live sind (**Live-Status**) oder alt
(**Zuletzt gemeldet · veraltet**). Die Felder zeigen:

- **Aktuell untersuchter Asteroid**: den Gehalt (Hoch, Mittel oder Niedrig), was noch übrig ist, einen Kern
  (Motherlode), falls der Prospektor einen gefunden hat, und den Reservenstand des Rings.
- **Erzsuche-Anzeige**: die Materialien im Asteroiden, in Prozent.
- **Drohnen**: Drohnen in deinem Laderaum und eine Schätzung, wie viele Sammeldrohnen noch arbeiten.
- **Raffinierte Einheiten & Fracht** und **Abbausitzung**: was du in dieser Sitzung raffiniert und gesammelt hast,
  geknackte Asteroiden und **Geschätzter Raffinadewert** insgesamt und pro Stunde.
- **Abbau-Ausstattung · konfiguriert**, **Letzte Abbauaktivität** und **Sitzungsverlauf**.

Ein Warnbanner erscheint, wenn das Schiff überhitzt oder in Gefahr ist.

**Sitzungen.** Mit **Sitzungen automatisch starten** (Standard: an) beginnt eine Sitzung von selbst, sobald du mit
dem Abbau anfängst. Du kannst auch auf **Sitzung starten** klicken. **Stopp** beendet sie, und
**Sitzung zurücksetzen** beginnt eine neue. Eine Abbausitzung endet auch, wenn du den Ort verlässt: springen, in den
Supercruise gehen, ein SRV oder einen Jäger starten, das Schiff wechseln oder dich ausloggen. Frühere Sitzungen
stehen unter **Sitzungsverlauf**.

**Preisschätzungen.** Die Werte sind Schätzungen, keine verdienten Credits. Klappe
**Preisschätzungen · Quellen und manuelle Preise** auf, um sie zu verbessern:

- **Verkaufspreise in der Nähe abrufen** sucht Käufer innerhalb von 100 Lj mit Berichten, die jünger als ein Tag
  sind. Es nutzt dieselben Marktdienste wie die Seite Handelswaren (siehe
  [Handel](FrameShift-Guide-Trade#woher-die-marktdaten-kommen)) und läuft nur, wenn du darauf klickst.
  **Abfrage stoppen** bricht es ab.
- Oder gib für eine Ware deinen eigenen Preis in Cr/t ein und klicke auf **Manuelle Preise speichern**. Leere ein
  Feld, um deinen Preis zu entfernen.

Die Zahl der Sammeldrohnen ist eine zeitbasierte Schätzung. Das Spiel meldet weder die Hitze in Prozent noch den
Inhalt der Raffineriebehälter oder Fragmente, daher zeigt FrameShift Command sie nicht.

### Einen Abbauort finden

**Orte & Suchen** durchsucht deine eigenen Scans und die Berichte der Community.

1. Wähle **Asteroidenbergbau** oder **Oberflächenbergbau mit dem Rhino**.
2. Für Asteroiden wähle **Gemeldete Fundorte** (Hotspots, die du oder andere gescannt haben) oder
   **Prospektionsorte** (Ringe, deren Typ die Ware enthalten kann, noch zu erkunden). Für Oberflächenbergbau mit dem
   Rhino nutze **Gemeldete Fundorte**.
3. Wähle die **Ware** (Asteroiden) oder **Rohstoffabdeckung** (Rhino).
4. Lass **Referenzsystem** leer, um rund um dein aktuelles System zu suchen, oder gib eines ein. Stelle den
   **Suchradius** ein (100 bis 5.000 Lj).
5. Grenze die Suche auf Wunsch ein: **Reserven** und **Ringtyp** (Asteroiden), **Quelle** (**Journal + Community**
   oder **Nur im Journal bestätigt**), **Alter der Beobachtung**, die Mindestzahl an Hotspots oder Fundorten,
   **Nur Referenzsystem** und **Nur Favoriten**. **Filter zurücksetzen** löscht sie.
6. Klicke auf **Orte suchen**.

Die Tabelle **Abbauorte** lässt sich nach Entfernung, Aktualität, Reservenstand oder Zahl der Meldungen sortieren.
**Details ansehen** zeigt einen Ort; dort kannst du **System kopieren**, **Zu Favoriten hinzufügen** oder die
Verkaufssuche unter Handelswaren öffnen.

Gut zu wissen:

- Community-Suchen nutzen Spansh: Schalte **Spansh-Suchen in der Nähe erlauben** unter
  **Einstellungen → Anbieter und Datenschutz → Spansh** ein. Ohne das werden nur deine eigenen Journal-Scans
  durchsucht.
- Eine Hotspot-Zahl sagt dir nicht, ob sich Hotspots überlappen oder wie hoch der Ertrag ist. Ein Prospektionsring
  ist ein Kandidat, kein bestätigter Hotspot.
- Rhino-Fundorte werden pro Himmelskörper gezählt. FrameShift Command kann nicht sagen, welchen Rohstoff ein Fundort
  hat oder wo auf dem Himmelskörper er liegt.
- Community-Berichte können veraltet oder unvollständig sein. Fehlt ein Ort in der Liste, ist das kein Beweis, dass
  dort nichts ist.

### Verkaufen, was du abgebaut hast

Unten unter **Orte & Suchen** hat **Abbaurohstoffe verkaufen** eine Auswahl **Ware verkaufen** und
**Handelswaren → Verkaufen öffnen**, das auf der Seite Handelswaren eine Verkaufssuche dafür ausführt. Die Seite
Handelswaren hat außerdem ein Feld **Rohstoffabbau → Rohstoffe verkaufen**, das deinen Erlös anhand der gefundenen
Käufer schätzt.

---

## Kampfeinsätze

**Kampfeinsätze** hat vier Reiter:

| Reiter | Was er zeigt |
|---|---|
| **Live-Kampf** | Dein Schiff, das zuletzt gescannte Ziel, die Summen dieser Sitzung und die letzten Ereignisse. |
| **Ziele** | Die Piloten, die du vor Kurzem gescannt hast. |
| **Kopfgelder** | Die Summen der Sitzung und **Belohnungen & Einlösungen**: zugesprochene und eingelöste Kopfgelder und Kampfanleihen. |
| **Verlauf** | **Abgeschlossene Kampfsitzungen** mit ihren Summen und **Erfasster Einsatzverlauf**. |

![Reiter Live-Kampf](images/fsc-guide-live-combat.png)

Unter **Live-Kampf** zieht sich **Mein Schiff – Kampfstatus** über den oberen Rand: Rumpf, Schilde,
Waffenhalterungen, Feuergruppe, Energieverteiler-Pips, Treibstoff, Fracht, Flugassistent, Schleichfahrt,
Massensperre und Hitze, mit deinen Waffen und ihrer Munition. Ein Banner warnt dich, zum Beispiel
**UNTER BESCHUSS**, **SCHILDE AUSGEFALLEN** oder **ABFANGEN GEMELDET**. Darunter zeigt **Aktuell gescanntes Ziel**
Pilot, Rang, rechtlichen Status, Fraktion und Kopfgeld.

Das sind die letzten Werte, die das Spiel gemeldet hat. Die Munition zählt beim Feuern nicht herunter, die
Schildladung in Prozent ist nicht verfügbar, und die Pips zeigen, wohin du Energie verteilt hast, nicht, was noch im
Kondensator ist.

**Sitzungen.** Eine Kampfsitzung beginnt von selbst bei Kampfaktivität (oder klicke auf **Sitzung starten**). Sie
behält ihre Summen über Supercruise, Andocken und Sprünge hinweg und endet, wenn du dich ausloggst, das Schiff
wechselst oder verlierst oder auf **Stopp** klickst. **Sitzung zurücksetzen** legt die aktuelle Sitzung unter
**Verlauf** ab und beginnt eine neue. Zugesprochene Kopfgelder und Kampfanleihen zählen als Belohnungen, nicht als
Abschüsse.

**Felder anordnen.** Klicke auf **Panels anordnen**, dann zieh ein Feld an seinem Griff oder nutze seine
Pfeilknöpfe. Klicke auf **Anordnen beenden**, wenn du fertig bist. **Panel-Reihenfolge zurücksetzen** stellt sie
wieder her. Die Reihenfolge wird für jeden Kommandanten gespeichert.

Kampfeinsätze braucht keinen Online-Dienst.

---

## Cockpit-Einstellungen und Sprachwarnungen

Jedes Cockpit hat eigene **Cockpit-Einstellungen** (in der Werkzeugleiste), Bergbau und Kampf richtest du also
getrennt ein:

- **Sitzungen automatisch starten**: startet eine Sitzung bei Abbau- oder Kampfaktivität. Anfangs an.
- **Live-Benachrichtigungen**: zeigt die Warnungen des Cockpits als Pop-ups. Anfangs aus.
- **Passende Sprachansagen**: spricht die Warnungen des Cockpits aus. Anfangs aus.
- **Wertschätzungen anzeigen**, **Kompakte Darstellung**, **Letzter Verlauf** (wie viele Ereignisse behalten werden)
  und Schalter, um Felder auszublenden, die du nicht nutzt.
- Nur Bergbau: **Gesamtkapazität der Sammeldrohnen überschreiben** und
  **Lebensdauer der Sammeldrohnen überschreiben (Sekunden)**, um die Schätzung der Sammeldrohnen an deine
  Drohnensteuerungen anzupassen.

Sprachwarnungen brauchen zwei weitere Schalter unter **Einstellungen → Sprachansagen**: Die Sprachansagen müssen an
sein, mit **Live-Warnungen des Bergbau-Cockpits (optional)** oder **Warnungen des Kampf-Cockpits (optional)**.
Bergbauwarnungen melden einen guten Prospektor-Wert, eine Motherlode, einen sich füllenden oder vollen Laderaum und
Hitze. Kampfwarnungen melden Rumpfschaden, ausgefallene und wieder aufgebaute Schilde, Angriffe, Abfangversuche,
einen verlorenen Jäger sowie zugesprochene Kopfgelder und Kampfanleihen. Jede Warnung wartet eine Weile, bevor sie
sich wiederholt.

Das taktische HUD zeigt Bergbau- und Kampfinformationen über dem Spiel selbst: siehe
[Taktisches HUD](FrameShift-Guide-Tactical-HUD).

---

## Mit Elite Intel

Elite Intel kann Rohstoffabbau und Kampfeinsätze per Stimme öffnen und das taktische HUD ein- oder ausschalten: siehe
[Sprachsteuerung](FrameShift-Voice-Control). Ist **Über Elite Intel sprechen** an, spricht Vega die Warnungen der
Cockpits: siehe [Eine Stimme für beide Apps](FrameShift-Elite-Intel#eine-stimme-für-beide-apps).
