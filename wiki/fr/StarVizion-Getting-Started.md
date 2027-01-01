# StarVizion: Premiers pas

StarVizion transforme des données en direct en petites fenêtres animées appelées **Vizlets** : un point qui suit votre
joystick, une barre qui se remplit avec vos gaz, le chat de votre stream, un Super Chat qui illumine l'écran.
Placez-les dans OBS, par-dessus votre jeu, sur un deuxième écran ou en VR.

StarVizion **lit seulement** vos contrôleurs et montre ce qu'ils font. Il n'envoie et ne modifie jamais aucune commande,
et ne touche jamais aux fichiers de votre jeu. Il fonctionne avec n'importe quel jeu, ou sans jeu.

> **Ceci est une bêta.** La version 0.5.0 est la première à télécharger. L'application n'existe qu'en anglais pour le
> moment : ces pages sont traduites, mais les libellés y restent en anglais, tels que l'application les affiche.
> Dites-nous ce qui ne marche pas dans le
> [chat Matrix](https://app.element.io/#/room/#krondor:matrix.org).

![Un Vizlet avec un point mobile et une barre de gaz par-dessus un jeu](images/sv-hero-in-game.png)

---

## Télécharger

**[Téléchargez StarVizion depuis sa page de versions](https://github.com/SudoKrondor/StarVizion/releases)**

| Votre ordinateur | Fichier |
|---|---|
| Windows 10 ou 11, 64 bits | `StarVizion-Setup.exe` |
| Linux, 64 bits, une distribution de 2022 ou plus récente (Ubuntu 22.04, Debian 12, Fedora 36 et suivantes) | `StarVizion-x86_64.AppImage` |

Jusqu'à la version 1.0, chaque version porte la mention **Pre-release** (préversion) sur cette page. Prenez celle du
haut, et ouvrez **Assets** si vous ne voyez pas les fichiers.

### Windows

1. Ouvrez `StarVizion-Setup.exe`. Votre navigateur peut signaler que ce fichier est rarement téléchargé : conservez-le.
2. Windows affiche parfois **Windows a protégé votre ordinateur** (Windows protected your PC), car StarVizion n'a pas de
   certificat payant. Cliquez sur **Informations complémentaires** (More info), puis sur **Exécuter quand même**
   (Run anyway).
3. Suivez l'installation. Elle ne concerne que votre compte et ne demande pas de droits d'administrateur.

Si Windows indique que **Smart App Control** (le contrôle intelligent des applications) l'a bloqué, il n'est pas
possible d'autoriser un seul programme. StarVizion ne peut pas fonctionner sur cet ordinateur tant que Smart App Control
est activé.

### Linux

1. Placez `StarVizion-x86_64.AppImage` là où vous voulez le garder. C'est le programme entier ; rien n'est installé.
2. Rendez-le exécutable, dans les propriétés du fichier ou dans un terminal :

   ```bash
   chmod +x StarVizion-x86_64.AppImage
   ```

3. Ouvrez-le. S'il signale que FUSE manque, installez `fuse3` avec votre gestionnaire de paquets.

### Vérifier le téléchargement (facultatif)

`SHA256SUMS.txt`, sur la même page, contient la somme de contrôle des deux fichiers. Comparez-la avec ce qu'affiche
cette commande :

```bash
# Windows
certutil -hashfile StarVizion-Setup.exe SHA256
# Linux
sha256sum StarVizion-x86_64.AppImage
```

---

## Votre premier Vizlet en deux minutes

StarVizion est livré avec des Vizlets tout prêts, appelés modèles (templates). Celui-ci demande un joystick ou une
manette de jeu. Pas de contrôleur sous la main ? Prenez plutôt **Dot Grid** ou **YouTube Chat**, et sautez les étapes 2
à 5.

1. Ouvrez l'onglet **EDITOR**, appuyez sur **+ New Vizlet from template** (nouveau Vizlet à partir d'un modèle) et
   choisissez **Stick Radar**. Sa fenêtre apparaît aussitôt en haut à droite de votre écran principal, et son graphe
   s'ouvre dans l'éditeur.
2. Repérez le nœud qui indique **missing** (absent). C'est le joystick avec lequel le modèle a été créé.
3. Sur ce nœud, ouvrez la liste du haut et choisissez votre propre joystick.
4. Si le nœud vous demande d'établir les correspondances, appuyez sur **Move it** (bougez-le) à côté de **Roll**
   (roulis) et inclinez votre joystick sur le côté. Faites de même pour **Pitch** (tangage) en le poussant vers l'avant.
5. Bougez le joystick. Le point suit.

![Stick Radar dans l'éditeur, avec la liste du nœud d'appareil ouverte](images/sv-first-vizlet.png)

Faites glisser la fenêtre où vous voulez. Il n'y a rien à enregistrer : StarVizion enregistre chaque changement tout
seul, et la barre du haut affiche **✔ All changes saved** (tout est enregistré).

**Et ensuite ?**

| Vous voulez | Lisez |
|---|---|
| L'afficher dans OBS, par-dessus votre jeu ou en VR | [OBS, jeux et VR](StarVizion-On-Screen) |
| En créer un vous-même, pas à pas | [Créer votre premier Vizlet](StarVizion-First-Vizlet) |
| Afficher le chat de votre stream, ou une alerte avec un son | [Chat et alertes](StarVizion-Live-Chat) |

---

## Tour de la fenêtre

![L'onglet LIBRARY avec les Vizlets, les HoloFrames et la bibliothèque](images/sv-library.png)

- **LIBRARY** (bibliothèque) contient tout ce que vous avez créé, ainsi que les modèles. C'est là que vous allumez et
  éteignez les Vizlets. Voir [Bibliothèque](StarVizion-Library).
- **EDITOR** (éditeur) est l'endroit où vous construisez. Voir [L'éditeur](StarVizion-Editor).
- **La barre du haut** contient aussi **Undo** (annuler), **Redo** (rétablir), un bouton haut-parleur qui coupe tous les
  sons, et l'engrenage qui ouvre **Settings** (réglages).
- **La barre du bas** contient l'**Output Log**, le journal de ce qui s'est passé, et **Problems**, qui ne liste que ce
  qu'il faut corriger maintenant. **Show in graph** (montrer dans le graphe), à côté d'un problème, vous y mène.

---

## Mises à jour

StarVizion cherche une nouvelle version à chaque démarrage. Quand il y en a une, la barre du haut l'annonce :

- **What is new** montre ce qui a changé.
- **Update and restart** la télécharge, vérifie qu'elle vient bien de nous, l'installe et relance StarVizion.

Rien ne s'installe jamais tout seul. Un redémarrage ferme vos Vizlets un instant : **ne faites donc pas de mise à jour
en plein stream**. Si une mise à jour échoue, StarVizion dit pourquoi, et rien n'a été modifié.

Dans **Settings**, vous pouvez désactiver **Look for a new version at start** (chercher une nouvelle version au
démarrage). **Also offer beta versions** (proposer aussi les versions bêta) est activé jusqu'à la version 1.0.

Un StarVizion plus ancien ne peut pas ouvrir ce qu'un plus récent a enregistré. Pour revenir à une version antérieure,
il faut donc aussi revenir à une [sauvegarde](StarVizion-Sharing-Backups#sauvegardes).

---

## Désinstaller

- **Windows :** désinstallez StarVizion dans **Paramètres → Applications** (Settings → Apps) de Windows.
- **Linux :** supprimez l'AppImage.

Ce que vous avez créé reste. Pour l'effacer aussi, supprimez ces dossiers :

| Système | Dossiers |
|---|---|
| Windows | `%APPDATA%\StarVizion` |
| Linux | `~/.local/share/StarVizion` et `~/.config/StarVizion` |
