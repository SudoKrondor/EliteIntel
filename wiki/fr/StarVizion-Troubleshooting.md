# StarVizion: Dépannage

Regardez d'abord **Problems** dans la barre du bas. Il liste ce qu'il faut corriger, et **Show in graph** (montrer dans
le graphe) vous y mène. À côté, l'**Output Log** (journal) dit ce qui s'est passé, et quand.

---

## Démarrage

**Windows affiche « Windows a protégé votre ordinateur » (Windows protected your PC).** StarVizion n'a pas de certificat
payant. Cliquez sur **Informations complémentaires** (More info), puis sur **Exécuter quand même** (Run anyway).

**Windows indique que Smart App Control l'a bloqué.** Il n'est pas possible d'autoriser un seul programme. StarVizion ne
peut pas fonctionner tant que Smart App Control (le contrôle intelligent des applications) est activé.

**L'AppImage ne fait rien sous Linux.** Rendez-la exécutable avec `chmod +x`, et lancez-la depuis un terminal pour voir
ce qu'elle dit. Si FUSE manque, installez `fuse3`. Votre distribution doit dater de 2022 ou après.

**« StarVizion is already running. » (StarVizion est déjà lancé)** Un seul à la fois peut utiliser vos données. Cherchez
sa fenêtre, ou arrêtez-le dans le gestionnaire des tâches.

**Il indique que vos créations ne peuvent pas être ouvertes.** Le fichier est endommagé, ou un StarVizion plus récent l'a
enregistré. **Start with a new one** (repartir d'un nouveau) garde l'ancien fichier à côté, sous un autre nom. Restaurez
ensuite une [sauvegarde](StarVizion-Sharing-Backups#sauvegardes). Ou bien choisissez **Quit** (quitter), et installez la
dernière version.

---

## Je ne vois pas mon Vizlet

1. Est-il sur **ON** dans **LIBRARY** ? S'il indique **ON, hidden** (allumé, masqué), appuyez sur **Show** (afficher) sur
   son HoloFrame, ou regardez **When to show** (quand l'afficher) dans les réglages de sa fenêtre.
2. Y a-t-il quelque chose sur le **nœud Vizlet** ? Seul ce qui figure dans sa liste est dessiné.
3. Activez **Show outline** (afficher le contour). La fenêtre est peut-être là, mais vide.
4. Dans **Vizlet Window**, mettez **X** et **Y** à 100. Elle est peut-être sur un écran qui n'est plus là.
5. Le jeu est-il en plein écran exclusif ? Utilisez le mode **sans bordure**.

---

## Il ne bouge pas

- Regardez le nœud de l'appareil. La barre bouge-t-elle quand vous bougez le joystick ? Sinon, l'appareil n'est pas
  connecté, ou c'est un autre axe.
- **missing** (absent) ou **to match** (à faire correspondre) sur le nœud :
  [choisissez votre appareil](StarVizion-Controllers#choisir-un-autre-appareil).
- La ligne de la Synapse est-elle rouge ? Sa formule contient une erreur.
- L'axe est-il sur la bonne ligne ? Sur **Rotation**, il fait tourner, et un cercle qui tourne semble immobile.

**Mon contrôleur n'est pas dans la liste.** Sous Linux, cherchez une commande
[sous les icônes](StarVizion-Controllers#linux--un-contrôleur-qui-napparaît-pas). Sous Windows, vérifiez que le
contrôleur fonctionne dans la fenêtre des contrôleurs de jeu de Windows.

---

## OBS

**Mon Vizlet n'est pas dans la liste d'OBS (Linux).** Activez **Capture window** (fenêtre à capturer) dans les réglages
de sa fenêtre.

**Le fond est noir.** Sous Windows, réglez la **Méthode de capture** (Capture Method) sur
**Windows 10 (1903 and up)**. Ou utilisez un
[fond coloré et un filtre Color Key](StarVizion-On-Screen#si-le-fond-nest-pas-transparent).

**Le Vizlet n'est plus par-dessus mon jeu depuis que j'ai activé Capture window (Linux).** Un jeu qui remplit l'écran le
recouvre. Dupliquez le Vizlet et activez **Capture window** dans un seul des deux.

**Il y a un cadre fin autour.** Désactivez **Show outline**.

---

## Je ne peux pas cliquer sur la fenêtre ni la faire glisser

**Click-through** (laisser passer les clics) ou **Locked** (verrouillée) est activé. Désactivez-le sur le nœud du Vizlet
ou dans **Vizlet Window**.

---

## Chat

- **Connect est grisé.** Survolez-le : il dit ce qui manque.
- **YouTube ne se connecte pas.** Le stream est-il en direct, et son chat activé ? Est-ce bien l'adresse de ce stream,
  et non celle du précédent ? **YouTube Data API v3** est-elle activée pour votre clé ?
- **Il s'arrête avec un message sur le quota.** La quantité que Google accorde par jour à votre clé est épuisée. Elle
  repart à zéro à minuit, heure du Pacifique.
- **Twitch me demande de me reconnecter.** Vous avez retiré l'autorisation sur Twitch, ou changé votre mot de passe.
  Appuyez sur **Connect** (connecter).
- **Rien ne s'affiche alors qu'il est connecté.** Appuyez sur **Try chat line** (essayer une ligne de chat). Si cette
  ligne s'affiche, attendez-en une vraie.

**Je n'entends aucun son.** Le haut-parleur de la barre du haut est-il coupé ? Le volume est-il monté, dans **Settings**
(réglages) et sur l'Audio ? Un son ne se joue que pour un événement de votre stream, pas pour un bouton de votre
contrôleur.

---

## Ce que cette bêta ne sait pas encore faire

- Afficher des images ou des vidéos
- Utiliser les données d'un jeu, ou des plugins créés par d'autres. Un plugin Elite Intel est prévu.
- Lire le clavier ou la souris
- La VR sous Linux
- S'afficher par-dessus un jeu en plein écran exclusif
- D'autres langues que l'anglais

---

## Dites-le-nous

Quelque chose ne marche pas ? Venez dans le [chat Matrix](https://app.element.io/#/room/#krondor:matrix.org)
([nouveau sur Matrix ?](../Matrix-How-To.html)) ou ouvrez un
[ticket sur GitHub](https://github.com/SudoKrondor/StarVizion/issues). Merci d'indiquer :

- votre système, et si vous utilisez Wayland ou X11 sous Linux,
- ce que vous avez fait et ce que vous avez vu,
- et ce que dit l'**Output Log**.

Si c'est un Vizlet en particulier qui pose problème,
[exportez-le](StarVizion-Sharing-Backups#partager-ce-que-vous-avez-créé) et joignez le fichier.
