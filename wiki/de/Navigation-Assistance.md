# Navigationshilfe

EliteIntel (EI) bietet Navigationshilfe in *Elite Dangerous*. Es unterstützt galaktische Koordinatenrouten für Flottenträger, Oberflächenkoordinatennavigation für Planeten und Monde sowie die Verfolgung von Exobiologie-Proben.

## Routenplanung für Flottenträger

EliteIntel verwendet [Spansh](https://spansh.co.uk) zur Planung von Sprungrou­ten für Flottenträger. So berechnen Sie eine Route:

1. **Galaxiekarte öffnen**: Jede Galaxiekartenansicht funktioniert. Die Flottenträgerkarte ist für diesen Schritt nicht erforderlich.
2. **Zielname kopieren**: Wählen Sie das Zielsternensystem aus. Klicken Sie auf die Kopierschaltfläche (die letzte Schaltfläche rechts in der Galaxiekartenoberfläche). Der Systemname befindet sich nun in der Zwischenablage.
3. **Routenberechnung anfordern**: Sagen Sie „Flottenträgerroute berechnen." EliteIntel liest den Systemnamen aus der Zwischenablage, prüft die aktuelle Position des Trägers und fragt Spansh ab, um eine Route zu erstellen. Die Route wird in der aktuellen Sitzung gespeichert.

**Hinweis**: Die Datenbank von Spansh enthält möglicherweise nicht alle Systeme. Wenn das aktuelle System des Trägers Spansh unbekannt ist, wählt EliteIntel den nächsten bekannten Stern in Sprungreichweite als Ausgangspunkt. Wenn das Zielsystem nicht in Spansh vorhanden ist, kann eine nahegelegene Alternative erforderlich sein.

### Route ausführen

Nach der Routenberechnung:

1. **Flottenträger-Galaxiekarte öffnen**: Greifen Sie über das Trägerverwaltungsmenü auf die Karte zu und klicken Sie auf das Textfeld oben.
2. **Nächstes Ziel abrufen**: Sagen Sie „Nächstes Flottenträgerziel eingeben." EliteIntel fügt den nächsten Systemnamen in das Feld ein.
3. **Sprung planen**: Bestätigen Sie den Sprung im Spiel. Wiederholen Sie dies für jeden Streckenabschnitt der Route.

### In FrameShift Command gespeicherte Routen

Eine Träger- oder Neutronenroute, die Sie von Spansh in [FrameShift Command](FrameShift-Command) importiert haben,
lässt sich genauso fliegen. Sagen Sie „Liste FrameShift-Routen“ und dann „Nutze FrameShift-Route 3“. Siehe
[Gespeicherte Routen](FrameShift-Saved-Routes).

## Oberflächenkoordinatennavigation

EliteIntel bietet sprachgeführte Navigation zu bestimmten Koordinaten auf einem Planeten oder Mond. Ein Navigationsmarker ist nicht erforderlich.

1. **Navigation starten**: Sagen Sie „Navigiere zu Breite 41.4325 Länge -75.2309" (ersetzen Sie dies durch Ihre Zielkoordinaten). EliteIntel führt Sie von der Umlaufbahn bis zur Oberfläche.
2. **Orbitaler Anflug**: Halten Sie im Supercruise eine moderate Geschwindigkeit. Es gibt eine leichte Text-zu-Sprache-Verzögerung, vermeiden Sie daher übermäßige Geschwindigkeit, um den Anweisungen genau folgen zu können. Zu langsam, und das Schiff könnte vorzeitig aus dem Supercruise herausfallen. Die Navigation auf der dunklen Seite eines Planeten erfordert Instrumentenflug.
3. **Gleitphase**: Bei etwa 400 km von der Oberfläche gibt EliteIntel Gleitwinkelaktualisierungen wie „Steiler Gleitwinkel, -40 Grad." Die Entscheidung zu gleiten oder sich für einen besseren Winkel neu zu positionieren, liegt beim Piloten. EliteIntel bietet nur Orientierungshilfe.
4. **Oberflächennavigation**: Nach der Landung führt EliteIntel Sie bis auf 1.000 Meter an das Ziel heran und fordert Sie auf, einen Landeplatz zu finden. Von diesem Punkt an führt EliteIntel Sie im SRV oder zu Fuß weiter, bis Sie sich innerhalb von 50 Metern vom Ziel befinden.
5. **Navigation abbrechen**: Sagen Sie jederzeit „Navigation abbrechen", um anzuhalten. Natürliche Formulierungen werden akzeptiert.

## Verwendungshinweise

- **Natürliche Sprache**: Formelle Befehlssyntax ist nicht erforderlich. Natürliche Sprache wird akzeptiert.
- **Navigation auf der dunklen Seite**: Die Navigation zu Koordinaten auf der dunklen Seite eines Planeten erfordert Instrumentenflug.
- **Spansh-Einschränkungen**: Wenn Spansh Ihr aktuelles System nicht erkennt, versuchen Sie einen benachbarten Stern, um die Route zu starten.

----
Community 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
