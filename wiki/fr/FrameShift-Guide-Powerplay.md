# FrameShift Command : Powerplay

La page **Powerplay** suit votre allégeance, votre rang et vos mérites à partir du journal du jeu, trouve des systèmes
où agir, et garde ceux que vous choisissez comme cibles, avec votre propre priorité et vos notes. Un onglet
facultatif, **Renseignements**, ajoute des rapports communautaires d'EliteHub.

La page a cinq onglets : **Ma puissance**, **Renseignements**, **Systèmes**, **Cibles** et **Stratégie**. Tous sauf
**Renseignements** fonctionnent hors ligne, à partir de votre propre journal. FrameShift Command ne prête jamais
allégeance, ne fait jamais défection et ne quitte jamais une puissance à votre place.

---

## Ma puissance

- **Puissance soutenue** : votre puissance, votre **Rang de loyauté enregistré** et vos **Mérites enregistrés**,
  chacun avec l'heure à laquelle le journal l'a signalé en dernier. La barre de progression vers le rang suivant est
  une valeur indicative : c'est le rang du jeu qui compte.
- **Informations sur la puissance** ouvre les détails de votre puissance et ses récompenses, avec un lien pour
  trouver son module spécial dans l'Équipement.
- Les valeurs en dessous montrent les mérites gagnés sous cette allégeance et pendant cette session, et quand tombe
  le prochain tick hebdomadaire (UTC).
- **Activité de mérites** liste vos derniers mérites. **Tout afficher / filtrer** ouvre l'historique complet, que
  vous pouvez filtrer par système, activité, puissance et dates.
- **Système actuel** affiche qui contrôle le système où vous êtes, et son état.

---

## Systèmes

**Systèmes** cherche parmi les systèmes que FrameShift Command a vus dans votre journal. Il ne connaît que les
systèmes que vous avez visités, la liste s'enrichit donc au fil de vos vols.

1. Réglez le **Système de référence**, ou cliquez sur le bouton à côté pour utiliser votre système actuel.
2. Choisissez un **Rayon de recherche** (100 à 5 000 al), la **Puissance dominante**, l'**État** et la **Fraîcheur
   des observations** (l'âge maximal d'un relevé). Réglez l'ordre de **Tri**.
3. Cliquez sur **Rechercher des systèmes**.
4. Cliquez sur un système dans les résultats. Le panneau à côté affiche sa puissance dominante, les puissances à
   portée, son état, sa faction dirigeante et sa population, et la dernière progression de contrôle enregistrée.

**Ouvrir la recherche de systèmes**, **Ouvrir Minage** et **Ouvrir Marchandises** transmettent ce système à ces
pages.

---

## Cibles

**Cibles** cherche de la même façon des systèmes où votre puissance peut agir, et garde ceux que vous enregistrez.

### Enregistrer une cible

1. Ouvrez **Cibles**. Réglez le **Système de référence** et le **Rayon de recherche**, la **Puissance sélectionnée**
   et l'**État**.
2. Choisissez le **Type de cible** : **Acquisition**, **Renforcement**, **Sabotage** ou **Défense**.
3. Cliquez sur **Rechercher des cibles**, puis sur un système dans les résultats.
4. Dans **Détails de la cible**, cliquez sur **Enregistrer comme cible**. La cible est enregistrée avec le type de
   cible que vous avez cherché.
5. Réglez **Ma priorité** sur **Haute**, **Normale** ou **Basse**, et écrivez ce que vous comptez y faire dans **Mes
   notes sur la cible** (jusqu'à 500 caractères).
6. Cliquez sur **Enregistrer les notes**. La page indique **Notes enregistrées localement.**

Pour voir toutes les cibles enregistrées, réglez **Type de cible** sur **Enregistrées** et lancez la recherche. Les
cibles enregistrées sont gardées où qu'elles soient, le rayon ne s'applique donc pas. Sélectionnez-en une pour
changer sa priorité ou ses notes, ou cliquez sur **Supprimer la cible**.

![Onglet Cibles de Powerplay avec une cible enregistrée](images/fsc-guide-powerplay-targets.png)

---

## Stratégie

**Stratégie** dessine le réseau de soutien de votre puissance autour d'un système de votre choix, à partir des
systèmes de votre journal : les bastions et les systèmes fortifiés soutiennent les systèmes à leur portée. Zoomez et
dézoomez, ou cliquez sur **Réinitialiser la vue**.

Sous **Évaluation stratégique**, choisissez un **Scénario modélisé** : **Retirer l'ancre sélectionnée**, **Passer
l'ancre sélectionnée en Fortifié** ou **Passer l'ancre sélectionnée en Exploité**. **Impact potentiel** liste les
systèmes qui perdraient tout le soutien que FrameShift Command connaît.

Ce sont des scénarios « et si » sur les systèmes que vous avez vus, pas des prévisions. Un système que vous n'avez pas
visité peut tout de même soutenir les autres.

---

## Renseignements (EliteHub)

L'onglet **Renseignements** cherche dans les rapports communautaires d'EliteHub, pour que vous puissiez voir des
systèmes que vous n'avez jamais visités. Il est désactivé tant que vous n'avez pas donné votre accord :

1. Ouvrez **Renseignements** et dépliez **Paramètres des renseignements Powerplay** (les mêmes réglages se trouvent
   dans **Paramètres → Services et confidentialité → Renseignements Powerplay**).
2. Activez **Activer les données communautaires EliteHub**.
3. Facultatif : collez une clé EliteHub dans **Clé API EliteHub (facultative)** et cliquez sur **Enregistrer la clé
   EliteHub de façon sécurisée**. Elle va dans le magasin d'identifiants de votre système. La recherche fonctionne
   sans clé.

Réglez ensuite le **Système de référence** (ou **Utiliser le système actuel**), la puissance, l'état signalé et le
rayon, et cliquez sur **Rechercher les systèmes communautaires**. Cliquez sur un rapport pour voir ses détails, dont
les **Conflits d'acquisition signalés**. **Système actuel · observation communautaire** compare ce que dit votre
journal avec ce que signale la communauté.

FrameShift Command n'envoie à EliteHub que les noms de systèmes, la puissance et l'état que vous cherchez. Il n'envoie
jamais votre journal ni votre nom de commandant. Les résultats sont conservés dix minutes ; **Actualiser les
rapports** relance la demande. Les rapports communautaires peuvent être dépassés, et le territoire change à chaque
tick hebdomadaire.

**Activer les renseignements Powerplay**, activé par défaut, doit rester activé pour que l'onglet Renseignements
puisse chercher, et pour les avis Powerplay, comme un changement de contrôle observé dans votre système actuel.

---

## Avec Elite Intel

Tant que vous avez prêté allégeance, Elite Intel liste toutes les cibles que vous avez enregistrées ici, de la plus
prioritaire à la moins prioritaire, quels que soient les filtres affichés par la page, et trace l'itinéraire vers
celle que vous choisissez. Voir [Cibles Powerplay](FrameShift-Saved-Places#cibles-powerplay).
