# FrameShift Command : paramètres, voix et confidentialité

FrameShift Command fonctionne à partir du journal du jeu, sur votre ordinateur. Tout ce qui va en ligne, et tout ce
qu'il dit à voix haute, est quelque chose que vous activez ici. Cette page passe en revue les **Paramètres**, les
annonces vocales, la page Recherche IA, et ce qui quitte votre ordinateur, et quand.

---

## Les sections des paramètres

| Section | Ce qu'elle contient |
|---|---|
| **Connexion au journal** | Le dossier des journaux : **Parcourir**, **Importer et surveiller**, **Déconnecter**. Voir [Premiers pas](FrameShift-Guide-Getting-Started#connecter-le-journal-du-jeu). |
| **Affichage et rejeu** | **Taille de texte**, **Disposition de la navigation**, **Interface compacte**, **Toujours au premier plan (cette session)** et le rejeu simulé. |
| **Notifications et superposition** | Où s'affichent les fenêtres de découverte, pendant combien de temps, et de quels types. Voir plus bas. |
| **HUD tactique — expérimental** | Le HUD dessiné par-dessus votre cockpit. Voir [HUD tactique](FrameShift-Guide-Tactical-HUD). |
| **Langue et voix** | Langue de l'application et langue des annonces. Voir [Premiers pas](FrameShift-Guide-Getting-Started#langue). |
| **Annonces vocales** | Le moteur vocal, les voix et ce qui est prononcé. Voir plus bas. |
| **Services et confidentialité** | Chaque service en ligne, avec son propre interrupteur. Voir plus bas. |
| **Intégrations** | La connexion à Elite Intel. Voir la fin de cette page. |
| **Données et mises à jour** | **Exporter une sauvegarde SQLite**, **Lire les diagnostics** et les mises à jour. Voir [Premiers pas](FrameShift-Guide-Getting-Started#vos-données). |

**Toujours au premier plan (cette session)** garde FrameShift Command au-dessus des autres fenêtres jusqu'à ce que
vous le fermiez ; ce réglage n'est pas enregistré.

---

## Notifications et superposition

Ces réglages décident comment s'affichent les avis de découverte et d'arrivée. Sans fenêtres contextuelles, les avis
vont quand même dans les Découvertes du système actuel du
[tableau de bord](FrameShift-Guide-Dashboard#découvertes-du-système-actuel).

**Affichage des fenêtres contextuelles**
- **Destination des notifications :** **FrameShift Command uniquement** (par défaut), **Superposition en jeu
  d'Elite Dangerous uniquement**, **Application et superposition en jeu** ou **Fenêtres contextuelles désactivées**.
- **Durée des fenêtres contextuelles :** 3, 5 ou 10 secondes. **Émettre un seul son de notification :** désactivé
  par défaut.

**Alertes de découverte**
- **Catégories de notifications :** **Exobiologie**, **Minage**, **HGE**, **Powerplay**, **Combat**, **Navigation**.
  En désactiver une arrête les nouveaux avis de ce type, à la fois les fenêtres contextuelles et l'historique.
- **Afficher les cartes de collecte d'échantillons :** une carte pour chaque échantillon génétique, avec la
  progression et la valeur estimée.

**Superposition en jeu** (Windows uniquement)
- Affiche les cartes par-dessus le jeu. Choisissez d'abord une destination qui inclut la superposition en jeu ;
  réglez ensuite **Écran** (**Automatique — client du jeu** trouve l'écran où se trouve le jeu), **Position**,
  **Taille des fenêtres contextuelles** et **Opacité**.
- La ligne d'état vous dit si FrameShift Command voit le jeu. Les cartes ne s'affichent que lorsque le jeu est au
  premier plan. **Tester la superposition** envoie une carte de test : revenez dans le jeu dans les 30 secondes pour
  la voir.
- Jouez en mode sans bordure ou fenêtré. Le plein écran exclusif peut masquer les cartes.

Sous Linux, les options de superposition en jeu sont grisées, et les avis ne s'affichent que dans FrameShift Command.

---

## Annonces vocales

FrameShift Command peut prononcer ses avis : HGE, exobiologie, points chauds de minage, et plus encore. Il utilise
Supertonic, les mêmes 45 voix qu'Elite Intel, générées sur votre propre ordinateur. Rien n'est envoyé en ligne pour
parler.

### Installer le moteur vocal

Le moteur vocal n'est pas inclus dans le programme d'installation. Installez-le une fois, dans **Paramètres →
Annonces vocales** :

1. Sous Linux, la page n'affiche que **Installer le moteur vocal** tant que ce n'est pas fait ; les réglages de voix
   apparaissent ensuite. Sous Windows, ouvrez l'onglet **Bibliothèque de voix**.
2. Appuyez sur **Télécharger et installer Supertonic** (environ 155 Mo). Les fichiers sont téléchargés, vérifiés et
   décompressés.
3. Quand la case indique **Vérifié et installé**, c'est terminé. Tout fonctionne hors ligne à partir de là.

Pas d'internet sur le PC de jeu ? **Importer les archives d'origine** accepte à la place les deux fichiers de
téléchargement d'origine.

### Les onglets

- **Général :** **Activer les annonces vocales** (désactivé tant que vous ne l'activez pas). **Niveau d'annonce**
  choisit **Découvertes et échantillons importants** (par défaut) ou **Toutes les catégories activées**. Aussi
  **Volume vocal principal**, **Débit vocal global**, **Masquer les annonces répétées pendant cette visite du
  système**, et **Tester une annonce**.
- **Attribution des voix :** quatre catégories, chacune avec sa voix, son volume, son débit et ses interrupteurs :
  - **HGE :** **HGE confirmés**, **Opportunités HGE prévues**, **Signaux confirmés sur le point d'expirer**.
  - **Exobiologie :** **Signaux biologiques**, **Échantillons génétiques**, **Analyse terminée**, **Découvertes de
    grande valeur**.
  - **Minage :** **Points chauds confirmés**, **Réserves vierges confirmées**, **Gisements signalés par la
    communauté**.
  - **Autres :** événements Powerplay, alertes du cockpit de combat et guidage de navigation. Désactivé par défaut.
- **Bibliothèque de voix :** parcourez les 45 voix, **Écouter l'exemple** pour en entendre une, et attribuez-la à une
  catégorie.
- **Avancé :** threads du processeur, cache audio, et **Choisir le dossier de stockage du modèle** pour garder les
  voix ailleurs.

**Arrêter la lecture**, en haut, coupe aussitôt la parole. Les **Catégories de notifications** ci-dessus s'appliquent
toujours : un type désactivé là n'est pas prononcé non plus.

### Où va le son

- **Windows :** **Périphérique de sortie vocale** choisit la sortie, ou **Sortie par défaut de Windows**. Si le
  périphérique choisi disparaît, la parole s'arrête jusqu'à ce que vous en choisissiez un autre.
- **Linux :** la parole sort sur la sortie par défaut de votre système, via PipeWire ou PulseAudio (ou ALSA, où le
  curseur de volume n'a aucun effet). Dirigez-la dans vos paramètres de son.

Avec Elite Intel connecté, VEGA peut prononcer ces lignes à la place : voir [Avec Elite Intel](#avec-elite-intel).

---

## Services et confidentialité

Chaque service en ligne a son propre interrupteur dans **Paramètres → Services et confidentialité**, et tous sont
désactivés au départ. Aucun ne tourne pendant le rejeu simulé. Les données communautaires peuvent être dépassées :
FrameShift Command indique quand chaque rapport a été fait.

- **EDSM :** **Autoriser les recherches de systèmes EDSM**. Détails des stations et des systèmes depuis EDSM,
  utilisés par la Recherche de systèmes, la Recherche d'HGE, Missions, Exploration et le tableau de bord.
- **Spansh :** **Autoriser les recherches de proximité Spansh**. Recherches autour d'un système : stations, services,
  marchés, candidats HGE et points chauds de minage.
- **Renseignements Powerplay :** **Activer les données communautaires EliteHub** ajoute les données Powerplay
  d'EliteHub à la page Powerplay. Une clé EliteHub est facultative.
- **Renseignements exobiologiques :** **Autoriser les recherches de systèmes Canonn en lecture seule** ajoute les
  observations communautaires de vie de Canonn.
- **Assistant OpenAI :** pour la Recherche IA, voir plus bas.
- **EDData** n'est pas ici : son interrupteur, **Autoriser les requêtes EDData (système et filtres)**, se trouve sur
  la page [Marchandises](FrameShift-Guide-Trade).

---

## Recherche IA

La Recherche IA répond à des questions sur vos propres enregistrements : vos vaisseaux, matériaux, ingénieurs,
missions et configurations enregistrées. Elle peut aussi vous ébaucher une configuration de vaisseau. Elle utilise
OpenAI avec votre propre clé, et vous payez OpenAI pour ce que vous utilisez. Tout le reste de FrameShift Command
fonctionne sans elle.

### La configurer

1. Obtenez une clé API auprès d'OpenAI.
2. Ouvrez **Paramètres → Services et confidentialité → Assistant OpenAI**.
3. Activez **Autoriser le partage à la demande du contexte du commandant avec l'IA**.
4. Collez la clé dans **Clé API** et appuyez sur **Enregistrer la clé de façon sécurisée**. L'état passe à **Clé
   configurée**.
5. Choisissez un **Modèle**. **Supprimer la clé** efface de nouveau la clé.

### Poser une question

Ouvrez **Recherche IA** depuis le menu, ou écrivez dans la zone du tableau de bord. Saisissez une question et
appuyez sur la flèche. Les réponses sont construites à partir de ce que votre journal a enregistré, plus les rapports
communautaires déjà enregistrés depuis les services que vous avez activés. La Recherche IA ne consulte rien en direct,
vérifiez donc les prix et les stocks dans le jeu. La conversation n'est pas enregistrée : elle s'efface quand vous
changez de commandant.

### Ébaucher une configuration

Demandez un vaisseau pour une tâche, comme l'exploration ou le minage de cœur. Une réponse peut contenir jusqu'à trois
cartes **Brouillon de départ**, avec le coût, la portée de saut, la soute et l'énergie. **Appliquer le brouillon au
planificateur** ouvre le brouillon dans [Vaisseaux et configurations](FrameShift-Guide-Ships-Builds), où le
planificateur calcule les vraies valeurs. Rien n'est enregistré tant que vous ne l'enregistrez pas. Vérifiez les
ingénieurs et les stocks avant d'acheter.

### Ce qui est envoyé

Uniquement quand vous appuyez sur envoyer : votre question, et les enregistrements que l'IA demande à FrameShift
Command, comme votre système actuel, vos matériaux, vaisseaux, ingénieurs, missions et vos configurations
enregistrées récentes. Votre nom d'utilisateur est retiré des chemins de fichiers. OpenAI reçoit la consigne de ne pas
conserver la requête. Aucune requête n'est jamais envoyée à cause d'un événement survenu dans le jeu.

---

## Ce qui quitte votre ordinateur

Rien n'est envoyé depuis votre journal : ni le journal, ni le nom de votre commandant, ni votre historique. Il n'y a
aucun envoi vers Inara ou EDDN.

| Interrupteur | Ce qui est envoyé | Quand |
|---|---|---|
| **Vérifier automatiquement les mises à jour** (activé dès le départ) | Une requête vers la page des versions sur GitHub ; aucune donnée de commandant | Au démarrage puis toutes les six heures ; le téléchargement seulement quand vous appuyez sur **Mettre à jour maintenant** |
| **Autoriser les recherches de systèmes EDSM** | Les noms des systèmes que vous recherchez | Quand vous cherchez ; quand vous arrivez dans un système ; en arrière-plan pour les systèmes d'un itinéraire tracé |
| **Autoriser les recherches de proximité Spansh** | Le système autour duquel vous cherchez, la portée et vos filtres | Quand vous cherchez ; aussi après chaque saut, pour les candidats HGE et les points chauds de minage proches de vous |
| **Activer les données communautaires EliteHub** | Les noms de systèmes, la puissance et l'état que vous avez choisis | Quand vous cherchez, et avec l'**Actualisation automatique de Powerplay**, qui réutilise les résultats pendant dix minutes |
| **Autoriser les recherches de systèmes Canonn en lecture seule** | Le nom du système où vous êtes | À l'arrivée, ou quand vous appuyez sur **Actualiser les données communautaires** |
| **Autoriser les requêtes EDData** (page Marchandises) | Un nom de système, la marchandise et la portée | Quand vous cherchez des marchés avec EDData |
| **Autoriser le partage à la demande du contexte du commandant avec l'IA** | Votre question et les enregistrements que l'IA demande | Uniquement quand vous envoyez une question |
| **Télécharger et installer Supertonic** | Un téléchargement normal depuis GitHub | Uniquement quand vous appuyez dessus |
| **Activer la connexion Elite Intel** | Des commandes de page et des lignes à prononcer, uniquement à l'intérieur de votre ordinateur | Tant que la connexion est active |

---

## Avec Elite Intel

**Paramètres → Intégrations → Elite Intel** relie FrameShift Command à Elite Intel qui tourne sur le même ordinateur.
Activez **Activer la connexion Elite Intel**, et VEGA peut ouvrir les pages de FrameShift Command, activer et
désactiver son HUD tactique, et utiliser vos configurations, itinéraires et cibles Powerplay enregistrés. Avec les
annonces vocales activées et **Parler via Elite Intel** activé, VEGA prononce les annonces de FrameShift Command avec
la voix de votre vaisseau, et les deux applications ne parlent donc jamais en même temps. Voir
[FrameShift Command avec Elite Intel](FrameShift-Elite-Intel) et [Commande vocale](FrameShift-Voice-Control).
