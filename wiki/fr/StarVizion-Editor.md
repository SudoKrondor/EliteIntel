# StarVizion: L'éditeur

L'onglet **EDITOR** est l'endroit où vous construisez. Chaque Vizlet s'ouvre dans son propre onglet avec son graphe, et
sa vraie fenêtre, sur votre bureau, change pendant que vous travaillez. Il n'y a ni OK ni Appliquer.

![L'éditeur avec ses trois volets](images/sv-editor.png)

---

## Les parties de l'écran

**À gauche : Input sources (sources d'entrée).** Tout ce qui apporte des données en direct. **DEVICES** (appareils)
regroupe vos contrôleurs, **PLUGINS** regroupe YouTube, Twitch et Streaming. Faites glisser une icône sur le graphe pour
l'utiliser. Le champ de recherche trouve un appareil, un axe, un bouton ou un élément par son nom.

**Au milieu : le graphe.** Un onglet pour chaque Vizlet ou HoloFrame ouvert. Faites glisser un onglet vers un bord pour
en voir deux côte à côte, ou hors de la barre pour le rendre flottant. Double-cliquez dessus pour renommer le Vizlet.

**À droite : le volet replié au départ.** Il a trois onglets :

- **Library** (bibliothèque) contient les modèles et les éléments que vous avez mis de côté. Faites-en glisser un sur le
  graphe.
- **Selected Node** (nœud sélectionné) contient tous les réglages du nœud sur lequel vous avez cliqué.
- **Vizlet Window** (fenêtre du Vizlet) contient les réglages de la
  [fenêtre](StarVizion-On-Screen#la-fenêtre-du-vizlet).

**La barre d'outils** contient **+ New Vizlet**, **+ New Vizlet from template**, puis **+ Engram**, **+ Synapse**,
**+ Glia** et **+ Kinesis**, et **Make Cortex** (créer un Cortex).

---

## Se déplacer

| Pour | Faites ceci |
|---|---|
| Déplacer le graphe | Molette de la souris, ou faites glisser le fond vide du graphe |
| Zoomer | **Ctrl** + molette, ou les boutons en bas à droite |
| Tout voir | **Fit all** |
| Trouver un nœud | **Ctrl+F**, tapez une partie de son nom, puis **Entrée** pour le suivant |
| Réduire un nœud | Double-cliquez sur sa barre de titre |
| Élargir un nœud | Faites glisser son bord |

---

## Relier

- **Faites glisser une pièce** par son nom sur un emplacement, ou sur une ligne qui indique **drop here** (déposer ici).
- Une même pièce peut aller dans autant d'emplacements que vous voulez.
- **Retirez-la** en la faisant glisser hors de son emplacement, ou avec le **×** à côté.
- Quand une pièce ne peut pas aller quelque part, rien ne change, et une ligne au-dessus du graphe dit pourquoi.
- **Cliquez sur le nom d'une pièce** pour renommer ce qu'elle représente. Les formules qui utilisent ce nom changent
  avec lui.

---

## Sélectionner, copier et supprimer

| Pour | Faites ceci |
|---|---|
| Sélectionner plusieurs nœuds | **Ctrl**+clic, ou maintenez **Ctrl** et tracez un cadre. **Maj** fonctionne aussi. |
| Dupliquer, avec les mêmes connexions | **Ctrl+D** |
| Copier dans ce Vizlet ou dans un autre | **Ctrl+C**, puis **Ctrl+V** dans l'autre graphe |
| Supprimer | **Suppr** ou **Retour arrière** |
| Annuler et rétablir | **Ctrl+Z**, et **Ctrl+Y** ou **Ctrl+Maj+Z** |
| Tout le reste | Clic droit sur le nœud |

L'annulation remonte jusqu'à 500 étapes, tant que vous ne fermez pas StarVizion.

---

## Champs numériques

Faites glisser un nombre vers la gauche ou la droite pour le changer, utilisez les touches fléchées, ou cliquez dessus
et tapez. Maintenez **Maj** pour des pas plus grands et **Alt** pour des pas plus fins.

---

## Cortex : replier une partie

Quand un graphe devient grand, mettez-en une partie dans un **Cortex**, un cadre qui porte un nom.

1. Sélectionnez les nœuds.
2. Appuyez sur **Make Cortex** et tapez un nom.
3. **Collapse** (réduire) en fait un seul petit nœud, et **Expand** (développer) le rouvre.

![Un Cortex, développé et réduit](images/sv-cortex.png)

Tout ce qu'il contient continue de fonctionner. **Ungroup** (dégrouper) enlève le cadre et laisse les nœuds. Vous pouvez
copier un Cortex entier dans un autre Vizlet, le garder dans la bibliothèque ou
[l'exporter](StarVizion-Sharing-Backups#partager-ce-que-vous-avez-créé). Le nœud Vizlet ne peut pas aller dans un
Cortex, et un autre Cortex non plus.

---

## Quand quelque chose ne va pas

**Problems**, dans la barre du bas, indique combien de choses sont à corriger : une formule avec une erreur, ou un
contrôleur débranché. **Show in graph** (montrer dans le graphe) ouvre le bon Vizlet et sélectionne le nœud. Tant que
vous n'avez pas corrigé une formule, le dessin reste tel qu'il était quand elle fonctionnait encore.
