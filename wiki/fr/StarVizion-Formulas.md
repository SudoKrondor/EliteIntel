# StarVizion: Formules

Vous pouvez construire beaucoup sans une seule formule. Quand vous voulez aller plus loin, chaque ligne d'une Synapse a
un **ƒ** qui en ouvre une. Le langage s'appelle **StarCalc**, et il se lit comme les formules d'un tableur.

![Une formule ouverte sur la ligne d'une Synapse](images/sv-formula.png)

---

## Partir de l'existant

Prenez une forme large de 300 pixels. Activez **In Synapse** (dans la Synapse) à côté de sa largeur, **Width**, déposez
votre manette des gaz sur cette ligne dans la Synapse, et appuyez sur **ƒ**. StarVizion a écrit la formule pour vous :

```text
(Axis1 + 1) / 2 * 300
```

**`Axis1` n'est qu'un exemple.** Sur chaque contrôleur, les axes s'appellent `Axis1`, `Axis2`, etc., et les boutons
`Button1`, `Button2`. Pour trouver le vôtre, bougez-le et regardez quelle barre bouge sur le nœud de l'appareil.

Un axe va de −1 à 1. Plus 1, puis divisé par deux, il va de 0 à 1. Multiplié par 300, il va de 0 à 300 pixels. Changez
le 300, et voyez ce qui se passe.

Effacez toute la formule pour retrouver la première. Tant qu'une formule contient une erreur, **ƒ** est rouge, un
message dit ce qui ne va pas, et le dessin reste tel qu'il était.

## Taille ou position ?

La formule ci-dessus sert pour une **taille**. Sur **Left/right** (gauche/droite) et **Up/down** (haut/bas), elle ne convient pas :
un tout petit mouvement envoie le dessin hors de la fenêtre. Là, en **Fit**, 1 est déjà le bord de la fenêtre, 0 le milieu et −1
l'autre bord, exactement comme l'axe.

| Sur Left/right ou Up/down, en Fit | Écrivez |
|---|---|
| D'un bord à l'autre | `Axis1` |
| Presque jusqu'aux bords | `Axis1 * 0.8` |
| Du milieu à un bord | `(Axis1 + 1) / 2` |
| Dans l'autre sens | `-Axis1` |

En **Pixels**, 1 est à un pixel du milieu : là, il faut multiplier, `Axis1 * 100`.

---

## Recettes

| Vous voulez | Écrivez |
|---|---|
| Une barre aussi haute que la fenêtre | `(Axis1 + 1) / 2 * VizletHeight` |
| Une aiguille lente et lourde | `smooth(Axis3, 3) * 90` |
| Ignorer un joystick pas tout à fait centré | `deadzone(Axis1, 0.05)` |
| Continuer à tourner tant que le joystick est incliné | `spin(Axis3, 180)` |
| Tourner en permanence | `time * 90` |
| Gonfler et rétrécir | `20 + sin(time * 3) * 5` |
| Vert au repos, rouge à fond | `lerp(#00FF00, #FF0000, (Axis1 + 1) / 2)` |
| Rouge tant qu'un bouton est pressé | `Button1 ? #FF0000 : #FFFFFF` |
| Les gaz en pour cent, sous forme de texte | `format((Axis1 + 1) * 50, 0) + "%"` |
| Deux textes ensemble | `YouTubeChatAuthor + ": " + YouTubeChatMessage` |
| La distance du joystick au centre | `length(Axis1, Axis2)` |

Utilisez les noms écrits sur vos propres pièces. Si vous [nommez un axe vous-même](StarVizion-Controllers), vos formules changent avec lui.

---

## Les règles

- **Les majuscules comptent.** `Axis1` et `axis1` sont deux noms différents.
- **`a ? b : c`** signifie : si `a` est activé, alors `b`, sinon `c`.
- **Le texte** se met entre guillemets droits doubles. Joignez des textes avec `+`. `\n` commence une nouvelle ligne.
- **Un nombre dans un texte** demande `format(number, decimals)`.
- **Les couleurs** s'écrivent `#RRGGBB`, ou `#RRGGBBAA` : `00` à la fin est invisible, `FF` est opaque.
- **Les décimales** s'écrivent avec un point, pas une virgule : `0.5`, et non `0,5`. La virgule sépare les valeurs d'une
  fonction.
- **Signes :** `+ - * / %`, et `^` pour les puissances. `== != < <= > >=` comparent. `&&` est « et », `||` est « ou »,
  `!` est « non ».
- **Les noms des choix** s'écrivent sans guillemets : `OutlineStyle = Button1 ? Dashed : Solid`.

---

## Ce que vous pouvez lire

| Nom | Ce que c'est |
|---|---|
| Le nom écrit sur une pièce | Un axe (de −1 à 1), un bouton (activé ou non), ou un élément d'un plugin |
| `VizletWidth`, `VizletHeight` | La taille de la fenêtre en pixels |
| `SynapseWidth`, `SynapseHeight`, `SynapseX`, `SynapseY` | La partie de la fenêtre où la Synapse dessine |
| `time`, `deltaTime` | Les secondes écoulées depuis le démarrage du Vizlet, et depuis la dernière image |
| `engram.Width`, `kinesis.Rotation`, `glia.Opacity` | Ce qui est réglé sur le nœud lui-même |
| `pi`, `e` | Les deux constantes |

La liste à côté de la formule, dans les éditeurs, les contient tous. Faites-en glisser un dans la formule, ou
double-cliquez dessus.

**Variables :** sous **STARCALC**, dans l'éditeur de Synapse, une ligne avec un nouveau nom, comme
`Speed = (Axis1 + 1) / 2`, donne un nom à un calcul. Toutes les lignes de cette Synapse peuvent l'utiliser.

---

## Toutes les fonctions

| Fonction | Ce qu'elle donne |
|---|---|
| `abs(x)`, `sign(x)` | Sans son signe moins ; −1, 0 ou 1 |
| `round(x)`, `floor(x)`, `ceiling(x)` | Arrondi, arrondi vers le bas, arrondi vers le haut |
| `min(a, b)`, `max(a, b)` | Le plus petit, le plus grand. Accepte aussi plus de deux valeurs. |
| `clamp(value, min, max)` | Jamais en dessous ni au-dessus de ces limites |
| `map(value, from min, from max, to min, to max)` | D'une plage à une autre : `map(Axis1, -1, 1, 0, 300)` |
| `lerp(a, b, how far)` | Entre deux nombres ou deux couleurs. 0 est le premier, 1 le second. |
| `smooth(value, speed)` | Suit lentement. 0 est immédiat, 10 est très lent. |
| `deadzone(value, size)` | 0 près du milieu. Le joystick à fond reste à fond. |
| `spin(value, speed)` | Un angle qui continue de tourner, de ce nombre de degrés par seconde |
| `rising(on/off)` | Activé seulement à l'instant où quelque chose s'active |
| `format(number, decimals)` | Un nombre sous forme de texte |
| `rgba(red, green, blue, alpha)` | Une couleur à partir de quatre nombres de 0 à 1 |
| `dark(colour, amount)` | Une teinte plus sombre. 1 est noir. |
| `length(x, y)` | La distance au centre |
| `sin`, `cos`, `tan`, `atan2(y, x)` | En radians. `rad()` et `deg()` convertissent les degrés en radians et inversement. |
| `sqrt`, `exp`, `ln`, `log10` | Racine carrée, exponentielle et logarithmes |
| `pick(which, first, second)` | Celui qui est à cette place, en comptant à partir de 1 |
| `spread(which, how many, distance)` | Des espaces réguliers, pour les [copies](StarVizion-Synapses#copies) |
| `walkx(how far, x1, y1, x2, y2)`, `walky(…)` | Un endroit sur le chemin qui relie ces points |

---

## Une forme à partir d'une formule

La forme **Custom formula** (formule personnalisée) dessine ce que vous calculez. `t` va de 0 à 1 le long du contour, et
`x` et `y` disent où il se trouve. Voici une fleur :

```text
Size = 60
r = Size * (1 + 0.3 * sin(t * 5 * 2 * pi))
x = cos(t * 2 * pi) * r
y = sin(t * 2 * pi) * r
```

![Une fleur dessinée par une Custom formula](images/sv-custom-formula.png)

La formule d'une forme ne peut lire ni votre contrôleur ni le temps. Pour faire bouger la forme, mettez-la sur une
Synapse.
