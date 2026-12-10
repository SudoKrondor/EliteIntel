# FrameShift Command avec Elite Intel

Elite Intel est la voix. [FrameShift Command](FrameShift-Command) est le planificateur et le tableau de bord. Chacun
fonctionne seul. Lancez les deux, connectez-les, et vous planifiez dans FrameShift Command pendant que VEGA suit le plan
avec vous : elle ouvre ses pages, lui demande configurations, ingénieurs, itinéraires et cibles, affiche les réponses
sur l'[overlay HUD](UI-HUD-Overlay) d'Elite Intel, trace les itinéraires et pose les rappels.

![FrameShift Command et Elite Intel côte à côte](images/fsc-and-ei-side-by-side.png)

---

## Connecter les deux applis

Il n'y a rien à activer dans Elite Intel. C'est FrameShift Command qui établit la connexion, et elle est désactivée
tant que vous ne l'activez pas :

1. Lancez Elite Intel.
2. Dans FrameShift Command, ouvrez **Paramètres → Intégrations → Elite Intel**.
3. Activez **Activer la connexion Elite Intel**.

VEGA annonce quand FrameShift Command se connecte, et de nouveau quand il s'en va. Avec **Se reconnecter
automatiquement tant que c'est activé**, peu importe quelle appli vous lancez en premier : FrameShift Command continue
d'essayer et se connecte dès qu'Elite Intel est lancé.

![FrameShift Command, Paramètres, Intégrations, Elite Intel](images/fsc-settings-elite-intel.png)

Les deux applis communiquent par une connexion interne à votre ordinateur (`127.0.0.1`). Rien ne passe par internet,
et aucune des deux n'envoie à qui que ce soit ce qui vient de l'autre. Elite Intel doit tourner sur le même ordinateur
que FrameShift Command. L'adresse se trouve sous **Paramètres de connexion avancés**, et vous ne devriez jamais avoir
à la changer.

> Les services en ligne de FrameShift Command (Spansh, EDSM, Canonn, EliteHub et sa Recherche IA) s'activent et se
> désactivent dans les paramètres de FrameShift Command, chacun avec votre consentement. Elite Intel n'y touche pas.

---

## Une seule voix pour les deux applis

FrameShift Command peut parler lui aussi : ses annonces et les alertes de son HUD tactique. Avec **Parler via Elite
Intel** activé, ce qui est le cas dès le départ, VEGA les prononce avec la voix de votre vaisseau tant que les applis
sont connectées, et FrameShift Command n'utilise sa propre voix que lorsqu'elles ne le sont pas. Les deux applis ne
parlent jamais en même temps.

- **Tester la voix d’Elite Intel**, sous le même interrupteur, envoie une phrase de test. Vous devez l'entendre par
  Elite Intel.
- VEGA prononce les phrases de FrameShift Command mot pour mot, dans la langue dans laquelle FrameShift Command les a
  écrites.
- Vous pouvez couper la parole à une phrase ordinaire, comme à VEGA. Une alerte urgente va jusqu'au bout.
- C'est FrameShift Command qui choisit ce qu'il annonce. Pour en entendre moins, désactivez des catégories dans
  FrameShift Command, sous **Paramètres → Annonces vocales** et dans les réglages **Notifications** du HUD tactique.
  Voir [Paramètres, voix et confidentialité](FrameShift-Guide-Settings).

---

## Ce que font les deux ensemble

Tout ce qui suit fonctionne à la voix, et seulement quand FrameShift Command est connecté. Sans lui, VEGA ne propose
pas du tout ces commandes, si bien qu'aucune ne peut déclencher autre chose par erreur. Comme toutes les commandes de
VEGA, elles demandent que le jeu soit lancé et au premier plan.

