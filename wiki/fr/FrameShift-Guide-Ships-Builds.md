# FrameShift Command : vaisseaux et configurations

**Vaisseaux et configurations**, dans [FrameShift Command](FrameShift-Command), affiche les vaisseaux et les modules
entreposés que votre journal de jeu a enregistrés, et vous permet de planifier des configurations de vaisseau et de
les enregistrer. Tout fonctionne hors ligne et rien ne change dans le jeu : une configuration est un plan, pas votre
vaisseau.

La page a quatre onglets : **Ma flotte**, **Modules entreposés**, **Planificateur de configurations** et
**Configurations enregistrées**.

---

## Ma flotte

Vos vaisseaux tels que le journal les a vus en dernier. Choisissez-en un pour voir son nom, l'endroit où il a été
enregistré en dernier, son rachat, sa portée de saut et la fraîcheur de sa configuration. Un vaisseau que vous
n'avez pas piloté depuis un moment affiche sa dernière configuration connue.

- **Voir la configuration** liste chaque emplacement : module, classe et catégorie, ingénierie et valeur.
- **Créer depuis la configuration enregistrée** démarre un brouillon dans le **Planificateur de configurations** à
  partir de ce vaisseau tel qu'il est équipé. C'est le moyen le plus rapide de planifier des changements sur un
  vaisseau que vous possédez.
- **Créer un brouillon vide** démarre un brouillon sur cette coque sans aucun équipement.

### Visionneuse du modèle de vaisseau

**Voir le modèle du vaisseau** affiche l'illustration de la coque (**Coque**) ou une photo (**Photo**). Sous **Modèle
3D et commandes de la visionneuse**, vous pouvez ajouter votre propre modèle 3D : **Importer un maillage 3D** accepte
un fichier GLB ou STL de moins de 25 Mo avec moins de 400 000 triangles (un GLB doit contenir ses textures). Le
modèle est conservé pour cette coque. Faites glisser pour le tourner, utilisez la molette pour zoomer ; **Rotation
automatique** et **Réinitialiser la vue** font le reste. **Remplacer le maillage** et **Supprimer le maillage** le
changent ou le retirent.

---

## Modules entreposés

Chaque module que le journal a enregistré en entrepôt, avec le nombre de modules modifiés et l'endroit où ils sont.
Filtrez par **Type de module**, **Taille**, **Lieu d'entreposage** et **État d'ingénierie**, ou cherchez par nom.

- **Planifier un transfert** montre ce qu'implique un transfert. Le transfert lui-même se fait dans le jeu.
- **Utiliser la configuration de base dans le brouillon** place le même module dans un emplacement correspondant de
  votre brouillon. Seul le module de base est copié, pas son ingénierie.

---

## Planificateur de configurations

![FrameShift Command, Planificateur de configurations, configuration du module](images/fsc-guide-build-planner.png)

### Planifier une configuration, étape par étape

1. Choisissez une **Coque** et saisissez un **Nom de la configuration**. Une **Configuration de départ** (par exemple
   **Explorateur** ou **Minage de cœur**) installe un équipement cohérent pour commencer ; **Personnalisé** part de
   zéro. Changer de coque démarre un nouveau brouillon.
2. Dans **Agencement de la configuration**, ouvrez **Modules principaux**, **Modules optionnels**, **Points
   d'emport** ou **Supports utilitaires** et cliquez sur un emplacement.
3. Dans **Configuration du module**, choisissez un **Module compatible**, ou **Réutiliser un module entreposé
   enregistré (configuration de base uniquement)**. Réglez sa **Priorité d'alimentation**.
4. Pour l'ingénierie, choisissez le **Plan d'ingénierie**, le **Grade cible**, les **Jets restants au grade cible**
   et un **Effet expérimental (matériaux uniquement)**. La fenêtre affiche les **Matériaux requis** et les
   **Ingénieurs disponibles pour ce plan et ce grade**, avec **Ouvrir dans Ingénierie**.
