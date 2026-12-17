# FrameShift Command: Handel, Marktmeldungen und Missionen

[FrameShift Command](FrameShift-Command) findet, wo du eine Ware kaufen und verkaufen kannst, plant Handelsrouten mit
einer Ware, bewertet deine Fracht, beobachtet die Märkte auf einen Preis, den du willst, und behält deine
angenommenen Missionen im Blick.

---

## Handelswaren

Die Seite **Handelswaren** hat vier Reiter: **Kaufen**, **Verkaufen**, **Handelsrouten** und **Meine Fracht**. Die
Suchleiste oben teilen sich alle.

![Seite Handelswaren mit Suchergebnissen unter Verkaufen](images/fsc-guide-commodities-search.png)

### Einen Käufer oder Verkäufer finden

1. Öffne den Reiter **Kaufen**, um zu finden, wo du kaufen kannst, oder **Verkaufen**, um zu finden, wo du verkaufen
   kannst.
2. Wähle die **Ware**. **Art der Ware** grenzt die Liste auf **Seltene Handelswaren** oder
   **Standard-Handelswaren** ein.
3. Prüfe das **Referenzsystem**. Es folgt beim Springen deinem aktuellen System, bis du selbst eines eingibst. Der
   Lupen-Knopf (**Aktuelles Journal-System verwenden**) lässt es dir wieder folgen.
4. Stelle **Suchradius** (25 bis 500 Lj), **Max. Marktalter** (1 bis 720 Stunden) und **Frachtmenge** in Tonnen ein.
   Gelistet werden nur Märkte mit genug Angebot oder Nachfrage für diese Menge. Unter **Verkaufen** kannst du außerdem
   **Mindestnachfrage** einstellen.
5. **Nur große Landeplätze** ist anfangs an und **Planetare Häfen** aus. Passe beides an dein Schiff an.
6. Klicke auf **Märkte suchen**.

Die Ergebnisse listen Station, Preis, Angebot oder Nachfrage, Entfernung, Landeplätze und **Marktalter** (ein grüner
Punkt heißt jünger als eine Stunde, cyan jünger als ein Tag, bernsteinfarben älter). **System kopieren** kopiert den
Systemnamen für die Galaxiekarte. Mit den Pfeilen blätterst du durch die Zeilen. **Mehr Berichte** holt die nächste
Seite mit Berichten vom Anbieter.

Bist du im Referenzsystem angedockt, wird der eigene Markt der Station, wie das Spiel ihn aufgezeichnet hat,
eingemischt. Eine neuere eigene Ablesung ersetzt einen älteren Community-Bericht.

### Eine Handelsroute planen

1. Öffne **Handelsrouten**, wähle die Ware und stelle den Radius und die **Frachtmenge** ein.
2. Prüfe **Einkaufsbudget Cr** (aus deinen Credits ausgefüllt) und stelle eine **Mindestbruttomarge Cr** ein.
3. Klicke auf **Routen suchen**. FrameShift Command sucht nach Verkäufern, wartet ein paar Sekunden, sucht nach
   Käufern und bildet Paare dort, wo dein Schiff landen kann.
4. Sortiere die Liste mit **Sortierung** nach Marge, Marge pro Tonne, Entfernung, wenigsten Sprüngen oder neuesten
   Berichten.
5. Klicke auf eine Route, um sie in die Karte **Handelsroutenplaner** zu laden. **Zum Routenplaner hinzufügen**
   speichert sie (bis zu 20), **Marktdetails anzeigen** zeigt beide Märkte, und **Systeme kopieren** kopiert beide
   Namen. **Gespeicherte Routen** listet die gespeicherten: Klicke auf eine, um sie zu laden, oder **Entfernen**.

FrameShift Command braucht deinen Frachtraum, den es aus dem Spieljournal liest: Meldet es den Frachtraum als
unbekannt, lade das Spiel in diesem Schiff, während FrameShift Command läuft. Entfernungen sind Luftlinien, und
**Mindestanzahl Sprünge** ist die geringste Zahl an Sprüngen, die deine Reichweite ohne Boost erlaubt, keine
geplottete Route. Die Bruttomarge lässt Betriebskosten und den Preisverfall beim Verkauf großer Mengen auf einmal
außer Acht.

### Meine Fracht

**Meine Fracht** listet, was in deinem Laderaum ist, mit **Erwerbskosten**, **Geschätzter Verkaufserlös** und
**Bruttomarge**. **Beste Käufer finden** wechselt zu **Verkaufen** und sucht nach dieser Ware. Missionsfracht und
gestohlene Fracht sind markiert und lassen sich so nicht suchen. Die Kosten erscheinen nur, wenn FrameShift Command
gesehen hat, wie du alles gekauft hast; abgebaute Fracht hat also keine. Der Erlös wird ausgefüllt, sobald eine
Suche unter **Verkaufen** einen Käufer mit genug Nachfrage gefunden hat.

### Die angedockte Station

Unter den Reitern zeigt **Waren der angedockten Station** die Station, an der du angedockt bist, und ihren Markt.
Wähle dort eine Ware und klicke auf **Käufer finden**, **Günstigste Quelle finden** oder **Handelsroute suchen**, um
danach zu suchen. Hat die Station noch keinen Markt, öffne im Spiel einmal den Warenmarkt der Station.

### Woher die Marktdaten kommen

Marktpreise kommen von zwei Community-Diensten. Klappe das Feld **Marktquelle, Zustimmung & Offline-Einstellungen**
unter den Ergebnissen auf, um zu wählen:

| **Anbieter** | Was er tut |
|---|---|
| **Automatisch mit Ausweichquelle** | Versucht Spansh, dann EDData, und nutzt nur die, die du erlaubt hast. |
| **Spansh** oder **EDData** | Nutzt nur diesen Dienst. |
| **Nur lokales Journal (offline)** | Zeigt nur den Markt der Station, an der du angedockt bist. |

- Spansh schaltest du unter **Einstellungen → Anbieter und Datenschutz → Spansh** mit
  **Spansh-Suchen in der Nähe erlauben** ein.
- EDData schaltest du hier ein, auf der Seite Handelswaren, mit
  **EDData-Abfragen erlauben (System und Filter)**. In den Einstellungen gibt es das nicht.
- Gesendet wird nur die Suche selbst: System, Ware, Radius und Filter. Dein Journal und dein Kommandantenname nicht.
- **Aktualisieren** führt die Suche erneut aus, ohne die gespeicherten Ergebnisse.

Community-Berichte sind unvollständig und können Stunden oder Tage alt sein: Prüfe das **Marktalter** und den Preis
im Spiel. Märkte von Flottenträgern sind nicht enthalten. Du kannst alle zwei Sekunden eine Suche starten.
**Meine Fracht** und **Waren der angedockten Station** funktionieren ohne jeden Online-Dienst.

### Das Fragefeld

Das Feld **KI-Suche / Assistent** hat ein Fragefeld, etwa „Where can I sell 120t of Platinum within 100 LY?“. Dieses
Feld ist keine KI. FrameShift Command liest Ware, Kauf oder Verkauf, Reichweite und Tonnen heraus, führt eine normale
Marktsuche aus und listet bis zu drei Stationen. Es antwortet nur auf Englisch.

**Eingerichtete KI fragen** ist der KI-Teil: Es schickt deine Frage an OpenAI. Das funktioniert erst, wenn du den
OpenAI-Assistenten mit deinem eigenen Schlüssel unter **Einstellungen → Anbieter und Datenschutz** eingerichtet hast
(siehe [Einstellungen, Stimme und Datenschutz](FrameShift-Guide-Settings)) und eine Suche Ergebnisse geliefert hat.

---

## Marktmeldungen

Eine Marktmeldung ist eine gespeicherte Suche aus Handelswaren, die FrameShift Command nach einem Zeitplan erneut
ausführt und die dir Bescheid gibt, wenn ein Markt deinen Preis erreicht.

![Seite Marktmeldungen mit einem Alarm](images/fsc-guide-market-alerts.png)

### Einen Alarm anlegen

1. Richte unter **Handelswaren** eine Suche unter **Kaufen** oder **Verkaufen** ein: Ware, Referenzsystem, Radius,
   Filter und **Frachtmenge**. Unter **Marktmeldungen** bringt dich **Aus der Warensuche erstellen** dorthin.
2. Klappe **Marktquelle, Zustimmung & Offline-Einstellungen** auf und klicke auf **Suchalarm speichern**.
3. Öffne **Marktmeldungen**. Der neue Alarm steht dort, ausgeschaltet.
4. Stelle **Preis Cr/t** ein. Ein Kauf-Alarm greift bei **Kaufen bis** diesem Preis, ein Verkauf-Alarm bei
   **Verkaufen ab** diesem Preis. Der Preis beginnt bei 0, stell ihn also zuerst ein: Ein Verkauf-Alarm bei 0 passt
   auf jeden Käufer.
5. Prüfe **Minimum Angebot t** (Kaufen) oder **Minimum Nachfrage t** (Verkaufen). Der Wert beginnt bei deiner
   Frachtmenge.
6. Wähle ein **Prüfintervall**: 5, 15, 30 oder 60 Minuten.
7. Setze den Haken bei **Geplante Überprüfungen**, um den Alarm einzuschalten. Entferne ihn, um den Alarm zu stoppen.

Du kannst einen Alarm umbenennen und bis zu 30 pro Kommandant behalten. **Jetzt prüfen** führt ihn sofort aus,
**Suche öffnen** öffnet die Suche unter Handelswaren, und **Entfernen** löscht ihn. Jeder Alarm zeigt, wann er
zuletzt geprüft wurde und wie viele Märkte gepasst haben.

### Wie die Prüfungen laufen

Geprüft wird nur, solange FrameShift Command offen ist: Schließt du es, wird nichts geprüft. Es führt höchstens alle
30 Sekunden einen Alarm aus; mit vielen Alarmen können die Prüfungen also später kommen als die gewählten Intervalle.
Ein Alarm nutzt dieselben Marktquellen wie Handelswaren und braucht daher eingeschaltetes Spansh oder EDData. Ein mit
**Nur lokales Journal (offline)** gespeicherter Alarm findet nie etwas.

### Das Pop-up

Ändert sich die Liste der passenden Märkte, erscheint in FrameShift Command für ein paar Sekunden ein Pop-up
**Neuer Marktbericht**. Es nennt den Alarm, Station und System und den gemeldeten Preis.
**Gespeicherte Alarme anzeigen** öffnet die Seite. Pop-ups erscheinen, solange der Alarm eingeschaltet ist.
**Jetzt prüfen** aktualisiert den Alarm ohne Pop-up.

Ein Bericht kann verzögert sein, ein Treffer ist also kein garantierter aktueller Preis. Prüfe ihn im Spiel, bevor du
losfliegst.

---

## Missionen

Die Seite **Missionen** listet die Missionen, die du angenommen hast, aus dem Spieljournal. Angebotene Missionen an
einer Missionstafel stehen nicht im Journal und erscheinen daher nicht.

### Missionsprotokoll

- **Missionen suchen…** durchsucht jedes Feld. **Ziel** oder **Typ** gruppiert die Liste.
- **Verlauf einbeziehen** fügt abgeschlossene, gescheiterte und abgebrochene Missionen hinzu.
- Jede Mission zeigt Fraktion, Ziel, Belohnung, Ablauf und Status. Eine Mission nach ihrer Frist bleibt **Aktiv** und
  wird als **Abgelaufen; warte auf Spielstatus** markiert, bis das Spiel meldet, wie sie ausgegangen ist.

### Zielplaner

Klappe **Zielplaner** auf, um deine Missionsstopps zu ordnen.

1. Jedes Ziel einer aktiven Mission hat ein Kästchen. Entferne den Haken bei denen, die du auslassen willst.
2. Ist die Position eines Ziels unbekannt, klicke auf **Fehlende Koordinaten über EDSM ermitteln**. Dafür brauchst du
   **EDSM-Systemabfragen erlauben** unter **Einstellungen → Anbieter und Datenschutz → EDSM**.
3. Der Planer listet die Stopps der Reihe nach, mit der Entfernung zum vorherigen.

Er ordnet bis zu 20 Ziele nach Luftlinie. Er plottet keine Sprünge und prüft weder Treibstoff noch Genehmigungen,
Frachtraum oder Fristen: Prüfe das im Spiel.

---

## Mit Elite Intel

Elite Intel kann Handelswaren, ihre Reiter, Missionen und Marktmeldungen per Stimme öffnen: siehe
[Sprachsteuerung](FrameShift-Voice-Control). Nennt das Pop-up eines Alarms eine Station in einem anderen System, sag
*„Bring mich dorthin“*, und Vega plottet die Route: siehe
[Bring mich dorthin, nach einer Marktmeldung](FrameShift-Saved-Places#bring-mich-dorthin-nach-einer-marktmeldung).
