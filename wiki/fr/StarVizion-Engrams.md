# StarVizion: Formes, texte et son

Un **Engram** est ce qui est dessiné : une forme, un texte, une grille, ou un son à jouer. Appuyez sur **+ Engram** pour
en créer un. Il peut aller directement sur le Vizlet, ou sur une [Synapse](StarVizion-Synapses) si quelque chose doit le
faire changer.

![Le nœud d'un Engram avec ses groupes ouverts](images/sv-engram-node.png)

---

## Sur le nœud

- **Visible** l'affiche ou le masque.
- **WHAT IT DRAWS** (ce qu'il dessine) contient la forme et ses dimensions.
- **LOOK** (aspect) contient le remplissage et le contour. Chacun a une couleur et un degré de transparence. Un contour
  peut être **Inside** (à l'intérieur), **Centre** (centré) ou **Outside** (à l'extérieur), et **Solid** (plein),
  **Dashed** (en tirets) ou **Dotted** (en pointillés).
- **STARCALC** sert aux [formules](StarVizion-Formulas).
- **Edit** (modifier) ouvre l'[éditeur d'Engram](#léditeur-dengram).

La chaîne à côté de **Width** (largeur) et **Height** (hauteur) garde leurs proportions.

L'interrupteur **In Synapse** (dans la Synapse), à côté d'un réglage, décide si une Synapse affiche une ligne pour lui.
Activez-le pour ce que votre joystick ou un bouton doit changer.

---

## Les formes

| Groupe | Formes |
|---|---|
| Rondes | Circle (cercle), Ellipse, Half circle (demi-cercle), Ring (anneau), Pie wedge (part de camembert), Arc, Arc band (bande en arc) |
| Droites | Square (carré), Rectangle, Rounded rectangle (rectangle arrondi), Capsule, Bar (barre), Diamond (losange), Hexagon (hexagone), Polygon (polygone), Trapezoid (trapèze), Parallelogram (parallélogramme) |
| Triangles et étoiles | Triangle, Equal-sided triangle (triangle équilatéral), Right triangle (triangle rectangle), Star (étoile), Heart (cœur) |
| Lignes | Line (ligne), Dashed line (ligne en tirets), Curve (courbe), Polyline (ligne brisée), Path (tracé), Closed outline (contour fermé) |
| Pour les instruments | Arrow (flèche), Chevron, Cross (croix), X, Crosshair (réticule), Tick marks (graduations), Bracket corners (coins de cadre) |
| Grilles | Grid (grille), Dot grid (grille de points), Polar grid (grille polaire), Radar |
| Texte | Text box (zone de texte), Text canvas (canevas de texte) |
| Autres | Custom formula (formule personnalisée), Audio |

Chacune est un point de départ. Une **Bar** est un rectangle avec d'autres nombres, vous pouvez donc passer de l'une à
l'autre. **Bitmap** est présent mais grisé : les images viendront plus tard.

---

## L'éditeur d'Engram

Appuyez sur **Edit** sur le nœud. L'éditeur s'ouvre dans son propre onglet.

![L'éditeur d'Engram avec les vignettes des formes et un Path dans l'aperçu](images/sv-engram-editor.png)

À gauche vous choisissez une forme, au milieu se trouvent ses réglages, et l'aperçu la montre en grand.

**Dessiner une Line ou un Path,** dans l'aperçu :

| Pour | Faites ceci |
|---|---|
| Ajouter un point à la fin | Cliquez |
| Ajouter un point entre deux autres | **Ctrl**+clic sur la ligne |
| Déplacer un point | Faites-le glisser |
| Courber un segment | Faites glisser le losange en son milieu |
| Supprimer un point | Clic droit dessus |

**Back to …** (revenir à) remet la forme telle qu'elle était quand vous l'avez choisie.

---

## Texte

Il y en a deux sortes :

- **Text box** sert aux mots que vous tapez, comme une étiquette.
- **Text canvas** sert aux mots qui viennent d'ailleurs, comme votre chat. Mettez-le sur une Synapse et attachez
  [YouTube ou Twitch](StarVizion-Live-Chat).

| Réglage | À quoi il sert |
|---|---|
| **Font**, **Font size** | Police et taille. StarVizion propose les polices de votre ordinateur. |
| **Direction** | Le sens du texte : horizontal, à l'envers, vers le haut, vers le bas, ou lettres droites les unes sous les autres. |
| **Lines align** | Alignement des lignes : à gauche, au centre ou à droite. |
| **Lines grow** | Où vont les nouvelles lignes. **Up** (vers le haut) garde la dernière ligne en bas, comme dans un chat. |
| **Wrap width** | La largeur où une ligne est coupée. 0 la coupe au bord de la fenêtre. |

Pour du texte par-dessus un jeu, activez le contour et mettez-le en noir. Des lettres blanches à bord sombre se lisent
sur n'importe quel fond.

---

## Son

Choisissez **Audio**, appuyez sur **Choose file** (choisir un fichier), puis sur **Listen** (écouter). StarVizion
accepte les fichiers WAV, MP3, Ogg Vorbis et FLAC jusqu'à 10 Mo. Il en fait sa propre copie, vous pouvez donc déplacer
ou supprimer le vôtre.

Un Audio se joue **une fois quand quelque chose arrive sur votre stream**, comme un follow ou un Super Chat. Mettez-le
sur une Synapse, et déposez l'événement sur **WHEN PRESSED** (à l'appui). Voir
[Alertes](StarVizion-Live-Chat#créer-une-alerte).

**Un bouton de votre contrôleur ne joue pas de son.** Le nœud indique « stays silent » (reste muet) quand il n'y a que
le bouton d'un contrôleur.

Chaque Audio a son **Volume**. Le volume général se trouve dans **Settings** (réglages), et le haut-parleur de la barre
du haut les coupe tous.
