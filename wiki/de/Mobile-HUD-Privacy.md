# Datenschutzrichtlinie von Elite Intel HUD

Diese Richtlinie gilt für **Elite Intel HUD**, die Android-App, die das HUD von Elite Intel auf einem Handy oder
Tablet zeigt. Die Desktop-App hat [eine eigene Richtlinie](Privacy).

*Zuletzt aktualisiert: 9. Dezember 2026*

## Kurz gesagt

Die App sendet nichts an uns oder an sonst jemanden. Sie spricht nur mit Elite Intel auf deinem eigenen PC, in
deinem eigenen Netzwerk. Sie teilt deinem PC ein paar Angaben über das Handy und seine Verbindung mit, damit der
Support-Bericht von Elite Intel erklären kann, warum sich ein Handy nicht verbunden hat. Dieser Bericht verlässt
deinen PC nur, wenn du ihn uns schickst.

## Womit die App spricht

Nur mit dem PC, mit dem du sie gekoppelt hast, über dein lokales Netzwerk, mit TLS verschlüsselt. Sie prüft das
Zertifikat des PCs gegen das beim Koppeln gesehene und spricht deshalb mit keinem anderen Rechner. Sie hat kein
Konto, keinen Analyse- oder Werbedienst und keine Absturzberichte und nutzt keinen Dienst im Internet.

Um deinen PC wiederzufinden, wenn sich seine Adresse ändert, fragt sie das lokale Netzwerk nach dem PC von Elite
Intel anhand seines Zertifikats (mDNS). Diese Frage verlässt dein Netzwerk nie.

## Was die App auf dem Handy speichert

- **Die Kopplung**: die Netzwerkadressen deines PCs, seinen Port, seinen Namen und Zertifikat-Fingerabdruck und
  das Token, das der PC diesem Handy gegeben hat.
- **Wie der PC zuletzt aussah**: die Sprache von Elite Intel und die Farben des Overlays, damit die App richtig
  aussieht, bevor der PC antwortet.
- **Deine Helligkeitseinstellung.**

Das bleibt im privaten Speicher der App auf dem Handy. Es ist von Handy-Backups und von der Übertragung auf ein
neues Gerät ausgenommen. **Diesen PC vergessen** im Menü der App löscht die Kopplung sowie Sprache und Farben;
das Deinstallieren der App löscht alles.

## Was der PC erhält

Beim Koppeln nennt das Handy deinem PC den Namen aus seinen eigenen Einstellungen, oder sein Modell, wenn es keinen hat (zum Beispiel „Pixel 7“), damit du deine Handys in der Liste
von Elite Intel auseinanderhalten kannst. Elite Intel speichert diesen Namen, einen Hash des Tokens des Handys
und wann es gekoppelt wurde und sich zuletzt verbunden hat, nur auf deinem PC. **Vergessen** im Abschnitt Mobile App von Elite Intel
löscht sie.

Bei jeder Verbindung nennt das Handy deinem PC außerdem sein Modell, seine Android-Version und API-Stufe, seine
Bildschirmgröße, wie es das HUD zeichnet, in welcher Art Netzwerk es ist (WLAN, mobile Daten, VPN), ob es die
Berechtigung für das lokale Netzwerk hat, welche Adresse des PCs geantwortet hat und wie es sie gefunden hat, und wie
viele Verbindungsversuche seit dem letzten erfolgreichen gescheitert sind und warum. Elite Intel speichert die
neuesten dieser Angaben für jedes Handy auf deinem PC und nimmt sie in seinen Support-Bericht auf, mit dem Handy
nummeriert statt benannt. Der Bericht verlässt deinen PC nur, wenn du ihn uns schickst (**Send Report** in Elite
Intel); wir nutzen ihn nur, um den Fehler zu beheben. **Vergessen** löscht auch diese Angaben.

Wenn du die Sprachtaste benutzt, meldet das Handy deinem PC, dass sie gedrückt wurde: schlafen oder aufwachen, oder
dass Push-to-Talk gehalten wird (jede Sekunde erneut, solange du hältst) oder losgelassen wurde. Elite Intel handelt
danach wie bei seinen eigenen Tasten und speichert nichts davon.

## Berechtigungen

- **Kamera**: nur, um den QR-Code zum Koppeln zu lesen. Das Bild wird auf dem Handy gelesen und nie gespeichert
  oder gesendet.
- **Lokales Netzwerk** (ab Android 17), **Netzwerkzugriff** und **Netzwerkstatus**: um deinen PC in deinem eigenen
  Netzwerk zu erreichen und dir zu sagen, wenn das Handy nicht im WLAN ist.
- Die App fragt **nicht** nach dem Mikrofon. Du sprichst ins Mikrofon deines PCs; das Handy nimmt nie Ton auf.

## Kinder

Die App sendet uns von niemandem etwas, auch nicht von Kindern. Nur ein Support-Bericht, den du selbst schickst,
erreicht uns.

## Änderungen dieser Richtlinie

Änderungen werden hier mit neuem Datum vermerkt und im GitHub-Repository:
[github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel).

## Fragen

Eröffne ein Issue auf GitHub oder frag im [Matrix-Chat](https://app.element.io/#/room/#krondor:matrix.org).
