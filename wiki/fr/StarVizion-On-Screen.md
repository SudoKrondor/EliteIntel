# StarVizion: OBS, jeux et VR

Chaque Vizlet est une fenêtre transparente à part entière. Cette page explique comment le placer là où vous et vos
spectateurs voulez le voir.

| Où | Comment | Windows | Linux |
|---|---|---|---|
| [OBS](#dans-obs) | Capture de fenêtre | Oui | Oui, avec **Capture window** activé |
| [Par-dessus un jeu](#par-dessus-votre-jeu) | Jeu en mode sans bordure ou fenêtré | Oui | Oui |
| [Deuxième écran](#sur-un-deuxième-écran) | Faites-le glisser dessus | Oui | Oui |
| [VR](#en-vr) | Desktop+ dans SteamVR | Oui | Pas encore |

---

## La fenêtre du Vizlet

Ouvrez un Vizlet dans l'éditeur, dépliez le volet de droite et choisissez **Vizlet Window** (fenêtre du Vizlet). Les
options les plus utilisées se trouvent aussi sur le nœud du Vizlet, dans le graphe.

![Le panneau Vizlet Window](images/sv-vizlet-window.png)

| Réglage | À quoi il sert |
|---|---|
| **Width**, **Height**, **X**, **Y** | Largeur, hauteur et position. Vous pouvez aussi faire glisser la fenêtre sur votre bureau. |
| **Always on top** | La garde au-dessus des autres fenêtres. |
| **Click-through** | Les clics traversent la fenêtre et vont au jeu derrière elle. Tant que c'est activé, vous ne pouvez ni la faire glisser ni faire de clic droit dessus. |
| **Locked** | Verrouillée : impossible de la déplacer par accident. |
| **Open when StarVizion starts** | La ramène au prochain démarrage si elle était allumée. |
| **Show outline** | Un trait fin autour de la fenêtre, pour repérer une nouvelle fenêtre. OBS et le casque le montrent aussi : **désactivez-le quand tout est en place**. |
| **When to show** | Quand l'afficher : **Always** (toujours), ou **Show while** (afficher pendant) ou **Hide while** (masquer pendant) que YouTube ou Twitch est connecté. |
| **Showing and hiding** | Comment elle apparaît et disparaît : **None** (sans effet), **Fade** (fondu) ou **Slide** (glissement) depuis un côté, et en combien de secondes. **Try** montre l'effet. |
| **Capture window** | Voir [Dans OBS](#dans-obs). |
| **Member of** | Les [HoloFrames](StarVizion-Library#holoframes) dont il fait partie. |

Faites un clic droit sur la fenêtre même du Vizlet pour **Edit** (modifier), **Lock** (verrouiller) et **Close**
(fermer).

---

## Dans OBS

### Windows

1. Allumez le Vizlet.
2. Dans OBS, ajoutez une source : **+ → Capture de fenêtre** (Window Capture).
3. Dans **Fenêtre** (Window), prenez celle qui porte le nom de votre Vizlet.
4. Dans **Méthode de capture** (Capture Method), prenez **Windows 10 (1903 and up)**. Cette méthode conserve le fond
   transparent.
5. Désactivez la capture du curseur (**Capture Cursor**).

### Linux

Un Vizlet ordinaire se place au-dessus de tout, et les programmes comme OBS ne le voient pas dans leur liste de
fenêtres. Commencez donc par en faire une fenêtre qu'ils voient :

1. Dans **Vizlet Window**, activez **Capture window** (fenêtre à capturer).
2. Dans OBS, ajoutez **Capture de fenêtre (Xcomposite)** (Window Capture) et prenez la fenêtre qui porte le nom de votre
   Vizlet. Les fenêtres de StarVizion passent par XWayland, cela fonctionne donc aussi sur un bureau Wayland.

![OBS avec un Vizlet comme source de capture de fenêtre par-dessus un jeu](images/sv-obs-window-capture.png)

> **Sous Linux, un jeu qui remplit l'écran recouvre une fenêtre de capture**, même avec **Always on top** activé. Si
> vous voulez la même image par-dessus votre jeu et dans OBS, faites-en deux : dupliquez le Vizlet avec **Duplicate**,
> et activez **Capture window** dans un seul des deux.

### Si le fond n'est pas transparent

Sous Windows, **Capture window** ne sert qu'à cela : activez-le d'abord.
Sous **Capture window**, réglez **Background** (fond) sur **Colour** (couleur) et choisissez une couleur que votre
Vizlet n'utilise pas. Ajoutez ensuite à la source, dans OBS, un filtre **Color Key** (incrustation par couleur) avec la
même couleur.

### Pendant le stream

- Utilisez **Hide** (masquer) et **Show** (afficher) sur un HoloFrame, plutôt que de l'éteindre et de le rallumer. Une
  fenêtre masquée reste ouverte, et OBS la garde.
- Renommer un Vizlet renomme sa fenêtre, et il faudra peut-être indiquer de nouveau à OBS laquelle capturer.

---

## Par-dessus votre jeu

1. Réglez le jeu en mode **sans bordure** ou **fenêtré**.
2. Laissez **Always on top** activé.
3. Faites glisser le Vizlet à sa place.
4. Activez **Click-through**, pour que la souris atteigne le jeu.

![Des Vizlets par-dessus le cockpit d'un jeu](images/sv-over-game.png)

En **plein écran exclusif**, le jeu possède tout l'écran, et un Vizlet ne peut pas s'afficher par-dessus. Utilisez le
mode sans bordure ou un deuxième écran.

---

## Sur un deuxième écran

Faites-y glisser la fenêtre. Cela fonctionne avec tous les modes d'affichage du jeu, plein écran exclusif compris. Si un
écran est débranché, tapez de nouvelles valeurs dans **X** et **Y** pour ramener la fenêtre.

---

## En VR

Sous **Windows**, utilisez [Desktop+](https://store.steampowered.com/app/1494460/Desktop/), un programme gratuit pour
SteamVR :

1. Allumez le Vizlet, puis lancez SteamVR et Desktop+.
2. Dans Desktop+, ajoutez un **overlay de fenêtre** (window overlay) et prenez la fenêtre qui porte le nom de votre
   Vizlet.
3. Placez-le dans votre cockpit, puis réglez sa taille et sa distance.

![Un Vizlet à côté du manche dans un cockpit en VR](images/sv-vr-desktop-plus.png)

Sous **Linux**, ce n'est pas encore possible.

---

## Remarques sur le bureau Linux

- Sur un bureau Wayland, les fenêtres de StarVizion passent par **XWayland**. Sans XWayland, elles ne peuvent ni rester
  au premier plan, ni être déplacées, ni revenir là où elles étaient.
- Il est testé sur KDE Plasma. GNOME devrait convenir, mais nous ne l'avons pas autant testé.
- Avec une mise à l'échelle fractionnaire, une fenêtre peut paraître légèrement floue. Sur KDE,
  **System Settings → Display → Legacy Applications** (configuration du système, affichage, anciennes applications)
  permet de laisser les programmes se mettre à l'échelle eux-mêmes.
