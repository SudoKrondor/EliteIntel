# FrameShift Command : commerce, alertes de marché et missions

[FrameShift Command](FrameShift-Command) trouve où acheter et vendre une marchandise, planifie des routes
commerciales à une seule marchandise, estime la valeur de votre cargaison, surveille les marchés pour le prix que
vous voulez, et suit vos missions acceptées.

---

## Marchandises

La page **Marchandises** a quatre onglets : **Acheter**, **Vendre**, **Routes commerciales** et **Ma cargaison**. La
barre de recherche en haut est commune à tous.

![Page Marchandises avec des résultats de recherche Vendre](images/fsc-guide-commodities-search.png)

### Trouver un acheteur ou un vendeur

1. Ouvrez l'onglet **Acheter** pour trouver où acheter, ou **Vendre** pour trouver où vendre.
2. Choisissez la **Marchandise**. **Type de marchandise** réduit la liste aux **Marchandises rares** ou aux
   **Marchandises standard**.
3. Vérifiez le **Système de référence**. Il suit votre système actuel au fil de vos sauts, jusqu'à ce que vous en
   saisissiez un vous-même. Le bouton loupe (**Utiliser le système actuel du journal**) le remet à vous suivre.
4. Réglez le **Rayon de recherche** (25 à 500 al), l'**Âge max. du marché** (1 à 720 heures) et la **Quantité de
   cargaison** en tonnes. Seuls les marchés ayant assez d'offre ou de demande pour cette quantité sont listés. Sur
   **Vendre**, vous pouvez aussi régler la **Demande minimale**.
5. **Grandes plateformes uniquement** est activé et **Ports planétaires** désactivé au départ. Changez-les selon
   votre vaisseau.
6. Cliquez sur **Rechercher des marchés**.

Les résultats listent la station, le prix, l'offre ou la demande, la distance, les plateformes d'atterrissage et
l'**Âge du marché** (un point vert signifie moins d'une heure, cyan moins d'un jour, orange plus ancien). **Copier le
système** copie le nom du système pour la carte de la galaxie. Les flèches font défiler les lignes. **Plus de
rapports** récupère la page de rapports suivante auprès du fournisseur.

Quand vous êtes amarré dans le système de référence, le marché de la station, tel que le jeu l'a enregistré, est
ajouté aux résultats. Un relevé à vous plus récent remplace un rapport communautaire plus ancien.

### Planifier une route commerciale

1. Ouvrez **Routes commerciales**, choisissez la marchandise et réglez le rayon et la **Quantité de cargaison**.
2. Vérifiez le **Budget d'achat (Cr)** (rempli d'après vos crédits) et réglez une **Marge brute minimale (Cr)**.
3. Cliquez sur **Rechercher des routes**. FrameShift Command cherche des vendeurs, attend quelques secondes, cherche
   des acheteurs, et les associe là où votre vaisseau peut se poser.
4. Utilisez **Tri** pour classer la liste par marge, marge par tonne, distance, nombre de sauts le plus faible ou
   rapports les plus récents.
5. Cliquez sur une route pour la charger dans la carte **Planificateur de routes commerciales**. **Ajouter au
   planificateur d'itinéraire** l'enregistre (20 au plus), **Voir les détails du marché** affiche les deux marchés,
   et **Copier les systèmes** copie les deux noms. **Routes enregistrées** liste celles que vous avez enregistrées :
   cliquez sur l'un d'eux pour le charger, ou sur **Supprimer**.

FrameShift Command a besoin de votre capacité de soute, qu'il lit dans le journal du jeu : s'il indique qu'elle est
inconnue, chargez une partie avec ce vaisseau pendant que FrameShift Command tourne. Les distances sont en ligne
droite, et **Sauts (minimum)** est le plus petit nombre de sauts que permet votre portée sans boost, pas un
itinéraire tracé. La marge brute ne tient compte ni des frais de fonctionnement ni de la baisse de prix quand vous
vendez beaucoup d'un coup.

### Ma cargaison

