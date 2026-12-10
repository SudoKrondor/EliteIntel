# FrameShift Command : matériaux et ingénierie

La page **Matériaux** de [FrameShift Command](FrameShift-Command) affiche les matériaux d'ingénierie que vous
détenez, où en obtenir davantage et ce que vous rapporte un échange chez un négociant en matériaux. **Ingénierie**
suit votre progression avec les ingénieurs et planifie vos déblocages, vos plans et les matériaux qu'ils coûtent. Les
deux fonctionnent hors ligne, à partir du journal du jeu et des données de référence fournies avec l'application.

---

## Matériaux

Choisissez **Bruts**, **Manufacturés** ou **Encodés**. Les matériaux sont rangés par famille, une ligne chacune, dans
l'ordre où un négociant en matériaux les présente. Chaque tuile affiche son grade, la quantité détenue par rapport à
la quantité transportable, et ce dont vos configurations enregistrées et vos objectifs ont encore besoin :
**Manque N** ou **Prêt · N prévus**.

![FrameShift Command, Matériaux, les meilleurs emplacements d'un matériau](images/fsc-guide-materials.png)

### Filtrer l'inventaire

- **Rechercher des matériaux…** en trouve un par son nom.
- **Grade** n'affiche qu'un seul grade.
- **Possédés uniquement**, **Manquants pour les configurations** et **Liste de suivi uniquement** réduisent la
  grille. L'étoile sur une tuile l'ajoute à votre liste de suivi.
- **Famille** n'affiche qu'une famille ; **Tri** bascule entre **Ordre du négociant** et **Alphabétique**.
- **Réinitialiser les filtres** les efface tous.

Vos choix sont conservés pour chaque commandant. Les matériaux gardiens et thargoïdes sont marqués **Matériaux non
échangeables**. Quand l'application ne peut pas prouver une limite, elle indique **Limite non vérifiée** plutôt que de
deviner.

### Où obtenir un matériau

Cliquez sur une tuile. La fenêtre a cinq onglets :

- **Meilleurs emplacements** : des sites connus tirés des données de référence. Filtrez-les par **Tous**,
  **Surface**, **HGE**, **Mission** ou **Autre**. Cliquez sur un nom de système ou sur les coordonnées pour les
  copier. Pour un site en surface, **Suivre l'emplacement** ouvre le Suivi de surface. Pour un matériau d'émission de
  haute qualité, **Trouver des candidats HGE** ouvre la [Recherche d'HGE](FrameShift-Guide-System-Search#recherche-dhge)
  prête à chercher.
- **Détails** : comment le matériau se récolte, et combien vos configurations et vos objectifs en demandent.
- **Utilisé dans** : les configurations enregistrées et les plans qui l'utilisent.
- **Négociants** : ce que vous rapporte un échange, et les négociants en matériaux du bon type les plus proches.
  **Rechercher des négociants à moins de 100 LY** nécessite **Paramètres → Services et confidentialité → Spansh →
  Autoriser les recherches de proximité Spansh**. **Trouver des négociants en matériaux proches** ouvre la
  [Recherche de systèmes](FrameShift-Guide-System-Search) filtrée sur ce négociant.
- **Notes** : notes de collecte et liens.

Un site de référence est une zone, pas une promesse : atteindre les coordonnées ne prouve pas qu'un gisement s'y
trouve.

**Vos propres emplacements.** Dans **Meilleurs emplacements**, le bouton **Emplacement personnel** ouvre un
formulaire : système, corps, nom du site, latitude, longitude, la date où vous l'avez vu et des notes. Cochez **J'ai
vérifié personnellement ce matériau à ces coordonnées.**, puis **Enregistrer l'emplacement personnel**. Vos sites
restent séparés des sites de référence.

### Planifier un échange

Ouvrez le **Planificateur d'échanges**. Choisissez la **Catégorie**, ce que vous allez **Céder**, ce que vous allez
**Recevoir** et la **Quantité souhaitée**. Le planificateur affiche le **Taux par lot**, combien céder, et le **Stock
prévu après l'échange**. Une ligne en dessous indique si vous avez assez à céder et si le résultat tient dans votre
capacité. Monter d'un grade dans une même famille coûte 6 pour 1 ; descendre d'un grade donne 3 pour 1 ; changer de
famille coûte davantage. Les matériaux Odyssey et gardiens ne s'échangent pas. Votre stock ne change que lorsque le
jeu signale l'échange.

### Suivi de surface

Le Suivi de surface est une petite fenêtre qui vous guide jusqu'à un site en surface, à pied ou en SRV. Il s'ouvre
depuis **Suivre l'emplacement**, depuis le bouton **Suivi** de la page Matériaux, ou depuis le bouton **Suivi de
surface** qui reste sur toutes les pages tant qu'une cible est définie. Il affiche une boussole avec le virage à
prendre, vos coordonnées et celles de la cible, la distance en surface et votre altitude, et indique **CIBLE
ATTEINTE** quand vous êtes sous le **Seuil d'arrivée (m)** (100 m au départ). **Arrêter de suivre** y met fin.

Dans **Paramètres du suivi**, **Toujours au premier plan** le garde par-dessus le jeu ; jouez pour cela en fenêtre
sans bordure, car le plein écran exclusif masque les autres fenêtres. Il fonctionne sous Windows et sous Linux.

---

## Ingénierie

La page a quatre onglets : **Vue d'ensemble**, **Planificateur d'ingénierie**, **Arbre de déblocage** et **Plans
épinglés**.

### Vue d'ensemble

Tous les ingénieurs, regroupés par distance en ligne droite depuis votre système actuel (**Dans ce système**, **À
moins de 100 LY** et ainsi de suite). **Rechercher des ingénieurs…** en trouve un par son nom ou par ce sur quoi il
travaille. Chaque carte montre où vous en êtes avec cet ingénieur (**Invité**, **Débloqué** et ainsi de suite), le
grade maximal de chaque chose qu'il modifie, votre grade d'accès et les plans qu'il propose. Pour un ingénieur qui
vous a invité, **Pour débloquer** liste ce qu'il demande, avec **Voir les exigences sur Inara** pour en lire plus
dans votre navigateur.

Votre progression vient uniquement du journal du jeu. Un ingénieur que vous n'avez jamais rencontré dans le journal
apparaît comme inconnu, et les livraisons partielles ne sont pas suivies.

### Planificateur d'ingénierie

![FrameShift Command, Planificateur d'ingénierie, planificateur de plans](images/fsc-guide-engineering-planner.png)

En haut, **Objectif d'ingénierie** réduit les ingénieurs à un type de travail (par exemple **Portée de saut / FSD**
ou **Boucliers**). **Conseils et prochaines étapes** suggère quoi faire ensuite.

Pour planifier un plan, utilisez le **Planificateur de plans d'ingénierie** :

1. Choisissez la **Catégorie d'ingénierie**, puis le **Module compatible**. Vos propres modules et vos configurations
   enregistrées viennent en premier.
2. Choisissez le **Plan**, le **Grade souhaité** et un **Effet expérimental**, ou **Aucun**.
3. Donnez-lui un **Nom de l'objectif** si vous le souhaitez.
4. Vérifiez **Jets restants estimés — modifiables, non garantis** : combien de jets vous prévoyez par grade.
   Changez-les selon votre chance. **Utiliser la progression enregistrée du module pour le budget** part de ce que
   votre module a déjà.
5. Lisez le **Budget de matériaux combiné** : requis, enregistré et manquant, pour chaque matériau, avec un échange
   possible quand il peut aider.
6. Appuyez sur **Enregistrer l'objectif d'ingénierie**.

Pour planifier tout un vaisseau, utilisez **Planifier une configuration de vaisseau enregistrée** sous **Objectifs
d'ingénierie personnels** : **Sélectionner une configuration locale**, puis **Enregistrer l'objectif d'ingénierie de
la configuration**. Chaque objectif affiche sa prochaine étape et les matériaux qui lui manquent encore. Vous pouvez
le mettre en pause, le modifier, le marquer comme fait (**Marquer terminé localement**) ou le supprimer.

### Arbre de déblocage

Un graphe de qui vous recommande à qui : **Débloqué**, **Invité** et **Inconnu** dans la légende. Cliquez sur un
ingénieur pour voir son système (avec **Copier**) et les **Conditions de déblocage · liste de preuves**. Quand le
journal ne peut pas dire si vous avez rempli une condition, notez-la vous-même sous **Suivi manuel**. **Ajouter un
objectif de déblocage** ajoute le déblocage à vos objectifs. Une coche manuelle est une note pour vous : elle ne
change jamais votre accès dans le jeu.

### Plans épinglés

Notez le plan que vous comptez épingler chez chaque ingénieur. Ces épingles n'existent que dans FrameShift Command :
elles ne lisent ni ne modifient vos plans épinglés dans le jeu, faites donc la correspondance à la main. Les
objectifs, les épingles et les relevés manuels sont conservés pour chaque commandant.

---

## Avec Elite Intel

Demandez à VEGA ce qu'il reste à modifier sur une configuration enregistrée, ou qui peut modifier l'un de vos modules
installés : voir [Ingénierie](FrameShift-Engineering). Ouvrez Matériaux sur un onglet (*« Affiche l'onglet
manufacturés dans FrameShift »*) ou n'importe quel onglet d'Ingénierie à la voix : voir
[Commande vocale](FrameShift-Voice-Control).
