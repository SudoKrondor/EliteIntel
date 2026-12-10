# FrameShift Command : exploration et exobiologie

La page **Exploration** de [FrameShift Command](FrameShift-Command) suit votre exploration à partir du journal du
jeu : les corps du système actuel, votre itinéraire, les espèces que vous échantillonnez, et ce que valent vos
données non vendues. Elle fonctionne hors ligne. Deux services en ligne, EDSM et Canonn, la complètent si vous les
activez.

La page a quatre onglets : **Vue d'ensemble**, **Itinéraire actif**, **Système et corps** et **Exobiologie**. Le
bouton **Historique et découvertes** et l'engrenage (paramètres) sont en haut.

---

## Vue d'ensemble

![Vue d'ensemble de l'Exploration](images/fsc-guide-explorer-overview.png)

- **Système actuel** liste les corps, ceux avec des signaux biologiques en premier, avec leur type, leurs signaux, où
  en est votre relevé, leur distance depuis le point d'arrivée et leur valeur estimée. **Voir tous les corps**
  affiche le reste. L'étiquette en haut indique si le scan du système est complet. Cliquez sur un corps pour ses
  détails.
- **Itinéraire** affiche votre itinéraire tracé et le nombre de systèmes restants. **Ouvrir le planificateur
  d'itinéraire** ouvre l'onglet **Itinéraire actif**.
