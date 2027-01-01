# StarVizion: Problemlösung

Sieh zuerst unter **Problems** (Probleme) in der unteren Leiste nach. Dort steht, was behoben werden muss, und
**Show in graph** (im Graphen zeigen) bringt dich hin. Das **Output Log** (Protokoll) daneben sagt, was wann passiert ist.

---

## Starten

**Windows meldet „Der Computer wurde durch Windows geschützt“ (Windows protected your PC).** StarVizion hat kein bezahltes
Zertifikat. Klicke auf **Weitere Informationen** (More info) und dann auf **Trotzdem ausführen** (Run anyway).

**Windows meldet, dass Smart App Control es blockiert hat.** Ein einzelnes Programm lässt sich nicht freigeben. Solange
Smart App Control eingeschaltet ist, läuft StarVizion nicht.

**Das AppImage tut unter Linux nichts.** Mach es mit `chmod +x` ausführbar und starte es aus einem Terminal, um zu sehen,
was es meldet. Fehlt FUSE, installiere `fuse3`. Deine Distribution muss von 2022 oder neuer sein.

**„StarVizion is already running.“ (StarVizion läuft bereits.)** Nur eines kann deine Daten zur selben Zeit benutzen. Such
sein Fenster oder beende es im Task-Manager.

**Es meldet, dass sich deine Sachen nicht öffnen lassen.** Die Datei ist beschädigt, oder ein neueres StarVizion hat sie
gespeichert. **Start with a new one** (mit einer neuen beginnen) behält die alte Datei unter anderem Namen daneben. Hol
dann ein [Backup](StarVizion-Sharing-Backups#backups) zurück. Oder drücke **Quit** (beenden) und installiere die neueste
Version.

---

## Ich sehe mein Vizlet nicht

1. Ist es in **LIBRARY** auf **ON** (an)? Steht dort **ON, hidden** (an, verborgen), drücke **Show** (zeigen) an seinem
   HoloFrame oder sieh in seinen Fenstereinstellungen unter **When to show** (wann zeigen) nach.
2. Hängt etwas am **Vizlet-Knoten**? Nur was in seiner Liste steht, wird gezeichnet.
3. Schalte **Show outline** (Rahmen zeigen) ein. Vielleicht ist das Fenster da, aber leer.
4. Setze in **Vizlet Window** **X** und **Y** auf 100. Vielleicht liegt es auf einem Monitor, den es nicht gibt.
5. Läuft das Spiel im exklusiven Vollbild? Nimm den **randlosen** Modus (borderless).

---

## Es bewegt sich nicht

- Sieh dir den Knoten des Geräts an. Bewegt sich der Balken, wenn du den Stick bewegst? Wenn nicht, ist das Gerät nicht
  verbunden, oder es ist eine andere Achse.
- **missing** (fehlt) oder **to match** (zuzuordnen) auf dem Knoten:
  [Wähle dein Gerät](StarVizion-Controllers#ein-anderes-gerät-wählen).
- Ist die Zeile in der Synapse rot? Ihre Formel hat einen Fehler.
- Liegt die Achse auf der richtigen Zeile? Auf **Rotation** dreht sie, und ein Kreis, der sich dreht, sieht aus, als
  stünde er still.

**Mein Controller ist nicht in der Liste.** Such unter Linux nach einem Befehl
[unter den Symbolen](StarVizion-Controllers#linux-ein-controller-der-nicht-auftaucht). Prüfe unter Windows, ob der
Controller im Gamecontroller-Fenster von Windows selbst funktioniert.

---

## OBS

**Mein Vizlet fehlt in der Liste von OBS (Linux).** Schalte in seinen Fenstereinstellungen **Capture window**
(Aufnahmefenster) ein.

**Der Hintergrund ist schwarz.** Stelle unter Windows die **Aufnahmemethode** (Capture Method) auf
**Windows 10 (1903 and up)**. Oder nimm einen
[farbigen Hintergrund und einen Color Key](StarVizion-On-Screen#wenn-der-hintergrund-nicht-durchsichtig-ist).

**Seit ich Capture window eingeschaltet habe, ist das Vizlet nicht mehr über meinem Spiel (Linux).** Ein
bildschirmfüllendes Spiel verdeckt es. Dupliziere das Vizlet und schalte **Capture window** nur bei einem der beiden ein.

**Um das Vizlet ist ein dünner Rahmen.** Schalte **Show outline** aus.

---

## Ich kann das Fenster nicht anklicken oder ziehen

**Click-through** (Klicks durchlassen) oder **Locked** (gesperrt) ist an. Schalte es auf dem Knoten des Vizlets oder in
**Vizlet Window** aus.

---

## Chat

- **Connect ist grau.** Zeig darauf: Dann steht dort, was fehlt.
- **YouTube verbindet sich nicht.** Ist der Stream live und sein Chat eingeschaltet? Ist es die Adresse dieses Streams und
  nicht die des letzten? Ist die **YouTube Data API v3** für deinen Schlüssel aktiviert?
- **Es hält mit einer Meldung über die Quota an.** Googles Tageskontingent für deinen Schlüssel ist aufgebraucht. Es
  beginnt um Mitternacht pazifischer Zeit von vorn.
- **Twitch will, dass ich mich neu anmelde.** Du hast die Erlaubnis bei Twitch entzogen oder dein Passwort geändert.
  Drücke **Connect** (verbinden).
- **Es ist verbunden, aber nichts erscheint.** Drücke **Try chat line** (Chatzeile testen). Erscheint diese Zeile, warte
  auf eine echte.

**Ich höre keinen Ton.** Ist der Lautsprecher in der oberen Leiste stumm? Ist die Lautstärke aufgedreht, in den
**Settings** (Einstellungen) und am Audio? Ein Ton spielt nur bei einem Ereignis deines Streams, nicht bei einem Button
deines Controllers.

---

## Was diese Beta noch nicht kann

- Bilder oder Videos zeigen
- Daten aus einem Spiel oder Plugins von anderen benutzen. Ein Elite-Intel-Plugin ist geplant.
- Tastatur oder Maus lesen
- VR unter Linux
- Über ein Spiel im exklusiven Vollbild zeichnen
- Andere Sprachen als Englisch

---

## Sag uns Bescheid

Etwas gefunden, das nicht funktioniert? Komm in den [Matrix-Chat](https://app.element.io/#/room/#krondor:matrix.org)
([neu bei Matrix?](../Matrix-How-To.html)) oder öffne ein
[Issue auf GitHub](https://github.com/SudoKrondor/StarVizion/issues). Bitte schreib dazu:

- dein System, und unter Linux, ob du Wayland oder X11 benutzt,
- was du getan und was du gesehen hast,
- und was im **Output Log** steht.

Macht ein bestimmtes Vizlet Ärger, [exportiere es](StarVizion-Sharing-Backups#teilen-was-du-gebaut-hast) und schick die
Datei mit.
