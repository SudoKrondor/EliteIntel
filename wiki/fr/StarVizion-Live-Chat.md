# StarVizion: Chat et alertes

Affichez votre chat YouTube et Twitch dans votre propre style, et laissez un follow, un raid ou un Super Chat déclencher
quelque chose. Vous pouvez tout construire et tout essayer **sans être en direct**.

![Un Vizlet de chat avec un Super Chat au-dessus](images/sv-chat-super-chat.png "narrow")

---

## Le plus rapide

1. Dans **EDITOR**, appuyez sur **+ New Vizlet from template** (nouveau Vizlet à partir d'un modèle) et choisissez
   **YouTube Chat**, **Twitch Chat**, **Streaming Chat** ou **Super Chat on Top**.
2. À gauche, sous **PLUGINS**, cliquez sur l'icône de YouTube, de Twitch ou de Streaming.
3. Sous **TRY WITHOUT A STREAM** (essayer sans stream), appuyez plusieurs fois sur **Try chat line** (essayer une ligne
   de chat). Des lignes inventées apparaissent dans votre Vizlet. Rien n'est envoyé nulle part.
4. Changez la police, la taille et les couleurs sur le nœud **Chat Text**.

![TRY WITHOUT A STREAM sous l'icône de YouTube](images/sv-try-without-stream.png)

**Type your own** (tapez la vôtre) envoie exactement ce que vous tapez, par exemple un très long message pour voir où il
passe à la ligne.

Quand le résultat vous plaît, reliez-le à votre stream.

---

## YouTube

YouTube demande une **clé API** (API key), une sorte de mot de passe qui permet à un programme de lire des données
publiques. Elle est gratuite.

### Obtenir une clé

1. Ouvrez la [console Google Cloud](https://console.cloud.google.com/) et connectez-vous.
2. Créez un **nouveau projet**. N'importe quel nom convient.
3. Allez dans **API et services → Bibliothèque** (APIs & Services → Library), trouvez **YouTube Data API v3** et appuyez
   sur **Activer** (Enable).
4. Allez dans **API et services → Identifiants** (Credentials), et choisissez **Créer des identifiants → Clé API**
   (Create credentials → API key).
5. Copiez la clé. Nous vous conseillons de la limiter à **YouTube Data API v3** au même endroit.

**Ne montrez jamais la clé en stream, et ne la donnez jamais à personne.** StarVizion l'affiche sous forme de points et
ne l'enregistre que sur votre ordinateur.

### Se connecter

1. Lancez votre direct sur YouTube. Il doit être public ou non répertorié, avec le chat en direct activé.
2. Cliquez sur l'icône de YouTube dans StarVizion et ouvrez **Go live** (passer en direct).
3. Collez la clé dans **API key**, et l'adresse du stream ou l'identifiant de la vidéo, pris sur YouTube ou YouTube
   Studio, dans **Stream address or video id**.
4. Appuyez sur **Connect** (connecter). Le point sur l'icône devient vert.

![Go live pour YouTube](images/sv-youtube-go-live.png)

StarVizion retient la clé. L'adresse, elle, change à chaque stream.

Google accorde à chaque clé une quantité d'utilisation par jour, appelée quota. StarVizion ne la consomme que pendant
qu'il est connecté.

---

## Twitch

Il n'y a ni clé, ni rien à remplir.

1. Cliquez sur l'icône de Twitch et ouvrez **Go live**.
2. Appuyez sur **Connect**. La première fois, Twitch s'ouvre dans votre navigateur et affiche un code. Vérifiez que
   StarVizion affiche le même, et autorisez-le.
3. StarVizion affiche **Signed in as** (connecté en tant que) et votre nom. Désormais, **Connect** aboutit directement.

![Connexion à Twitch](images/sv-twitch-sign-in.png)

StarVizion a seulement le droit de **lire**. Il ne peut ni écrire dans votre chat ni modifier votre chaîne, et il ne lit
que la vôtre. **Sign out** (se déconnecter) met fin à l'accès, et en informe Twitch.

---

## Les deux à la fois

L'icône **Streaming** mélange les deux chats en un seul, dans l'ordre d'arrivée des lignes. Chaque ligne indique d'où
elle vient : `YT` ou `TW`. Connectez d'abord YouTube et Twitch avec leurs propres icônes. Seules les lignes de chat sont
mélangées ; les Super Chats, les cheers, les follows et les raids restent avec leur plateforme.

---

## Ce que vous pouvez utiliser

Faites glisser l'icône sur le graphe. Son nœud contient tous les éléments et montre leur valeur en direct.

| Plateforme | Groupes |
|---|---|
| **YouTube** | Chat, Super Chat, Membership (souscription), Connection (connexion) |
| **Twitch** | Chat, Cheer, Subscription (abonnement), Follow, Raid, Connection (connexion) |
| **Streaming** | Chat |

![Le nœud Twitch avec ses groupes](images/sv-plugin-node.png)

- **History** (historique) est votre chat en un seul texte. Réglez le nombre de lignes, jusqu'à 50.
- **Author** (auteur), **Message**, **Amount** (montant), **Bits**, **Viewers** (spectateurs) et les autres sont les
  informations isolées.
- **Showing** (en cours d'affichage) est activé pendant quelques secondes après un événement. C'est ce qui sert aux
  alertes. Réglez sa durée, de 1 à 600 secondes.
- **In Synapse** (dans la Synapse), à côté d'un élément, permet aux textes et aux formules d'une Synapse de l'utiliser.

Les Super Chats, souscriptions, cheers, abonnements, follows et raids **passent chacun leur tour**. Si trois arrivent
ensemble, chacun garde toute sa durée.

---

## Créer une alerte

Un texte qui apparaît quand quelqu'un vous suit sur Twitch, avec un son :

1. Créez un Vizlet. Appuyez sur **+ Engram** et choisissez la forme **Text canvas** (canevas de texte). Appuyez sur
   **+ Synapse**, attachez-y le texte, et faites glisser la pièce de la Synapse sur le Vizlet.
2. Faites glisser l'icône de Twitch sur le graphe. Ouvrez **FOLLOW** et activez **In Synapse** à côté de **Author**.
3. Faites glisser la pièce du plugin, en haut à droite de son nœud, sur **drop here to attach** (déposer ici pour
   attacher) de la Synapse.
4. Sur la Synapse, dans le champ de **Canvas**, tapez :

   ```text
   TwitchFollowAuthor + " is on board!"
   ```

5. Sur le nœud Twitch, faites glisser la petite pièce au bout de **Showing**, sous **FOLLOW**, sur **WHEN PRESSED** (à
   l'appui). **Appear** (apparaître) s'active tout seul : le texte n'est là que pendant l'affichage du follow.
6. Appuyez sur **+ Engram**, choisissez **Audio**, prenez votre son et attachez-le à la même Synapse.
7. Cliquez sur l'icône de Twitch à gauche et appuyez sur **Try raid** (essayer un follow).

![Une alerte : le Showing du follow sur WHEN PRESSED, avec un texte et un son](images/sv-alert-graph.png)

**À votre goût :** mettez une [Kinesis](StarVizion-Motion-Effects#transitions) sur la Synapse, et donnez un nombre à
**Slide in** (entrée en glissant) et à **Typewriter** (machine à écrire).

**Seulement pour les gros Super Chats :** sous **Showing**, dans le groupe **SUPER CHAT**, se trouvent sept petits
carrés aux couleurs de YouTube. Désactivez ceux qui ne doivent pas déclencher l'alerte.

---

## Bon à savoir

- StarVizion ne se connecte que quand vous appuyez sur **Connect**, jamais de lui-même.
- Ce qui se passe pendant une coupure de la connexion n'est pas renvoyé.
- Sur Twitch, les messages supprimés, les points de chaîne, les trains de la hype et les sondages ne sont pas lus.
- Le chat n'est pas lu à voix haute.
- Pour n'afficher un Vizlet que pendant que vous êtes en direct, utilisez
  [When to show](StarVizion-On-Screen#la-fenêtre-du-vizlet) (quand l'afficher).