**Ma cargaison** liste le contenu de votre soute, avec le **Coût d'acquisition**, le **Revenu de vente estimé** et la
**Marge brute**. **Trouver les meilleurs acheteurs** passe sur **Vendre** et cherche cette marchandise. La cargaison
de mission et la cargaison volée sont signalées et ne peuvent pas être cherchées de cette façon. Le coût n'est
affiché que si FrameShift Command vous a vu acheter la totalité, la cargaison minée n'en a donc pas. Le revenu est
rempli dès qu'une recherche **Vendre** a trouvé un acheteur avec assez de demande.

### La station d'amarrage

Sous les onglets, **Marchandises de la station d'amarrage** affiche la station où vous êtes amarré et son marché.
Choisissez-y une marchandise et cliquez sur **Trouver des acheteurs**, **Trouver la source la moins chère** ou
**Rechercher une route commerciale** pour la chercher. Si la station n'a pas encore de marché, ouvrez une fois l'écran
Marchandises de la station dans le jeu.

### Origine des données de marché

Les prix du marché viennent de deux services communautaires. Dépliez le panneau **Source de marché, consentement et
paramètres hors ligne** sous les résultats pour choisir :

| **Fournisseur** | Ce qu'il fait |
|---|---|
| **Automatique avec repli** | Essaie Spansh, puis EDData, en n'utilisant que ceux que vous avez autorisés. |
| **Spansh** ou **EDData** | N'utilise que ce service. |
| **Journal local uniquement (hors ligne)** | N'affiche que le marché de la station où vous êtes amarré. |

- Spansh s'active dans **Paramètres → Services et confidentialité → Spansh** avec **Autoriser les recherches de
  proximité Spansh**.
- EDData s'active ici, sur la page Marchandises, avec **Autoriser les requêtes EDData (système et filtres)**. Ce
  n'est pas dans les Paramètres.
- Seule la recherche elle-même est envoyée : système, marchandise, rayon et filtres. Votre journal et votre nom de
  commandant ne le sont pas.
- **Actualiser** relance la recherche sans les résultats mis en mémoire.

Les rapports communautaires sont incomplets et peuvent dater de plusieurs heures ou jours : vérifiez l'**Âge du
marché**, et le prix dans le jeu. Les marchés des porte-vaisseaux ne sont pas inclus. Vous pouvez lancer une
recherche toutes les deux secondes. **Ma cargaison** et **Marchandises de la station d'amarrage** fonctionnent sans
aucun service en ligne.

### La zone de question

Le panneau **Recherche IA / Assistant** a une zone de question, par exemple « Où vendre 120 t de platine à moins de
100 al ? ». Cette zone n'est pas de l'IA. FrameShift Command en extrait la marchandise, achat ou vente, la portée et
les tonnes, lance une recherche de marché normale et liste jusqu'à trois stations. Ses réponses sont uniquement en
anglais.

**Interroger l'IA configurée** est la partie IA : elle envoie votre question à OpenAI. Elle ne fonctionne qu'une fois
l'assistant OpenAI configuré avec votre propre clé dans **Paramètres → Services et confidentialité** (voir
[Paramètres, voix et confidentialité](FrameShift-Guide-Settings)) et quand une recherche a donné des résultats.

---

## Alertes de marché

Une alerte de marché est une recherche Marchandises enregistrée que FrameShift Command relance à intervalles
réguliers, et qui vous prévient quand un marché atteint votre prix.

![Page Alertes de marché avec une alerte](images/fsc-guide-market-alerts.png)

### Créer une alerte

1. Dans **Marchandises**, préparez une recherche **Acheter** ou **Vendre** : marchandise, système de référence,
   rayon, filtres et **Quantité de cargaison**. Dans **Alertes de marché**, **Créer depuis la recherche
   Marchandises** vous y emmène.
2. Dépliez **Source de marché, consentement et paramètres hors ligne** et cliquez sur **Enregistrer l'alerte de
   recherche**.
