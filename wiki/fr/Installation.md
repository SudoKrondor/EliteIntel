# Installation

Elite Intel **V2.0** est la version actuelle.

---

## <img src="images/linux.png" class="inline" height="20" alt="Linux"> Linux <img src="images/windows.png" class="inline" height="20" alt="Windows"> Windows

1. Téléchargez le [👉**programme d'installation**👈](https://github.com/SudoKrondor/EliteIntel/releases).
2. Exécutez le programme d'installation et suivez les instructions à l'écran.
3. Lancez Elite Intel. **La première fois, un assistant de configuration vous guide pour tout** ce qu'il ne
   peut pas trouver lui-même.

Configuration terminée. Ensuite : [**l'interface, onglet par onglet**](UI).

### L'assistant de configuration

L'assistant ne s'ouvre que sur une nouvelle installation, avant la fenêtre principale. Il ne demande que ce qu'il
ne peut pas trouver lui-même, met une coche verte à tout ce qu'il a trouvé et ne dit rien à voix haute. **Retour**
fonctionne sur chaque écran, et si vous arrêtez en cours de route, il reprend là où vous en étiez la fois suivante.

| Écran | Ce qu'il fait |
|---|---|
| **Langue** | Chaque langue est nommée dans ses propres mots, et la langue de votre ordinateur est déjà choisie. |
| **Elite Dangerous** | Trouve le jeu : Steam, Epic, Frontier ou Oculus. Introuvable ? **Le trouver moi-même** : n'importe quel dossier proche du jeu convient. |
| **Fichiers du jeu** | Affiché seulement s'il manque quelque chose. Nouveau dans le jeu ? Lancez-le une fois ; l'assistant le remarque et continue. |
| **Microphone** | Choisissez le microphone dont la barre bouge quand vous parlez, puis **Tester mon microphone** : restez silencieux, puis comptez jusqu'à 12. |
| **IA** | Si votre ordinateur peut faire tourner le jeu et l'IA ensemble, il propose LM Studio, qui s'installe dans sa propre fenêtre pendant que vous continuez. Sinon Claude en ligne, environ 1-3 $ pour 100 heures de jeu : **Ouvrir la Claude Console**, créer une clé, la coller, **Tester**. D'autres services en ligne et votre propre serveur d'IA sont aussi proposés. |
| **Commandes** | Place sur des touches libres les commandes que VEGA utilise. Rien de ce que vous utilisez ne change. Sur un preset d'origine du jeu, vos commandes sont d'abord enregistrées comme votre propre preset, **Elite-Intel**, et une sauvegarde est faite. |
| **Prêt** | Comment réveiller VEGA (*« réveille-toi »*) et l'endormir (*« endors-toi »*), que les commandes ne marchent que fenêtre du jeu au premier plan, le push-to-talk et une voix de test. Sous Windows, une case à cocher sur le lancement en administrateur. |

Un abonnement Claude.ai (Pro ou Max) n'est pas une clé : il vous en faut une de la
[Claude Console](https://platform.claude.com). Si le jeu tourne quand les commandes sont ajoutées, ouvrez
*Options → Commandes* dans le jeu et refermez-le, ou redémarrez le jeu.

Tout ce que règle l'assistant peut être changé plus tard : l'IA dans [Services → Services IA](UI-Settings-Tab),
les commandes dans l'[onglet BindForge](UI-Bindings-Tab), le microphone dans l'[onglet Vega](UI-Vega-Tab) →
**CALIBRER L'AUDIO**.

---

## Ce qu'Elite Intel configure pour vous

Trois choses à connaître avant de commencer sur une nouvelle installation.

### LM Studio, installé pour vous

Si LM Studio ne sert qu'à Elite Intel, **laissez Elite Intel l'installer. C'est la méthode
recommandée.** Appuyez sur **Installer LM Studio** dans [Services → Services IA](UI-Settings-Tab) →
**LMStudio**. Elite Intel installe LM Studio, télécharge et charge le modèle, le teste, puis remplit
**Adresse** et **Modèle** pour vous. Ensuite, il démarre LM Studio avec ses services et l'arrête quand
vous les arrêtez ou fermez l'application : le modèle n'occupe la mémoire de votre carte graphique que
pendant qu'Elite Intel tourne. **Désinstaller LM Studio** le retire.

Le bouton n'apparaît que si vos cartes graphiques peuvent contenir le jeu et le modèle ensemble : une NVIDIA
de la série RTX 30 ou plus récente avec 16 Go, deux de ces cartes totalisant 16 Go, ou des cartes
AMD avec la même mémoire, en bêta. Le [guide LLM local](installing-local-llms) donne les détails. Si
vous utilisez LM Studio pour autre chose, installez-le vous-même : Elite Intel se contente alors
d'ajouter le modèle et de remplir les champs, et ne démarre, n'arrête ni ne supprime jamais votre LM
Studio.

### Votre HOTAS, vos joysticks et vos palonniers

La première fois que vous ouvrez l'[onglet BindForge](UI-Bindings-Tab), il sauvegarde vos fichiers de
commandes, trouve chaque copie du jeu sur ce PC et regarde ce qui est branché. D'origine, le jeu ne
connaît beaucoup de contrôleurs que par un identifiant matériel. BindForge propose un vrai nom, comme
*Throttle* ou *Pedals*, à chaque contrôleur qui n'en a pas, et vous pouvez **Passer**.

![Contrôleurs nommés dans le Concepteur d'alias](images/ui-bindings-alias-designer.png)

Ensuite, dans le [Concepteur d'alias](UI-Bindings-Tab#concepteur-dalias), cliquez sur l'**engrenage**
d'un contrôleur pour libeller ses boutons, axes et chapeaux. Appuyez sur un bouton et sa case
s'allume : vous savez lequel est lequel. Les libellés apparaissent dans l'écran Commandes du jeu et
dans l'Éditeur de raccourcis.

![Libellés des boutons dans l'Éditeur de périphérique](images/ui-bindings-device-editor.png)

### Le jeu acheté sur plusieurs boutiques

Vous avez Elite Dangerous sur Steam et sur Epic ? Toutes les copies partagent un seul jeu de
commandes, mais chacune garde sa propre liste de vos contrôleurs et des noms de boutons. Quand ces
listes divergent, vos commandes peuvent marcher dans une copie et retomber sur clavier et souris dans
l'autre. BindForge le repère à la première ouverture et propose **Accorder tes copies du jeu** :

![Accorder tes copies du jeu](images/install-reconcile-welcome.png)

1. **Brancher** — branchez les contrôleurs avec lesquels vous volez. Appuyez sur un bouton et sa
   ligne s'allume.
2. **Choisir** — répondez à quelques questions courtes, par exemple quel nom garder pour un contrôleur
   que chaque copie appelle différemment. Vos commandes suivent le nom choisi. Trop de questions ?
   **Tout faire comme dans une de mes copies...** règle tout comme dans la copie où vous jouez le plus.
3. **Vérifier** — voyez exactement ce que chaque copie aura, et pourquoi, avant tout changement.

![Vérifier le résultat](images/install-reconcile-check.png)

**Rien ne change avant la dernière étape, et tout est sauvegardé d'abord.** **Pas maintenant** laisse
vos fichiers tels quels. Si les fichiers de commandes d'une copie changent plus tard, par exemple après
une mise à jour du jeu, BindForge demande seulement **Quelle configuration est actuelle ?** et aligne
les autres.

---

### Nouveau dans Elite Dangerous ?

Le jeu ne crée ses fichiers de commandes qu'une fois que vous avez modifié quelque chose, et sans eux Elite Intel ne peut
pas piloter votre vaisseau. Terminez votre entraînement de commandant, puis dans *Options → Commandes* du jeu, réglez le
déplacement de l'interface de la carte de la galaxie sur les touches fléchées et appliquez.

### FrameShift Command, l'appli partenaire

Facultatif. [FrameShift Command](FrameShift-Command) est un planificateur et un tableau de bord créé par un autre
développeur. Installez-le, activez sa connexion Elite Intel, et VEGA peut ouvrir ses pages, faire les achats de vos
configurations enregistrées, planifier leur ingénierie et suivre vos itinéraires enregistrés. Voir
[FrameShift Command avec Elite Intel](FrameShift-Elite-Intel).

### Passer à un autre ordinateur

[**Sauvegarder paramètres et données**](UI-Settings-Tab), dans l'onglet Services, regroupe vos réglages, vos données et vos
commandes personnalisées dans un seul fichier que vous pouvez restaurer sur le nouvel ordinateur.

---

### Désinstallation (Linux)

```shell
~/.var/app/elite.intel.app/uninstall
```

----
Pour tout problème, utilisez **Signaler un bug** dans l'onglet Vega : votre description part directement à l'équipe, sans compte. Pour discuter avec nous, rejoignez la communauté sur Matrix avec un compte gratuit. L'application Element est le meilleur choix, mais n'importe quel navigateur récent suffit pour une discussion rapide. Les rapports de bugs et les pull requests sont les bienvenus.

Communauté 👉[**Matrix**](https://app.element.io/#/room/#krondor:matrix.org)👈