| | Ce que vous obtenez |
|---|---|
| [Commande vocale](FrameShift-Voice-Control) | Ouvrir à la voix n'importe quelle page ou onglet de FrameShift Command, et activer ou désactiver son HUD tactique. |
| [Recherche HGE](FrameShift-HGE-Search) | Demander à FrameShift Command où trouver un matériau d'émission de haute qualité, voir les systèmes sur l'overlay, et rejoindre l'un d'eux par son numéro. |
| [Configurations de vaisseau](FrameShift-Ship-Builds) | Choisir une configuration enregistrée dans FrameShift Command. VEGA trouve où acheter les pièces manquantes, trace l'itinéraire et garde la liste d'achats sur l'overlay. |
| [Ingénierie](FrameShift-Engineering) | Modifier une configuration enregistrée : quels ingénieurs, dans quel ordre, et les matériaux qui vous manquent. Ou demander qui peut modifier l'un de vos modules. |
| [Itinéraires enregistrés](FrameShift-Saved-Routes) | Suivre un itinéraire de porte-vaisseaux ou à neutrons importé dans FrameShift Command. |
| [Alertes et Powerplay](FrameShift-Saved-Places) | Rejoindre le système d'une alerte de marché, ou une cible Powerplay enregistrée dans FrameShift Command. |

Chaque appli suit le journal du jeu de son côté. Si l'une se trompe, l'autre n'en est pas affectée. FrameShift Command
suit un seul commandant à la fois : s'il en suit un autre que celui avec lequel vous jouez, VEGA le signale et ne fait
rien.

---

## Toutes les commandes

Inutile de les dire mot pour mot. Ce sont des exemples : dites ce que vous voulez, et VEGA comprend. Les mots entre
*[crochets]* sont à compléter vous-même. L'[onglet Actions → Commandes intégrées](UI-Actions-Tab) d'Elite Intel les
liste aussi, avec les phrases dans votre langue.

### Pages et HUD tactique

| Dites | Ce qui se passe |
|---|---|
| *« Ouvre matériaux dans FrameShift »* | FrameShift Command affiche cette page. N'importe quelle page de son menu. |
| *« Affiche l'onglet manufacturés dans FrameShift »* | La page, sur cet onglet. |
| *« Désactive le HUD FrameShift »*, *« masque le HUD tactique »* | Désactive le HUD tactique de FrameShift Command. |
| *« Active le HUD FrameShift »*, *« affiche le HUD tactique »* | Le réactive. |

### Recherche HGE

| Dites | Ce qui se passe |
|---|---|
| *« Utilise FrameShift pour trouver [matériau] »* | La Recherche d’HGE de FrameShift Command cherche, et les systèmes s'affichent sur l'overlay. |
| *« Utilise FrameShift pour trouver [matériau] dans un rayon de [200] années-lumière »* | Pareil, dans ce rayon. |
| *« Navigue vers le candidat [3] »* | Trace l'itinéraire vers ce système. |
| *« Affiche la liste HGE »* / *« ferme la liste des candidats »* | Fait revenir la carte, ou la range. |

### Configurations et pièces

| Dites | Ce qui se passe |
|---|---|
| *« Affiche mes configurations de vaisseau »* | Vos configurations enregistrées sur l'overlay, numérotées. |
| *« Pièces pour la configuration [2] »*, *« trouve les pièces pour la configuration [2] »* | Trouve les boutiques, trace l'itinéraire vers la première, affiche la liste d'achats sur l'overlay. |
| *« Pièces pour ce vaisseau »*, *« utilise FrameShift pour trouver les pièces de ce vaisseau »* | Pareil, pour la configuration créée à partir du vaisseau que vous pilotez. |
| *« Ferme la liste des configurations »* | Range la carte des configurations. Les numéros marchent toujours. |
| *« Vide la liste d'achats »* | Abandonne la liste d'achats. |

### Ingénierie

| Dites | Ce qui se passe |
|---|---|
| *« Modifie la configuration [2] »*, *« ingénieurs pour la configuration [2] »* | Le plan d'ingénierie de cette configuration : itinéraire vers le premier ingénieur, plan sur l'overlay. |
| *« Quelle ingénierie reste sur ce vaisseau ? »* | Le plan pour la configuration créée à partir du vaisseau que vous pilotez. |
| *« Trouve un négociant pour mes matériaux d'ingénierie »* | Trace l'itinéraire vers le négociant de matériaux le plus proche pour les échanges que propose le plan. |
| *« Efface le plan d'ingénierie »* | Abandonne le plan. |
| *« Qui peut modifier mon [réacteur FSD] au grade [5] ? »*, *« ingénieur le plus proche pour mes [boucliers] »* | Les ingénieurs qui peuvent travailler sur ce module installé, sur l'overlay. |
| *« Naviguer vers l'ingénieur [2] »* | Trace l'itinéraire vers cet ingénieur et pose un rappel. |
| *« Ferme la liste des ingénieurs »* | Range la carte. Les numéros marchent toujours. |