3. Ouvrez **Alertes de marché**. La nouvelle alerte s'y trouve, désactivée.
4. Réglez le **Prix Cr/t**. Une alerte Acheter correspond à **Acheter à ce prix ou moins**, une alerte Vendre à
   **Vendre à ce prix ou plus**. Le prix part de 0, réglez-le donc en premier : une alerte Vendre à 0 correspond à
   tous les acheteurs.
5. Vérifiez **Minimum offre t** (Acheter) ou **Minimum demande t** (Vendre). La valeur part de votre quantité de
   cargaison.
6. Choisissez un **Intervalle de vérification** : 5, 15, 30 ou 60 minutes.
7. Cochez **Vérifications programmées** pour activer l'alerte. Décochez-la pour arrêter l'alerte.

Vous pouvez renommer une alerte, et en garder jusqu'à 30 par commandant. **Vérifier maintenant** la lance tout de
suite, **Ouvrir la recherche** ouvre la recherche dans Marchandises, et **Supprimer** l'efface. Chaque alerte indique
quand elle a été vérifiée pour la dernière fois et combien de marchés correspondaient.

### Comment se font les vérifications

Les vérifications ne se font que tant que FrameShift Command est ouvert : fermez-le, et plus rien n'est vérifié. Il
lance au plus une alerte toutes les 30 secondes, donc avec beaucoup d'alertes les vérifications peuvent arriver plus
tard que les intervalles choisis. Une alerte utilise les mêmes sources de marché que Marchandises, il faut donc que
Spansh ou EDData soit activé. Une alerte enregistrée avec **Journal local uniquement (hors ligne)** ne trouve jamais
rien.

### La fenêtre contextuelle

Quand la liste des marchés correspondants change, une fenêtre **Nouveau rapport de marché** apparaît quelques
secondes dans FrameShift Command. Elle nomme l'alerte, la station et le système, et le prix signalé. **Voir les
alertes enregistrées** ouvre la page. Les fenêtres apparaissent tant que l'alerte est activée. **Vérifier
maintenant** met l'alerte à jour sans fenêtre contextuelle.

Un rapport peut être en retard, une correspondance ne garantit donc pas le prix actuel. Vérifiez-le dans le jeu avant
de partir.

---

## Missions

La page **Missions** liste les missions que vous avez acceptées, d'après le journal du jeu. Les missions proposées sur
un tableau des missions ne sont pas dans le journal, elles n'apparaissent donc pas.

### Journal des missions

- **Rechercher des missions…** cherche dans tous les champs. **Destination** ou **Type de mission** regroupe la
  liste.
- **Inclure l'historique** ajoute les missions terminées, échouées et abandonnées.
- Chaque mission affiche sa faction, sa destination, sa récompense, son expiration et son statut. Une mission qui a
  dépassé son échéance reste **En cours** et est marquée **Expirée ; en attente de l'état du jeu** jusqu'à ce que le
  jeu indique comment elle s'est terminée.

### Planificateur de destination

Dépliez le **Planificateur de destination** pour ordonner les étapes de vos missions.

1. Chaque destination d'une mission en cours a une case à cocher. Décochez celles que vous voulez laisser de côté.
2. Si la position d'une destination est inconnue, cliquez sur **Résoudre les coordonnées manquantes via EDSM**. Il
   faut pour cela **Autoriser les recherches de systèmes EDSM** dans **Paramètres → Services et confidentialité →
   EDSM**.
3. Le planificateur liste les étapes dans l'ordre, avec la distance depuis la précédente.

Il ordonne jusqu'à 20 destinations par distance en ligne droite. Il ne trace pas les sauts et ne vérifie ni le
carburant, ni les permis, ni la capacité de soute, ni les échéances : vérifiez-les dans le jeu.

---

## Avec Elite Intel

Elite Intel peut ouvrir Marchandises, ses onglets, Missions et Alertes de marché à la voix : voir
[Commande vocale](FrameShift-Voice-Control). Quand la fenêtre contextuelle d'une alerte nomme une station dans un
autre système, dites *« Emmène-moi là-bas »* et VEGA trace l'itinéraire : voir
[Emmène-moi là-bas, après une alerte de marché](FrameShift-Saved-Places#emmène-moi-là-bas-après-une-alerte-de-marché).
