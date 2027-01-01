# StarVizion: Erste Schritte

StarVizion macht aus Live-Daten kleine animierte Fenster, die **Vizlets** heißen: ein Punkt, der deinem Stick folgt,
ein Balken, der sich mit deinem Schubregler füllt, dein Stream-Chat, ein Super Chat, der den Bildschirm aufleuchten
lässt. Zeig sie in OBS, über deinem Spiel, auf einem zweiten Monitor oder in VR.

StarVizion **liest** deine Controller **nur** und zeigt, was sie tun. Es sendet oder verändert nie Eingaben und rührt
die Dateien deines Spiels nicht an. Es funktioniert mit jedem Spiel und auch ganz ohne.

> **Das ist eine Beta.** Version 0.5.0 ist die erste, die du herunterladen kannst. Die App gibt es vorerst nur auf
> Englisch. Diese Seiten sind übersetzt, aber die Beschriftungen bleiben englisch, so wie die App sie zeigt. Sag uns
> im [Matrix-Chat](https://app.element.io/#/room/#krondor:matrix.org), was nicht funktioniert.

![Ein Vizlet mit beweglichem Punkt und Schubbalken über einem Spiel](images/sv-hero-in-game.png)

---

## Herunterladen

**[Hol dir StarVizion von der Release-Seite](https://github.com/SudoKrondor/StarVizion/releases)**

| Dein Computer | Datei |
|---|---|
| Windows 10 oder 11, 64 Bit | `StarVizion-Setup.exe` |
| Linux, 64 Bit, eine Distribution von 2022 oder neuer (Ubuntu 22.04, Debian 12, Fedora 36 und neuer) | `StarVizion-x86_64.AppImage` |

Bis Version 1.0 ist jede Version auf dieser Seite als **Pre-release** (Vorabversion) markiert. Nimm die oberste und
klappe **Assets** auf, falls du die Dateien nicht siehst.

### Windows

1. Öffne `StarVizion-Setup.exe`. Dein Browser meldet vielleicht, dass die Datei selten heruntergeladen wird: Behalte
   sie.
2. Eventuell zeigt Windows **Der Computer wurde durch Windows geschützt** (Windows protected your PC), weil StarVizion kein
   bezahltes Zertifikat hat. Klicke auf **Weitere Informationen** (More info) und dann auf **Trotzdem ausführen** (Run
   anyway).
3. Folge dem Setup. Es installiert nur für dich und verlangt keine Administratorrechte.

Meldet Windows, dass **Smart App Control** die Datei blockiert hat, lässt sich kein einzelnes Programm freigeben.
Solange Smart App Control eingeschaltet ist, läuft StarVizion auf diesem Computer nicht.

### Linux

1. Lege `StarVizion-x86_64.AppImage` dort ab, wo es bleiben soll. Das ist das ganze Programm, installiert wird nichts.
2. Mach die Datei ausführbar, in ihren Eigenschaften oder im Terminal:

   ```bash
   chmod +x StarVizion-x86_64.AppImage
   ```

3. Öffne sie. Wenn FUSE fehlt, installiere `fuse3` mit deinem Paketmanager.

### Download prüfen (optional)

`SHA256SUMS.txt` auf derselben Seite enthält die Prüfsummen beider Dateien. Vergleiche sie mit dem, was dieser Befehl
ausgibt:

```bash
# Windows
certutil -hashfile StarVizion-Setup.exe SHA256
# Linux
sha256sum StarVizion-x86_64.AppImage
```

---

## Dein erstes Vizlet in zwei Minuten

StarVizion bringt fertige Vizlets mit, die Vorlagen (Templates). Dieses hier braucht einen Joystick oder ein Gamepad.
Kein Controller zur Hand? Nimm stattdessen **Dot Grid** oder **YouTube Chat** und überspringe die Schritte 2 bis 5.

1. Öffne den Tab **EDITOR**, drücke **+ New Vizlet from template** (neues Vizlet aus Vorlage) und wähle
   **Stick Radar**. Das Fenster erscheint sofort oben rechts auf deinem Hauptmonitor, und der Graph öffnet sich im Editor.
2. Such den Knoten, auf dem **missing** (fehlt) steht. Das ist der Stick, mit dem die Vorlage gebaut wurde.
3. Öffne auf diesem Knoten oben die Auswahl und wähle deinen eigenen Stick.
4. Will der Knoten Achsen zuordnen, drücke **Move it** (bewegen) neben **Roll** und bewege deinen Stick zur Seite. Mach
   dasselbe bei **Pitch** und bewege ihn nach vorn.
5. Bewege den Stick. Der Punkt folgt.

![Stick Radar im Editor mit geöffneter Geräteauswahl auf dem Knoten](images/sv-first-vizlet.png)

Zieh das Fenster dorthin, wo du es haben willst. Speichern musst du nichts: StarVizion sichert jede Änderung von
selbst, und in der oberen Leiste steht **✔ All changes saved** (alle Änderungen gespeichert).

**Wie geht es weiter?**

| Du willst | Lies |
|---|---|
| es in OBS, über deinem Spiel oder in VR zeigen | [OBS, Spiele und VR](StarVizion-On-Screen) |
| Schritt für Schritt ein eigenes bauen | [Dein erstes Vizlet bauen](StarVizion-First-Vizlet) |
| deinen Stream-Chat oder einen Alert mit Ton zeigen | [Chat und Alerts](StarVizion-Live-Chat) |

---

## Das Fenster im Überblick

![Der Tab LIBRARY mit Vizlets, HoloFrames und der Library](images/sv-library.png)

- **LIBRARY** (Bibliothek) enthält alles, was du gebaut hast, und die Vorlagen. Hier schaltest du Vizlets ein und aus.
  Siehe [Library](StarVizion-Library).
- **EDITOR** ist der Ort zum Bauen. Siehe [Der Editor](StarVizion-Editor).
- **Die obere Leiste** hat außerdem **Undo** (rückgängig), **Redo** (wiederholen), einen Lautsprecher, der alle Töne
  stummschaltet, und das Zahnrad für die **Settings** (Einstellungen).
- **Die untere Leiste** hat das **Output Log**, ein Protokoll dessen, was passiert ist, und **Problems**, wo nur steht,
  was jetzt behoben werden muss. **Show in graph** (im Graphen zeigen) neben einem Problem bringt dich direkt dorthin.

---

## Updates

StarVizion sucht beim Start nach einer neuen Version. Gibt es eine, steht sie in der oberen Leiste:

- **What is new** zeigt, was sich geändert hat.
- **Update and restart** lädt sie herunter, prüft, dass sie wirklich von uns kommt, installiert sie und startet
  StarVizion neu.

Nichts wird je von selbst installiert. Ein Neustart schließt deine Vizlets für einen Moment, also **aktualisiere nicht
mitten im Stream**. Schlägt ein Update fehl, sagt StarVizion warum, und es wurde nichts verändert.

In den **Settings** kannst du **Look for a new version at start** (beim Start nach neuer Version suchen) ausschalten.
**Also offer beta versions** (auch Beta-Versionen anbieten) ist bis 1.0 eingeschaltet.

Ein älteres StarVizion kann nicht öffnen, was ein neueres gespeichert hat. Wer zu einer älteren Version zurückgeht,
muss deshalb auch zu einem [Backup](StarVizion-Sharing-Backups#backups) zurückgehen.

---

## Deinstallieren

- **Windows:** Deinstalliere StarVizion in Windows unter **Einstellungen → Apps** (Settings → Apps).
- **Linux:** Lösche das AppImage.

Was du gebaut hast, bleibt erhalten. Soll auch das weg, lösche diese Ordner:

| System | Ordner |
|---|---|
| Windows | `%APPDATA%\StarVizion` |
| Linux | `~/.local/share/StarVizion` und `~/.config/StarVizion` |
