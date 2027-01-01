# StarVizion: Chat und Alerts

Zeig deinen YouTube- und Twitch-Chat in deinem eigenen Stil und lass einen Follow, einen Raid oder einen Super Chat etwas
auslösen. All das kannst du bauen und ausprobieren, **ohne live zu sein**.

![Ein Chat-Vizlet mit einem Super Chat darüber](images/sv-chat-super-chat.png "narrow")

---

## Der schnellste Weg

1. Drücke im **EDITOR** **+ New Vizlet from template** (neues Vizlet aus Vorlage) und wähle **YouTube Chat**,
   **Twitch Chat**, **Streaming Chat** oder **Super Chat on Top**.
2. Klicke links unter **PLUGINS** auf das Symbol von YouTube, Twitch oder Streaming.
3. Drücke unter **TRY WITHOUT A STREAM** (ohne Stream ausprobieren) ein paarmal **Try chat line** (Chatzeile testen). In
   deinem Vizlet erscheinen erfundene Zeilen. Es wird nichts irgendwohin gesendet.
4. Ändere Schriftart, Größe und Farben auf dem Knoten **Chat Text**.

![TRY WITHOUT A STREAM unter dem YouTube-Symbol](images/sv-try-without-stream.png)

**Type your own** (selbst schreiben) schickt genau das, was du tippst, etwa eine sehr lange Nachricht, um zu sehen, wie
sie umbricht.

Wenn es gut aussieht, verbinde es mit deinem Stream.

---

## YouTube

YouTube verlangt einen **API-Schlüssel** (API key), eine Art Passwort, mit dem ein Programm öffentliche Daten lesen darf.
Er ist kostenlos.

### Einen Schlüssel holen