- **Découvertes exobiologiques** liste les espèces présentes sur les corps du système actuel, le degré de certitude
  de FrameShift Command pour chacune (de **Identifié** jusqu'à **Prédit** et les simples signaux), vos échantillons et
  la valeur de base.

### Estimations des gains

Le bandeau en haut de **Vue d'ensemble** et d'**Exobiologie** affiche **Cartographie estimée** et **Exobiologie
estimée** : ce que valent les données que vous n'avez pas encore vendues, depuis votre dernière vente ou votre
dernière mort. Chacune a deux valeurs :

- **Base** : la valeur sans bonus.
- **Avec bonus de premier*** : la valeur si chaque analyse est une première découverte enregistrée, soit cinq fois la
  base. C'est le meilleur des cas, pas une promesse.

Ce sont des estimations. Vous ne gagnez les crédits qu'en vendant les données, et des ventes partielles ou des
journaux manquants peuvent les fausser.

---

## Itinéraire actif

**Itinéraire actif** suit un seul itinéraire à la fois. Choisissez-le dans **Mode d'itinéraire** :

| **Mode d'itinéraire** | L'itinéraire |
|---|---|
| **Itinéraire du jeu** | L'itinéraire tracé dans le jeu. FrameShift Command se contente de le lire : tracez-le ou effacez-le dans le jeu. |
| **CSV importé** | Un itinéraire tiré d'un fichier `.csv` de Spansh. Cliquez sur **Importer un CSV** et choisissez le fichier. |
| **Destinations enregistrées** | Votre propre liste. Saisissez un **Nom du système** et cliquez sur **Ajouter une destination**. |

- **Étapes de l'itinéraire** liste chaque système, marqué actuel, visité ou non visité, avec un bouton de copie.
- **Vue d'ensemble de l'itinéraire** affiche le prochain point de passage, les sauts et la distance restants et la
  destination finale.
- Cliquez sur une étape pour la voir dans **Point de passage sélectionné** : son étoile, sa distance par rapport à
  vous, si vous l'avez visitée, et si elle avait été découverte avant vous.
- **Exporter l'itinéraire** enregistre l'itinéraire dans un fichier CSV.

Les destinations enregistrées et les itinéraires importés ne changent jamais l'itinéraire dans le jeu : tracez-le
vous-même dans le jeu. Cet itinéraire est aussi distinct du planificateur d'itinéraire de la page **Navigation** :
voir [Planificateur d'itinéraire et porte-vaisseaux](FrameShift-Guide-Navigation-Carrier).

Avec EDSM activé, un nom de destination en rouge chaud n'a pas de fiche EDSM, et un nom en gris est connu d'EDSM.
L'absence de fiche EDSM ne prouve pas que personne n'y est allé.

---

## Système et corps

Choisissez n'importe quel système enregistré dans **Système enregistré** (le système actuel est marqué **Position en
direct**). Le tableau **Corps du système** liste chaque corps avec son type, sa distance depuis le point d'arrivée,
son état de scan (cartographié, scanné ou signal seulement), ses signaux biologiques, son atmosphère et sa gravité,
et sa valeur estimée. **Rechercher des corps** et **Catégorie de corps** réduisent la liste. **Détails** ouvre un
corps, et le bouton feuille l'ouvre dans l'onglet **Exobiologie**.

---

## Exobiologie

![Onglet Exobiologie avec une espèce suivie](images/fsc-guide-exobiology.png)

### Échantillonner une espèce

1. Choisissez le corps dans **Sélectionnez un corps enregistré**. **Corps actuel** affiche son atmosphère, sa
   gravité, sa température et ses signaux biologiques.
2. **Assistant d'exobiologie** liste les espèces qui peuvent y pousser, chacune avec ses indices. Un signal de genre
   seul ne dit pas de quelle espèce il s'agit : les prédictions tirées des conditions du corps sont des
   possibilités, pas des découvertes.
3. Cliquez sur **Suivre l'espèce** sur celle que vous échantillonnez. **Espèces suivies** affiche vos échantillons
   (sur 3) et sa valeur de base.
4. **Relevé biologique** liste chaque espèce du corps avec ses échantillons et son statut.

### Le suivi

**Suivi de surface** (à basculer avec **Afficher les prédictions**) affiche votre cap, votre position, l'échantillon
le plus proche que vous avez prélevé et la distance à prendre avant que l'échantillon suivant compte. Il fonctionne
uniquement à partir de vos échantillons enregistrés.

**Détacher le suivi** ouvre les mêmes indications dans une petite fenêtre séparée, pour la garder à côté du jeu. Il
faut l'application de bureau (Windows ou Linux), pas le navigateur.

---

## Historique et découvertes

**Historique et découvertes** ouvre **Historique d'exploration et découvertes**, avec trois onglets : **Historique**
(ce que vous avez observé), **Liste de contrôle** (les organismes que vous avez enregistrés) et **Ventes**. Cherchez
par système, corps ou espèce, filtrez par **Date enregistrée** et par catégorie, et utilisez **Exporter le CSV
filtré**. Il s'agit uniquement de votre propre journal : nouveau pour votre commandant ne veut pas dire nouveau pour
la galaxie.

---

## Notifications d'exploration

L'engrenage ouvre **Notifications d'exploration**, en trois parties.

**Renseignements exobiologiques** (aussi dans **Paramètres → Services et confidentialité**, pour chaque commandant) :

- **Activer le renseignement exobiologique** : l'interrupteur principal des fonctions d'exobiologie.
- **Inclure les signalements de la communauté** et **Actualiser automatiquement les données communautaires à
  l'arrivée** : utilisent les observations de Canonn.
- **Prédictions environnementales** : suggèrent des espèces d'après les conditions du corps.
- **Valeur de base minimale pour une notification d'exobiologie (Cr)** : 10 000 000 au départ. Les découvertes plus
  modestes ne déclenchent pas d'avis.
- **Autoriser les recherches de systèmes Canonn en lecture seule** : le consentement pour Canonn, désactivé tant que
  vous ne l'activez pas.

**Alertes de découverte** : **Signaux biologiques confirmés**, **Analyse génétique terminée** et **Échantillon
génétique enregistré** sont activés ; **Entrée du Codex enregistrée** et **Corps scanné de grande valeur** sont
désactivés. Les alertes ne viennent que des nouveaux événements pendant que vous jouez : les mises à jour
d'itinéraire, les arrivées, l'historique importé et le rejeu restent silencieux.

**Où apparaissent les fenêtres contextuelles** : les mêmes réglages d'affichage que **Paramètres → Notifications et
superposition**. **Destination des notifications** les envoie dans FrameShift Command, par-dessus le jeu, aux deux,
ou nulle part. Les fenêtres par-dessus le jeu sont réservées à Windows : sous Linux, elles apparaissent dans
FrameShift Command. Voir [Paramètres, voix et confidentialité](FrameShift-Guide-Settings).

---

## Services en ligne

Les deux sont désactivés tant que vous ne les activez pas, et aucun ne reçoit votre journal ni votre nom de
commandant.

- **EDSM** (**Paramètres → Services et confidentialité → EDSM**, **Autoriser les recherches de systèmes EDSM**) :
  envoie les noms des systèmes de votre itinéraire à EDSM pour colorer les destinations qu'il connaît. Les résultats
  sont conservés six heures.
- **Canonn** (**Autoriser les recherches de systèmes Canonn en lecture seule**, dans l'engrenage d'Exploration ou
  dans les Paramètres) : envoie le système actuel à Canonn pour obtenir les observations communautaires d'espèces.
  Les résultats sont conservés six heures.

Les observations communautaires peuvent être incomplètes ou dépassées. Les corps, scans, échantillons, la progression
de l'itinéraire, les valeurs et l'historique viennent tous de votre journal et fonctionnent sans elles.

---

## Avec Elite Intel

Elite Intel peut ouvrir Exploration et chacun de ses onglets à la voix : voir
[Commande vocale](FrameShift-Voice-Control). Avec **Parler via Elite Intel** activé, VEGA prononce les annonces de
découverte de FrameShift Command : voir
[Une seule voix pour les deux applis](FrameShift-Elite-Intel#une-seule-voix-pour-les-deux-applis).
