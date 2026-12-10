# FrameShift Command : tableau de bord

Le tableau de bord est la console d'information de bord de FrameShift Command : votre commandant et votre vaisseau,
le système où vous êtes, la station où vous vous trouvez, et ce que vous avez trouvé dans ce système pendant cette
visite. Tout vient du journal du jeu, il fonctionne donc hors ligne.

![Tableau de bord de FrameShift Command](images/fsc-guide-dashboard.png)

---

## Les panneaux

Survolez une valeur pour voir d'où elle vient et de quand elle date. Une valeur que le journal n'a pas encore donnée à
FrameShift Command affiche **Indisponible** ou inconnu ; FrameShift Command ne devine pas.

### COMMANDANT / VAISSEAU

Votre nom, votre rang, l'**Allégeance de la puissance**, l'**Escadron**, le **Solde** et la **Rép. locale**, avec le
vaisseau que vous pilotez et sa **Portée de saut**, sa **Capacité de soute**, sa **Capacité de carburant**,
l'**Intégrité de la coque**, la **Puissance du bouclier**, le **Coût de rachat** et le **DPS (rafale)**. Une portée de
saut marquée **max.** est le maximum donné par le jeu lui-même, pas une valeur pour votre chargement actuel.
**Configuration actuelle** ouvre le vaisseau dans [Vaisseaux et configurations](FrameShift-Guide-Ships-Builds).

### SYSTÈME ACTUEL

L'**Allégeance**, le **Gouvernement**, la **Sécurité**, l'**Économie**, la **Population** et la **Faction dirigeante**
du système, ses coordonnées, et combien de corps, de corps à anneaux et de stations vous y avez observés. Ces nombres
sont ce que votre journal a vu, pas un recensement complet. L'étoile à côté du nom met le système en favori. **Voir
les détails du système** l'ouvre dans la [Recherche de systèmes](FrameShift-Guide-System-Search).

L'image radar est décorative, et les illustrations du système et de la station ne montrent pas le vrai lieu.

### Le panneau de station

Son titre dit où vous êtes : **STATION D'AMARRAGE**, **POSITION ACTUELLE — NON AMARRÉ** ou
**POSITION ACTUELLE — À PIED**. Une fois amarré, il affiche le type de la station, sa distance à l'étoile d'arrivée,
sa faction, les **Plateformes d'atterrissage** et l'**État de la station**, puis les tuiles des **Services de la
station**. Vous pouvez aussi mettre une station en favori avec l'étoile.

Les tuiles montrent les services que la station a annoncés. Une tuile allumée sur laquelle on peut cliquer ouvre la
page correspondante :

