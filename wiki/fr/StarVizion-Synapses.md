# StarVizion: Synapses

Une **Synapse** est l'endroit où vos données rencontrent votre dessin. Attachez-y une forme, déposez-y un axe ou un
bouton, et la forme bouge, grandit, tourne ou s'illumine.

![Le nœud d'une Synapse avec ses parties](images/sv-synapse-node.png)

---

## Attacher des éléments

Tout va sur **drop here to attach** (déposer ici pour attacher) :

| Déposez | Ce qui se passe |
|---|---|
| Un **Engram** | Il est dessiné. Vous pouvez en attacher plusieurs. |
| Un **axe** | Le premier déplace le dessin sur **Left/right** (gauche/droite), le deuxième sur **Up/down** (haut/bas), et le troisième est **Rotation**. Choisissez autre chose dans la liste de la ligne. |
| Un **bouton** | Il va sur [WHEN PRESSED](#à-lappui-when-pressed). |
| Une **Kinesis** ou une **Glia** | Le dessin [bouge](StarVizion-Motion-Effects#kinesis--place-et-mouvement) ou [brille](StarVizion-Motion-Effects#glia--lueur-flou-et-couleur). Une seule de chaque. |
| Un **plugin** | Ses éléments peuvent servir dans les textes et les formules. |
| Une autre **Synapse** | Tout son dessin bouge et change avec celui-ci. |

Faites ensuite glisser la pièce de la Synapse elle-même sur le nœud Vizlet.

---

## Les lignes

Sous **WHEN PRESSED** se trouve une ligne pour tout ce que la Synapse peut changer, regroupée par nœud d'origine.
Déposez un axe sur une ligne, et c'est cela qu'il change.

| Sur une ligne | À quoi ça sert |
|---|---|
| Le petit bouton rond | Inverse le sens. |
| Le champ avec **°** ou **px** | Jusqu'où va un axe poussé à fond. |
| **Fit** et **Pixels** | Avec **Fit** (ajuster), un axe à fond atteint le bord de la fenêtre, quelle que soit sa taille. Avec **Pixels**, 1 vaut un pixel. |
| Un champ avec **only here** | « Seulement ici » : vous avez changé une valeur dans cette Synapse uniquement. Le **×** la rétablit. |
| **ƒ** | Ouvre la [formule](StarVizion-Formulas). En rouge, elle contient une erreur. |

La ligne qu'il vous faut n'est pas là ? Allez sur l'Engram, la Kinesis ou la Glia, et activez **In Synapse** (dans la
Synapse) à côté de ce réglage.

**Filled only** (remplies seulement) masque toutes les lignes inutilisées.

---

## À l'appui (WHEN PRESSED)

Déposez un bouton sur la Synapse et choisissez ce qu'il fait. Vous pouvez activer plusieurs effets à la fois.

| Effet | Relâché | Pressé |
|---|---|---|
| **Fill in** (remplir) | Un contour | Rempli |
| **Change colour** (changer de couleur) | Sa propre couleur | La couleur que vous choisissez, rouge au départ |
| **Light up** (illuminer) | Tel quel | Brille |
| **Brighten** (éclaircir) | Pâle | Vif |
| **Grow** (agrandir) | Tel quel | 1,3 fois plus grand |
| **Appear** (apparaître) | Absent | Présent |

![WHEN PRESSED avec deux effets activés](images/sv-when-pressed.png)

Les lignes qu'un effet utilise reçoivent deux champs, **Released** (relâché) et **Pressed** (pressé), où vous réglez vos
propres valeurs. Un effet grisé dit pourquoi quand vous le survolez.

Un événement de votre stream, comme un follow, fonctionne exactement comme un bouton. Voir
[Alertes](StarVizion-Live-Chat#créer-une-alerte).

### Plusieurs boutons à la fois

Faites glisser sur la Synapse la pièce située à côté de **BUTTONS** sur un appareil, ou à côté d'un groupe de huit. La
forme est dessinée une fois par bouton, et chaque copie réagit au sien.

Sous **Arrange** (disposer), placez-les en **Ring** (anneau), **Row** (ligne), **Column** (colonne) ou **Grid**
(grille).

Pour mettre chacun exactement là où il se trouve sur votre vrai contrôleur, appuyez sur **Edit** (modifier) sur la
Synapse, et dans l'aperçu choisissez **Place buttons** (placer les boutons).

![Des boutons placés comme sur le vrai contrôleur, dont un pressé](images/sv-place-buttons.png)

---

## Taille et place du dessin

Sous **DRAWING SIZE AND PLACE**, vous donnez à la Synapse une partie de la fenêtre, comme la moitié gauche. Les neuf
points choisissent le coin ou le bord auquel elle s'accroche. Ce qui dépasse de cette partie est coupé.

---

## Copies

**Copies** dessine la même forme plusieurs fois. Activez l'option et écrivez combien :

| Vous écrivez | Vous obtenez |
|---|---|
| `Dot * 4` | Quatre points au même endroit |
| `Dot * (5, 3)` | Cinq en largeur et trois en hauteur |

Sur les lignes du dessous, vous dites en quoi chaque copie diffère, avec les mots `copy`, `copies`, `column`, `columns`, `row` et `rows` :

```text
Dot * (5, 3)
  OffsetX = spread(column, columns, SynapseWidth)
  OffsetY = spread(row, rows, SynapseHeight)
```

Cela répartit quinze points régulièrement sur le dessin. Il peut y avoir 100 copies au plus.

---

## L'éditeur de Synapse

Appuyez sur **Edit** sur le nœud, ou double-cliquez sur une partie vide de celui-ci, pour avoir plus de place.

![L'éditeur de Synapse avec l'aperçu et TRY IT](images/sv-synapse-editor.png)

- **PREVIEW** (aperçu) montre le dessin **In the Vizlet window** (dans la fenêtre du Vizlet) ou **Close up** (de près).
  Faites glisser son cadre pour le déplacer ou le redimensionner.
- **TRY IT** (essayer) fait jouer le dessin sans toucher à votre contrôleur : faites glisser un axe, ou maintenez un
  bouton. **Back to real** (retour au réel) y met fin.
- Les onglets contiennent toutes les formules, réunies au même endroit, et les boutons.
