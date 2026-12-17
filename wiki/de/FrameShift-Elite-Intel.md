# FrameShift Command mit Elite Intel

Elite Intel ist die Stimme. [FrameShift Command](FrameShift-Command) ist der Planer und das Dashboard. Jede App
funktioniert für sich. Lass beide laufen, verbinde sie, und du planst in FrameShift Command, während VEGA den Plan mit
dir fliegt: Sie öffnet seine Seiten, fragt es nach Builds, Ingenieuren, Routen und Zielen, legt die Antworten auf das
[HUD-Overlay](UI-HUD-Overlay) von Elite Intel, plottet die Routen und setzt die Erinnerungen.

![FrameShift Command und Elite Intel nebeneinander](images/fsc-and-ei-side-by-side.png)

---

## Die beiden Apps verbinden

In Elite Intel gibt es nichts einzuschalten. FrameShift Command stellt die Verbindung her, und sie ist aus, bis du
sie einschaltest:

1. Starte Elite Intel.
2. Öffne in FrameShift Command **Einstellungen → Integrationen → Elite Intel**.
3. Schalte **Elite Intel-Verbindung aktivieren** ein.

VEGA sagt, wenn FrameShift Command sich verbindet, und noch einmal, wenn es weg ist. Mit **Automatisch neu
verbinden, solange aktiviert** ist es egal, welche App du zuerst startest: FrameShift Command versucht es weiter und
verbindet sich, sobald Elite Intel läuft.

![FrameShift Command, Einstellungen, Integrationen, Elite Intel](images/fsc-settings-elite-intel.png)

Die beiden Apps sprechen über eine Verbindung innerhalb deines eigenen Computers (`127.0.0.1`). Nichts geht über das
Internet, und keine der beiden Apps schickt etwas von der anderen an irgendwen. Elite Intel muss auf demselben
Computer laufen wie FrameShift Command. Die Adresse steht unter **Erweiterte Verbindungseinstellungen**, und du
solltest sie nie ändern müssen.

> Die eigenen Online-Dienste von FrameShift Command (Spansh, EDSM, Canonn, EliteHub und seine KI-Suche) werden in den
> Einstellungen von FrameShift Command ein- und ausgeschaltet, jeder mit deiner Zustimmung. Elite Intel ändert sie
> nicht.

---

## Eine Stimme für beide Apps

FrameShift Command kann auch sprechen: seine Ansagen und die Meldungen seines Taktischen HUD. Mit **Über Elite Intel
sprechen**, das von Anfang an an ist, spricht VEGA sie in der Stimme deines Schiffs, solange die Apps verbunden
sind, und FrameShift Command nutzt seine eigene Stimme nur, solange sie es nicht sind. Die beiden Apps reden nie
durcheinander.

- **Sprachausgabe von Elite Intel testen**, unter demselben Schalter, schickt eine Testzeile. Du solltest sie von
  Elite Intel hören.
- VEGA spricht die Zeilen von FrameShift Command Wort für Wort, in der Sprache, in der FrameShift Command sie
  geschrieben hat.
- Du kannst über eine gewöhnliche Zeile hinwegsprechen, so wie bei VEGA. Eine dringende Meldung wird erst zu Ende
  gesprochen.
- FrameShift Command entscheidet, was es ansagt. Willst du weniger hören, schalte in FrameShift Command Kategorien
  aus, unter **Einstellungen → Sprachansagen** und in den Einstellungen **Benachrichtigungen** des Taktischen HUD.
  Siehe [Einstellungen, Stimme und Datenschutz](FrameShift-Guide-Settings).

---

## Was das Gespann kann

Alles hier funktioniert per Stimme, und nur solange FrameShift Command verbunden ist. Ohne es bietet VEGA diese
Befehle gar nicht an, also kann keiner davon versehentlich etwas anderes auslösen. Wie alle Befehle von VEGA brauchen
sie das laufende Spiel im Vordergrund.