5. **Trouver où acheter** ouvre la
   [recherche d'équipement](FrameShift-Guide-System-Search#trouver-le-vendeur-le-plus-proche-dun-module) pour trouver
   le vendeur le plus proche (il faut que Spansh soit activé dans **Paramètres → Services et confidentialité**).
6. Appuyez sur **Appliquer au brouillon**. Recommencez pour chaque emplacement.
7. Surveillez les valeurs en haut : **Estimation du bouclier**, **Modèle d'intégrité de la coque**, **Masse à
   vide**, **Consommation d'énergie**, **Estimation d'un saut** et **Coût d'achat de base**. Sous **Validation de la
   configuration et plan de matériaux**, réglez la **Cargaison embarquée (t)** et le **Carburant embarqué (t)**, et
   vérifiez quels modules restent alimentés.
8. Si vous le souhaitez, notez un **Rôle (libellé local)** et des **Notes** sous **Notes et rôle de la
   configuration**.
9. Appuyez sur **Enregistrer**. Si une configuration de ce nom existe, confirmez **Remplacer la configuration
   enregistrée ?**

Votre brouillon survit aux changements de page et aux redémarrages, mais il n'est pas enregistré tant que vous
n'appuyez pas sur **Enregistrer**.

> **Seules les configurations enregistrées comptent.** Elite Intel, les objectifs d'ingénierie et les besoins en
> matériaux de la page Matériaux lisent vos configurations enregistrées. Un brouillon non enregistré leur est
> invisible.

### Trouver une configuration de saut

**Recherche de configuration de saut sous contraintes** cherche la meilleure portée de saut en ne changeant que le
réacteur FSD et le générateur. Saisissez un **Coût maximal de la configuration complète (Cr)** et une **Capacité de
soute minimale (t)**, appuyez sur **Trouver une configuration de saut**, puis sur **Appliquer le candidat au
brouillon** ou **Écarter le candidat**.

### Ce qui est modélisé et ce qui ne l'est pas

- Les coûts sont les prix de base du catalogue.
- L'ingénierie modifie la masse, l'énergie et la portée de saut dans les valeurs affichées. Les résistances, les
  dégâts par seconde, la vitesse, la thermique et les effets des expérimentaux sur les statistiques apparaissent comme
  **NON MODÉLISÉ**.
- L'**Estimation du bouclier** est la puissance totale du bouclier, pas son état actuel.
- Les données des vaisseaux et des modules sont fournies avec l'application, à partir des données publiées par
  Coriolis. Coriolis lui-même n'est pas utilisé.

---

## Configurations enregistrées

![FrameShift Command, Configurations enregistrées, comparaison de configurations](images/fsc-guide-saved-builds.png)

La **Bibliothèque des configurations enregistrées** liste vos configurations. Cherchez-les, filtrez par vaisseau et
triez par **Dernière mise à jour** ou **Nom (A–Z)**. Pour la configuration sélectionnée :

- **Charger la configuration** l'ouvre dans le Planificateur de configurations pour la modifier.
- **Dupliquer** en fait une copie pour essayer une variante.
- **Matériaux d'ingénierie manquants** liste les matériaux qui vous manquent pour son ingénierie.
- **Comparer avec** choisit une deuxième configuration. **Comparaison des statistiques clés** montre les différences
  côte à côte.
- **Supprimer** l'efface, après confirmation.

### Importer et exporter

FrameShift Command lit et écrit deux formats : **FrameShift JSON** et **SLEF**, le format de configuration que
partagent de nombreux outils pour Elite (fichiers jusqu'à 500 Ko). Utilisez **Exporter FrameShift JSON** ou
**Exporter SLEF** sur une configuration, et **Importer FrameShift JSON / SLEF** pour en faire entrer une. Si un
fichier SLEF contient plusieurs configurations, vous en choisissez une. Un import devient un brouillon non
enregistré : lisez les avertissements, puis appuyez sur **Enregistrer** pour le garder. Il n'y a pas d'import ni
d'export Coriolis ou EDSY.

Les configurations sont conservées dans la base de données de FrameShift Command, un ensemble par commandant.

---

## Avec Elite Intel

Choisissez une configuration enregistrée par son numéro : VEGA trouve où acheter les pièces qui vous manquent, trace
l'itinéraire et garde une liste d'achats sur l'overlay : voir [Configurations de vaisseau](FrameShift-Ship-Builds).
Demandez ensuite quels ingénieurs la configuration demande : voir [Ingénierie](FrameShift-Engineering).
