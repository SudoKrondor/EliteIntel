# FrameShift Command: Systemsuche, HGE-Suche und Galaxiekarte

Diese drei Seiten stehen im Menü von [FrameShift Command](FrameShift-Command) unter **GALAKTISCHE AUFKLÄRUNG** und
**WERKZEUGE**. Die **Systemsuche** findet Systeme, Stationen, Dienste und Modulverkäufer rund um ein System deiner
Wahl. Die **HGE-Suche** zeigt High Grade Emissions in deinem aktuellen System und sagt vorher, wo du nach einem
gewählten Material suchen solltest. Die **Galaxiekarte** ist eine Liste der Systeme, die du besucht hast.

---

## Online-Abfragen

Beide Suchseiten nutzen Community-Daten. Jeder Dienst hat einen eigenen Schalter, und beide sind aus, bis du sie
einschaltest:

- **Einstellungen → Anbieter und Datenschutz → EDSM → EDSM-Systemabfragen erlauben**: exakte Systemnamen und die
  Details eines ausgewählten Systems (Übersicht, Stationen, Fraktionen, Himmelskörper).
- **Einstellungen → Anbieter und Datenschutz → Spansh → Spansh-Suchen in der Nähe erlauben**: Suchen nach Systemen
  und Stationen in der Nähe mit allen Filtern, Modulverkäufer und die Suche nach HGE-Kandidaten.

Gesendet werden nur die Systemnamen, der Radius und die Filter, mit denen du suchst. Dein Journal und dein
Kommandantenname nie. Mit beiden Schaltern aus funktioniert die Systemsuche trotzdem mit den Systemen, die du besucht
hast, und den Orten, die du gespeichert hast. Community-Daten können Tage alt sein: Jedes Ergebnis zeigt, woher es
stammt und wie alt es ist.

> Das Einschalten von Spansh startet außerdem nach jedem Sprung eine automatische HGE-Suche im Radius der HGE-Suche.

---

## Systemsuche

Wähle in der Auswahlliste **Suchmodus**, wonach du suchst: **Systeme**, **Stationen & Dienste**, **Ausrüstung** oder
**Gespeicherte Ziele**.

![FrameShift Command, Systemsuche, ein ausgewähltes System](images/fsc-guide-system-search.png)

### Systeme oder Stationen finden

1. Lass **Referenzsystem** leer, um rund um dein aktuelles System zu suchen, oder gib ein anderes ein.
2. Wähle einen **Suchradius**: 10, 25, 50 oder 100 Lj.
3. Grenze mit **Zugehörigkeit**, **Wirtschaft**, **Landeplatz** und dem Dienste-Menü ein. In diesem Menü entscheidet
   **Übereinstimmung**, ob eine einzige Station **ALLE Dienstleistungen an einer Station** haben muss oder ob einer
   davon reicht.
4. Für mehr öffne **Erweiterte Filter**: **Powerplay-Präsenz im System**, **Regierung**, **Sicherheit**,
   Bevölkerung, **Genehmigungspflicht**, **Fraktionszustand** und **Planetare Häfen ausschließen (nur bekannte
   Einträge)**. Schließe mit **Filter anwenden**.
5. Drücke **Systeme suchen** (oder **Stationen suchen** im Modus **Stationen & Dienste**).

Um ein einzelnes System nach Namen zu finden, gib seinen exakten Namen in **Systeme suchen (exakter Name bei EDSM)**
ein. Das ist keine Suche nach Namensteilen. **Nur lokale / gespeicherte Einträge** sucht, ohne online zu gehen.
**Aktualisieren** führt die letzte Suche erneut aus; **Filter zurücksetzen** fängt von vorn an.

**Suchergebnisse** zeigt 20 Zeilen auf einmal; **Sortieren nach** sortiert sie nach Entfernung, Name oder
Bevölkerung. Spansh antwortet in Seiten von bis zu 50 Berichten: **Nächste 50** und **Vorherige 50** laden mehr.
Filter und Sortierung gelten innerhalb der geladenen Seite, nicht für die ganze Galaxie, und ein System mit
unbekanntem Wert passt nie zu einem Filter. Nur mit EDSM deckt **Stationen & Dienste** allein die Stationen des
Referenzsystems ab.

### Ein System lesen

Klicke auf ein Ergebnis. Die rechte Seite füllt sich mit **Systemübersicht**, **Stationen & Dienstleistungen**,
**Lokale Fraktionen (BGS)** und **Himmelskörper & Erkundung** des Systems, dann **Schnellzugriff / Unterstützung in
der Nähe**: der **Nächste bekannte Ingenieur** sowie Kacheln für einen Materialhändler, einen Technologiehändler und
Ausrüstung, die eine bekannte Station öffnen oder nach einer suchen. Klicke auf einen Eintrag in einem Feld, um seine
Details zu sehen:

- Eine Station: **Handelswaren hier öffnen**, **Ausrüstungssuche öffnen**, **Als Ziel / zur Route hinzufügen**.
- Eine Fraktion: **HGE-Potenzial prüfen** öffnet die HGE-Suche mit dem Material, das Zustand und Zugehörigkeit dieser
  Fraktion ergeben.
- Ein Himmelskörper: **Im Rohstoffabbau öffnen**, oder **Engineering-Materialien**, um ein Material auf der Seite
  [Materialien](FrameShift-Guide-Materials-Engineering) zu sehen.

Die Leiste unten bietet **Für Galaxiekarte kopieren** (den Namen in die Suche der Galaxiekarte im Spiel einfügen),
**Handelswaren öffnen**, **Zur Route hinzufügen** und **System merken**.

### Den nächsten Händler für ein Modul finden

