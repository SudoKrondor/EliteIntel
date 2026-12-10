# Installation

Elite Intel **V2.0** ist die aktuelle Version.

---

## <img src="images/linux.png" class="inline" height="20" alt="Linux"> Linux <img src="images/windows.png" class="inline" height="20" alt="Windows"> Windows

1. Den [👉**Installer**👈](https://github.com/SudoKrondor/EliteIntel/releases) herunterladen.
2. Den Installer ausführen und den Anweisungen auf dem Bildschirm folgen.
3. Elite Intel starten. **Beim ersten Start führt dich ein Einrichtungsassistent durch alles**, was er nicht
   selbst herausfinden kann.

Setup abgeschlossen. Weiter mit [**der Benutzeroberfläche, Reiter für Reiter**](UI).

### Der Einrichtungsassistent

Der Assistent öffnet sich nur bei einer frischen Installation, vor dem Hauptfenster. Er fragt nur, was er nicht
selbst herausfinden kann, zeigt einen grünen Haken für alles, was er gefunden hat, und spricht nichts laut aus.
**Zurück** funktioniert auf jedem Bildschirm, und wenn du mittendrin aufhörst, macht er beim nächsten Mal dort
weiter.

| Bildschirm | Was er tut |
|---|---|
| **Sprache** | Jede Sprache steht in ihren eigenen Worten da, die Sprache deines Computers ist schon gewählt. |
| **Elite Dangerous** | Findet das Spiel: Steam, Epic, Frontier oder Oculus. Nicht gefunden? **Selbst suchen**: Jeder Ordner in der Nähe des Spiels genügt. |
| **Spieldateien** | Nur zu sehen, wenn etwas fehlt. Neu im Spiel? Starte es einmal; der Assistent merkt es und macht weiter. |
| **Mikrofon** | Wähle das Mikrofon, dessen Balken sich beim Sprechen bewegt, dann **Mikrofon testen**: still sein, dann bis 12 zählen. |
| **KI** | Kann dein Computer Spiel und KI zusammen ausführen, bietet er LM Studio an, das sich in einem eigenen Fenster installiert, während du weitermachst. Sonst Claude online, etwa 1–3 $ pro 100 Stunden Spielzeit: **Claude Console öffnen**, einen Schlüssel erstellen, einfügen, **Testen**. Andere Online-Dienste und dein eigener KI-Server stehen auch zur Wahl. |
| **Steuerung** | Legt die Steuerungen, die VEGA drückt, auf freie Tasten. Nichts, was du jetzt benutzt, ändert sich. Auf einem Standard-Preset des Spiels wird deine Steuerung erst als eigenes Preset gespeichert, **Elite-Intel**, und eine Sicherung erstellt. |
| **Fertig** | Wie du VEGA weckst (*„wach auf“*) und schlafen schickst (*„geh schlafen“*), dass Befehle nur bei Spielfenster im Vordergrund wirken, Push-to-Talk und eine Teststimme. Unter Windows ein Kästchen zum Ausführen als Administrator. |

Ein Claude.ai-Abo (Pro oder Max) ist kein Schlüssel: Du brauchst einen aus der
[Claude Console](https://platform.claude.com). Läuft das Spiel, während die Steuerungen hinzugefügt werden,
öffne im Spiel *Optionen → Steuerung* und schließe es wieder, oder starte das Spiel neu.

Alles, was der Assistent einstellt, lässt sich später ändern: die KI unter [Dienste → KI-Dienste](UI-Settings-Tab),
die Steuerung im [Reiter BindForge](UI-Bindings-Tab), das Mikrofon im [Vega-Reiter](UI-Vega-Tab) →
**AUDIO KALIBRIEREN**.

---

## Was Elite Intel für dich einrichtet

Drei Dinge, die du bei einer frischen Installation vorab kennen solltest.

### LM Studio, für dich installiert

Nutzt du LM Studio nur für Elite Intel, **lass Elite Intel es installieren. Das ist der empfohlene
Weg.** Drücke **LM Studio installieren** unter [Dienste → KI-Dienste](UI-Settings-Tab) →
**LMStudio**. Elite Intel installiert LM Studio, lädt das Modell herunter und lädt es, testet es und
trägt **Adresse** und **Modell** für dich ein. Danach startet es LM Studio mit seinen Diensten und
beendet es, wenn du sie stoppst oder die App schließt – das Modell belegt den Speicher deiner
Grafikkarte also nur, solange Elite Intel läuft. **LM Studio deinstallieren** entfernt es wieder.

Die Schaltfläche erscheint nur, wenn deine Grafikkarten Spiel und Modell zusammen fassen: eine NVIDIA-Karte
ab der RTX-30-Serie mit 16 GB, zwei solche Karten mit zusammen 16 GB oder AMD-Karten mit
gleich viel Speicher, als Beta. Details stehen in der [Lokale LLM-Anleitung](installing-local-llms).
Nutzt du LM Studio auch für anderes, installiere es selbst: Elite Intel fügt dann nur das Modell hinzu
und füllt die Felder aus, und startet, stoppt oder entfernt dein LM Studio nie.

### Dein HOTAS, deine Joysticks und Pedale

Wenn du den [Reiter BindForge](UI-Bindings-Tab) zum ersten Mal öffnest, sichert er deine
Steuerungsdateien, findet jede Kopie des Spiels auf diesem PC und schaut, was angeschlossen ist. Ab
Werk kennt das Spiel viele Controller nur über eine Hardware-ID. BindForge bietet jedem Controller
ohne Namen einen echten an, etwa *Throttle* oder *Pedals*, und du kannst das **Überspringen**.

![Benannte Controller im Alias-Designer](images/ui-bindings-alias-designer.png)

Später drückst du im [Alias-Designer](UI-Bindings-Tab#alias-designer) das **Zahnrad** eines
Controllers, um seine Tasten, Achsen und Hats zu beschriften. Drückst du eine Taste, leuchtet ihr Feld
auf – so siehst du, welche welche ist. Die Beschriftungen erscheinen im Steuerungsbildschirm des Spiels
und im Bindungseditor.

![Tastenbeschriftungen im Geräte-Editor](images/ui-bindings-device-editor.png)

### Das Spiel aus mehr als einem Shop

Du hast Elite Dangerous bei Steam und bei Epic? Alle Kopien teilen sich eine Steuerung, aber jede führt
ihre eigene Liste deiner Controller und Tastennamen. Weichen die Listen voneinander ab, kann deine
Steuerung in der einen Kopie funktionieren und in der anderen auf Tastatur und Maus zurückfallen.
BindForge erkennt das beim ersten Öffnen und bietet **Spielkopien angleichen** an:

![Spielkopien angleichen](images/install-reconcile-welcome.png)

1. **Anschließen** – schließe die Controller an, mit denen du fliegst. Drückst du eine Taste,
   leuchtet ihre Zeile auf.
2. **Wählen** – beantworte ein paar kurze Fragen, etwa welchen Namen ein Controller behalten soll, den
   jede Kopie anders nennt. Deine Steuerung folgt dem gewählten Namen. Zu viele Fragen? **Alles wie in
   einer meiner Kopien einrichten...** richtet alles so ein wie in der Kopie, die du am meisten spielst.
3. **Prüfen** – sieh genau, was jede Kopie bekommt und warum, bevor sich etwas ändert.

![Ergebnis prüfen](images/install-reconcile-check.png)

**Bis zum letzten Schritt ändert sich nichts, und vorher wird alles gesichert.** **Nicht jetzt** lässt
deine Dateien unangetastet. Ändern sich später die Steuerungsdateien einer Kopie, etwa nach einem
Spiel-Update, fragt BindForge nur **Welche Einrichtung ist aktuell?** und gleicht die anderen an.

---

### Neu in Elite Dangerous?

Das Spiel legt seine Steuerungsdateien erst an, wenn du etwas geändert hast, und ohne sie kann Elite Intel
dein Schiff nicht bedienen. Schließe dein Kommandantentraining ab und stelle dann im Spiel unter *Optionen →
Steuerung* die UI-Bewegung der Galaxiekarte auf die Pfeiltasten und übernimm das.

### FrameShift Command, die Partner-App

Optional. [FrameShift Command](FrameShift-Command) ist ein Planer und Dashboard eines anderen Entwicklers. Installiere
es, schalte seine Verbindung zu Elite Intel ein, und VEGA kann seine Seiten öffnen, für deine gespeicherten Builds
einkaufen, ihre Modifikationen planen und deine gespeicherten Routen fliegen. Siehe
[FrameShift Command mit Elite Intel](FrameShift-Elite-Intel).

### Umzug auf einen anderen Rechner

[**Einstellungen & Daten sichern**](UI-Settings-Tab) im Reiter Dienste legt deine Einstellungen, deine Daten
und deine eigenen Befehle in einer Datei ab, die du auf dem neuen Rechner wiederherstellen kannst.

---

### Deinstallation (Linux)

```shell
~/.var/app/elite.intel.app/uninstall
```

----
Bei Problemen nutze **Fehler melden** im Reiter Vega: Deine Beschreibung geht direkt an das Team, ganz ohne Konto. Zum Chatten mit uns komm mit einem kostenlosen Konto in die Community auf Matrix. Am besten mit der App Element, für einen kurzen Chat reicht aber jeder aktuelle Browser. Fehlermeldungen und Pull Requests sind willkommen.

Community 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