| | Was du bekommst |
|---|---|
| [Sprachsteuerung](FrameShift-Voice-Control) | Jede Seite und jeden Tab von FrameShift Command per Stimme öffnen und sein Taktisches HUD ein- oder ausschalten. |
| [HGE-Suche](FrameShift-HGE-Search) | FrameShift Command fragen, wo ein Material aus hochgradigen Emissionen zu finden ist, die Systeme im Overlay sehen und eines per Nummer anfliegen. |
| [Schiffs-Builds](FrameShift-Ship-Builds) | Einen in FrameShift Command gespeicherten Build wählen. VEGA findet, wo es die fehlenden Teile gibt, plottet die Route und hält die Einkaufsliste im Overlay. |
| [Engineering](FrameShift-Engineering) | Einen gespeicherten Build modifizieren: welche Ingenieure, in welcher Reihenfolge, und welche Materialien dir fehlen. Oder fragen, wer eines deiner Module modifizieren kann. |
| [Gespeicherte Routen](FrameShift-Saved-Routes) | Eine Träger- oder Neutronenroute fliegen, die du in FrameShift Command importiert hast. |
| [Meldungen und Powerplay](FrameShift-Saved-Places) | Zum System einer Marktmeldung fliegen oder zu einem Powerplay-Ziel, das du in FrameShift Command gespeichert hast. |

Jede App folgt dem Spieljournal für sich. Macht eine von ihnen etwas falsch, ist die andere davon nicht betroffen.
FrameShift Command folgt immer nur einem Kommandanten: Folgt es einem anderen als dem, den du gerade spielst, sagt
VEGA das und tut nichts.

---

## Alle Befehle

Du musst sie nicht wörtlich sagen. Es sind Beispiele: Sag, was du meinst, und VEGA findet es heraus. Die Wörter in
*[Klammern]* setzt du selbst ein. Der [Reiter Aktionen → Integrierte Befehle](UI-Actions-Tab) von Elite Intel listet
sie auch, mit den Phrasen in deiner Sprache.

### Seiten und das Taktische HUD

| Sag | Was passiert |
|---|---|
| *„Öffne Materialien in FrameShift“* | FrameShift Command wechselt auf diese Seite. Jede Seite aus seinem Menü. |
| *„Zeige den Tab Hergestellt in FrameShift“* | Die Seite, auf diesem Tab. |
| *„Schalte das FrameShift-HUD aus“*, *„blende das taktische HUD aus“* | Schaltet das Taktische HUD von FrameShift Command aus. |
| *„Schalte das FrameShift-HUD ein“*, *„blende das taktische HUD ein“* | Schaltet es wieder ein. |

### HGE-Suche

| Sag | Was passiert |
|---|---|
| *„Finde mit FrameShift [Material]“* | Die HGE-Suche von FrameShift Command sucht, und die Systeme kommen ins Overlay. |
| *„Finde mit FrameShift [Material] im Umkreis von [200] Lichtjahren“* | Dasselbe, in dieser Reichweite. |
| *„Navigiere zu Kandidat [3]“* | Plottet die Route zu diesem System. |
| *„Zeige die HGE-Liste“* / *„schließe die Kandidatenliste“* | Holt die Karte zurück oder legt sie weg. |

### Schiffs-Builds und Teile

| Sag | Was passiert |
|---|---|
| *„Zeige meine Schiffs-Builds“* | Deine gespeicherten Builds im Overlay, nummeriert. |
| *„Besorge Teile für Build [2]“*, *„kaufe Teile für Build [2]“* | Findet die Händler, plottet die Route zum ersten und legt die Einkaufsliste ins Overlay. |
| *„Teile für dieses Schiff“*, *„finde Teile für dieses Schiff in FrameShift“* | Dasselbe, für den Build, der aus dem Schiff entstand, das du gerade fliegst. |
| *„Schließe die Build-Liste“* | Legt die Build-Karte weg. Die Nummern funktionieren weiter. |
| *„Leere die Einkaufsliste“* | Verwirft die Einkaufsliste. |

### Engineering

| Sag | Was passiert |
|---|---|
| *„Modifiziere Build [2]“*, *„Ingenieure für Build [2]“* | Der Modifikationsplan für diesen Build: Route zum ersten Ingenieur, Plan im Overlay. |
| *„Welche Modifikationen fehlen diesem Schiff?“* | Der Plan für den Build, der aus dem Schiff entstand, das du gerade fliegst. |
| *„Finde einen Materialhändler für die Modifikationen“* | Plottet zum nächsten Materialhändler für die Tauschgeschäfte, die der Plan vorschlägt. |
| *„Leere den Modifikationsplan“* | Verwirft den Plan. |
| *„Wer kann mein [FSD] auf Grad [5] modifizieren?“*, *„nächster Ingenieur für meine [Schilde]“* | Die Ingenieure, die an diesem eingebauten Modul arbeiten können, im Overlay. |
| *„Navigiere zu Ingenieur [2]“* | Plottet die Route zu diesem Ingenieur und setzt eine Erinnerung. |
| *„Schließe die Ingenieursliste“* | Legt die Karte weg. Die Nummern funktionieren weiter. |

### Gespeicherte Routen

| Sag | Was passiert |
|---|---|
| *„Liste FrameShift-Routen“*, *„zeige meine gespeicherten Routen“* | Deine Träger- und Neutronenrouten im Overlay, nummeriert. |
| *„Nutze FrameShift-Route [3]“*, *„fliege Route [3]“* | Lädt diese Route und beginnt, sie zu fliegen. |
| *„Schließe die Routenliste“* | Legt die Karte weg. Die Nummern funktionieren weiter. |

### Marktmeldungen und Powerplay

| Sag | Was passiert |
|---|---|
| *„Bring mich dorthin“*, *„plotte die Route dorthin“*, *„setz Kurs dorthin“* | Innerhalb von zwei Minuten nach einer Marktmeldung von FrameShift Command: plottet die Route zu diesem System. |
| *„Zeig meine Powerplay-Ziele“* | Solange du verpflichtet bist: die Ziele, die du in FrameShift Command gespeichert hast, im Overlay, nummeriert. |
| *„Navigiere zu Powerplay-Ziel [4]“* | Plottet die Route zu diesem Ziel. |
| *„Schließ die Powerplay-Zielliste“* | Legt die Karte weg. Die Nummern funktionieren weiter. |

### Jede nummerierte Liste

Die Kandidaten, Builds, Ingenieure, Routen und Powerplay-Ziele sind nummerierte Listen im Overlay, wie die eigenen
Lesezeichen von Elite Intel. Es ist immer nur eine auf dem Bildschirm, und diese Befehle wirken auf die, die gerade
zu sehen ist:

| Sag | Was passiert |
|---|---|
| *„Nächste Seite“*, *„vorherige Seite“* | Blättert die Liste auf dem Bildschirm um. |
| *„Navigiere zu Nummer [3]“* | Zeile 3 der Kandidaten, Ingenieure, Powerplay-Ziele oder Lesezeichen auf dem Bildschirm. |

Eine Liste bleibt im Gedächtnis, bis eine neue derselben Art sie ersetzt. Schließt du ihre Karte oder lässt sie
liegen, bis sie sich von selbst schließt, funktionieren die Nummern weiter: *„navigiere zu Kandidat 3“* führt
weiterhin zu Kandidat 3.

Die Listen erscheinen im Overlay oder auf deinem Handy mit der [HUD-App fürs Handy](Mobile-HUD). Ohne beides sagt
VEGA, wie viele sie gefunden hat, und bittet dich, das Overlay einzuschalten, um sie nummeriert zu sehen.

---

## Sprachen

FrameShift Command gibt es auf Englisch, Französisch, Deutsch, Spanisch, Russisch und brasilianischem Portugiesisch.
Jeder Name bleibt in der Sprache, in der du ihn siehst:

- **Module, Materialien und Baupläne** lauten so, wie dein Spielclient sie zeigt, damit ein Teil im Overlay genauso
  aussieht wie auf dem Ausrüstungsbildschirm.
- **Seiten und Tabs von FrameShift Command** heißen so, wie FrameShift Command sie anzeigt. Ruf eine Seite unter
  diesem Namen.
- **Alles andere** sagt VEGA in der Sprache von Elite Intel.

Spielst du Elite Intel auf Italienisch, Ukrainisch oder Portugiesisch, kommen die Namen aus dem Spiel in der Sprache
deines Spielclients, wie im Rest von Elite Intel auch.

---

## Wenn es nicht funktioniert

| Du hörst | Was zu tun ist |
|---|---|
| Gar nichts: Der Befehl tut etwas anderes oder nichts | FrameShift Command ist nicht verbunden. Prüfe in FrameShift Command **Einstellungen → Integrationen → Elite Intel**. |
| FrameShift ist nicht verbunden | Starte FrameShift Command und schalte **Elite Intel-Verbindung aktivieren** ein. |
| FrameShift hat nicht geantwortet | FrameShift Command ist beschäftigt oder hängt. Versuch es noch einmal. Starte es neu, wenn es öfter passiert. |
| FrameShift folgt einem anderen Commander | Stell FrameShift Command auf den Kommandanten um, den du spielst. |
| Zwei Stimmen gleichzeitig | Schalte in FrameShift Command **Über Elite Intel sprechen** ein. |

Wenn du ein Problem mit dem Gespann in unserem [Matrix-Chat](https://app.element.io/#/room/#krondor:matrix.org)
meldest, sag, welche Version jeder App du nutzt.