1. Öffne die [Google Cloud Console](https://console.cloud.google.com/) und melde dich an.
2. Lege ein **neues Projekt** an. Der Name ist egal.
3. Geh zu **APIs und Dienste → Bibliothek** (APIs & Services → Library), such **YouTube Data API v3** und drücke
   **Aktivieren** (Enable).
4. Geh zu **APIs und Dienste → Anmeldedaten** (Credentials) und wähle **Anmeldedaten erstellen → API-Schlüssel** (Create
   credentials → API key).
5. Kopiere den Schlüssel. Wir raten dir, ihn an derselben Stelle auf **YouTube Data API v3** zu beschränken.

**Zeig den Schlüssel nie im Stream und gib ihn niemandem.** StarVizion zeigt ihn als Punkte und speichert ihn nur auf
deinem Computer.

### Verbinden

1. Starte deinen Livestream auf YouTube. Er muss öffentlich oder nicht gelistet sein, mit eingeschaltetem Livechat.
2. Klicke in StarVizion auf das YouTube-Symbol und öffne **Go live** (live gehen).
3. Füge bei **API key** den Schlüssel ein und bei **Stream address or video id** die Adresse des Streams oder die
   Video-ID aus YouTube oder YouTube Studio.
4. Drücke **Connect** (verbinden). Der Punkt am Symbol wird grün.

![Go live für YouTube](images/sv-youtube-go-live.png)

StarVizion merkt sich den Schlüssel. Die Adresse ist bei jedem Stream eine neue.

Google gibt jedem Schlüssel ein Tageskontingent, Quota genannt. StarVizion verbraucht es nur, solange es verbunden ist.

---

## Twitch

Hier gibt es keinen Schlüssel und nichts auszufüllen.

1. Klicke auf das Twitch-Symbol und öffne **Go live**.
2. Drücke **Connect**. Beim ersten Mal öffnet sich Twitch in deinem Browser und zeigt einen Code. Prüfe, ob StarVizion
   denselben zeigt, und erlaube den Zugriff.
3. StarVizion zeigt **Signed in as** (angemeldet als) und deinen Namen. Von nun an verbindet **Connect** direkt.

![Anmelden bei Twitch](images/sv-twitch-sign-in.png)

StarVizion darf nur **lesen**. Es kann weder in deinen Chat schreiben noch deinen Kanal ändern, und es liest nur deinen
eigenen Kanal. **Sign out** (abmelden) beendet das und teilt es auch Twitch mit.

---

## Beide zugleich

Das Symbol **Streaming** mischt beide Chats zu einem, in der Reihenfolge, in der die Zeilen kamen. Jede Zeile sagt, woher
sie ist: `YT` oder `TW`. Verbinde YouTube und Twitch zuerst über ihre eigenen Symbole. Gemischt werden nur Chatzeilen;
Super Chats, Cheers, Follows und Raids bleiben bei ihrer eigenen Plattform.

---

## Was du benutzen kannst

Zieh das Symbol auf den Graphen. Sein Knoten enthält jedes Element und zeigt dessen Wert live.

| Plattform | Gruppen |
|---|---|
| **YouTube** | Chat, Super Chat, Membership (Mitgliedschaft), Connection (Verbindung) |
| **Twitch** | Chat, Cheer, Subscription (Abo), Follow, Raid, Connection (Verbindung) |
| **Streaming** | Chat |

![Der Twitch-Knoten mit seinen Gruppen](images/sv-plugin-node.png)

- **History** (Verlauf) ist dein Chat als ein Text. Stell ein, wie viele Zeilen, bis zu 50.
- **Author** (Autor), **Message** (Nachricht), **Amount** (Betrag), **Bits**, **Viewers** (Zuschauer) und so weiter sind
  die einzelnen Angaben.
- **Showing** (wird gezeigt) ist einige Sekunden lang an, nachdem etwas passiert ist. Das benutzt du für Alerts. Stell
  ein, wie lange, von 1 bis 600 Sekunden.
- **In Synapse** neben einem Element lässt die Texte und Formeln einer Synapse es benutzen.

Super Chats, Mitgliedschaften, Cheers, Abos, Follows und Raids **kommen der Reihe nach dran**. Treffen drei zusammen ein,
bekommt jeder seine volle Zeit.

---

## Einen Alert bauen

Ein Text, der erscheint, wenn dir jemand auf Twitch folgt, mit einem Ton:

1. Lege ein Vizlet an. Drücke **+ Engram** und wähle die Form **Text canvas** (Textfläche). Drücke **+ Synapse**, häng den
   Text daran und zieh das Teil der Synapse auf das Vizlet.
2. Zieh das Twitch-Symbol auf den Graphen. Öffne **FOLLOW** und schalte neben **Author** **In Synapse** ein.
3. Zieh das Teil des Plugins oben rechts an seinem Knoten auf **drop here to attach** (zum Anhängen hier ablegen) an der
   Synapse.
4. Tippe an der Synapse in das Feld bei **Canvas**:

   ```text
   TwitchFollowAuthor + " is on board!"
   ```

5. Zieh am Twitch-Knoten das kleine Teil am Ende von **Showing** unter **FOLLOW** auf **WHEN PRESSED** (wenn gedrückt).
   **Appear** (erscheinen) schaltet sich von selbst ein: Der Text ist nur da, solange der Follow gezeigt wird.
6. Drücke **+ Engram**, wähle **Audio**, such deinen Ton aus und häng es an dieselbe Synapse.
7. Klicke links auf das Twitch-Symbol und drücke **Try raid** (Follow testen).

![Ein Alert: Showing des Follows auf WHEN PRESSED, mit Text und Ton](images/sv-alert-graph.png)

**Mach ihn zu deinem:** Häng eine [Kinesis](StarVizion-Motion-Effects#übergänge-transitions) an die Synapse und gib
**Slide in** (hereingleiten) und **Typewriter** (Schreibmaschine) eine Zahl.

**Nur für große Super Chats:** Unter **Showing** in der Gruppe **SUPER CHAT** sind sieben kleine Quadrate in den Farben
von YouTube. Schalte die aus, die nichts auslösen sollen.

---

## Gut zu wissen

- StarVizion verbindet sich nur, wenn du **Connect** drückst, nie von selbst.
- Was passiert, während die Verbindung unterbrochen ist, wird nicht nachgeliefert.
- Auf Twitch werden gelöschte Nachrichten, Kanalpunkte, Hype Trains und Umfragen nicht gelesen.
- Der Chat wird nicht vorgelesen.
- Soll ein Vizlet nur zu sehen sein, während du live bist, nimm
  [When to show](StarVizion-On-Screen#das-fenster-des-vizlets) (wann zeigen).
