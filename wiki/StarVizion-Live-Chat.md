# StarVizion: Chat and Alerts

Show your YouTube and Twitch chat in your own style, and let a follow, a raid or a Super Chat set something off. You can
build and try all of it **without being live**.

![A chat Vizlet with a Super Chat above it](images/sv-chat-super-chat.png "narrow")

---

## The quickest way

1. In **EDITOR**, press **+ New Vizlet from template** and pick **YouTube Chat**, **Twitch Chat**, **Streaming Chat** or
   **Super Chat on Top**.
2. On the left, under **PLUGINS**, click the icon of YouTube, Twitch or Streaming.
3. Under **TRY WITHOUT A STREAM**, press **Try chat line** a few times. Made-up lines appear in your Vizlet. Nothing is
   sent anywhere.
4. Change the font, the size and the colours on the **Chat Text** node.

![TRY WITHOUT A STREAM under the YouTube icon](images/sv-try-without-stream.png)

**Type your own** sends exactly what you type, such as a very long message to see how it wraps.

When it looks right, connect it to your stream.

---

## YouTube

YouTube asks for an **API key**, a kind of password that lets a program read public data. It is free.

### Get a key

1. Open the [Google Cloud console](https://console.cloud.google.com/) and sign in.
2. Make a **new project**. Any name will do.
3. Go to **APIs & Services → Library**, find **YouTube Data API v3** and press **Enable**.
4. Go to **APIs & Services → Credentials**, and choose **Create credentials → API key**.
5. Copy the key. We advise you to restrict it to **YouTube Data API v3** in the same place.

**Never show the key on stream, and never give it to anyone.** StarVizion shows it as dots and saves it on your
computer only.

### Connect

1. Start your live stream on YouTube. It has to be public or unlisted, with live chat on.
2. Click the YouTube icon in StarVizion and open **Go live**.
3. Paste the **API key** and the **Stream address or video id**, from YouTube or YouTube Studio.
4. Press **Connect**. The dot on the icon turns green.

![Go live for YouTube](images/sv-youtube-go-live.png)

StarVizion remembers the key. The address is a new one for each stream.

Google gives each key a daily allowance, called quota. StarVizion uses it only while it is connected.

---

## Twitch

There is no key, and nothing to fill in.

1. Click the Twitch icon and open **Go live**.
2. Press **Connect**. The first time, Twitch opens in your browser and shows a code. Check that StarVizion shows the
   same one, and allow it.
3. StarVizion says **Signed in as** and your name. From now on, **Connect** goes straight through.

![Signing in to Twitch](images/sv-twitch-sign-in.png)

StarVizion may only **read**. It cannot write in your chat or change your channel, and it reads your own channel only.
**Sign out** ends it, and tells Twitch so.

---

## Both at once

The **Streaming** icon mixes both chats into one, in the order the lines came. Each line says where it is from: `YT` or
`TW`. Connect YouTube and Twitch with their own icons first. Only chat lines are mixed; Super Chats, cheers, follows
and raids stay with their own platform.

---

## What you can use

Drag the icon onto the graph. Its node has every item, and shows its value live.

| Platform | Groups |
|---|---|
| **YouTube** | Chat, Super Chat, Membership, Connection |
| **Twitch** | Chat, Cheer, Subscription, Follow, Raid, Connection |
| **Streaming** | Chat |

![The Twitch node with its groups](images/sv-plugin-node.png)

- **History** is your chat as one text. Set how many lines, up to 50.
- **Author**, **Message**, **Amount**, **Bits**, **Viewers** and so on are the single facts.
- **Showing** is on for some seconds after something happened. It is what you use for alerts. Set how long, from 1 to 600
  seconds.
- **In Synapse** beside an item lets the texts and formulas of a Synapse use it.

Super Chats, memberships, cheers, subscriptions, follows and raids **take turns**. If three arrive together, each one
gets its full time.

---

## Make an alert

A text that appears when somebody follows you on Twitch, with a sound:

1. Make a Vizlet. Press **+ Engram** and pick the shape **Text canvas**. Press **+ Synapse**, attach the text to it, and
   drag the Synapse's piece onto the Vizlet.
2. Drag the Twitch icon onto the graph. Open **FOLLOW** and switch on **In Synapse** beside **Author**.
3. Drag the plugin's piece, at the top right of its node, onto **drop here to attach** on the Synapse.
4. On the Synapse, in the box at **Canvas**, type:

   ```text
   TwitchFollowAuthor + " is on board!"
   ```

5. On the Twitch node, drag the small piece at the end of **Showing**, under **FOLLOW**, onto **WHEN PRESSED**.
   **Appear** goes on by itself: the text is there only while the follow shows.
6. Press **+ Engram**, pick **Audio**, choose your sound and attach it to the same Synapse.
7. Click the Twitch icon on the left and press **Try raid**.

![An alert: the follow's Showing on WHEN PRESSED, with a text and a sound](images/sv-alert-graph.png)

**Make it yours:** put a [Kinesis](StarVizion-Motion-Effects#transitions) on the Synapse, and give **Slide in** and
**Typewriter** a number.

**Only for large Super Chats:** under **Showing** in the group **SUPER CHAT** are seven small squares in YouTube's
colours. Switch off the ones that should not set it off.

---

## Good to know

- StarVizion connects only when you press **Connect**, never by itself.
- What happens while the connection is down is not sent again.
- On Twitch, deleted messages, channel points, hype trains and polls are not read.
- Chat is not read aloud.
- To show a Vizlet only while you are live, use [When to show](StarVizion-On-Screen#the-vizlets-window).
