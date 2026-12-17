# FrameShift Command : premiers pas

Cette page vous mène du téléchargement à un [FrameShift Command](FrameShift-Command) qui fonctionne : l'installer, le
relier au journal du jeu, vous repérer dans le menu, le tenir à jour et protéger vos données.

[[youtube:36dxfPQ5I5Y]]

---

## Installer

Téléchargez FrameShift Command depuis la page des versions de Dominik :
**[github.com/Domo1702/frameshift-command](https://github.com/Domo1702/frameshift-command/releases/latest)**

- **Windows :** lancez le programme d'installation `.exe`. FrameShift Command a besoin de Microsoft Edge WebView2,
  présent sur la plupart des PC ; s'il manque sur le vôtre, le programme d'installation le télécharge, restez donc
  connecté. Le programme d'installation n'est pas signé, Windows peut donc vous avertir avant de le lancer.
- **Linux (x86-64) :** installez le `.deb` ou le `.rpm` avec votre gestionnaire de paquets, ou rendez l'AppImage
  exécutable et lancez-la (certaines distributions ont besoin de FUSE pour les AppImages). FrameShift Command a besoin
  de WebKitGTK 4.1 et de GTK 3 ; les paquets DEB et RPM les installent avec lui.

**Tutoriels vidéo :** Dominik prépare une série de tutoriels vidéo sur FrameShift Command sur sa chaîne YouTube, **[youtube.com/@Hajdek-M8](https://www.youtube.com/@Hajdek-M8)**.

---

## Connecter le journal du jeu

Elite Dangerous écrit un journal de tout ce que vous faites. FrameShift Command le lit et ne le modifie jamais. Il ne
l'envoie jamais non plus en ligne.

### Où se trouve le journal

| Installation | Où FrameShift Command le cherche |
|---|---|
| Windows | `Saved Games\Frontier Developments\Elite Dangerous` dans votre dossier utilisateur |
| Linux, Steam avec Proton (Steam en Flatpak aussi) | Le préfixe Proton du jeu, sous `steamapps/compatdata/359320`, dans chacune de vos bibliothèques Steam |
| Linux, autres lanceurs (Lutris, Heroic et d'autres) | Pas trouvé tout seul : utilisez **Parcourir** |

### Premier lancement

1. Lancez FrameShift Command. Tant qu'aucun commandant n'est chargé, le tableau de bord affiche
   **BIENVENUE, COMMANDANT**.
2. S'il a trouvé votre dossier de journaux, il indique **Dossier des journaux détecté sur cet ordinateur.** Appuyez
   sur **Importer les journaux détectés**.
3. Sinon, appuyez sur **Connecter les journaux**. Cela ouvre **Paramètres → Connexion au journal**. Appuyez sur
   **Parcourir**, choisissez le dossier, puis appuyez sur **Importer et surveiller**.

FrameShift Command importe d'abord tout l'historique de votre journal. Avec des années de jeu, cela peut prendre un
moment. Ensuite, il guette les nouvelles lignes pendant que vous jouez. Il retient le dossier et se reconnecte tout
seul au lancement suivant.

**Déconnecter**, sur la même page des paramètres, arrête la surveillance. Ce qui a déjà été importé reste.

![Carte de bienvenue de FrameShift Command](images/fsc-guide-welcome.png)

### Choisir votre commandant

La liste déroulante en haut de la fenêtre choisit les enregistrements de quel commandant vous voyez. **Suivre le
commandant actif** affiche celui avec lequel vous jouez en ce moment. Chaque commandant est listé avec son mode de
jeu : **Live**, **Live Odyssey** ou **Legacy**. Legacy a ses propres enregistrements ; Live et Live Odyssey en
partagent un seul.

À côté, vous voyez vos crédits, votre vaisseau et votre système. Entre deux chargements de partie, les crédits sont
une estimation : ils sont recalés à chaque chargement du jeu.

### Est-ce connecté ?

La barre en haut de chaque page affiche l'état de la connexion au journal, la **Dernière synchronisation** et les
**Sources de données** que vous avez activées.

| État | Signification |
|---|---|
| **Surveillance active** | Connecté. Les nouveaux événements apparaissent pendant que vous jouez. |
| **Importation en cours** | Lecture de l'historique de votre journal. |
| **Déconnecté** | Aucun dossier de journaux connecté. |
| **Simulé** | Vous regardez le rejeu simulé, pas vos propres enregistrements. |
| **Erreur** | Quelque chose s'est mal passé. Vérifiez le dossier dans **Paramètres → Connexion au journal**. |

### Essayer sans le jeu

**Essayer le rejeu simulé**, sur la carte de bienvenue, charge un commandant inventé pour que vous puissiez faire le
tour. Un bandeau indique **REJEU SIMULÉ · Tous les enregistrements de commandant affichés ici sont simulés.** et
**Avancer le rejeu** le fait progresser. Le rejeu ne touche jamais à vos vrais enregistrements et ne fait aucune
recherche en ligne.

Pour en sortir, reconnectez votre dossier de journaux : **Paramètres → Connexion au journal → Importer et surveiller**.

---

## Le menu principal

Le menu de gauche a le tableau de bord en haut, puis trois groupes. Sous **Paramètres → Affichage et rejeu →
Interface**, **Disposition de la navigation** bascule entre **Barre latérale complète**, **Rail d'icônes** et
**Automatique**.

| Page | À quoi elle sert | Guide |
|---|---|---|
| **Tableau de bord** | Votre vaisseau, votre système et votre station d'un coup d'œil, et les découvertes de cette visite. | [Tableau de bord](FrameShift-Guide-Dashboard) |
| **RENSEIGNEMENTS GALACTIQUES** | | |
| **Recherche de systèmes** | Trouver des systèmes, des stations et des services autour de vous. | [Recherche de systèmes](FrameShift-Guide-System-Search) |
| **Recherche d'HGE** | Où trouver des émissions de haute qualité pour un matériau. | [Recherche de systèmes](FrameShift-Guide-System-Search#recherche-dhge) |
| **Missions** | Vos missions acceptées, leur avancement et un ordre d'étapes suggéré. | [Commerce](FrameShift-Guide-Trade#missions) |
| **Matériaux** | Vos matériaux, et où en obtenir davantage. | [Matériaux et ingénierie](FrameShift-Guide-Materials-Engineering#matériaux) |
| **Marchandises** | Où acheter et vendre, les routes commerciales et votre cargaison. | [Commerce](FrameShift-Guide-Trade#marchandises) |
| **OPÉRATIONS** | | |
| **Ingénierie** | Ingénieurs, plans et planifications d'ingénierie. | [Matériaux et ingénierie](FrameShift-Guide-Materials-Engineering#ingénierie) |
| **Vaisseaux et configurations** | Votre flotte, vos modules entreposés et vos configurations enregistrées. | [Vaisseaux et configurations](FrameShift-Guide-Ships-Builds) |
| **Minage** | Un cockpit de minage en direct, et une recherche de points chauds. | [Minage et combat](FrameShift-Guide-Mining-Combat#minage) |
| **Opérations de combat** | Un cockpit de combat en direct : votre vaisseau, votre cible, primes et obligations de combat. | [Minage et combat](FrameShift-Guide-Mining-Combat#opérations-de-combat) |
| **Navigation** | Le planificateur d'itinéraire : importer et suivre des itinéraires Spansh. | [Navigation et porte-vaisseaux](FrameShift-Guide-Navigation-Carrier#planificateur-ditinéraire) |
| **Exploration** | Corps célestes, scans, votre itinéraire tracé, exobiologie et gains non vendus. | [Exploration](FrameShift-Guide-Exploration) |
| **Powerplay** | Votre allégeance, votre rang et vos mérites, et les systèmes cibles. | [Powerplay](FrameShift-Guide-Powerplay) |
| **Porte-vaisseaux** | Votre porte-vaisseaux, ses services et ses sauts. | [Navigation et porte-vaisseaux](FrameShift-Guide-Navigation-Carrier#porte-vaisseaux) |
| **UTILITAIRES** | | |
| **Recherche IA** | Poser des questions sur vos enregistrements, avec votre propre clé OpenAI. | [Paramètres](FrameShift-Guide-Settings#recherche-ia) |
| **Alertes de marché** | Des recherches de marché enregistrées, revérifiées tant que FrameShift Command est ouvert. | [Commerce](FrameShift-Guide-Trade#alertes-de-marché) |
| **Carte galactique** | La liste des systèmes que vous avez visités. | [Recherche de systèmes](FrameShift-Guide-System-Search#carte-galactique) |
| **Paramètres** | Journal, affichage, notifications, voix, confidentialité et données. | [Paramètres](FrameShift-Guide-Settings) |

---

## Mises à jour

**Windows.** FrameShift Command cherche une nouvelle version au démarrage puis toutes les six heures. Quand il y en a
une, un bandeau la nomme. Rien n'est téléchargé tant que vous n'appuyez pas sur **Mettre à jour maintenant**.
L'application se ferme alors, s'installe et se rouvre. Vos paramètres et les données du journal sont conservés. **Me le
rappeler plus tard** masque le bandeau. Vous pouvez vérifier à la main, ou couper la vérification automatique, dans
**Paramètres → Données et mises à jour → Mises à jour de l'application**.

**Linux.** Sous Linux, les mises à jour sont manuelles. Téléchargez le paquet plus récent depuis la page des versions
et installez-le par-dessus l'ancien, de la même façon que la première fois. Vos données restent.

---

## Vos données

Tout ce que sait FrameShift Command se trouve dans une seule base de données sur votre ordinateur,
`frameshift.sqlite` :

- **Windows :** `%APPDATA%\com.frameshift.command\`
- **Linux :** `~/.local/share/com.frameshift.command/`

**Paramètres → Données et mises à jour → Base de données et diagnostics → Lire les diagnostics** affiche le chemin
exact. Les clés API (OpenAI, EliteHub) ne sont pas dans la base de données : elles vont dans le magasin d'identifiants
de votre système (Gestionnaire d'identification Windows, ou GNOME Keyring ou KWallet sous Linux).

### Sauvegarder

Appuyez sur **Paramètres → Données et mises à jour → Base de données et diagnostics → Exporter une sauvegarde SQLite**
et enregistrez le fichier `frameshift-backup.sqlite`. Il contient les enregistrements privés de votre journal, gardez-le
donc pour vous. Les dispositions de pages que vous avez enregistrées n'y sont pas.

### Restaurer

Il n'y a pas de bouton de restauration. Pour restaurer à la main :

1. Fermez FrameShift Command.
2. Déplacez le `frameshift.sqlite` actuel, ainsi que les fichiers à côté qui se terminent par `-wal` et `-shm`, en
   lieu sûr.
3. Copiez votre sauvegarde dans le dossier et renommez-la `frameshift.sqlite`.
4. Lancez FrameShift Command.

Vos journaux sont le véritable registre. Si la base de données est un jour perdue, la mettre de côté et réimporter vos
journaux reconstruit votre commandant. Ce qui n'existe que dans FrameShift Command, comme les configurations et les
itinéraires enregistrés, a besoin de la sauvegarde.

---

## Langue

**Paramètres → Langue et voix** propose deux choix distincts.

- **Langue de l'application :** **Suivre Elite Dangerous**, **Suivre le système** ou **Choisir manuellement**.
  FrameShift Command existe en anglais, allemand, français, espagnol, russe et portugais du Brésil. Une nouvelle
  installation suit votre système d'exploitation. Les traductions sont récentes et encore en cours de relecture par
  des locuteurs natifs. Quelques libellés restent en anglais.
- **Langue des annonces :** **Utiliser la langue de l'application**, ou l'une des six. Vous pouvez par exemple lire
  en allemand et entendre de l'anglais. Les annonces ont besoin du moteur vocal : voir
  [Paramètres, voix et confidentialité](FrameShift-Guide-Settings#annonces-vocales).

---

## Avec Elite Intel

Faites tourner Elite Intel à côté de FrameShift Command, et VEGA peut ouvrir ses pages à la voix, prononcer ses
annonces avec la voix de votre vaisseau et suivre les plans que vous y préparez. Voir
[FrameShift Command avec Elite Intel](FrameShift-Elite-Intel) pour relier les deux applications.
