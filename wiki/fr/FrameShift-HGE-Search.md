# FrameShift Command : recherche HGE

Les émissions de haute qualité (HGE) sont l'endroit où tombent les matériaux manufacturés les plus rares. Le matériau
que donnent les HGE d'un système dépend de l'état de sa faction et de son allégeance. La **Recherche d’HGE** de
[FrameShift Command](FrameShift-Command) connaît ces règles. Demandez à la voix, et VEGA affiche les systèmes trouvés
sur l'overlay d'Elite Intel, prêts à être rejoints.

---

## Demander un matériau

- *« Utilise FrameShift pour trouver des isolants pharmaceutiques. »*
- *« Utilise FrameShift pour trouver des alliages militaires dans un rayon de 200 années-lumière. »*
- *« Cherche des HGE de proto-radiateurs dans FrameShift. »*
- *« Demande à FrameShift de trouver de la protection impériale. »*

VEGA dit qu'elle interroge FrameShift Command. FrameShift Command lance la recherche sur sa page Recherche d’HGE, où
vous la voyez comme si vous l'aviez tapée vous-même. Cela peut prendre jusqu'à une demi-minute, car FrameShift Command
interroge Spansh à un rythme raisonnable.

![Recherche d’HGE de FrameShift Command](images/fsc-hge-finder.png)

Les matériaux que FrameShift Command recherche :

- Protection impériale
- Composites Core Dynamics
- Proto-radiateurs
- Proto-alliages radiologiques
- Composants improvisés
- Isolants pharmaceutiques
- Alliages militaires
- Supercondensateurs militaires

**Rayon.** FrameShift Command cherche dans un rayon de 100, 250, 500, 1 000 ou 5 000 années-lumière. Indiquez un
rayon, et il cherche dans le plus petit de ces rayons qui le couvre, puis VEGA ne garde que les systèmes situés dans
le rayon que vous avez indiqué. N'en indiquez aucun, et FrameShift Command utilise le rayon réglé sur sa page
Recherche d’HGE.

---

## Choisir un système

VEGA ne lit pas la liste à voix haute : une suite de noms d'étoiles, c'est du bruit. Elle dit le rayon de recherche,
et affiche les systèmes sur l'overlay, numérotés, huit par page, dans l'ordre où FrameShift Command les liste, chacun
avec sa distance. Le matériau est nommé sur la carte comme votre jeu le nomme.

![Candidats HGE sur l'overlay](images/ei-overlay-hge-candidates.png)

| Dites | Ce qui se passe |
|---|---|
| *« Navigue vers le candidat 3 »*, ou *« navigue vers le numéro 3 »* | Trace l'itinéraire vers le système 3. |
| *« Page suivante »*, *« page précédente »* | Tourne la page. |
| *« Ferme la liste des candidats »* | Range la carte. Les numéros marchent toujours. |
| *« Affiche la liste HGE »*, *« affiche les résultats de FrameShift »* | Fait revenir la carte. |

La liste reste jusqu'à ce que votre prochaine recherche la remplace, même quand la carte se ferme d'elle-même au bout
de deux minutes.

Si l'overlay est désactivé, les systèmes restent sur la page Recherche d’HGE de FrameShift Command, et VEGA le dit.

> Une HGE prédite est un endroit probable, pas une promesse. L'état de faction qui la produit peut changer au prochain
> tick.

---

## En cas de problème

| Vous entendez | Que faire |
|---|---|
| FrameShift n'a trouvé aucun système candidat | Redemandez avec un rayon plus grand. |
| Les recherches Spansh sont désactivées dans FrameShift | Activez Spansh dans **Paramètres → Services et confidentialité** de FrameShift Command. |
| FrameShift ne sait pas encore où nous sommes | Laissez FrameShift Command rattraper le journal : faites un saut, ou rechargez le jeu. |
| FrameShift ne peut pas chercher ce matériau | Ce n'est pas l'un des matériaux ci-dessus. |
| FrameShift n'a pas pu lancer la recherche | FrameShift Command a refusé. Il explique pourquoi sur sa page Recherche d’HGE. |
| FrameShift n'a pas répondu, ou n'est pas connecté | Voir [Avec Elite Intel](FrameShift-Elite-Intel#en-cas-de-problème). |
