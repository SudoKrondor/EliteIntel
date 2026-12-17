# FrameShift Command : itinéraires enregistrés

Tracez un itinéraire de porte-vaisseaux ou à neutrons sur [Spansh](https://spansh.co.uk), importez-le dans le
**Planificateur d’itinéraire** de [FrameShift Command](FrameShift-Command), et il le garde. FrameShift Command garde
jusqu'à 20 itinéraires, jusqu'à ce que vous les supprimiez. Choisissez-en un à la voix, et Elite Intel le suit comme
il suit ses propres itinéraires, pendant que FrameShift Command suit votre progression.

---

## Importer l'itinéraire

1. Tracez l'itinéraire sur Spansh : **Fleet Carrier** ou **Neutron Plotter**.
2. Téléchargez-le au format **JSON**. Un fichier CSV n'a pas les adresses de système ni les coordonnées dont Elite Intel
   a besoin pour le suivre, et FrameShift Command vous prévient quand vous en importez un.
3. Dans FrameShift Command, ouvrez le **Planificateur d’itinéraire** et importez le fichier.

![Planificateur d’itinéraire de FrameShift Command](images/fsc-route-planner.png)

---

## Le choisir et le suivre

| Dites | Ce qui se passe |
|---|---|
| *« Liste les itinéraires FrameShift »*, *« affiche mes itinéraires enregistrés »* | Vos itinéraires enregistrés sur l'overlay, numérotés, chacun marqué PORTE-VAISSEAUX ou NEUTRONS, dans l'ordre où le Planificateur d’itinéraire les liste. |
| *« Utilise l'itinéraire FrameShift 3 »*, *« suis l'itinéraire 3 »* | Charge l'itinéraire 3 et commence à le suivre. |
| *« Page suivante »*, *« page précédente »* | Tourne la page de la carte. |
| *« Ferme la liste des itinéraires »* | Range la carte. Les numéros marchent toujours. |

![Itinéraires FrameShift sur l'overlay](images/ei-overlay-fsc-routes.png)

Charger un itinéraire remplace l'itinéraire de porte-vaisseaux ou l'itinéraire à neutrons qu'Elite Intel avait tracé
avant. FrameShift Command commence aussi à le suivre, comme si vous aviez appuyé sur son bouton **Suivre l’itinéraire**,
et VEGA le dit. Si FrameShift Command refuse de le suivre (l'itinéraire a été prévu pour un autre vaisseau ou un autre
porte-vaisseaux), VEGA vous dit pourquoi, et le suit quand même.

Les itinéraires du Galaxy Plotter ne sont pas proposés : Elite Intel ne peut pas mettre un tel itinéraire dans le jeu.

### Un itinéraire de porte-vaisseaux

Pour votre propre porte-vaisseaux. Les porte-vaisseaux d'escadron ne sont pas proposés.

- **Votre porte-vaisseaux est sur l'itinéraire :** VEGA part de là où il se trouve.
- **Votre porte-vaisseaux est ailleurs :** elle trace sur Spansh l'approche du porte-vaisseaux jusqu'au début de
  l'itinéraire, avec le tritium et la charge de votre porte-vaisseaux, et l'itinéraire prend la suite. Si le début est
  à plus de 2 000 années-lumière du porte-vaisseaux, elle vous dit à quelle distance il est et ne trace rien.
- **Votre porte-vaisseaux est déjà au bout :** il n'y a rien à suivre.

VEGA donne la destination, le nombre de sauts et le tritium. Ensuite, suivez-le comme d'habitude :
*« programme la prochaine destination »* dans la carte galactique du porte-vaisseaux. Voir
[Navigation](Navigation-Assistance).

### Un itinéraire à neutrons

- **Vous êtes sur l'itinéraire :** VEGA part de là où vous êtes.
- **Vous êtes ailleurs :** le premier tracé vous emmène au début de l'itinéraire.

VEGA donne la destination et le nombre de points de passage. Ensuite, suivez-le comme d'habitude :
*« trace la route vers la prochaine étoile à neutrons »*.

---

## En cas de problème

| Vous entendez | Que faire |
|---|---|
| Aucun itinéraire de porte-vaisseaux ou de neutrons n'est enregistré dans FrameShift | Importez-en un dans le Planificateur d’itinéraire de FrameShift Command. |
| Cet itinéraire n'a pas d'adresses de système | Il a été importé depuis un fichier CSV. Téléchargez-le sur Spansh en JSON et importez-le à nouveau. |
| Cet itinéraire n'est plus enregistré dans FrameShift | Il a été supprimé dans FrameShift Command. Redemandez la liste. |
| Nous sommes déjà au bout de cet itinéraire | Il ne reste rien à suivre. |
| FrameShift suit un autre commandant que celui du jeu | Chargez le même commandant dans les deux applis. |
| FrameShift n'a pas répondu, ou n'est pas connecté | Voir [Avec Elite Intel](FrameShift-Elite-Intel#en-cas-de-problème). |
