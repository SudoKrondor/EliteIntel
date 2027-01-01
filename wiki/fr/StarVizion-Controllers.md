# StarVizion: Contrôleurs

StarVizion montre tous les joysticks, manettes des gaz, palonniers, volants, manettes de jeu et boîtiers de boutons que
votre ordinateur connaît. Il ne fait que les lire : il ne gêne donc aucun jeu ni aucun autre programme.

---

## Mettre un contrôleur dans votre graphe

Sous **Input sources → DEVICES** (sources d'entrée, appareils), faites glisser son icône sur le graphe. Un point vert
signifie qu'il est connecté.

![Un nœud d'appareil avec ses axes et ses boutons](images/sv-device-node.png)

- **AXES** contient une barre par axe, qui se remplit à partir du milieu. Bougez une commande et regardez quelle barre
  bouge.
- **BUTTONS** contient un voyant par bouton, par groupes de huit. Les quatre directions d'un chapeau chinois (hat) sont
  les derniers boutons.
- **In use only** (utilisés seulement) masque tout ce qui n'est pas relié.
- **DEVICE INFO** donne les détails de l'appareil et permet de choisir une autre icône.

Double-cliquez sur le titre pour donner à l'appareil un nom à vous, comme `Left stick`. Cliquez sur le nom d'un axe ou
d'un bouton pour le nommer aussi, par exemple `Yaw` ou `Trigger`. Ces noms servent dans tous les Vizlets, et dans les
[formules](StarVizion-Formulas).

---

## Que faire d'un axe ou d'un bouton

Faites-le glisser sur une [Synapse](StarVizion-Synapses) :

- **Un axe** sur **drop here to attach** (déposer ici pour attacher) déplace ou fait tourner le dessin. Sur l'une des
  lignes, comme **Width** (largeur), il change cette valeur.
- **Un bouton** va sur **WHEN PRESSED** (à l'appui), et vous choisissez ce qui se passe.
- **La pièce à côté de BUTTONS**, ou à côté d'un groupe de huit, apporte tous ces boutons d'un coup.

Un axe va de −1 à 1, avec 0 au milieu. Une manette des gaz est en général à −1 à un bout et à 1 à l'autre.

---

## Choisir un autre appareil

Vous avez un nouveau joystick, ou bien un modèle ou le Vizlet d'un ami a été créé avec un autre. Rien n'est à refaire :

1. Ouvrez la liste en haut du nœud de l'appareil et choisissez le vôtre. Ou déposez l'icône de votre appareil sur le
   nœud.
2. Si les deux ne sont pas du même modèle, **MATCH SIGNALS** (faire correspondre les signaux) s'ouvre, avec une ligne
   pour chaque axe et chaque bouton utilisés.
3. Appuyez sur **Move it** (bougez-le) et bougez l'axe, ou sur **Press it** (pressez-le) et pressez le bouton. Ou
   choisissez-le dans la liste. **Échap** arrête.

![MATCH SIGNALS avec un axe encore à faire correspondre](images/sv-match-signals.png)

Le point d'interrogation dans le titre du nœud dit ce qui se passe :

| Il indique | Signification |
|---|---|
| **unplugged** | Débranché : l'appareil a déjà été là. Branchez-le, et tout reprend. |
| **missing** | Absent : le Vizlet a été créé avec un appareil que cet ordinateur n'a jamais eu. Choisissez le vôtre. |
| **2 to match** | Deux axes ou boutons attendent encore leur place sur le nouvel appareil. |

---

## Deux fois le même modèle

Deux joysticks identiques se distinguent par leur numéro de série. Si les vôtres n'en ont pas, StarVizion peut vous
demander lequel est lequel : bougez-en un, regardez les petites barres, et répondez **Yes** (oui) ou **No** (non).

---

## Linux : un contrôleur qui n'apparaît pas

Linux ne reconnaît pas tous les appareils comme des joysticks, par exemple certains freins à main, pédaliers et boîtiers
de boutons. Quand StarVizion en voit un, son nom figure sous les icônes dans **Input sources**, avec une commande :

1. Appuyez sur **Copy** (copier).
2. Collez la commande dans un terminal et exécutez-la. Elle demande votre mot de passe. Vous ne le faites qu'une fois.
3. L'appareil apparaît aussitôt, sans redémarrage.

![La commande pour un contrôleur que Linux cache](images/sv-linux-hidden-controller.png)

StarVizion n'exécute jamais la commande lui-même. Elle ne vous donne accès qu'à ce seul modèle.

---

## Pas encore disponible

Le clavier et la souris ne sont pas des sources d'entrée dans cette version.
