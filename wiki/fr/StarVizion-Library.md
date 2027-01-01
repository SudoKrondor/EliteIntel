# StarVizion: Bibliothèque

L'onglet **LIBRARY** montre tout ce que vous avez créé en trois colonnes : vos **Vizlets**, vos **HoloFrames**, et la
**Library** (bibliothèque) avec les modèles et les éléments que vous avez mis de côté.

![L'onglet LIBRARY, avec des Vizlets allumés, éteints et masqués](images/sv-library.png)

---

## Vos Vizlets

Chaque Vizlet a une carte avec son image et son nom.

| Sur la carte | À quoi ça sert |
|---|---|
| **▶** | Allume ou éteint le Vizlet. Allumé, sa fenêtre est sur votre bureau. |
| **OFF**, **ON**, **ON, hidden** | Son état actuel : éteint, allumé, ou allumé mais masqué. Un Vizlet masqué tourne, mais on ne le voit pas. |
| Double-clic | L'ouvre dans l'[éditeur](StarVizion-Editor). |
| **···** | Rename… (renommer), Duplicate (dupliquer), Save to Library (garder dans la bibliothèque), Export… (exporter), Delete… (supprimer) |

![Une carte de Vizlet avec son menu ouvert](images/sv-vizlet-card.png)

- **+ New Vizlet** en crée un vide et l'ouvre dans l'éditeur.
- **Import…** ajoute un fichier que quelqu'un vous a donné. Voir
  [Partage et sauvegardes](StarVizion-Sharing-Backups).
- Deux Vizlets ne peuvent pas avoir le même nom. OBS retrouve une fenêtre par son nom, il faut donc un nom différent
  pour chacun.
- Un Vizlet allumé quand vous avez fermé StarVizion se rallume la fois suivante, sauf si vous désactivez
  **Open when StarVizion starts** (ouvrir au démarrage de StarVizion) dans les
  [réglages de sa fenêtre](StarVizion-On-Screen#la-fenêtre-du-vizlet).

**Delete…** devient définitif quand vous fermez StarVizion. D'ici là, **Undo** (annuler) ramène le Vizlet.

---

## La colonne Library

Filtrez-la par **Vizlets**, **Nodes** (nœuds) ou **Cortexes**, et par **Template** (les nôtres) ou **User** (les
vôtres), ou cherchez par nom.

Pour utiliser un élément, appuyez sur son **+**, double-cliquez dessus ou faites-le glisser où vous le voulez. Vous
obtenez toujours **une copie** : la modifier ne change jamais l'original de la bibliothèque.

Pour garder ici quelque chose à vous, utilisez **Save to Library**. La commande se trouve dans le menu **···** d'un
Vizlet, et dans le menu du clic droit d'un nœud ou d'un Cortex dans l'éditeur.

---

## Les modèles

| Modèle | Ce qu'il montre | Ce qu'il lui faut |
|---|---|---|
| **Stick Radar** | Un point qui suit votre joystick sur des anneaux. | Un joystick |
| **Throttle Gauge** | Un repère qui se déplace le long d'une barre. Rendez la fenêtre plus large que haute, et la barre se couche. | Une manette des gaz |
| **Throttle Bar** | Une barre qui se remplit avec les gaz. | Une manette des gaz |
| **Button Lights** | Huit voyants, un par bouton. | N'importe quel contrôleur à boutons |
| **YouTube Chat** | Votre chat en direct sur YouTube. | [YouTube](StarVizion-Live-Chat#youtube) |
| **Twitch Chat** | Votre chat en direct sur Twitch. | [Twitch](StarVizion-Live-Chat#twitch) |
| **Streaming Chat** | Les deux chats en un, dans l'ordre d'arrivée des lignes. | YouTube, Twitch ou les deux |
| **Super Chat on Top** | Les Super Chats l'un après l'autre, au-dessus de votre chat YouTube. | YouTube |
| **Range Rings** | Des anneaux et des rayons qui remplissent la fenêtre. | Rien |
| **Dot Grid** | Des points qui remplissent la fenêtre. | Rien |

Il y a aussi deux modèles de HoloFrame : **Flight Deck** (Stick Radar, Throttle Bar et Button Lights) et
**Streaming** (Streaming Chat, Stick Radar et Button Lights).

![La liste de + New Vizlet from template](images/sv-templates.png)

Un modèle avec contrôleur indique **missing** (absent) tant que vous n'avez pas
[choisi votre propre appareil](StarVizion-Controllers#choisir-un-autre-appareil) sur son nœud.

---

## HoloFrames

Un **HoloFrame** est un groupe de Vizlets que vous allumez, éteignez ou masquez ensemble : un pour voler, un autre pour
streamer. Un Vizlet peut appartenir à autant de HoloFrames que vous voulez.

- **+ New HoloFrame** en crée un vide. Ou déposez un Vizlet dessus, et le nouveau HoloFrame le contient déjà.
- Faites glisser d'autres Vizlets sur sa carte.
- **▶** sur la carte allume ou éteint tous ses Vizlets.
- **Hide** (masquer) les fait disparaître sans les fermer, et **Show** (afficher) les ramène. Les fenêtres restent
  ouvertes, OBS ne les perd donc pas. Leurs sons s'estompent aussi.

![Une carte de HoloFrame contenant trois Vizlets](images/sv-holoframe-card.png)

Éteindre un HoloFrame ne ferme que les Vizlets qu'il a lui-même allumés, et laisse ceux dont un autre HoloFrame allumé a
encore besoin. Un Vizlet présent dans deux HoloFrames n'est masqué que si les deux le sont.

### L'éditeur de HoloFrame

Double-cliquez sur la carte d'un HoloFrame, ou choisissez **Edit** dans son menu. Le graphe montre le HoloFrame et un
nœud pour chaque Vizlet qu'il contient. Faites glisser des Vizlets depuis la gauche, ou retirez-en un avec **×**. Le
retirer ne le supprime pas.

Vous pouvez aussi y faire glisser **YouTube** ou **Twitch**, puis choisir sur le nœud du HoloFrame :

- **Show while** connecté (afficher pendant) : tout l'ensemble apparaît quand vous passez en direct.
- **Hide while** connecté (masquer pendant) : il disparaît quand vous passez en direct.

![L'éditeur de HoloFrame, avec YouTube réglé pour afficher l'ensemble pendant la connexion](images/sv-holoframe-editor.png)
