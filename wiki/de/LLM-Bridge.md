# LLM-Bridge (experimentell)

> **Experimentell. Nur für fortgeschrittene Nutzer. Nutzung auf eigene Gefahr.**
> Mit der LLM-Bridge spricht Elite Intel mit KI-Modellen, die wir nicht unterstützen. Wie gut das
> funktioniert, hängt ganz von dem Modell ab, das du dahinter setzt. Es kann gut funktionieren, es
> kann Parameter und Daten erfinden, oder es funktioniert gar nicht. Das Elite-Intel-Team kann dir
> bei Problemen nicht helfen, die auftreten, während die Bridge in Gebrauch ist.

[Elite Intel Bridge](https://github.com/ai4coo/EliteIntelBridge) ist eine kleine App, die neben
Elite Intel auf deinem Computer läuft. Elite Intel glaubt, mit LM Studio zu sprechen, aber die
Bridge reicht jede Frage an das Kommandozeilen-Tool eines KI-Abos weiter, das du schon hast, und
schickt die Antwort zurück.

Sie ist ein eigenes Projekt, gebaut von einem Mitglied der Community, nicht vom Elite-Intel-Team.

<img src="images/llm-bridge.png" width="400" alt="Elite Intel Bridge mit Claude als gewählter KI und Anfragen in der Activity-Liste">

---

## Für wen ist das

Die Bridge ist für Spieler, die schon ein KI-Abo bezahlen, sich in einem Befehlsfenster zurechtfinden
und experimentieren wollen. Wenn Elite Intel einfach funktionieren soll, nimm eine der unterstützten
Einrichtungen:

| Unterstützte Einrichtung | Anleitung |
|--------------------------|-----------|
| **Lokal**: LM Studio mit `google/gemma-4-e4b` | [LLM auswählen](installing-local-llms) |
| **Cloud**: ein API-Schlüssel von xAI, OpenAI, Anthropic, Google oder DeepSeek | [Cloud-LLM](cloud-llm-options) |

Elite Intel ist um diese herum gebaut und getestet. Seine Anweisungen, seine Befehle und die Art,
wie es die Antworten liest, sind auf sie abgestimmt.

---

## Bevor du anfängst

Lies das alles zuerst. Wenn dir irgendetwas davon nicht passt, nutze die Bridge nicht.

**Die Ergebnisse sind von Modell zu Modell verschieden.** Elite Intel bittet das Modell, den
richtigen Befehl zu wählen und seine Details auszufüllen: einen Systemnamen, eine Ware, eine
Entfernung. Ein Modell, für das es nicht gebaut wurde, kann:

| Was passieren kann | Woran du es merkst |
|--------------------|--------------------|
| **Es funktioniert gut** | Vega antwortet und handelt wie auf einem unterstützten Modell |
| **Es erfindet Dinge** | Falsche Befehle, ausgedachte Parameter, Systeme oder Stationen, die es nicht gibt, Preise oder Entfernungen, die nicht in deinen Daten stehen |
| **Es funktioniert gar nicht** | Vega antwortet nicht, antwortet spät oder scheitert bei jeder Anfrage |

Ein Modell kann sich auch heute gut verhalten und morgen schlecht, wenn sein Hersteller es aktualisiert.

**Prüfe die Bedingungen deines Abos.** Die Bridge steuert ein privates KI-Abo aus einer anderen
App heraus. Jeder Anbieter hat dafür eigene Regeln, und manche erlauben es nicht. Auf dem Spiel
steht dein Konto.

**Jede Frage zählt gegen dein Abo.** Wenn du das Nutzungslimit deines Plans erreichst, antwortet
Vega nicht mehr, bis das Limit zurückgesetzt wird.

**Hilfe kommt von der Bridge, nicht von uns.** Wenn Elite Intel sich falsch verhält, während es mit
der Bridge verbunden ist, melde es auf der [Issue-Seite](https://github.com/ai4coo/EliteIntelBridge/issues)
der Bridge und nenne das KI-Tool und das Modell, das du benutzt hast. Bitte melde es nicht dem
Elite-Intel-Team: Wir können einen Fehler in Elite Intel nicht von einem Fehler in einem Modell
unterscheiden, für das wir es nicht gebaut haben. Um zu prüfen, ob ein Problem bei uns liegt,
wechsle zurück zu einer unterstützten Einrichtung und versuche es noch einmal.

---

## Womit es funktioniert

Die Bridge benutzt das Kommandozeilen-Tool deines KI-Abos, keinen API-Schlüssel:

| KI | Kommandozeilen-Tool | Mit Elite Intel getestet |
|----|---------------------|--------------------------|
| **Claude** (Pro, Max, Team oder Enterprise) | Claude Code | Ja. Am schnellsten, und der eigene Vorschlag der Bridge |
| **ChatGPT** (Plus, Pro, Business, Edu oder Enterprise) | Codex CLI | Ja |
| **Grok** (ein Plan, der Grok Build enthält) | Grok CLI | Ja |
| **Gemini** (ein Google-Konto) | Antigravity CLI | Nicht von uns |

„Getestet“ heißt, dass die Bridge mit diesem Tool und seinem leichten Standardmodell ausprobiert
wurde, um zu zeigen, dass die Idee funktioniert. Es heißt nicht, dass das Modell unterstützt wird,
und es sagt nichts über andere Modelle.

In der Bridge kannst du für jedes Tool ein anderes Modell wählen oder jeden Modellnamen eintippen,
den das Tool annimmt. Jedes Modell, das du wählst, ist ein eigenes Experiment. Die leichten,
schnellen Modelle, mit denen die Bridge startet, sind der beste Anfang: Vega stellt kurze Fragen,
und du wartest auf jede Antwort.

Du brauchst Windows 10 oder 11 oder Linux (Ubuntu 24.04 oder neuer). Die Bridge muss auf **demselben
PC wie Elite Intel** laufen: Verbindungen von anderen Computern nimmt sie nicht an.

---

## Einrichten

Die [eigene Anleitung](https://github.com/ai4coo/EliteIntelBridge#quick-start) der Bridge hat die
vollständigen, aktuellen Schritte, mit den Installationsbefehlen für jedes KI-Tool. Kurz gesagt:

1. **Installiere ein KI-Kommandozeilen-Tool und melde dich an**, mit dem Konto, zu dem dein Abo gehört.
2. **Installiere Elite Intel Bridge** von ihrer [Releases-Seite](https://github.com/ai4coo/EliteIntelBridge/releases).
3. **Starte die Bridge, wähle deine KI und drücke Test.** Eine grüne Zeile sagt, dass die KI geantwortet hat.
4. **Kopiere die beiden Zeilen, die die Bridge für Elite Intel zeigt**: **Address for EliteIntel**
   und **Model name for EliteIntel**. Jede hat einen **Copy**-Knopf.
5. **In Elite Intel** öffne **Dienste → KI-Dienste → Sprachmodell (LLM)** und wähle **LMStudio**.
   Füge die Adresse in **Adresse** und den Modellnamen in **Modell** ein und drücke **Speichern**:

| Feld | Wert |
|------|------|
| **Adresse** | `http://127.0.0.1:18434/v1/chat/completions`, außer du hast den Port der Bridge geändert |
| **Modell** | Der Modellname aus der Bridge. Er beginnt immer mit `eibridge/`, zum Beispiel `eibridge/claude-haiku` |

6. **Starte die Dienste** auf dem Reiter Vega **oder starte sie neu**.

Am `eibridge/` vorne im Modellnamen erkennt Elite Intel, dass eine Bridge im Spiel ist. Wenn die
Dienste zum ersten Mal damit starten, sagt dir Vega einmal, dass du über eine Bridge mit einem
anderen KI-Modell verbunden bist und dass sich ihr Verhalten nicht vorhersagen lässt. Das ist so
gewollt. Du hörst es danach nicht wieder. Elite Intel lässt außerdem sein eigenes LM Studio
gestoppt, solange eine Bridge eingetragen ist, damit es keinen Grafikspeicher belegt.

---

## Beim Spielen

- **Starte die Bridge vor dem Spielen** und lass sie laufen. Du kannst sie minimieren. Läuft sie
  nicht, kann Vega nicht antworten.
- **Wenn du in der Bridge eine andere KI oder ein anderes Modell wählst, ändert sich der
  Modellname.** Kopiere den neuen Namen wieder in das Feld **Modell** von Elite Intel.
- **Jede Frage erscheint in der Activity-Liste der Bridge**, mit der Zeit, die die Antwort gebraucht
  hat. Wenn Vega still wird, schau zuerst dort nach.
- **Genaue Befehlssätze bleiben sofort.** Die erkennt Elite Intel selbst, ohne die KI zu fragen,
  also funktionieren sie genauso wie bei jeder anderen Einrichtung.

---

## Zurückwechseln

Um zu einer unterstützten Einrichtung zurückzukehren, trage entweder deine LM-Studio-Adresse und
`google/gemma-4-e4b` wieder unter **LMStudio** ein, oder wähle **Cloud-Einrichtung** und richte
einen Anbieter ein wie unter [Cloud-LLM](cloud-llm-options). Drücke **Speichern**, starte die
Dienste auf dem Reiter Vega neu und schließe die Bridge. Sonst muss in Elite Intel nichts
rückgängig gemacht werden.