### Itinéraires enregistrés

| Dites | Ce qui se passe |
|---|---|
| *« Liste les itinéraires FrameShift »*, *« affiche mes itinéraires enregistrés »* | Vos itinéraires de porte-vaisseaux et à neutrons sur l'overlay, numérotés. |
| *« Utilise l'itinéraire FrameShift [3] »*, *« suis l'itinéraire [3] »* | Charge cet itinéraire et commence à le suivre. |
| *« Ferme la liste des itinéraires »* | Range la carte. Les numéros marchent toujours. |

### Alertes de marché et Powerplay

| Dites | Ce qui se passe |
|---|---|
| *« Emmène-moi là-bas »*, *« trace la route là-bas »*, *« mets le cap là-bas »* | Dans les deux minutes qui suivent une alerte de marché de FrameShift Command : trace l'itinéraire vers ce système. |
| *« Montre mes cibles Powerplay »* | Si vous êtes engagé : les cibles enregistrées dans FrameShift Command, sur l'overlay, numérotées. |
| *« Naviguer vers la cible Powerplay [4] »* | Trace l'itinéraire vers cette cible. |
| *« Ferme la liste des cibles Powerplay »* | Range la carte. Les numéros marchent toujours. |

### Toutes les listes numérotées

Les candidats, configurations, ingénieurs, itinéraires et cibles Powerplay sont des listes numérotées sur l'overlay,
comme les signets d'Elite Intel. Une seule est à l'écran à la fois, et ces phrases agissent sur celle qui s'y trouve :

| Dites | Ce qui se passe |
|---|---|
| *« Page suivante »*, *« page précédente »* | Tourne la page de la liste à l'écran. |
| *« Navigue vers le numéro [3] »* | La ligne 3 des candidats, ingénieurs, cibles Powerplay ou signets à l'écran. |

Une liste reste en mémoire jusqu'à ce qu'une nouvelle liste du même type la remplace. Fermer sa carte, ou la laisser se
fermer d'elle-même, garde les numéros valables : *« navigue vers le candidat 3 »* mène toujours au candidat 3.

Les listes s'affichent sur l'overlay, ou sur votre téléphone avec l'[appli HUD pour téléphone](Mobile-HUD). Sans
aucun des deux, VEGA dit combien elle en a trouvé et vous demande d'activer l'overlay pour les voir numérotées.

---

## Langues

FrameShift Command existe en anglais, français, allemand, espagnol, russe et portugais brésilien. Chaque nom reste
dans la langue où vous le voyez :

- **Modules, matériaux et plans de modification** s'écrivent comme votre client de jeu les affiche, si bien qu'une
  pièce sur l'overlay ressemble à ce que montre l'écran d'équipement.
- **Les pages et onglets de FrameShift Command** portent le nom que FrameShift Command leur donne. Appelez une page
  par ce nom.
- **Tout le reste**, VEGA le dit dans la langue d'Elite Intel.

Si vous utilisez Elite Intel en italien, en ukrainien ou en portugais, les noms du jeu arrivent dans la langue de
votre client de jeu, comme partout ailleurs dans Elite Intel.

---

## En cas de problème

| Vous entendez | Que faire |
|---|---|
| Rien du tout : la commande fait autre chose, ou rien | FrameShift Command n'est pas connecté. Vérifiez **Paramètres → Intégrations → Elite Intel** dans FrameShift Command. |
| FrameShift n'est pas connecté | Lancez FrameShift Command et activez **Activer la connexion Elite Intel**. |
| FrameShift n'a pas répondu | FrameShift Command est occupé ou bloqué. Réessayez. Redémarrez-le si cela se répète. |
| FrameShift suit un autre commandant que celui du jeu | Passez FrameShift Command sur le commandant avec lequel vous jouez. |
| Deux voix à la fois | Activez **Parler via Elite Intel** dans FrameShift Command. |

Quand vous signalez un problème avec les deux applis sur notre [chat Matrix](https://app.element.io/#/room/#krondor:matrix.org),
indiquez la version de chacune.
