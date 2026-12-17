# FrameShift Command : planificateur d'itinéraire et porte-vaisseaux

Le **Planificateur d'itinéraire** suit un itinéraire à neutrons ou de porte-vaisseaux que vous avez tracé sur
[Spansh](https://spansh.co.uk), étape par étape, au fil de vos arrivées. La page **Porte-vaisseaux** affiche votre
propre porte-vaisseaux : où il se trouve, son prochain saut et ses services, avec une fenêtre de compte à rebours qui
reste par-dessus le jeu. Les deux fonctionnent hors ligne, à partir du journal du jeu.

---

## Planificateur d'itinéraire

Ouvrez **Navigation** dans le menu (sous **OPÉRATIONS**). La page a pour titre **Planificateur d'itinéraire**.
FrameShift Command ne trace pas d'itinéraires lui-même et n'en trace jamais dans le jeu : il importe un itinéraire
terminé depuis Spansh et en suit la progression.

### Obtenir un itinéraire sur Spansh

1. Sur spansh.co.uk, tracez un itinéraire avec le **Neutron Plotter** ou le planificateur **Fleet Carrier**.
2. Téléchargez l'itinéraire terminé au format **JSON**. C'est le format à utiliser.

Un fichier CSV fonctionne aussi dans FrameShift Command, mais seulement avec des en-têtes de colonnes en anglais, et
il ne contient pas les adresses des systèmes. Elite Intel ne peut pas suivre un itinéraire sans elles : un itinéraire
importé depuis un CSV peut donc être suivi ici, mais pas piloté à la voix. Les itinéraires du Galaxy Plotter et les
listes de corps d'exploration sont refusés : utilisez un export du Neutron Plotter ou du planificateur Fleet Carrier.

### L'importer

1. Cliquez sur **Importer un fichier Spansh** et choisissez le fichier. Il est lu sur votre ordinateur ; rien ne
   part en ligne. Le fichier peut faire jusqu'à 2 Mo, avec 2 à 2 000 systèmes.
2. L'aperçu **Importer un itinéraire** affiche le nombre d'étapes, le départ et l'arrivée, et s'il s'agit de **Sauts
   du porte-vaisseaux** ou de **Points de passage du vaisseau**. Vérifiez la liste **Étapes de l'itinéraire**.
3. Changez le **Nom de l'itinéraire** si vous le souhaitez. Au départ, c'est le nom du fichier.
4. Ouvrez **Détails du fichier** pour lire les éventuels avertissements, par exemple qu'un fichier CSV n'a pas
   d'adresses de systèmes, ou que le fichier n'a pas d'estimations de tritium.
5. Cliquez sur **Enregistrer et suivre** pour le suivre tout de suite, ou sur **Enregistrer pour plus tard** pour
   garder l'itinéraire que vous suivez déjà. **Annuler l'import** l'abandonne.

![Planificateur d'itinéraire suivant un itinéraire de porte-vaisseaux](images/fsc-guide-route-planner.png)

### Itinéraires enregistrés

La liste **Itinéraires enregistrés** garde jusqu'à 20 itinéraires (elle affiche **N / 20**), chacun marqué **Suivi
en cours**, **En pause**, **Terminé** ou **Enregistré**. Cliquez sur un itinéraire pour le consulter. Cela ne change
pas l'itinéraire que vous suivez : **Afficher l'itinéraire suivi** vous y ramène. Pour suivre l'itinéraire que vous
consultez, cliquez sur **Suivre l'itinéraire** (ou **Reprendre l'itinéraire** s'il est en pause, **Recommencer
l'itinéraire** s'il est terminé).

Sous **Actions sur l'itinéraire**, vous pouvez **Renommer** un itinéraire, l'**Exporter** dans un fichier ou le
**Supprimer**. Vous ne pouvez pas supprimer l'itinéraire que vous suivez.

### Suivre un itinéraire

Le suivi affiche le **SYSTÈME SUIVANT** en grands caractères, le nombre d'étapes atteintes et les années-lumière
restantes. La progression avance toute seule chaque fois que vous arrivez dans le système suivant.

- **Copier le système suivant** place le nom du système suivant dans le presse-papiers, prêt à être collé dans la
  carte de la galaxie. Chaque ligne des **Étapes de l'itinéraire** a son propre bouton de copie.
- **Pause** arrête le suivi. L'itinéraire garde sa position.
- **Marquer comme atteint** compte l'étape suivante comme atteinte. Ne l'utilisez que lorsqu'une arrivée a été
  manquée.
- Sous **Actions sur l'itinéraire** pendant le suivi : **Étape précédente** recule d'une étape, et **Corriger la
  prochaine étape** avec **Définir la prochaine étape** vous place sur n'importe quelle étape de la liste.

Un itinéraire est lié au vaisseau ou au porte-vaisseaux pour lequel il a été prévu. Si vous changez, la page vous le
signale : revenez-y pour continuer le suivi. Les itinéraires à neutrons listent des points de passage, pas chaque
saut, et les valeurs de tritium d'un itinéraire de porte-vaisseaux sont les estimations du fichier, pas votre
réservoir.

### HUD de navigation (Windows uniquement)

Le bouton engrenage à côté de **Importer un fichier Spansh** ouvre les paramètres du **HUD de navigation**. Le HUD de
navigation est une petite fenêtre qui reste par-dessus le jeu et affiche le système suivant et votre progression. Il
ne fonctionne que sous Windows. Sous Linux, ses commandes sont grisées.

- **Afficher le HUD** l'active. **Verrouiller la position et la taille** et **Clics traversants** laissent votre
  souris atteindre le jeu. **Récupérer / déverrouiller le HUD** le ramène au milieu de l'écran si vous l'avez perdu.
- **Mode** : **Minimal navigation**, **Neutron / ship navigation** (ajoute le boost, l'état du FSD, les étapes de
  ravitaillement et à neutrons) ou **Fleet Carrier navigation** (ajoute le compte à rebours du départ et l'estimation
  de tritium).
- Des curseurs règlent l'opacité, l'échelle, la taille de police et la taille de la fenêtre.
- **Raccourcis globaux facultatifs** : activez **Activer les raccourcis globaux** pour le masquer et l'afficher avec
  Ctrl+Alt+N et copier le système suivant avec Ctrl+Alt+C. Vous pouvez choisir d'autres touches Ctrl+Alt.

Jouez en mode sans bordure ou fenêtré : le plein écran exclusif peut le masquer.

---

## Porte-vaisseaux

La page **Porte-vaisseaux** affiche le porte-vaisseaux que vous possédez, tel que le journal du jeu l'a enregistré en
dernier. Si elle indique **Aucun porte-vaisseaux possédé enregistré**, ouvrez une fois l'écran de gestion de votre
porte-vaisseaux dans le jeu. Les porte-vaisseaux d'escadron et ceux où vous vous êtes seulement amarré ne sont pas
affichés.

- **Vue d'ensemble** : le nom du porte-vaisseaux, son indicatif et sa position, le **Saut programmé** avec un compte
  à rebours en direct et **Copier la destination**, puis le **Tritium**, la **Capacité libre**, l'**Accès à
  l'amarrage** et les principaux services.
- **Services** : chaque service du porte-vaisseaux, marqué **Actif**, **Suspendu** ou **Non installé**.
- **Historique des sauts** : vos 50 derniers sauts, chacun **Demandé**, **Annulé** ou **Confirmé**.

Tout ici est le dernier état enregistré. Le compte à rebours continue quand le jeu se ferme, mais un compte à rebours
à zéro ne signifie pas que le porte-vaisseaux a sauté : la page attend que le jeu signale le saut. Les changements
faits pendant que FrameShift Command ne tournait pas apparaissent dès que le jeu les écrit, par exemple la prochaine
fois que vous ouvrez la gestion du porte-vaisseaux.

### La superposition du compte à rebours de saut

Cochez **Afficher la superposition de saut** en bas de la page. Une petite fenêtre affiche **SAUT DANS** avec le
compte à rebours, la destination et l'heure de départ. Elle reste au premier plan, que le jeu tourne ou non. Elle
fonctionne sous Windows et sous Linux, même si la note de la page ne mentionne que Windows.

![Superposition du compte à rebours de saut du porte-vaisseaux par-dessus le jeu](images/fsc-guide-carrier-overlay.png)

Faites glisser son en-tête pour la déplacer. Cliquez sur **Paramètres de la superposition** dans la page pour :

- **Verrouiller la position**, et **Clics transmis au jeu** (les boutons de la superposition ne fonctionnent plus
  tant que c'est activé).
- **Afficher les services** : ajoute les tuiles Réparation, Ravitaillement, Réarmement et Marché.
- **Largeur**, **Taille du texte** et **Opacité du fond**.
- **En haut à droite** / **En bas à droite** : la place dans ce coin de son écran.
- **Déverrouiller et recentrer la superposition** : la ramène si elle est perdue ou verrouillée.

Le × sur la superposition la masque. Jouez en mode sans bordure ou fenêtré : le plein écran exclusif peut la masquer.

---

## Avec Elite Intel

Elite Intel liste les itinéraires de porte-vaisseaux et à neutrons que vous avez enregistrés dans le planificateur
d'itinéraire et suit celui que vous choisissez, pendant que FrameShift Command en suit la progression. Voir
[Itinéraires enregistrés](FrameShift-Saved-Routes).