| Tuile | Ouvre |
|---|---|
| **Équipement** | La recherche de modules dans la [Recherche de systèmes](FrameShift-Guide-System-Search#trouver-le-vendeur-le-plus-proche-dun-module) |
| **Chantier naval** | [Vaisseaux et configurations](FrameShift-Guide-Ships-Builds) |
| **Marché des marchandises** | [Marchandises](FrameShift-Guide-Trade#marchandises) |
| **Tableau des missions** | [Missions](FrameShift-Guide-Trade#missions) |
| **Négociants** | Les négociants en matériaux et les courtiers en technologie dans la [Recherche de systèmes](FrameShift-Guide-System-Search) |

FrameShift Command ne déduit jamais les services d'une station de son type. Si le journal n'a pas de liste de
services, il indique **Aucune liste de services vérifiée n'est disponible.** Avec EDSM activé (**Paramètres →
Services et confidentialité → EDSM**), il consulte aussi le signalement communautaire d'EDSM pour la station et marque
ces données **Signalé par la communauté**. Les données du journal sont marquées **Confirmé par le journal**.

### RECHERCHE IA / ASSISTANT

Une zone pour poser une question, comme « négociant en matériaux le plus proche ». Appuyer sur la flèche ouvre la
**Recherche IA** avec votre question déjà remplie ; elle n'est pas envoyée tant que vous ne l'envoyez pas vous-même.
Il faut votre propre clé OpenAI et votre consentement. D'ici là, la zone affiche **Facultatif · à configurer dans les
Paramètres**. Voir [Recherche IA](FrameShift-Guide-Settings#recherche-ia).

### Bouton d'itinéraire

Quand un itinéraire est tracé sur la carte de la galaxie, la barre d'outils affiche **Itinéraire d'exploration · N
points de passage**. Il ouvre l'itinéraire dans [Exploration](FrameShift-Guide-Exploration).

---

## Découvertes du système actuel

En bas, **Découvertes du système actuel** rassemble ce que FrameShift Command a remarqué dans ce système pendant cette
visite, en trois panneaux :

- **Minage :** points chauds et anneaux vierges. **Ouvrir Minage** mène à [Minage](FrameShift-Guide-Mining-Combat).
- **HGE :** émissions de haute qualité confirmées et prévues. **Ouvrir Recherche d'HGE** mène à la
  [Recherche d'HGE](FrameShift-Guide-System-Search#recherche-dhge).
- **Exobiologie :** une carte de résumé quand la vie est possible ici. **Ouvrir Exploration** affiche les détails.

Marquez une entrée comme lue, ou écartez-la. Le X en haut d'un panneau vide ce panneau pour cette visite. Faites
glisser le bord inférieur pour agrandir ou réduire la fenêtre ; le bouton de réinitialisation lui rend sa hauteur
automatique.

---

## Avis d'arrivée

Quand vous sautez dans un système, FrameShift Command vous dit ce qu'il y a de bon à savoir :

| Avis | Quand |
|---|---|
| **Émissions de haute qualité confirmées** | Votre journal montre dans ce système une HGE qui n'a pas expiré. L'avis indique le temps restant. |
| **Matériaux HGE potentiels** | L'état de faction et l'allégeance du système correspondent aux règles d'un matériau HGE. C'est une prévision, pas un signal. |
| **Point chaud de minage vierge identifié** / **Point chaud de minage détecté** | Vous avez cartographié ici un anneau avec des points chauds, ou, avec Spansh activé, Spansh en signale pour ce système. |

Un avis apparaît sous forme de petite carte pendant quelques secondes. **Ouvrir les détails** vous emmène au bon
endroit : une HGE confirmée vers **Confirmé dans le système actuel** de la Recherche d'HGE, une HGE prévue vers
**Trouver des systèmes candidats** avec le matériau déjà rempli, un avis de minage vers Minage. Plusieurs arrivées
se mettent en file. Chaque avis va aussi dans les Découvertes du système actuel, pour que vous puissiez le lire plus
tard.

Les avis ne viennent que du jeu en direct. Ils ne se déclenchent pas pour l'historique de votre journal, dans le
rejeu simulé, ni pour le système où vous êtes quand FrameShift Command démarre : il faut d'abord un saut.

Les HGE prévues dépendent d'états de faction qui changent, et les signalements de Spansh peuvent être dépassés.

### Paramètres des fenêtres contextuelles

Sous **Paramètres → Notifications et superposition** :

- **Destination des notifications :** **FrameShift Command uniquement** (par défaut), **Superposition en jeu
  d'Elite Dangerous uniquement**, **Application et superposition en jeu**, ou **Fenêtres contextuelles
  désactivées**. Sans fenêtres contextuelles, les avis vont quand même dans les Découvertes du système actuel.
- **Durée des fenêtres contextuelles :** 3, 5 ou 10 secondes. **Émettre un seul son de notification** ajoute un son.
- **Catégories de notifications :** désactivez **HGE** ou **Minage** pour ne plus recevoir du tout ces avis.

Les options de superposition en jeu affichent les cartes par-dessus le jeu lui-même. Elles sont **Windows
uniquement** : sous Linux, les avis ne s'affichent que dans FrameShift Command. Voir
[Paramètres](FrameShift-Guide-Settings#notifications-et-superposition) pour l'écran, la position et la taille.
FrameShift Command peut aussi prononcer les avis HGE et de minage une fois les
[annonces vocales](FrameShift-Guide-Settings#annonces-vocales) activées.

---

## MATÉRIAUX COLLECTÉS

Quand vous ramassez des matériaux en jouant, un avis **MATÉRIAUX COLLECTÉS** apparaît en haut du tableau de bord. Il
liste vos dernières collectes avec la quantité détenue par rapport à la limite, et l'**espace restant**. Il disparaît
au bout de 30 secondes, ou fermez-le avec son X.

---

## Personnaliser

**Personnaliser**, dans la barre d'outils, ouvre les réglages du tableau de bord. Appuyez sur **Terminé** pour les
fermer.

- **Espacement :** **Compact** ou **Aéré**.
- **Afficher les services de station non listés :** montre aussi les services qu'une station n'a pas annoncés, grisés
  et marqués **Non listé**.
- **Enregistrer la disposition**, **Charger la disposition enregistrée** et **Rétablir par défaut** conservent et
  restaurent la disposition de votre tableau de bord. Les dispositions sont gardées dans le stockage de la fenêtre de
  l'application, pas dans la base de données, une sauvegarde de la base ne les contient donc pas.

---

## Avec Elite Intel

Dites *« Ouvre le tableau de bord dans FrameShift »* et VEGA amène FrameShift Command sur cette page. Avec les
annonces vocales activées et **Parler via Elite Intel** activé, VEGA prononce les avis d'arrivée avec la voix de votre
vaisseau. Voir [Commande vocale](FrameShift-Voice-Control) et
[FrameShift Command avec Elite Intel](FrameShift-Elite-Intel).
