# StarVizion: Mouvement et effets

Deux nœuds donnent vie à un dessin. Une **Kinesis** dit où il est et comment il bouge. Une **Glia** le fait briller, le
rend flou et l'estompe. Appuyez sur **+ Kinesis** ou **+ Glia**, et déposez-la sur une [Synapse](StarVizion-Synapses).
Une seule peut servir à plusieurs Synapses.

**0 veut dire désactivé.** Chaque effet commence à 0 et agit dès que vous lui donnez un nombre.

---

## Kinesis : place et mouvement

![Le nœud d'une Kinesis](images/sv-kinesis-node.png)

### Place

| Réglage | À quoi il sert |
|---|---|
| **Position X**, **Position Y** | Où se trouve le dessin. Avec **Fit** (ajuster), 100 % correspond au bord de la fenêtre. |
| **Rotation** | Le tourne dans le sens horaire, en degrés. |
| **Scale X**, **Scale Y** | Son échelle, donc sa taille. En dessous de 0, il est en miroir. |
| **Pivot X**, **Pivot Y** | Le point par lequel il est placé, autour duquel il tourne et à partir duquel il grandit. |

**Le pivot mérite qu'on s'y arrête.** Une barre qui doit grandir vers le haut a besoin de son pivot sur son bord
inférieur, et une aiguille à son pied. Si vous le laissez au milieu, une barre grandit des deux côtés et une aiguille
tourne comme une hélice.

### Transitions

Elles se jouent à l'arrivée d'un dessin ou d'un texte, comme le Super Chat suivant.

| Réglage | À quoi il sert |
|---|---|
| **Typewriter** | Machine à écrire : tape un texte, à ce nombre de lettres par seconde. |
| **Fade in** | Le nombre de secondes qu'il met à apparaître en fondu. |
| **Slide in**, **Slide from** | Le nombre de secondes qu'il met à entrer en glissant, et de quel côté. |
| **Leave same way** | Il sort comme il est entré. |

### Animations

Elles tournent en permanence.

| Réglage | À quoi il sert |
|---|---|
| **Wave**, **Wave speed** | Vague et vitesse de la vague : ondule de haut en bas. Dans un texte, chaque lettre le fait. |
| **Shake** | Le fait trembler. |
| **Scroll long** | Une ligne trop longue pour la fenêtre défile, comme un bandeau d'informations. |

---

## Glia : lueur, flou et couleur

![Le nœud d'une Glia, et son effet sur une forme](images/sv-glia-node.png)

| Groupe | À quoi il sert |
|---|---|
| **Opacity and blending** | Opacité et fusion : son degré de transparence, et comment il se mélange à ce qui est derrière lui dans le même Vizlet : **Normal**, **Add** (ajouter), **Screen** (écran) ou **Multiply** (multiplier). |
| **Outer glow** | De la lumière tout autour. |
| **Inner glow** | De la lumière à l'intérieur de son bord. |
| **Drop shadow** | Une ombre derrière lui. |
| **Blur** | Le rend flou. |
| **Gradient** | Dégradé : passe d'une couleur à une autre, en ligne ou depuis le centre. |
| **Edge fade** | L'estompe vers ses bords. |
| **Colour tint** | Teinte l'ensemble. |
| **Pulse and flicker** | Fait monter et descendre la lumière, ou la fait vaciller comme une lampe en panne. |

Sur la barre **Gradient**, cliquez pour ajouter une couleur, faites-en glisser une pour la déplacer, et tirez-la vers le
bas hors de la barre pour la supprimer.

> **Scintillement et épilepsie photosensible.** Un scintillement rapide peut provoquer des crises chez certaines
> personnes, y compris parmi vos spectateurs. Gardez-le lent et petit, ou laissez-le désactivé.

---

## Le piloter avec votre contrôleur

Tout ce qui se trouve ici peut suivre un axe ou un bouton. Activez **In Synapse** (dans la Synapse) à côté du réglage,
et la Synapse reçoit une ligne pour lui. Déposez votre manette des gaz sur **Outer glow** : plus vous la poussez, plus
le dessin brille.