1. Wähle den Modus **Ausrüstung**.
2. Durchsuche den Katalog (**Module suchen…**) oder filtere nach **Kategorie**, **Größe** und **Bewertung**. Setze
   den Haken bei **Nur großer Landeplatz**, wenn du ein großes Schiff fliegst.
3. Drücke beim Modul **Nächsten finden**. Es findet die nächste Station, die es laut Berichten verkauft, innerhalb
   des Radius der Werkzeugleiste. **Nächste 50 Berichte durchsuchen** sucht weiter unten in der Liste.
4. **System kopieren** kopiert den Systemnamen; **Stationsdetails** zeigt die Station.

Dafür brauchst du **Spansh-Suchen in der Nähe erlauben**. **Suchbereich zurücksetzen** löscht die Filter. Der
[Build-Planer](FrameShift-Guide-Ships-Builds) schickt dich mit schon gewähltem Modul hierher.

### Gespeicherte Ziele und die Reiseliste

Der Stern bei einem System oder einer Station merkt es dir vor. Der Modus **Gespeicherte Ziele** listet deine
Lesezeichen, mit **Gespeicherte Ziele filtern**, um eines zu finden. Jedes hat eine **Lokale Notiz** (bis zu 500
Zeichen, gespeichert während du tippst), **Zur Route hinzufügen** und **Entfernen**.

**Zur Route hinzufügen** setzt einen Ort auf die **Lokale Zielreihenfolge**, eine Liste mit bis zu 20 Stopps.
**Nach Reiseentfernung ordnen** bringt sie in eine sinnvolle Reihenfolge. Sie ist ein Plan zum Lesen: Im Spiel setzt
sie keine Route.

Lesezeichen, Notizen, die Reiseliste und deine letzten Filter werden für jeden Kommandanten getrennt gespeichert.

---

## HGE-Suche

### Bestätigt im aktuellen System

Verzeichnet das Spieljournal eine High Grade Emission in dem System, in dem du bist, zeigt eine Karte sie unter
**Bestätigt im aktuellen System**: ihre Bedrohungsstufe, die Fraktion, die sie hervorgebracht hat, und wie lange sie
noch besteht. Das Material ist unbekannt, bis du hineinfliegst. Klicke auf die Karte für die Details. Setze den Haken
bei **Abgelaufene Beobachtungen einbeziehen**, um auch abgelaufene zu sehen. Dieser Teil funktioniert offline. Ein
Sprung leert ihn.

### Kandidatensysteme finden

1. Schalte **Spansh-Suchen in der Nähe erlauben** ein. Ohne das bleibt **Suchen** ausgegraut.
2. Wähle unter **Gewünschtes Material** eines der acht Materialien aus High Grade Emissions.
3. Lass **Referenzsystem** leer, um deinem aktuellen System zu folgen, oder gib eines ein. Der Fadenkreuz-Knopf
   (**Aktuellem Journal-System folgen**) kehrt zu deinem aktuellen System zurück.
4. Wähle den **Radius**: 100, 250, 500, 1.000 oder 5.000 Lj.
5. Wähle unter **Empfohlener Zustand** einen Zustand. Die Liste zeigt nur die Fraktionszustände, die dieses
   Material liefern, und die Zugehörigkeit gibt das Material vor.
6. Unter **Zusätzliche Filter** ist **Genehmigungspflichtige Systeme ausschließen** von Anfang an eingeschaltet.
7. Drücke **Suchen**.

![FrameShift Command, HGE-Suche, vorhergesagte Kandidatensysteme](images/fsc-guide-hge-candidates.png)

**Vorhergesagte Kandidatensysteme** zeigt vier Karten auf einmal: das System, seine Entfernung, die passende Fraktion
und wie alt der Bericht ist. **Sortieren nach** bietet **Nähe & Aktualität** (Standard: nah und frisch gemeldet),
**Entfernung** oder **Alter der Beobachtung**. **Nächste Anbieterseite** lädt die nächsten 50 Berichte. Änderst du
einen Filter, drücke erneut **Suchen**.

Auf einer Karte kopiert **System kopieren** den Namen für die Galaxiekarte im Spiel. **Details ansehen** zeigt die
passenden Fraktionen mit ihrem Einfluss, die Bevölkerung und ob eine Genehmigung nötig ist, mit **Systemsuche
öffnen**, um das System zu lesen.

Flieg hin und halte nach den Signalquellen Ausschau. Ein Kandidat ist ein Fraktionstreffer, keine Sichtung:
**Fraktionsbedingungen deuten auf Kandidaten hin; keine Garantie für HGE oder Drops.** Zustände können sich beim
nächsten Tick ändern. Das Feld **Vorhersageregeln & Quellen** unten listet, welcher Zustand und welche Zugehörigkeit
welches Material liefern.

---

## Galaxiekarte

Trotz ihres Namens ist diese Seite keine Karte. Sie ist eine Liste der Systeme, die du laut deinem Spieljournal
besucht hast, jedes mit seinen x / y / z-Koordinaten, einem Knopf **System kopieren** und **Hier Märkte suchen**,
das [Handelswaren](FrameShift-Guide-Trade) mit diesem System als Referenz öffnet. Es gibt keine Suche, keinen Filter
und keine Sortierung. Sie funktioniert offline.

---

## Mit Elite Intel

Frag Vega nach einem Material aus High Grade Emissions, und FrameShift Command führt die Suche in seiner HGE-Suche
aus, während die Systeme nummeriert und flugbereit auf dem Overlay von Elite Intel erscheinen. Siehe
[HGE-Suche](FrameShift-HGE-Search). Jede dieser Seiten kannst du per Stimme öffnen: siehe
[Sprachsteuerung](FrameShift-Voice-Control).
