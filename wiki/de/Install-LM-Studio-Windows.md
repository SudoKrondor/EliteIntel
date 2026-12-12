## Lokales LLM – Windows-Setup (LM Studio)

Ein lokales LLM zu betreiben hält alle Daten privat und offline. Es gibt keine Abonnementgebühren. Hardware- und Stromkosten fallen an.

Es erfordert [LM Studio](https://lmstudio.ai) und eine leistungsfähige GPU.

---

### Für wen diese Anleitung ist

Diese Anleitung richtet LM Studio von Hand auf einem PC ein, der **nur das Modell betreibt**: einem zweiten PC in
deinem Netzwerk, während das Spiel auf deinem Spiele-PC läuft, der dann keinerlei Inferenzlast trägt.

> **Spiel und Modell auf einem PC?** Dann brauchst du diese Anleitung nicht. Hat dein Spiele-PC eine NVIDIA RTX
> 3090 (24 GB) oder besser oder zwei oder mehr Karten mit zusammen etwa 20 GB, installiert und richtet
> Elite Intel LM Studio für dich ein: siehe
> [LLM auswählen](installing-local-llms).

### Hardware für den LLM-PC

- **12 GB Grafikspeicher.** Das Modell braucht etwa 6,3 GB, das lässt Spielraum.
- **Rechenleistung der Klasse RTX 3080 oder besser.** Eine langsamere Karte fasst das Modell, antwortet aber zu
  langsam, um nützlich zu sein.

---

### Empfohlenes Modell

| Modell | Benötigter VRAM | Hinweise |
|---|---|---|
| `google/gemma-4-e4b` | ~6,3 GB | ✅ Erforderlich |

> **Warum dieses Modell?** Es unterstützt das Function Calling, das der Begleiter benötigt. Ein Modell, das keinen
> Tool-Aufruf erzeugen kann, kann die App nicht steuern – ganz gleich, wie gut es formuliert.
> Siehe [LLM auswählen](installing-local-llms).

---

### Schritt 1 – LM Studio installieren

Öffne **PowerShell** und führe aus:

```powershell
irm https://lmstudio.ai/install.ps1 | iex
```

Damit werden das `lms`-CLI und **llmster**, der Hintergrundserver von LM Studio, installiert. Die LM Studio-Desktop-App wird dabei **nicht** installiert. Öffne nach der Installation ein **neues** PowerShell-Fenster, damit die Änderungen wirksam werden.

Prüfen, ob es funktioniert:

```powershell
lms --help
```

> **Hinweis:** Wenn die LM Studio-Desktop-App bereits installiert ist, ist das `lms`-CLI möglicherweise bereits verfügbar. Führe `lms --help` aus, bevor du das Installationsskript ausführst.

---

### Schritt 2 – Das Modell herunterladen

Starte den Hintergrundserver von LM Studio und lade dann das Modell herunter:

```powershell
lms daemon up
lms get google/gemma-4-e4b
```

Wenn der Name nicht exakt aufgelöst wird, listet `lms get` die gefundenen Kandidaten auf;
wähle einen mit den Pfeiltasten und Enter.

Um heruntergeladene Modelle aufzulisten:

```powershell
lms ls
```

[LM Studio hat einen bekannten Fehler](https://github.com/lmstudio-ai/lmstudio-bug-tracker/issues/917). In manchen Fällen schlägt der Download fehl mit:
```Error: No staff picks found with the specified search criteria.```

Lade in diesem Fall die GGUF-Datei von der Seite des Modells auf HuggingFace von Hand herunter und importiere sie:

```powershell
lms import C:\pfad\zu\dem-modell.gguf
```

---

### Schritt 3 – Den Server starten

Das Modell laden und den Inferenzserver starten:

```powershell
lms daemon up
lms load google/gemma-4-e4b --context-length 8192 --gpu max
lms server start --bind 0.0.0.0
```

`lms daemon up` tut nichts, wenn der Hintergrundserver bereits läuft. Du kannst es also jedes Mal mit ausführen.

`--bind 0.0.0.0` macht den Server für andere PCs in deinem Netzwerk erreichbar. Ohne diese Angabe antwortet er nur diesem PC.

**HINWEIS**: `--context-length 8192` ist erforderlich, und zwar genau 8192: Mit einem kleineren Fenster halluziniert das Modell, mit einem größeren wird jede Antwort zu langsam.

> **Lass den Spiele-PC herein.** Wenn der Server zum ersten Mal im Netzwerk lauscht, fragt die Windows Defender Firewall möglicherweise, ob er zugelassen werden soll. Erlaube es für **private** Netzwerke. Fragt sie nie und der Spiele-PC kommt nicht durch, lege eine eingehende Regel für TCP-Port 1234 an.

Prüfe es vom **Spiele-PC** aus: Öffne einen Browser mit dieser Adresse, mit der Adresse des LLM-PCs anstelle von `LLM_PC_IP`:

```
http://LLM_PC_IP:1234/v1/models
```

Du solltest eine JSON-Liste der geladenen Modelle erhalten. Die Modell-ID-Zeichenfolge in dieser Antwort gibst du in das Feld **Modell** von Elite Intel ein.

Den Server stoppen:

```powershell
lms server stop
```

> ⚠️ **Wichtig:** Der LM Studio-Server **überlebt keine Neustarts**. Führe die drei Befehle aus Schritt 3 nach jedem Neustart erneut aus oder richte den Autostart aus Schritt 4 ein.

---

### Schritt 4 – (Optional) Autostart beim Booten

Damit der Server nach einem Neustart wieder läuft, registriere eine geplante Aufgabe, die bei jeder Anmeldung die Befehle aus Schritt 3 ausführt. Führe alles Folgende in **PowerShell** aus.

Erstelle zuerst das Startskript:

```powershell
New-Item -ItemType Directory -Force -Path C:\Scripts | Out-Null
@'
$lms = "$env:USERPROFILE\.lmstudio\bin\lms.exe"
& $lms daemon up
& $lms load google/gemma-4-e4b --yes --context-length 8192 --gpu max
& $lms server start --bind 0.0.0.0
'@ | Set-Content -Path C:\Scripts\start-lmstudio.ps1
```

Das legt `C:\Scripts\start-lmstudio.ps1` an. Es startet den Hintergrundserver, lädt das Modell mit den Einstellungen, die Elite Intel braucht, und startet den Inferenzserver: dieselben drei Befehle wie in Schritt 3.

Registriere dann die Aufgabe:

```powershell
$me        = "$env:USERDOMAIN\$env:USERNAME"
$action    = New-ScheduledTaskAction -Execute "powershell.exe" -Argument '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File "C:\Scripts\start-lmstudio.ps1"'
$trigger   = New-ScheduledTaskTrigger -AtLogOn -User $me
$principal = New-ScheduledTaskPrincipal -UserId $me -LogonType Interactive
Register-ScheduledTask -TaskName "LM Studio Server" -Action $action -Trigger $trigger -Principal $principal
```

Die Aufgabe läuft unter deinem Konto, bei der Anmeldung, ohne Administratorrechte. `-WindowStyle Hidden` verhindert, dass bei jeder Anmeldung ein Konsolenfenster offen bleibt. Beim Start des Skripts kann kurz ein Fenster aufblitzen.

> **„Zugriff verweigert"?** Bei manchen Windows-Installationen darf nur ein Administrator eine Aufgabe registrieren.
> Öffne PowerShell mit **Als Administrator ausführen** und führe dieselben Befehle erneut aus. Die Aufgabe läuft
> trotzdem unter deinem Konto, ohne Administratorrechte.

Zum Testen ohne Neustart beende, was Schritt 3 gestartet hat, und starte dann die Aufgabe:

```powershell
lms unload --all
lms server stop
Start-ScheduledTask -TaskName "LM Studio Server"
```

Prüfe nach einer Minute `http://LLM_PC_IP:1234/v1/models` vom Spiele-PC aus, wie in Schritt 3.

Zum Entfernen der Aufgabe:

```powershell
Unregister-ScheduledTask -TaskName "LM Studio Server" -Confirm:$false
```

---

### Schritt 5 – Elite Intel konfigurieren

**Am Spiele-PC:** Öffne in Elite Intel **Dienste → KI-Dienste**. Wähle unter **Sprachmodell (LLM)** die Option **LMStudio**:

- **Adresse**: `http://LLM_PC_IP:1234/v1/chat/completions`, wobei `LLM_PC_IP` die Adresse des LLM-PCs in deinem Netzwerk ist (`ipconfig` auf dem LLM-PC zeigt sie).
- **Modell**: die Modell-ID-Zeichenfolge aus `http://LLM_PC_IP:1234/v1/models` einfügen. Ein Modell bedient sowohl Befehle als auch Abfragen.

Für ein lokales LLM wird kein API-Schlüssel benötigt.

Klicke auf **Speichern**. Elite Intel startet das Sprachmodell daraufhin selbst neu.

---

Community 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
