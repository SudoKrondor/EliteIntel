# FrameShift Command : HUD tactique et superpositions

Le **HUD tactique** dessine des panneaux par-dessus votre cockpit : ce dont vous avez besoin pour le minage,
l'exobiologie ou le combat, et des cartes d'alerte en direct, lus dans le journal du jeu. Il est expérimental.
FrameShift Command a aussi quelques fenêtres plus petites qui restent par-dessus le jeu ; elles sont listées à la fin
de cette page.

---

## Ce qu'affiche le HUD

Le HUD a une disposition par activité. Chacune a un bandeau en haut qui nomme le mode, des panneaux à gauche et à
droite, un bandeau en bas, et les cartes d'alerte.

| Disposition | Gauche | Droite | Bas |
|---|---|---|---|
| **Minage** | Votre dernier scan de prospection | La session de minage : cargaison, drones, raffiné, noyaux | L'expédition de minage |
| **Exobiologie** | Suivi des échantillons : espèce, progression | Relevé de surface : position, cap, altitude | L'expédition |
| **Combat** | Renseignements sur la cible | Votre état défensif | Missions de combat et session |
| **Notifications** | Relevé du vaisseau : boucliers, coque, carburant, cargaison | Navigation | Votre position |

La disposition Minage a aussi un repère **Conseil de prospection**. Le HUD choisit la disposition d'après ce que vous
faites (voir [HUD adaptatif](#hud-adaptatif-et-réalité-virtuelle)).

![HUD tactique par-dessus le cockpit pendant le minage](images/fsc-guide-tactical-hud.png)

---

## L'activer

1. Vérifiez que le journal est connecté (**Paramètres → Connexion au journal**).
2. Réglez le jeu en mode sans bordure ou fenêtré.
3. Ouvrez **Paramètres → HUD tactique — expérimental** et activez **Activer le HUD tactique**.

Le HUD démarre aussitôt avec les données de votre journal en direct, puis à chaque démarrage de FrameShift Command,
jusqu'à ce que vous le désactiviez. Le désactiver arrête le HUD et conserve vos dispositions. L'onglet **Vue
d'ensemble** propose **Démarrer**, **Arrêter** et **Redémarrer** si vous en avez besoin.

### L'essayer avec des données de démonstration

Dans **Vue d'ensemble**, cliquez sur **Lancer le mode de test du prototype**. Le HUD affiche des données de
démonstration, marquées **DONNÉES DE DÉMONSTRATION**, pour que vous puissiez le voir sans voler. **Moniteur de test
de bureau** choisit l'écran utilisé dans ce mode (−1 est votre écran principal). Cliquez sur **Démarrer** pour
revenir aux données en direct.

---

## L'agencer

L'**Aperçu du cockpit**, à gauche des paramètres, montre le HUD tel qu'il apparaîtra. Choisissez **Minage**,
**Exobiologie**, **Combat** ou **Notifications** au-dessus pour sélectionner la disposition que vous modifiez. Faites
glisser un panneau dans l'aperçu pour le déplacer, ou sélectionnez-le et utilisez les touches fléchées.

Dans l'onglet **Éditeur de disposition** :

- **Panneau à éditer** : le panneau gauche ou droit, le bandeau du haut ou du bas, ou le **Conseil de prospection**
  (Minage uniquement). Chacun peut être masqué avec son interrupteur d'affichage.
- **Échelle des panneaux**, **Opacité des panneaux**, **Horizontal %** et **Vertical %**. Les panneaux latéraux ont
  aussi **Rotation (axe Y)** et **Inclinaison**, pour s'accorder à l'angle de votre cockpit.
- **Thème** : **Couleur d'accent du HUD** (orange par défaut), **Opacité du HUD**, **Opacité du fond**, **Taille de
  texte à 1080p**, **Épaisseur de la bordure** et **Intensité de la lueur**.
- **Restaurer cette disposition** réinitialise la disposition que vous modifiez. **Rétablir les valeurs par défaut du
  HUD**, en bas de la page, réinitialise tout.

Les **Profils de disposition** gardent des ensembles complets de dispositions, par exemple un par écran. Saisissez un
**Nom du profil** et cliquez sur **Enregistrer les dispositions actuelles**. Choisissez un **Profil enregistré** et
cliquez sur **Charger les dispositions** pour y revenir.

---

## Notifications

L'onglet **Notifications** règle les cartes d'alerte du HUD. Elles sont distinctes des fenêtres contextuelles de
FrameShift Command.

- **Préréglage des notifications** : **Équilibré** (par défaut), **Minimal**, **Critiques uniquement**, ou un
  préréglage adapté au **Minage**, à l'**Exobiologie**, au **Combat** ou à l'**Exploration spatiale**. Modifier
  vous-même une règle le passe en **Personnalisé**.
- **Afficher les notifications en direct**, **Notifications compactes**, et **Résumer les alertes manquées** (le
  nombre d'alertes que vous avez manquées pendant que le HUD était masqué).
- **Confidentialité pour le streaming**, activé par défaut, masque le détail des communications et des avis
  d'escadrille.
- **Lire à voix haute les notifications éligibles** lit les alertes à voix haute. Il faut que la catégorie **Autres**
  soit activée dans **Paramètres → Annonces vocales**.
- **Règles par catégorie** : choisissez une **Catégorie de notification** (sécurité du vaisseau, minage, combat,
  missions, etc.) et activez-la ou désactivez-la, réglez sa **Priorité minimale**, un **Délai de réactivation de la
  catégorie** et la durée d'affichage de ses cartes.
- **Historique des notifications en direct** liste les alertes passées, avec recherche et filtres. Il est effacé à la
  fermeture de FrameShift Command, sauf si vous activez **Conserver l'historique entre les redémarrages**.

---

## Visibilité

Le HUD se masque tout seul dans les menus et les cartes, il ne couvre donc jamais la carte de la galaxie, les
services de la station, le FSS, etc. L'onglet **Visibilité** les liste sous forme d'interrupteurs, tous activés par
défaut, plus **Masquer quand le jeu perd le focus**. Il se masque aussi quand le jeu est réduit.

Certains écrans ne donnent aucun signal que le HUD puisse lire, comme le menu Échap et les caméras externes. Pour
ceux-là, réglez un **Raccourci de masquage d'urgence** : il est **Non assigné** au départ ; choisissez-en un de
Ctrl+Maj+F1 à Ctrl+Maj+F12. Si un autre programme utilise cette touche, la page le signale ; choisissez-en une autre.
Le raccourci, ou le bouton **Masquage d'urgence**, masque aussitôt le HUD. Il reste masqué jusqu'à ce que vous
cliquiez sur **Reprendre dès que possible**.

---

## HUD adaptatif et réalité virtuelle

Le **HUD adaptatif** choisit la disposition d'après ce que vous faites : minage, exobiologie, combat, voyage,
commerce. Réglez **Mode HUD demandé** sur **Automatique**, ou verrouillez une disposition. Un **Préréglage adaptatif**
(**Équilibre intelligent**, **Axé sur le combat**, **Axé sur l'exploration** et d'autres) règle ce qu'il surveille et
la facilité avec laquelle le combat prend le dessus.

La **Réalité virtuelle** affiche les panneaux dans votre casque via SteamVR. Lancez SteamVR, puis réglez la **Cible
d'affichage** sur **VR uniquement**, **Bureau et VR** ou **Automatique** (**Bureau uniquement** est le réglage par
défaut). Sous **Disposition spatiale**, vous placez chaque panneau autour de vous ; le centre de votre champ de vision
reste dégagé.

---

## Plateformes

- **Windows** : jouez en mode sans bordure ou fenêtré.
- **Linux** : il faut une session X11 avec un compositeur, ou XWayland sur un bureau Wayland, avec le jeu (Proton)
  dans le même XWayland. Une session Wayland native sans XWayland est refusée.
- Le plein écran exclusif n'est pris en charge sur aucun des deux systèmes.

En cas de problème, l'onglet **Diagnostic** donne des conseils. Sous **Examiner le rapport d'assistance**,
**Télécharger le rapport d'assistance** enregistre un rapport à envoyer à l'auteur de FrameShift Command.

---

## Autres superpositions

| Fenêtre | Ce que c'est | L'activer | Plateformes |
|---|---|---|---|
| HUD tactique | Les panneaux de cockpit de cette page | **Paramètres → HUD tactique — expérimental → Activer le HUD tactique** | Windows, Linux |
| Superposition de saut du porte-vaisseaux | Le compte à rebours de saut de votre porte-vaisseaux, toujours au premier plan | Page Porte-vaisseaux → **Afficher la superposition de saut** | Windows, Linux |
| HUD de navigation | Le système suivant de l'itinéraire que vous suivez | Page Navigation → engrenage → **Afficher le HUD** | Windows uniquement |
| Fenêtres de découverte en jeu | Les alertes de FrameShift Command affichées par-dessus le jeu | **Paramètres → Notifications et superposition → Affichage des fenêtres contextuelles → Destination des notifications** | Windows uniquement |
| Suivi de surface / Suivi d'exobiologie | Une boussole vers un site de matériau ou un organisme, dans sa propre fenêtre | Matériaux → **Suivi** ; Exploration → **Détacher le suivi** | Windows, Linux |

Aucune ne touche au jeu lui-même. Toutes nécessitent le mode sans bordure ou fenêtré. Voir
[Planificateur d'itinéraire et porte-vaisseaux](FrameShift-Guide-Navigation-Carrier) pour la superposition du
porte-vaisseaux et le HUD de navigation, [Paramètres](FrameShift-Guide-Settings) pour les fenêtres contextuelles, et
[Exploration](FrameShift-Guide-Exploration) et [Matériaux et ingénierie](FrameShift-Guide-Materials-Engineering) pour
les suivis.

---

## Avec Elite Intel

Dites *« Désactive le HUD FrameShift »* ou *« Affiche le HUD tactique »* : voir
[Commande vocale](FrameShift-Voice-Control#activer-ou-désactiver-le-hud-tactique). Avec Elite Intel connecté, les
alertes parlées du HUD arrivent avec la voix de VEGA : voir
[Une seule voix pour les deux applis](FrameShift-Elite-Intel#une-seule-voix-pour-les-deux-applis).
