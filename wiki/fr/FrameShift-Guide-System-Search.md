# FrameShift Command : recherche de systèmes, recherche d'HGE et carte galactique

Ces trois pages se trouvent sous **RENSEIGNEMENTS GALACTIQUES** et **UTILITAIRES** dans le menu de
[FrameShift Command](FrameShift-Command). **Recherche de systèmes** trouve des systèmes, des stations, des services
et des vendeurs de modules autour d'un système de votre choix. **Recherche d'HGE** affiche les émissions de haute
qualité de votre système actuel et prédit où chercher un matériau donné. **Carte galactique** est une liste des
systèmes que vous avez visités.

---

## Recherches en ligne

Les deux pages de recherche utilisent des données communautaires. Chaque service a son propre interrupteur, et les
deux sont désactivés tant que vous ne les activez pas :

- **Paramètres → Services et confidentialité → EDSM → Autoriser les recherches de systèmes EDSM** : noms exacts de
  systèmes, et détails d'un système sélectionné (vue d'ensemble, stations, factions, corps).
- **Paramètres → Services et confidentialité → Spansh → Autoriser les recherches de proximité Spansh** : recherches
  de systèmes et de stations à proximité avec tous les filtres, vendeurs de modules, et recherche de candidats HGE.

Seuls les noms de systèmes, le rayon et les filtres de votre recherche sont envoyés. Votre journal et votre nom de
commandant ne le sont jamais. Avec les deux interrupteurs désactivés, la Recherche de systèmes fonctionne toujours sur
les systèmes que vous avez visités et les lieux que vous avez enregistrés. Les données communautaires peuvent dater de
plusieurs jours : chaque résultat indique d'où il vient et son âge.

> Activer Spansh lance aussi une recherche d'HGE automatique après chaque saut, à la portée réglée dans la Recherche
> d'HGE.

---

## Recherche de systèmes

Choisissez ce que vous cherchez dans la liste **Mode de recherche** : **Systèmes**, **Stations et services**,
**Équipement** ou **Destinations enregistrées**.

![FrameShift Command, Recherche de systèmes, un système sélectionné](images/fsc-guide-system-search.png)

### Trouver des systèmes ou des stations

1. Laissez **Système de référence** vide pour chercher autour de votre système actuel, ou saisissez-en un autre.
2. Choisissez un **Rayon de recherche** : 10, 25, 50 ou 100 al.
3. Affinez avec **Allégeance**, **Économie**, **Plateforme d'atterrissage** et le menu des services. Dans ce menu,
   **Correspondance** décide si une même station doit avoir **TOUS les services dans une seule station**, ou si
   n'importe lequel suffit.
4. Pour aller plus loin, ouvrez **Filtres avancés** : **Présence de puissance dans le système**, **Gouvernement**,
   **Sécurité**, population, **Permis requis**, **État de faction** et **Exclure les ports planétaires (relevés
   connus uniquement)**. Fermez avec **Appliquer les filtres**.
5. Appuyez sur **Rechercher des systèmes** (ou **Rechercher des stations** en mode **Stations et services**).

Pour trouver un système par son nom, saisissez son nom exact dans **Rechercher des systèmes (nom exact avec EDSM)**.
Ce n'est pas une recherche sur une partie du nom. **Relevés locaux / enregistrés uniquement** cherche sans aller en
ligne. **Actualiser** relance la dernière recherche ; **Effacer les filtres** repart de zéro.

**Résultats de recherche** affiche 20 lignes à la fois ; **Trier par** les trie par distance, nom ou population.
Spansh répond par pages de 50 rapports au plus : **50 suivants** et **50 précédents** en chargent davantage. Les
filtres et le tri s'appliquent à la page chargée, pas à toute la galaxie, et un système dont une valeur est inconnue
ne correspond jamais à un filtre. Avec EDSM seul, **Stations et services** ne couvre que les stations du système de
référence.

### Lire un système

Cliquez sur un résultat. La partie droite se remplit avec la **Vue d'ensemble du système**, **Stations et services**,
**Factions locales (BGS)** et **Corps et exploration**, puis **Liens rapides / Aide à proximité** : l'**Ingénieur
connu le plus proche**, et des tuiles pour un négociant en matériaux, un courtier en technologie et l'équipement, qui
ouvrent une station connue ou en cherchent une. Cliquez sur n'importe quel élément d'un panneau pour ses détails :

- Une station : **Ouvrir Marchandises ici**, **Ouvrir la recherche d'équipement**, **Ajouter une destination / à
  l'itinéraire**.
- Une faction : **Vérifier le potentiel HGE** ouvre la Recherche d'HGE sur le matériau que donnent l'état et
  l'allégeance de cette faction.
- Un corps : **Ouvrir dans Minage**, ou **Matériaux d'ingénierie** pour voir un matériau dans la page
  [Matériaux](FrameShift-Guide-Materials-Engineering).

La barre du bas propose **Copier pour la carte de la galaxie** (collez le nom dans la recherche de la carte de la
galaxie du jeu), **Ouvrir Marchandises**, **Ajouter à l'itinéraire** et **Ajouter le système aux favoris**.

### Trouver le vendeur le plus proche d'un module

1. Choisissez le mode **Équipement**.
2. Cherchez dans le catalogue (**Rechercher des modules…**) ou filtrez par **Catégorie**, **Taille** et **Classe**.
   Cochez **Grande plateforme d'atterrissage uniquement** si vous pilotez un grand vaisseau.
3. Sur le module, appuyez sur **Trouver le plus proche**. Il trouve la station la plus proche signalée comme le
   vendant, dans le rayon de la barre d'outils. **Rechercher les 50 rapports suivants** cherche plus loin dans la
   liste.
4. **Copier le système** copie le nom du système ; **Détails de la station** affiche la station.

Il faut **Autoriser les recherches de proximité Spansh**. **Réinitialiser la portée de recherche** efface les
filtres. Le [Planificateur de configurations](FrameShift-Guide-Ships-Builds) vous envoie ici avec le module déjà
choisi.

### Destinations enregistrées et itinéraire

L'étoile sur un système ou une station l'ajoute aux favoris. Le mode **Destinations enregistrées** liste vos favoris,
avec **Filtrer les destinations enregistrées** pour en retrouver un. Chacun a une **Note locale** (jusqu'à 500
caractères, enregistrée pendant la saisie), **Ajouter à l'itinéraire** et **Supprimer**.

**Ajouter à l'itinéraire** place un lieu dans l'**Itinéraire des destinations locales**, une liste de 20 étapes au
plus. **Trier par distance de trajet** les met dans un ordre logique. C'est un plan à lire : il ne définit pas
d'itinéraire dans le jeu.

Les favoris, les notes, l'itinéraire et vos derniers filtres sont conservés pour chaque commandant.

---

## Recherche d'HGE

### Confirmé dans le système actuel

Quand le journal du jeu enregistre une émission de haute qualité dans le système où vous êtes, une carte l'affiche
sous **Confirmé dans le système actuel** : son niveau de menace, la faction qui l'a fait apparaître et le temps qu'il
lui reste. Le matériau reste inconnu tant que vous n'y êtes pas allé. Cliquez sur la carte pour les détails. Cochez
**Inclure les observations expirées** pour voir celles qui ont disparu. Cette partie fonctionne hors ligne. Un saut
la vide.

### Trouver des systèmes candidats

1. Activez **Autoriser les recherches de proximité Spansh**. Sans cela, **Rechercher** reste grisé.
2. Choisissez le **Matériau souhaité** : l'un des huit matériaux des émissions de haute qualité.
3. Laissez **Système de référence** vide pour suivre votre système actuel, ou saisissez-en un. Le bouton en forme de
   viseur (**Suivre le système actuel du journal**) revient à votre système actuel.
4. Choisissez le **Rayon** : 100, 250, 500, 1 000 ou 5 000 al.
5. Choisissez l'**État proposé**. Il ne liste que les états de faction qui donnent ce matériau, et l'allégeance est
   fixée par le matériau.
6. Sous **Filtres supplémentaires**, **Exclure les systèmes sous permis** est activé dès le départ.
7. Appuyez sur **Rechercher**.

![FrameShift Command, Recherche d'HGE, systèmes candidats prédits](images/fsc-guide-hge-candidates.png)

**Systèmes candidats prédits** affiche quatre cartes à la fois : le système, sa distance, la faction qui correspond
et l'âge du rapport. **Trier par** propose **Proximité et récence** (par défaut : proche et signalé récemment),
**Distance** ou **Ancienneté de l'observation**. **Page suivante du fournisseur** charge les 50 rapports suivants. Si
vous changez un filtre, appuyez de nouveau sur **Rechercher**.

Sur une carte, **Copier le système** copie le nom pour la carte de la galaxie du jeu. **Voir les détails** affiche les
factions correspondantes avec leur influence, la population et la nécessité ou non d'un permis, avec **Ouvrir la
recherche de systèmes** pour lire le système.

Allez-y et cherchez les sources de signal. Un candidat est une correspondance de faction, pas une observation : **Les
conditions de faction suggèrent des candidats ; aucune HGE ni aucun butin garanti.** Les états peuvent changer au
prochain tick. Le panneau **Règles et sources des prédictions**, en bas, liste quel état et quelle allégeance donnent
quel matériau.

---

## Carte galactique

Malgré son nom, cette page n'est pas une carte. C'est une liste des systèmes que votre journal de jeu vous a vu
visiter, chacun avec ses coordonnées x / y / z, un bouton **Copier le système** et **Rechercher des marchés ici**, qui
ouvre [Marchandises](FrameShift-Guide-Trade) avec ce système comme référence. Il n'y a ni recherche, ni filtre, ni
tri. Elle fonctionne hors ligne.

---

## Avec Elite Intel

Demandez à VEGA un matériau d'émission de haute qualité : FrameShift Command lance la recherche dans sa Recherche
d'HGE pendant que les systèmes s'affichent, numérotés, sur l'overlay d'Elite Intel, prêts pour le trajet. Voir
[Recherche HGE](FrameShift-HGE-Search). Vous pouvez ouvrir chacune de ces pages à la voix : voir
[Commande vocale](FrameShift-Voice-Control).
