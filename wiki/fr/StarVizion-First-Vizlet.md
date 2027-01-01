# StarVizion: Créer votre premier Vizlet

En dix minutes, vous construisez un point qui suit votre joystick et s'illumine quand vous pressez la gâchette. En
chemin, vous rencontrez tous les types d'éléments de StarVizion.

![La construction du Vizlet complet dans l'éditeur, de la fenêtre vide au point sur une grille radar](images/sv-tutorial-build.png "player")

Toute la construction, de la fenêtre vide au Vizlet terminé, prend ici 80 secondes. La vidéo n'a pas de son. Passez en plein
écran pour lire les libellés ; chaque étape est expliquée plus bas.

---

## Comment tout s'assemble

Vous construisez en reliant des **nœuds**, de gauche à droite :

| Nœud | En une phrase |
|---|---|
| **Device** ou **Plugin** | L'appareil ou le module d'où viennent les données en direct : votre joystick, ou votre stream. |
| **Engram** | *Ce qui* est dessiné : une forme, un texte ou un son. |
| **Synapse** | Relie les deux : *ce qui change* quand les données changent. |
| **Kinesis** | *Où* se trouve le dessin, et comment il bouge. |
| **Glia** | Comment il *brille*, devient flou et s'estompe. |
| **Vizlet** | La fenêtre où tout aboutit. |

Chaque connexion est une pièce de puzzle. Les pièces qui vont ensemble ont la même forme, et si un élément ne peut pas
aller là où vous le déposez, une ligne au-dessus du graphe dit pourquoi. Vous ne pouvez rien casser : **Ctrl+Z** annule
chaque étape.

---

## 1. Créer la fenêtre

Ouvrez **EDITOR** et appuyez sur **+ New Vizlet**. Une fenêtre vide avec un contour s'ouvre en haut à droite de votre
écran. Le graphe contient un seul nœud, le Vizlet.

## 2. Créer un point

Appuyez sur **+ Engram**. Un cercle orange apparaît dans le graphe, son nom prêt à être saisi. Tapez `Dot` (point) et
appuyez sur **Entrée**.

## 3. Créer la Synapse

1. Appuyez sur **+ Synapse**, tapez `Follow Stick` (suivre le joystick) et appuyez sur **Entrée**.
2. Faites glisser la pièce **Dot**, en haut à droite de l'Engram, sur **drop here to attach** (déposer ici pour
   attacher) de la Synapse.
3. Faites glisser la pièce de la Synapse elle-même sur **drop an Engram or Synapse here** (déposer ici un Engram ou une
   Synapse) du nœud Vizlet.

Le point est maintenant au milieu de votre fenêtre.

![Le point attaché à la Synapse, et la Synapse sur le Vizlet](images/sv-tutorial-dot.png)

## 4. Ajouter votre joystick

1. À gauche, sous **DEVICES** (appareils), trouvez votre joystick et faites glisser son icône sur le graphe.
2. Inclinez le joystick sur le côté et observez les barres sous **AXES**. Celle qui bouge est la bonne.
3. Faites glisser cet axe sur **drop here to attach** de la Synapse. Il y reçoit sa propre ligne, qui indique
   **Left/right** (gauche/droite).
4. Faites de même avec l'axe avant-arrière. Il devient **Up/down** (haut/bas).

Bougez le joystick. Le point le suit jusqu'aux bords de la fenêtre.

- **Il part dans le mauvais sens ?** Appuyez sur le petit bouton rond à côté de **Left/right** ou de **Up/down**.
- **Ce n'est pas du tout la bonne direction ?** Ouvrez la liste de cette ligne et choisissez-en une autre.

Vous n'avez pas ajouté de **Kinesis**, et pourtant il y en a une maintenant. StarVizion l'a ajoutée, car le mouvement
est justement le rôle d'une Kinesis.

![Deux axes d'un joystick sur la Synapse, et le point décentré](images/sv-tutorial-axes.png)

## 5. L'illuminer avec la gâchette

1. Pressez votre gâchette et observez les voyants sous **BUTTONS** (boutons). Ouvrez les autres groupes de huit si vous
   ne la voyez pas.
2. Faites glisser ce bouton sur la Synapse. Il va se placer sur **WHEN PRESSED** (à l'appui).
3. **Fill in** (remplir) est déjà activé : le point n'est plus qu'un contour, et se remplit quand vous pressez. Cliquez
   aussi sur **Light up** (illuminer) et **Grow** (agrandir).

Les deux petites images montrent le point relâché (**Released**) et pressé (**Pressed**). Pressez la gâchette et
regardez-le dans la fenêtre.

![WHEN PRESSED avec Fill in, Light up et Grow activés](images/sv-tutorial-when-pressed.png)

## 6. Placer des anneaux derrière

1. Appuyez de nouveau sur **+ Engram** et tapez `Rings` (anneaux).
2. Sur le nœud, sous **WHAT IT DRAWS** (ce qu'il dessine), ouvrez la liste des formes et choisissez **Radar**.
3. Faites glisser sa pièce directement sur le nœud Vizlet. Ce qui ne bouge pas n'a pas besoin de Synapse.

La liste du nœud Vizlet donne l'ordre des couches : **la ligne du haut est devant**. Faites glisser une ligne vers le
haut ou le bas pour le changer.

![L'Engram Rings, relié directement au nœud Vizlet, sous Follow Stick](images/sv-tutorial-finished.png)

## 7. Terminer

1. Double-cliquez sur l'onglet et donnez un nom au Vizlet.
2. Faites glisser sa fenêtre à sa place.
3. Désactivez **Show outline** (afficher le contour) sur le nœud Vizlet, et activez **Click-through** (laisser passer
   les clics) s'il va par-dessus un jeu.

---

## Des idées pour continuer

- Déposez un troisième axe, par exemple votre palonnier, sur la Synapse : il fait tourner le dessin.
- Appuyez sur **+ Glia**, déposez-la sur la Synapse et essayez **Outer glow** (lueur extérieure).
- Faites glisser la pièce à côté de **BUTTONS** sur une nouvelle Synapse qui porte un cercle. Vous obtenez un voyant par
  bouton, que vous pouvez [disposer en anneau ou en grille](StarVizion-Synapses#plusieurs-boutons-à-la-fois).
- Ouvrez un [modèle](StarVizion-Library#les-modèles) et regardez comment il est fait.
