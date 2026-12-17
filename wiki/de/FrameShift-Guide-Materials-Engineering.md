# FrameShift Command: Materialien und Engineering

Die Seite **Materialien** von [FrameShift Command](FrameShift-Command) zeigt die Engineering-Materialien, die du hast,
wo du mehr bekommst und was dir ein Tausch beim Materialhändler bringt. **Engineering** verfolgt deinen Fortschritt
bei den Ingenieuren und plant deine Freischaltungen, Baupläne und die Materialien, die sie kosten. Beides funktioniert
offline, aus deinem Spieljournal und den Referenzdaten, die mit der App kommen.

---

## Materialien

Wähle **Roh**, **Hergestellt** oder **Kodiert**. Die Materialien stehen in ihren Familien, eine Zeile pro Familie, in
der Reihenfolge, in der ein Materialhändler sie listet. Jede Kachel zeigt die Stufe, wie viele du hast im Verhältnis
zu dem, was du tragen kannst, und was deine gespeicherten Builds und Ziele noch brauchen: **Es fehlen N** oder
**Bereit · N geplant**.

![FrameShift Command, Materialien, die besten Fundorte eines Materials](images/fsc-guide-materials.png)

### Den Bestand filtern

- **Materialien suchen…** findet eines nach Namen.
- **Stufe** zeigt nur eine Stufe.
- **Nur vorhandene**, **Fehlend für Builds** und **Nur Beobachtungsliste** grenzen das Raster ein. Der Stern auf
  einer Kachel setzt sie auf deine Beobachtungsliste.
- **Familie** zeigt eine Familie; **Sortierung** wechselt zwischen **Händlerreihenfolge** und **Alphabetisch**.
- **Filter zurücksetzen** löscht alle.

Deine Auswahl wird für jeden Kommandanten gespeichert. Guardian- und Thargoid-Materialien sind als **Nicht tauschbare
Materialien** markiert. Wo die App ein Limit nicht belegen kann, steht dort **Limit unbestätigt**, statt zu raten.

### Wo du ein Material bekommst

Klicke auf eine Kachel. Der Dialog hat fünf Reiter:

- **Beste Fundorte**: bekannte Fundstellen aus den Referenzdaten. Filtere sie nach **Alle**, **Oberfläche**,
  **HGE**, **Missionen** oder **Sonstige**. Klicke auf einen Systemnamen oder die Koordinaten, um sie zu kopieren.
  Bei einer Fundstelle auf der Oberfläche öffnet **Fundort verfolgen** den Oberflächen-Tracker. Bei einem Material
  aus High Grade Emissions öffnet **HGE-Kandidaten finden** die
  [HGE-Suche](FrameShift-Guide-System-Search#hge-suche) suchbereit.
- **Details**: wie das Material gesammelt wird und wie viel deine Builds und Ziele brauchen.
- **Verwendet in**: die gespeicherten Builds und die Baupläne, die es verwenden.
- **Händler**: was dir ein Tausch bringt, und die nächsten Materialhändler der passenden Art. **Händler im Umkreis
  von 100 LY suchen** braucht **Einstellungen → Anbieter und Datenschutz → Spansh → Spansh-Suchen in der Nähe
  erlauben**. **Materialhändler in der Nähe finden** öffnet die [Systemsuche](FrameShift-Guide-System-Search),
  gefiltert auf diesen Händler.
- **Notizen**: Farming-Notizen und Links.

Eine Referenz-Fundstelle ist ein Gebiet, kein Versprechen: Die Koordinaten zu erreichen beweist nicht, dass dort ein
Vorkommen ist.

**Deine eigenen Fundorte.** Unter **Beste Fundorte** öffnet der Knopf **Persönlicher Fundort** ein Formular: System,
Himmelskörper, Name der Fundstelle, Breitengrad, Längengrad, das Datum, an dem du sie gesehen hast, und Notizen. Setze
den Haken bei **Ich habe dieses Material an diesen Koordinaten persönlich bestätigt.**, dann
**Persönlichen Fundort speichern**. Deine Fundstellen bleiben getrennt von den Referenz-Fundstellen.

### Einen Tausch planen

Öffne den **Tauschplaner**. Wähle **Kategorie**, unter **Abgeben** was du hergibst, unter **Erhalten** was du
bekommst, und die **Gewünschte Menge**. Der Planer zeigt das **Tauschverhältnis**, wie viel du abgeben musst, und
**Voraussichtlicher Bestand nach dem Tausch**. Eine Zeile darunter sagt, ob du genug zum Abgeben hast und ob das
Ergebnis in deine Kapazität passt. Eine Stufe höher in derselben Familie kostet 6 zu 1; eine Stufe tiefer bringt 3
für 1; ein Familienwechsel kostet mehr. Odyssey- und Guardian-Materialien lassen sich nicht tauschen. Dein Bestand
ändert sich erst, wenn das Spiel den Tausch meldet.

### Oberflächen-Tracker

Der Oberflächen-Tracker ist ein kleines Fenster, das dich zu Fuß oder im SRV zu einer Fundstelle auf der Oberfläche
führt. Er öffnet sich über **Fundort verfolgen**, über den Knopf **Tracker** auf der Seite Materialien oder über den
Knopf **Oberflächen-Tracker**, der auf jeder Seite bleibt, solange ein Ziel gesetzt ist. Er zeigt einen Kompass mit
der nötigen Drehung, deine Koordinaten und die des Ziels, die Entfernung über die Oberfläche und deine Flughöhe, und
meldet **ZIEL ERREICHT**, sobald du innerhalb der **Ankunftsschwelle (m)** bist (anfangs 100 m).
**Verfolgung beenden** schließt ihn.

Unter **Tracker-Einstellungen** hält **Immer im Vordergrund** ihn über dem Spiel; spiele dafür in einem randlosen
Fenster, denn exklusives Vollbild verdeckt andere Fenster. Er funktioniert unter Windows und Linux.

---

## Engineering

Die Seite hat vier Reiter: **Übersicht**, **Engineering-Planer**, **Freischaltbaum** und **Angeheftete Baupläne**.

### Übersicht

Alle Ingenieure, gruppiert nach Luftlinie von deinem aktuellen System (**In diesem System**, **Innerhalb von
100 LY** und so weiter). **Ingenieure suchen…** findet einen nach Namen oder nach dem, woran er arbeitet. Jede Karte
zeigt, wie weit du mit diesem Ingenieur bist (**Eingeladen**, **Freigeschaltet** und so weiter), die Höchststufe für
jedes Modul, das er bearbeitet, deine Zugangsstufe und die Baupläne, die er anbietet. Bei einem Ingenieur, der dich
eingeladen hat, listet **Zum Freischalten**, was er verlangt, und **Anforderungen auf Inara ansehen** öffnet mehr
dazu in deinem Browser.

Dein Fortschritt stammt allein aus dem Spieljournal. Ein Ingenieur, dem du im Journal nie begegnet bist, erscheint als
unbekannt, und Teillieferungen werden nicht verfolgt.

### Engineering-Planer

![FrameShift Command, Engineering-Planer, Bauplanplaner](images/fsc-guide-engineering-planner.png)

Oben grenzt **Engineering-Fokus** die Ingenieure auf eine Art von Arbeit ein (zum Beispiel
**Sprungreichweite / FSA** oder **Schilde**). **Hinweise & nächste Schritte** schlägt vor, was als Nächstes zu tun ist.

Um einen Bauplan zu planen, nutze den **Engineering-Bauplanplaner**:

1. Wähle unter **Engineering-Kategorie** die Kategorie, dann unter **Kompatibles Modul** das Modul. Deine eigenen Module und gespeicherten Builds
   stehen oben.
2. Wähle **Bauplan**, **Gewünschte Stufe** und unter **Experimenteller Effekt** einen Effekt oder **Keiner**.
3. Trag auf Wunsch einen **Zielname** ein.
4. Prüfe **Geschätzte verbleibende Durchläufe – bearbeitbar, nicht garantiert**: wie viele Durchläufe du pro Stufe
   erwartest. Passe sie an dein Glück an. **Erfassten Modulfortschritt für das Budget verwenden** geht von dem aus,
   was dein Modul schon hat.
5. Lies **Kombiniertes Materialbudget**: benötigt, erfasst und fehlend, für jedes Material, mit einem möglichen
   Tausch, wo einer hilft.
6. Drücke **Engineering-Ziel speichern**.

Um ein ganzes Schiff zu planen, nutze **Gespeicherten Schiffs-Build planen** unter **Persönliche Engineering-Ziele**:
**Lokalen Build wählen**, dann **Engineering-Ziel des Builds speichern**. Jedes Ziel zeigt seinen nächsten Schritt
und die Materialien, die es noch braucht. Du kannst es pausieren, bearbeiten, als erledigt markieren
(**Lokal als abgeschlossen markieren**) oder entfernen.

### Freischaltbaum

Ein Graph, wer dich an wen weiterempfiehlt: **Freigeschaltet**, **Eingeladen** und **Unbekannt** in der Legende.
Klicke auf einen Ingenieur, um sein System (mit **Kopieren**) und **Freischaltbedingungen · Nachweis-Checkliste** zu
sehen. Wo das Journal nicht sagen kann, ob du eine Bedingung erfüllt hast, trägst du sie selbst unter
**Manuelle Erfassung** ein. **Freischaltziel hinzufügen** setzt die Freischaltung auf deine Ziele. Ein manueller
Haken ist eine Notiz für dich: An deinem Zugang im Spiel ändert er nie etwas.

### Angeheftete Baupläne

Notiere dir, welchen Bauplan du bei jedem Ingenieur anheften willst. Diese Markierungen gibt es nur in FrameShift
Command: Sie lesen und setzen keine angehefteten Baupläne im Spiel, gleiche sie also von Hand ab. Ziele, angeheftete
Baupläne und manuelle Einträge werden für jeden Kommandanten getrennt gespeichert.

---

## Mit Elite Intel

Frag Vega, was ein gespeicherter Build noch an Engineering braucht oder wer eines deiner eingebauten Module
modifizieren kann: siehe [Engineering](FrameShift-Engineering). Öffne Materialien auf einem Reiter
(*„Zeige den Tab Hergestellt in FrameShift“*) oder jeden Engineering-Reiter per Stimme: siehe
[Sprachsteuerung](FrameShift-Voice-Control).
