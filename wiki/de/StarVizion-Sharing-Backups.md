# StarVizion: Teilen, Backups und Einstellungen

Gib einem Freund ein Vizlet, sichere, was du gebaut hast, und richte StarVizion ein, wie es dir gefällt.

---

## Teilen, was du gebaut hast

**Weitergeben:** Wähle **Export…** (exportieren) im Menü **···** eines Vizlets oder HoloFrames oder im Rechtsklickmenü
eines Knotens oder Cortex. Du bekommst eine einzige Datei, mit den Tönen darin.

**Bekommen:** Drücke **Import…** (importieren) in **LIBRARY** oder lass die Datei auf das Fenster von StarVizion fallen.

![Die Schaltfläche Import… und ein importiertes, ausgeschaltetes Vizlet](images/sv-import.png)

| Du teilst | Die Datei endet auf |
|---|---|
| Ein Vizlet | `.svvizlet` |
| Einen HoloFrame mit seinen Vizlets | `.svholoframe` |
| Einen Cortex | `.svcortex` |
| Einen einzelnen Knoten | `.svengram`, `.svsynapse`, `.svkinesis`, `.svglia` |

- Ein importiertes Vizlet oder ein importierter HoloFrame ist **OFF** (aus). Sieh es dir erst an und schalte es dann ein.
- Wurde es für einen Controller gebaut, [wähle deinen](StarVizion-Controllers#ein-anderes-gerät-wählen).
- Die Seriennummern deiner Controller stehen **nicht** in der Datei, ebenso wenig dein YouTube-Schlüssel und deine
  Twitch-Anmeldung.
- Eine Datei kann kein Programm ausführen. Sie enthält nur Formen, Einstellungen und Formeln.

---

## Backups

StarVizion legt beim ersten Start jedes Tages ein Backup an und behält die letzten sieben. Die Zahl änderst du unter
**Settings → Backups → Automatic** (Einstellungen, Backups, automatisch). **Back up now** (jetzt sichern) legt eines an,
das bleibt, bis du seine Datei löschst.

![Ein geöffnetes Backup in den Settings](images/sv-backup.png)

Klicke auf ein Backup, um zu sehen, was darin ist, und dann:

- **Put back** (zurückholen) bringt ein einzelnes Stück zurück, das du nicht mehr hast. Hast du es noch, heißt der Button
  **Put back a copy** (Kopie zurückholen), und das Stück aus dem Backup kommt neben deines.
- **Put everything back…** (alles zurückholen) stellt alles so wieder her, wie es war. Was du jetzt hast, wird vorher
  gesichert. Mit **Undo** (rückgängig) lässt sich das nicht zurücknehmen.

Nicht im Backup sind dein Theme, die Aufteilung des Fensters, dein YouTube-Schlüssel und deine Twitch-Anmeldung.

Die Backups liegen in einem Ordner neben deinen Daten, der unter **Backups** genannt ist. Eine kaputte Festplatte nimmt
beides mit, also kopiere ab und zu eines an einen anderen Ort.

---

## Einstellungen

Das Zahnrad in der oberen Leiste öffnet sie.

![Das Fenster Settings](images/sv-settings.png)

| Einstellung | Was sie tut |
|---|---|
| **Theme** | Farbschema: **Dark** (dunkel), **Light** (hell), **Colour-blind friendly** (für Farbenblinde geeignet) oder **High contrast** (hoher Kontrast). Es ändert StarVizion, nie deine Vizlets. |
| **Text size** | Textgröße, von 90 bis 150 %. **Strg** mit **+** oder **−** ändert sie auch, und **Strg+0** setzt sie zurück. |
| **Moving dashes on Signal wires** | Bewegte Striche auf den Leitungen zeigen, in welche Richtung die Daten laufen. |
| **Volume** | Wie laut alle Töne sind. |
| **Updates** | Siehe [Updates](StarVizion-Getting-Started#updates). |
| **Backups** | Siehe oben. |

---

## Wo deine Daten liegen

| | Windows | Linux |
|---|---|---|
| Was du gebaut hast | `%APPDATA%\StarVizion` | `~/.local/share/StarVizion` |
| Einstellungen | `%APPDATA%\StarVizion` | `~/.config/StarVizion` |

Starte StarVizion mit `--data-folder` und einem Ordner, um einen zweiten, getrennten Satz zu führen:

```bash
./StarVizion-x86_64.AppImage --data-folder ~/StarVizion-test
```

---

## Was deinen Computer verlässt

| Wann | Was | An wen |
|---|---|---|
| Beim Start, falls du es nicht ausgeschaltet hast | Eine Anfrage nach der neuesten Version. GitHub sieht deine IP-Adresse, wie jede Website, und nichts darüber, was du tust. | GitHub |
| Einmal am Tag, falls du es nicht ausgeschaltet hast | Die Version und ob es Windows oder Linux ist, unter einer zufälligen Kennung, die nichts über dich aussagt. So sehen wir, wie viele StarVizion nutzen. Google sieht deine IP-Adresse, wie jede Website. | Google (Firebase) |
| Solange YouTube verbunden ist | Dein API-Schlüssel und die ID deines Streams | Google |
| Solange Twitch verbunden ist | Deine Anmeldung | Twitch |

Das ist alles. Was du tust und was du baust, wird nie gezählt oder an uns gesendet, und es gibt kein Konto bei uns und
keine Werbung. Um die tägliche Zählung auszuschalten, öffne die **Settings** (Einstellungen) und entferne das Häkchen
bei **Count this installation** (diese Installation zählen).

Schlüssel und Anmeldung liegen in Dateien
auf deinem Computer und werden nie ins Protokoll geschrieben. Sie sind nicht verschlüsselt, also gib deinen Datenordner
niemandem.
