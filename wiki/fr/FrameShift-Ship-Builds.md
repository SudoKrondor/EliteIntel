# FrameShift Command : configurations de vaisseau

Vous planifiez un vaisseau dans **Vaisseaux et configurations** de [FrameShift Command](FrameShift-Command) et vous
l'enregistrez. Ensuite, il vous faut les pièces. VEGA demande à FrameShift Command ce qui manque encore, trouve où
l'acheter, trace l'itinéraire et garde une liste d'achats sur l'overlay, en rayant les pièces à mesure que vous les
achetez.

![FrameShift Command, Vaisseaux et configurations, Configurations enregistrées](images/fsc-ship-builds.png)

---

## Choisir une configuration

| Dites | Ce qui se passe |
|---|---|
| *« Affiche mes configurations de vaisseau »* | Vos configurations enregistrées sur l'overlay, numérotées. Celles créées à partir du vaisseau que vous pilotez viennent en premier. |
| *« Pièces pour la configuration 2 »*, *« trouve les pièces pour la configuration 2 »* | Les boutiques pour la configuration 2. |
| *« Pièces pour ce vaisseau »*, *« utilise FrameShift pour trouver les pièces de ce vaisseau »* | Les boutiques pour la configuration créée à partir du vaisseau que vous pilotez. S'il y a plusieurs configurations pour cette coque, elles s'affichent sur la carte numérotée pour que vous choisissiez. |
| *« Page suivante »*, *« page précédente »* | Tourne la page de la carte. |
| *« Ferme la liste des configurations »* | Range la carte. Les numéros marchent toujours. |

Les configurations se choisissent par numéro, pas par nom. Deux configurations pour une même coque, c'est courant
(« Anaconda minage de cœur », « Anaconda minage laser »), et un numéro n'est jamais mal compris.

![Configurations de vaisseau sur l'overlay](images/ei-overlay-ship-builds.png)

Seules les configurations **enregistrées** comptent. Un brouillon non enregistré dans le Planificateur de
configurations n'est pas touché.

---

## Ce que VEGA calcule

FrameShift Command compare la configuration avec le vaisseau à partir duquel elle a été créée, ou avec le vaisseau que
vous pilotez, et range chaque pièce dans l'une de trois catégories :

- **À acheter :** pas installée, et pas entreposée.
- **Entreposée :** vous la possédez déjà. VEGA vous le dit, et ne vous envoie pas l'acheter.
- **Ingénierie seulement :** installée, mais pas encore modifiée comme le demande la configuration. Voir
  [Ingénierie](FrameShift-Engineering).

Ensuite VEGA trouve les boutiques, pour le vaisseau que vous pilotez en ce moment : sa plateforme d'atterrissage et sa
portée de saut. Vous n'avez pas besoin de piloter le vaisseau auquel les pièces sont destinées. Achetez et entreposez
un module là où il est vendu, puis transférez-le vers votre vaisseau ou votre porte-vaisseaux.

Elle prévoit jusqu'à trois arrêts, dans cet ordre :

1. **Engagé auprès d'une puissance ?** Le Stronghold Carrier le plus proche de cette puissance, s'il est à six sauts
   ou moins.
2. **Élite dans un rang ?** Jameson Memorial dans Shinrarta Dezhra, s'il est à six sauts ou moins.
3. **Ensuite** les stations qui ont le plus de pièces restantes, dans un rayon de 500 années-lumière, les plus proches
   d'abord. Seules comptent les stations dont les données d'équipement datent de moins de sept jours.

---

## Ce que vous entendez et voyez

Un seul résumé : combien de pièces, ce qu'elles coûtent au total (et votre solde, s'il ne suffit pas), le premier
arrêt et combien de pièces il propose, combien d'autres arrêts, et ce qu'aucun arrêt ne vend. Puis les pièces déjà
entreposées, les modules qui n'ont besoin que d'ingénierie, et qu'il vous faut d'abord la coque si vous n'en possédez
aucune.

VEGA trace l'itinéraire vers le premier arrêt et pose un rappel pour l'équipement sur place.

La liste d'achats s'affiche sur l'overlay : chaque arrêt, les pièces à y acheter, puis les pièces qu'aucun arrêt ne
vend. Elle s'affiche quand vous vous dirigez vers un arrêt, ou que vous êtes dans le système d'un arrêt, pour ne pas
cacher vos autres cartes le reste du temps.

![Liste d'achats sur l'overlay](images/ei-overlay-build-parts.png)

**Achetez une pièce, et elle sort de la liste**, que vous l'installiez ou que vous l'entreposiez, même quand la carte
est masquée. Rien à dire.

Pour voir ce qui reste, redemandez les pièces de la configuration : cela crée aussi une liste toute neuve.
*« Vide la liste d'achats »* l'abandonne.

Ensuite, modifiez-la : *« modifie la configuration 2 »*. Voir [Ingénierie](FrameShift-Engineering).

---

## Modules Guardian et Powerplay

- Les modules **Guardian** doivent d'abord être débloqués, auprès d'un courtier en technologie Guardian. Une fois
  débloqués, ils sont vendus sur les Stronghold Carriers, à Jameson Memorial, et dans les stations qui ont un courtier
  Guardian. Elite Intel ne peut pas savoir si vous en avez débloqué un, donc VEGA vous le rappelle.
- Les modules **Powerplay** ne sont vendus que sur les Stronghold Carriers de cette puissance, aux commandants engagés
  auprès d'elle qui ont assez de mérites. VEGA dit que l'achat dépend de votre rang Powerplay.

---

## En cas de problème

| Vous entendez | Que faire |
|---|---|
| FrameShift suit un autre commandant que celui du jeu | Chargez le même commandant dans les deux applis. |
| Il n'y a aucune configuration de vaisseau enregistrée dans FrameShift | Créez-en une dans **Vaisseaux et configurations** et enregistrez-la. |
| FrameShift n'a aucune configuration pour ce vaisseau | FrameShift Command ouvre son Planificateur de configurations, prêt à en commencer une. |
| FrameShift n'a pas encore d'équipement enregistré pour ce vaisseau | Montez à bord du vaisseau, ou ouvrez son équipement, pour que le journal l'enregistre. |
| FrameShift ne peut pas lire cette configuration | Ouvrez-la dans **Vaisseaux et configurations** : un élément ne correspond plus au catalogue. |
| FrameShift n'a pas encore chargé le journal | Attendez que FrameShift Command ait fini de lire vos journaux. |
| FrameShift affiche des données simulées | FrameShift Command est dans son rejeu simulé. Reconnectez-y votre dossier de journaux. |
| Il ne reste rien à acheter | Vous avez toutes les pièces. VEGA vous dit quand même ce qui est entreposé et ce qui demande de l'ingénierie. |
| Vous ne possédez pas encore cette coque | Achetez d'abord le vaisseau dans un chantier naval. Les pièces peuvent attendre en entrepôt. |
| FrameShift n'a pas répondu, ou n'est pas connecté | Voir [Avec Elite Intel](FrameShift-Elite-Intel#en-cas-de-problème). |
