# FrameShift Command : minage et combat

[FrameShift Command](FrameShift-Command) a un cockpit en direct pour chacun : **Minage** suit votre prospecteur, votre
raffinerie et votre cargaison, et **Opérations de combat** suit votre vaisseau, votre cible et vos primes. Les deux
fonctionnent à partir du journal du jeu pendant que vous jouez. Minage peut aussi chercher des endroits où miner.

---

## Minage

La page **Minage** a deux vues : **Minage en direct** et **Sites et recherches**. Elle s'ouvre sur Minage en direct
quand vous avez prospecté récemment, et retient la dernière vue utilisée.

### Minage en direct

![Cockpit de minage en direct pendant une session](images/fsc-guide-live-mining.png)

Le badge à côté du titre indique si les relevés sont en direct (**État en direct**) ou anciens (**Dernier relevé ·
obsolète**). Les panneaux affichent :

- **Astéroïde prospecté actuel** : la teneur (Élevé, Moyen ou Faible), ce qu'il reste, un noyau (filon principal) si
  le prospecteur en a trouvé un, et le niveau de réserve de l'anneau.
- **Relevé de prospection** : les matériaux de l'astéroïde, en pourcentage.
- **Drones** : les drones dans votre soute, et une estimation du nombre de collecteurs encore au travail.
- **Unités raffinées et cargaison** et **Session de minage** : ce que vous avez raffiné et collecté pendant cette
  session, les astéroïdes fracturés, et la **Valeur raffinée estimée** au total et par heure.
- **Configuration de minage · Configurée**, **Activité de minage récente** et **Historique des sessions**.

Un bandeau d'avertissement apparaît quand le vaisseau surchauffe ou est en danger.

**Sessions.** Avec **Démarrer les sessions automatiquement** activé (par défaut), une session démarre toute seule
quand vous commencez à miner. Vous pouvez aussi cliquer sur **Démarrer la session**. **Arrêter** y met fin, et
**Réinitialiser la session** en commence une nouvelle. Une session de minage se termine aussi quand vous quittez
l'endroit : saut, passage en supercroisière, lancement d'un SRV ou d'un chasseur, changement de vaisseau ou
déconnexion. Les sessions passées sont listées sous **Historique des sessions**.

**Estimations de prix.** Les valeurs sont des estimations, pas des crédits gagnés. Dépliez **Estimations de prix ·
sources et prix manuels** pour les améliorer :

- **Récupérer les prix de vente à proximité** cherche des acheteurs à moins de 100 al avec des rapports de moins d'un
  jour. Il utilise les mêmes services de marché que la page Marchandises (voir
  [Commerce](FrameShift-Guide-Trade#origine-des-données-de-marché)) et ne tourne que quand vous cliquez dessus.
  **Arrêter la recherche** l'annule.
- Ou saisissez votre propre prix en Cr/t pour une marchandise et cliquez sur **Enregistrer les prix manuels**. Videz
  un champ pour retirer votre prix.

Le nombre de collecteurs est une estimation fondée sur le temps. Le jeu n'indique ni la chaleur en pourcentage, ni le
contenu des bacs de la raffinerie, ni les fragments, FrameShift Command ne les affiche donc pas.

### Trouver où miner

**Sites et recherches** cherche dans vos propres scans et dans les rapports de la communauté.

1. Choisissez **Minage d'astéroïdes** ou **Minage de surface au Rhino**.
2. Pour les astéroïdes, choisissez **Sites signalés** (points chauds que vous ou d'autres avez scannés) ou **Sites à
   prospecter** (anneaux dont le type peut contenir la marchandise, encore à explorer). Pour le minage de surface au
   Rhino, utilisez **Sites signalés**.
3. Choisissez la **Marchandise** (astéroïdes) ou la **Couverture des ressources** (Rhino).
4. Laissez **Système de référence** vide pour chercher autour de votre système actuel, ou saisissez-en un. Réglez le
   **Rayon de recherche** (100 à 5 000 al).
5. Affinez la recherche si vous le souhaitez : **Réserve** et **Type d'anneau** (astéroïdes), **Source** (**Journal
   + communauté** ou **Confirmé par le journal uniquement**), **Ancienneté de l'observation**, le nombre minimal de
   points chauds ou de sites, **Système de référence uniquement** et **Favoris uniquement**. **Réinitialiser les
   filtres** les efface.
6. Cliquez sur **Rechercher des sites**.

Le tableau **Sites de minage** peut être trié par distance, fraîcheur, niveau de réserve ou nombre de signalements.
**Voir les détails** affiche un site, où vous pouvez **Copier le système**, **Ajouter aux favoris**, ou ouvrir la
recherche de vente de Marchandises.

À savoir :

- Les recherches communautaires utilisent Spansh : activez **Autoriser les recherches de proximité Spansh** dans
  **Paramètres → Services et confidentialité → Spansh**. Sans cela, seuls les scans de votre propre journal sont
  cherchés.
- Un nombre de points chauds ne dit pas s'ils se chevauchent, ni quel est le rendement. Un anneau à prospecter est
  un candidat, pas un point chaud confirmé.
- Les sites Rhino sont comptés par corps. FrameShift Command ne peut pas savoir quelle ressource contient un site, ni
  où il se trouve sur le corps.
- Les rapports communautaires peuvent être dépassés ou incomplets. Un lieu absent de la liste ne prouve pas qu'il n'y
  a rien.

### Vendre ce que vous avez miné

En bas de **Sites et recherches**, **Vendre les ressources minées** propose un sélecteur **Vendre la marchandise** et
**Ouvrir Marchandises → Vendre**, qui lance une recherche de vente pour elle dans la page Marchandises. La page
Marchandises a aussi un panneau **Minage → Vendre les ressources** qui estime vos revenus d'après les acheteurs
trouvés.

---

## Opérations de combat

**Opérations de combat** a quatre onglets :

| Onglet | Ce qu'il affiche |
|---|---|
| **Combat en direct** | Votre vaisseau, la dernière cible scannée, les totaux de cette session et les événements récents. |
| **Cibles** | Les pilotes scannés récemment. |
| **Primes** | Les totaux de la session, et **Gains et encaissements** : primes et obligations de combat obtenues et encaissées. |
| **Historique** | **Sessions de combat terminées** avec leurs totaux, et **Historique des opérations enregistrées**. |

![Onglet Combat en direct](images/fsc-guide-live-combat.png)

Dans **Combat en direct**, **Mon vaisseau — État de combat** occupe le haut : coque, boucliers, points d'emport,
groupe de tir, répartition d'énergie, carburant, cargaison, assistance de vol, mode silencieux, blocage de masse et
chaleur, avec vos armes et leurs munitions. Un bandeau vous avertit, par exemple **ATTAQUE EN COURS**, **BOUCLIERS
HORS SERVICE** ou **INTERDICTION SIGNALÉE**. En dessous, **Cible scannée actuelle** affiche le pilote, son rang, son
statut légal, sa faction et sa prime.

Ce sont les dernières valeurs signalées par le jeu. Les munitions ne diminuent pas pendant que vous tirez, la charge
du bouclier en pourcentage n'est pas disponible, et la répartition d'énergie montre où vous avez mis l'énergie, pas
ce qu'il reste dans le condensateur.

**Sessions.** Une session de combat démarre toute seule dès qu'il y a de l'activité de combat (ou cliquez sur
**Démarrer la session**). Elle garde ses totaux à travers la supercroisière, l'amarrage et les sauts, et se termine
quand vous vous déconnectez, changez de vaisseau ou perdez votre vaisseau, ou quand vous cliquez sur **Arrêter**.
**Réinitialiser la session** range la session en cours dans **Historique** et en commence une nouvelle. Les primes et
obligations obtenues sont comptées comme des gains, pas comme des éliminations.

**Disposer les panneaux.** Cliquez sur **Disposer les panneaux**, puis faites glisser un panneau par sa poignée ou
utilisez ses boutons fléchés. Cliquez sur **Terminer la disposition** quand vous avez fini. **Réinitialiser l'ordre
des panneaux** les remet en place. L'ordre est conservé pour chaque commandant.

Opérations de combat ne nécessite aucun service en ligne.

---

## Paramètres du cockpit et alertes vocales

Chaque cockpit a ses propres **Paramètres du cockpit** (dans la barre d'outils), le minage et le combat se règlent
donc séparément :

- **Démarrer les sessions automatiquement** : démarre une session sur une activité de minage ou de combat. Activé au
  départ.
- **Notifications en direct** : affiche les alertes du cockpit en fenêtres contextuelles. Désactivé au départ.
- **Annonces vocales éligibles** : prononce les alertes du cockpit. Désactivé au départ.
- **Afficher les estimations de valeur**, **Affichage compact**, **Historique récent** (combien d'événements
  garder), et des interrupteurs pour masquer les panneaux que vous n'utilisez pas.
- Minage uniquement : **Remplacement de la capacité totale des collecteurs** et **Remplacement de la durée de vie des
  collecteurs (secondes)**, pour corriger l'estimation des collecteurs selon vos contrôleurs de drones.

Les alertes vocales ont besoin de deux interrupteurs de plus, dans **Paramètres → Annonces vocales** : les annonces
vocales doivent être activées, avec **Alertes en direct du cockpit de minage (sur activation)** ou **Alertes du
cockpit de combat (sur activation)**. Les alertes de minage couvrent un bon relevé de prospection, un filon
principal, une soute qui se remplit ou est pleine, et la chaleur. Les alertes de combat couvrent les dégâts à la
coque, la perte et le retour des boucliers, les attaques, les interdictions, un chasseur perdu, et les primes et
obligations obtenues. Chaque alerte attend un moment avant de se répéter.

Le HUD tactique affiche des informations de minage et de combat par-dessus le jeu : voir
[HUD tactique](FrameShift-Guide-Tactical-HUD).

---

## Avec Elite Intel

Elite Intel peut ouvrir Minage et Opérations de combat à la voix, et activer ou désactiver le HUD tactique : voir
[Commande vocale](FrameShift-Voice-Control). Avec **Parler via Elite Intel** activé, VEGA prononce les alertes du
cockpit : voir [Une seule voix pour les deux applis](FrameShift-Elite-Intel#une-seule-voix-pour-les-deux-applis).
