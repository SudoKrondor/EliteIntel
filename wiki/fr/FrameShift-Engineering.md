# FrameShift Command : ingénierie

[FrameShift Command](FrameShift-Command) connaît les plans de modification, les ingénieurs, où ils travaillent, ceux que
vous avez débloqués et les matériaux que vous avez. Demandez à la voix, et VEGA en fait un voyage : quel ingénieur
d'abord, quoi fabriquer chez lui, et quels matériaux vous manquent encore.

---

## Modifier une configuration enregistrée

L'étape qui suit l'[achat des pièces](FrameShift-Ship-Builds) : votre configuration demande une ingénierie que vos
modules n'ont pas encore.

| Dites | Ce qui se passe |
|---|---|
| *« Modifie la configuration 2 »*, *« ingénieurs pour la configuration 2 »* | Le plan d'ingénierie de la configuration 2 de votre [liste des configurations](FrameShift-Ship-Builds#choisir-une-configuration). |
| *« Quelle ingénierie reste sur ce vaisseau ? »*, *« modifie ce vaisseau avec FrameShift »* | Le plan pour la configuration créée à partir du vaisseau que vous pilotez. S'il y a plusieurs configurations pour cette coque, elles s'affichent sur la carte numérotée pour que vous choisissiez. |
| *« Trouve un négociant pour mes matériaux d'ingénierie »* | Trace l'itinéraire vers le négociant de matériaux le plus proche pour les échanges que propose le plan. |
| *« Efface le plan d'ingénierie »* | Abandonne le plan. |

FrameShift Command ouvre son **Planificateur d'ingénierie** pendant qu'il répond. Il ne fait que lire : il n'épingle
aucun plan et ne change rien.

### Ce que FrameShift Command calcule

Il compare la configuration avec le vaisseau à partir duquel elle a été créée, ou avec le vaisseau que vous pilotez.
Un module est écarté quand le même module dans cet emplacement a déjà le plan de modification, au grade demandé ou
plus, avec l'effet expérimental quand la configuration en demande un. Pour chaque module restant, il choisit
l'ingénieur : un qui propose ce module à ce grade, ceux que vous avez débloqués d'abord, puis le plus proche.

### Ce que vous entendez et voyez

VEGA dit combien de modules sont à modifier, chez combien d'ingénieurs, et le premier arrêt : l'ingénieur débloqué le
plus proche qui a du travail pour vous, avec le nombre de modules à faire chez lui. Puis, selon le cas :

- que des ingénieurs dont le plan a besoin sont encore verrouillés, et que **Ingénierie → Arbre de déblocage** dans
  FrameShift Command explique comment les débloquer (*« ouvre l'arbre de déblocage dans FrameShift »*) ;
- un module qu'aucun ingénieur ne peut amener au grade que demande la configuration ;
- combien de matériaux vous manquent, et combien d'entre eux un échange couvre.

Elle trace l'itinéraire vers le premier arrêt et y pose un rappel avec les plans et les grades à fabriquer.

Le plan s'affiche sur l'overlay sous le titre **INGÉNIERIE** : un en-tête par ingénieur avec son système, les modules à
fabriquer chez lui avec plan et grade, puis les modules qu'aucun ingénieur ne peut faire, les matériaux qui vous
manquent avec la quantité que vous avez, et les échanges. Comme la liste d'achats, il s'affiche quand vous vous dirigez
vers l'un de ses ingénieurs, ou que vous êtes dans ce système, pour ne pas cacher vos autres cartes le reste du temps.

![Plan d'ingénierie sur l'overlay](images/ei-overlay-build-engineering.png)

**Fabriquez un module jusqu'à son grade, et il sort du plan.** Rien à dire.

### Matériaux manquants

FrameShift Command propose des échanges à partir des matériaux que vous avez en surplus et dont le plan n'a pas besoin,
au plus un pour chaque matériau qui vous manque. Dites *« trouve un négociant pour mes matériaux d'ingénierie »*, et
VEGA trace l'itinéraire vers le négociant de matériaux le plus proche du bon type (bruts, manufacturés ou encodés),
avec les échanges dans le rappel d'arrivée.

---

## Trouver un ingénieur pour un module

- *« Qui peut modifier mon réacteur FSD au grade 5 ? »*
- *« Ingénieur le plus proche pour mes boucliers. »*
- *« Trouve un ingénieur pour mes propulseurs. »*
- *« Quels ingénieurs travaillent sur les répartiteurs de puissance ? »*

VEGA sait de quel module vous parlez d'après ce que votre vaisseau a d'installé. Les abréviations marchent : FSD,
AFMU, SCB, HRP, MRP, DSS. *« Boucliers »*, c'est le générateur de bouclier, pas la réserve de cellules d'énergie.
N'indiquez aucun grade, et vous obtenez tous les ingénieurs qui travaillent dessus.

FrameShift Command répond avec les ingénieurs qui le proposent, ceux que vous avez débloqués d'abord, puis les plus
proches, jusqu'à douze. VEGA dit combien il y en a et lequel des débloqués est le plus proche, et les affiche sur
l'overlay sous le titre **INGÉNIEURS**, numérotés : chacun avec le grade qu'il propose, son système et sa distance, et
**VERROUILLÉ** sur ceux que vous n'avez pas encore débloqués.

| Dites | Ce qui se passe |
|---|---|
| *« Naviguer vers l'ingénieur 2 »*, ou *« navigue vers le numéro 2 »* | Trace l'itinéraire et pose un rappel à la base de l'ingénieur, avec le module et le grade. |
| *« Page suivante »*, *« page précédente »* | Tourne la page de la carte. |
| *« Ferme la liste des ingénieurs »* | Range la carte. Les numéros marchent toujours. |

Si un seul ingénieur peut le faire, VEGA trace l'itinéraire tout de suite. Si l'ingénieur est verrouillé, elle le
précise en traçant l'itinéraire.

Pour un module que vous n'avez pas installé, cherchez-le plutôt sur la page **Ingénierie** de FrameShift Command.

---

## En cas de problème

| Vous entendez | Que faire |
|---|---|
| Plus rien à modifier | Chaque module est modifié comme le demande la configuration. |
| Aucun ingénieur ne propose le module à ce grade | Demandez un grade plus bas, ou vérifiez le plan de modification dans FrameShift Command. |
| Aucun ingénieur ne travaille sur le module | Ce module ne peut pas être modifié. |
| Aucun module de ce type n'est installé sur ce vaisseau | Nommez un module que vous avez installé. |
| Je ne connais pas encore les modules de ce vaisseau | Ouvrez l'équipement, ou rechargez le jeu, pour que le journal enregistre l'équipement du vaisseau. |
| FrameShift suit un autre commandant que celui du jeu | Chargez le même commandant dans les deux applis. |
| FrameShift n'a pas répondu, ou n'est pas connecté | Voir [Avec Elite Intel](FrameShift-Elite-Intel#en-cas-de-problème). |

Les effets expérimentaux sont nommés en anglais, quelle que soit votre langue : ils n'ont pas encore de traduction.
