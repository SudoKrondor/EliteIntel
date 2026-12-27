# Appli HUD pour téléphone

**Elite Intel HUD** affiche les cartes de l'overlay HUD sur votre téléphone ou votre tablette, pour que l'écran du
jeu reste dégagé. Posez-le à côté de votre écran et il devient un écran de cockpit : votre mission, votre
itinéraire et vos favoris, et ce que vous et Vega venez de dire, en direct.

![Le HUD sur téléphone avec une carte de mission de massacre](images/mobile-hud-cockpit.png)

C'est **un écran avec un bouton** : le bouton vocal, qui endort et réveille Vega, ou sert de push-to-talk. Il
n'envoie jamais de commande et ne contrôle ni votre PC ni le jeu. Il ne parle qu'à Elite Intel sur votre propre PC,
par votre réseau domestique, chiffré.

## Ce qu'il vous faut

- Elite Intel 2.0 ou plus récent sur votre PC Windows ou Linux.
- Un téléphone ou une tablette Android, Android 9 ou plus récent, sur le même réseau que le PC.
- L'appli **Elite Intel HUD**, gratuite sur [Google Play](https://play.google.com/store/apps/details?id=elite.intel.hud).

## Obtenir l'appli

**[Obtenir Elite Intel HUD sur Google Play](https://play.google.com/store/apps/details?id=elite.intel.hud)**

Vous lisez ceci sur votre PC ? Visez le code avec l'appareil photo du téléphone pour y ouvrir la page du store,
puis appuyez sur **Installer**.

![QR code qui ouvre Elite Intel HUD sur Google Play](images/mobile-hud-play-qr.png)

Une fois l'appli installée, associez-la à votre PC comme décrit ci-dessous. Bloqué ? Demandez sur le
[chat Matrix](https://app.element.io/#/room/#krondor:matrix.org).

## Appairage

1. Sur le PC, ouvrez l'[onglet Vega](UI-Vega-Tab), puis **RÉGLAGES DE L'OVERLAY**. L'overlay lui-même peut rester
   éteint.
2. Sous **APPLI MOBILE**, activez **Afficher le HUD sur mon téléphone**. Sous Windows, le pare-feu demande si Elite
   Intel peut accepter des connexions depuis votre réseau : choisissez **Autoriser**, sinon votre téléphone ne
   pourra pas se connecter.
3. Appuyez sur **Appairer un téléphone**. Un QR code s'affiche.
4. Ouvrez l'appli sur le téléphone et pointez-la vers le code. L'appareil photo du téléphone marche aussi.

Ensuite, le téléphone se connecte tout seul chaque fois qu'Elite Intel tourne avec l'option activée. Plusieurs
téléphones et tablettes peuvent être appairés, et chacun peut être oublié séparément avec **Oublier** dans la même
section.

## Utilisation

- **Balayez** entre les cartes. La carte en direct, celle que l'overlay afficherait, a une balise **DIRECT** qui
  pulse, et sur toute autre carte le bord de l'écran tourné vers elle pulse.
- **Touchez deux fois** n'importe où pour revenir à la carte en direct. Laissé 20 secondes sans le toucher, le
  téléphone y revient tout seul.
- **Appui long** n'importe où pour le menu : appairer à nouveau, oublier ce PC, luminosité et à propos.
- Quand le jeu ne tourne pas, le téléphone affiche **EN VEILLE**.
- Tournez le téléphone à l'horizontale pour voir les cartes et la conversation côte à côte.

![Le HUD sur téléphone à l'horizontale](images/mobile-hud-landscape.png)

L'appli parle la langue d'Elite Intel, pas celle du téléphone, et reprend les couleurs de l'overlay. Changez l'une
ou l'autre sur le PC et le téléphone suit.

## Le bouton vocal

Entre les cartes et la conversation (au-dessus de la conversation quand le téléphone est à l'horizontale), un bouton
pour Vega. Ce qu'il fait suit votre réglage sur le PC :

- **En mains libres :** touchez **DORMIR** pour endormir Vega, et **SE RÉVEILLER** pour réveiller Vega, comme avec
  le bouton de l'[onglet Vega](UI-Vega-Tab) ou en disant « va dormir ». Vega répond à voix haute, et le bouton
  affiche **À L'ÉCOUTE** ou **ENDORMI**.
- **En push-to-talk :** maintenez **PARLER** pendant que vous parlez, et relâchez quand vous avez fini, comme votre
  propre bouton push-to-talk. Vous parlez dans le micro de votre PC comme toujours : le téléphone n'écoute jamais.

Si le téléphone perd le Wi-Fi pendant que vous maintenez **PARLER**, Elite Intel ferme le micro de lui-même en
quelques secondes. Le bouton demande une version d'Elite Intel 2.0 du 9 décembre 2026 ou plus récente ; avec une
plus ancienne, il n'apparaît pas.

## Quand il ne peut pas se connecter

L'écran « Signal perdu » dit pourquoi, simplement : le téléphone n'est pas en Wi-Fi, il est sur un autre réseau
que le PC, Elite Intel n'est pas lancé ou l'option est désactivée, ou quelque chose sur le PC bloque la connexion.
Il réessaie tout seul ; touchez pour réessayer tout de suite.

![L'écran « Signal perdu » avec la raison](images/mobile-hud-signal-lost.png)

- Une courte coupure laisse les cartes à l'écran, assombries sous **RECONNEXION**, jusqu'au retour de la liaison.
- Si l'adresse du PC change, après un redémarrage du routeur par exemple, le téléphone le retrouve tout seul.
- **Windows :** si le réseau est marqué **Public**, la section Appli mobile le signale. Le pare-feu de Windows y
  bloque généralement les téléphones. Dans les Paramètres Windows, Réseau et Internet, ouvrez ce réseau et choisissez
  **Réseau privé**.
- Si le PC a été réinstallé ou remplacé, appairez à nouveau depuis le menu.

## Confidentialité

L'appli ne nous envoie rien ; elle donne à votre PC quelques informations pour le rapport d'assistance d'Elite Intel. Les détails sont dans sa [politique de confidentialité](Mobile-HUD-Privacy).

Elite Intel HUD n'est ni affiliée à Frontier Developments plc, ni approuvée par elle. Elite Dangerous est une
marque de Frontier Developments plc.
