# HUD-App fürs Handy

**Elite Intel HUD** zeigt die Karten des HUD-Overlays auf deinem Handy oder Tablet, damit dein Spielbildschirm frei
bleibt. Stell es neben deinen Monitor, und es wird zum Cockpit-Display: deine Mission, Route und Lesezeichen und
was du und Vega gerade gesagt habt, live.

![Das Handy-HUD mit einer Massaker-Missionskarte](images/mobile-hud-cockpit.png)

Es ist **ein Display mit einer Taste**: der Sprachtaste, die Vega schlafen legt und weckt oder als Push-to-Talk
dient. Es sendet nie Befehle und steuert weder deinen PC noch das Spiel. Es spricht nur mit Elite Intel auf deinem
eigenen PC, über dein Heimnetz, verschlüsselt.

## Was du brauchst

- Elite Intel 2.0 oder neuer auf deinem Windows- oder Linux-PC.
- Ein Android-Handy oder -Tablet ab Android 9 im selben Netzwerk wie der PC.
- Die App **Elite Intel HUD** aus Google Play. Sie ist gerade im Test: siehe **Die App bekommen** unten.

## Die App bekommen

Elite Intel HUD ist noch kein einfacher Download aus dem Store. Google Play schickt jede neue App eines neuen
Entwicklers zuerst durch einen geschlossenen Test: Mindestens 12 Tester müssen sie 14 Tage am Stück installiert
haben, bevor Google sie überhaupt für den öffentlichen Store prüft. Bis dahin sehen nur Tester die App, und der Weg
hinein führt über die Testergruppe [elite-intel-mobile-testers](https://groups.google.com/g/elite-intel-mobile-testers). Jeder kann beitreten, und jeder Tester
bringt die öffentliche Veröffentlichung näher.

1. Tritt am Handy oder PC der Google-Gruppe [Elite Intel mobile testers](https://groups.google.com/g/elite-intel-mobile-testers) bei, mit dem Google-Konto,
   das dein Handy für Google Play nutzt.
2. Öffne in der Gruppe den Beitrag zum Test und folge seinem Link, um Tester zu werden.
3. Installiere **Elite Intel HUD** aus Google Play auf dem Handy. Nach dem Beitritt kann es ein paar Minuten
   dauern, bis die App auftaucht.

Sagt Google Play, die App sei **nicht verfügbar**, bist du der Gruppe noch nicht beigetreten, oder das Handy nutzt
ein anderes Google-Konto als das, mit dem du beigetreten bist. Hängst du fest? Frag im
[Matrix-Chat](https://app.element.io/#/room/#krondor:matrix.org).

## Koppeln

1. Öffne am PC den [Reiter Vega](UI-Vega-Tab), dann **OVERLAY-EINSTELLUNGEN**. Das Overlay selbst kann aus bleiben.
2. Schalte unter **MOBILE APP** die Option **HUD auf meinem Handy zeigen** ein. Unter Windows fragt die Firewall,
   ob Elite Intel Verbindungen aus deinem Netzwerk annehmen darf: Wähle **Zulassen**, sonst kann sich dein Handy
   nicht verbinden.
3. Drücke **Handy koppeln**. Ein QR-Code erscheint.
4. Öffne die App auf dem Handy und richte sie auf den Code. Die Kamera-App des Handys geht auch.

Danach verbindet sich das Handy von selbst, wann immer Elite Intel mit eingeschaltetem Schalter läuft. Mehrere
Handys und Tablets lassen sich koppeln, und jedes kann im selben Abschnitt mit **Vergessen** einzeln entfernt
werden.

## Bedienung

- **Wische** zwischen den Karten. Die aktuelle Karte, die das Overlay zeigen würde, hat ein pulsierendes
  **LIVE**-Signal, und auf jeder anderen Karte pulsiert der Bildschirmrand, der zu ihr zeigt.
- **Tippe doppelt** irgendwo, um zur aktuellen Karte zurückzukehren. Bleibt das Handy 20 Sekunden unberührt, kehrt
  es von selbst zurück.
- **Drücke lange** irgendwo für das Menü: neu koppeln, diesen PC vergessen, Helligkeit und Über die App.
- Läuft das Spiel nicht, zeigt das Handy **BEREITSCHAFT**.
- Dreh das Handy quer, um Karten und Gespräch nebeneinander zu sehen.

![Das Handy-HUD im Querformat](images/mobile-hud-landscape.png)

Die App spricht die Sprache von Elite Intel, nicht die des Handys, und nutzt die Farben des Overlays. Ändere
eins davon am PC, und das Handy folgt.

## Die Sprachtaste

Zwischen den Karten und dem Gespräch (im Querformat über dem Gespräch) sitzt eine Taste für Vega. Was sie tut,
richtet sich nach deiner Einstellung am PC:

- **Freihändig sprechen:** Tippe auf **SCHLAFEN**, um Vega schlafen zu legen, und auf **AUFWACHEN**, um Vega wieder
  zu wecken, wie mit der Taste im [Reiter Vega](UI-Vega-Tab) oder mit „geh schlafen“. Vega antwortet laut, und die
  Taste zeigt **HÖRT ZU** oder **SCHLAFEND**.
- **Push-to-Talk:** Halte **SPRECHEN** gedrückt, während du sprichst, und lass los, wenn du fertig bist, wie deine
  eigene Push-to-Talk-Taste. Du sprichst wie immer ins Mikrofon deines PCs: Das Handy hört nie zu.

Verliert das Handy das WLAN, während du **SPRECHEN** hältst, schließt Elite Intel das Mikrofon nach wenigen Sekunden
von selbst. Die Taste braucht einen Build von Elite Intel 2.0 vom 9. Dezember 2026 oder neuer; mit einem älteren
erscheint sie nicht.

## Wenn es keine Verbindung bekommt

Der Bildschirm „Kein Signal“ sagt in klaren Worten, warum: Das Handy ist nicht im WLAN, es ist in einem anderen
Netzwerk als der PC, Elite Intel läuft nicht oder der Schalter ist aus, oder etwas auf dem PC blockiert die
Verbindung. Es versucht es von selbst weiter; tippe, um es sofort zu versuchen.

![Der Bildschirm „Kein Signal“ mit dem Grund](images/mobile-hud-signal-lost.png)

- Bei einem kurzen Aussetzer bleiben die Karten gedimmt unter **VERBINDE ERNEUT** stehen, bis die Verbindung
  zurück ist.
- Ändert sich die Adresse des PCs, etwa nach einem Router-Neustart, findet das Handy ihn von selbst wieder.
- **Windows:** Ist das Netzwerk als **Öffentlich** markiert, sagt der Abschnitt Mobile App das. Die
  Windows-Firewall blockiert Handys dort meist. Öffne in den Windows-Einstellungen unter Netzwerk und Internet
  dieses Netzwerk und wähle **Privates Netzwerk**.
- Wurde der PC neu installiert oder ersetzt, kopple neu über das Menü.

## Datenschutz

Die App sendet uns nichts; sie nennt deinem PC ein paar Angaben für den Support-Bericht von Elite Intel. Die Einzelheiten stehen in ihrer [Datenschutzrichtlinie](Mobile-HUD-Privacy).

Elite Intel HUD ist nicht mit Frontier Developments plc verbunden und wird nicht von ihr unterstützt. Elite
Dangerous ist eine Marke von Frontier Developments plc.
