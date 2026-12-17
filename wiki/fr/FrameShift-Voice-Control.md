# FrameShift Command : commande vocale

Avec [FrameShift Command connecté](FrameShift-Elite-Intel), vous pouvez ouvrir ses pages sans lâcher le manche, et
activer ou désactiver son HUD tactique.

---

## Ouvrir une page ou un onglet

Nommez la page, et dites FrameShift pour que VEGA sache de quelle appli vous parlez :

- *« Ouvre matériaux dans FrameShift. »*
- *« Affiche l'onglet manufacturés dans FrameShift. »*
- *« Passe FrameShift sur le planificateur d'ingénierie. »*
- *« Ouvre la recherche d’HGE dans FrameShift. »*

FrameShift Command affiche cette page, et VEGA dit laquelle elle a ouverte. Nommez un onglet, et la page s'ouvre sur
cet onglet. Nommez seulement la page, et elle s'ouvre sur le dernier onglet affiché.

![FrameShift Command, Matériaux, Manufacturés](images/fsc-materials-tab.png)

Les pages que vous pouvez ouvrir :

| Page | Onglets que vous pouvez nommer |
|---|---|
| Tableau de bord | |
| Recherche de systèmes | |
| Recherche d’HGE | |
| Missions | |
| Matériaux | Bruts, Manufacturés, Encodés, Planificateur d'échanges |
| Marchandises | Acheter, Vendre, Routes commerciales, Ma cargaison |
| Ingénierie | Vue d'ensemble, Planificateur d'ingénierie, Arbre de déblocage, Plans épinglés |
| Vaisseaux et configurations | Ma flotte, Modules entreposés, Planificateur de configurations, Configurations enregistrées |
| Minage | |
| Opérations de combat | |
| Planificateur d’itinéraire | |
| Exploration | Vue d'ensemble, Itinéraire actif, Système et corps, Exobiologie |
| Powerplay | |
| Porte-vaisseaux | Vue d'ensemble, Services, Historique des sauts |
| Recherche IA | |
| Alertes de marché | |
| Carte galactique | |
| Paramètres | HUD tactique |

Appelez une page par le nom sous lequel FrameShift Command l'affiche, dans sa propre langue. FrameShift Command
communique ses pages à Elite Intel à chaque connexion, et de nouveau quand vous changez sa langue : une page ajoutée
dans une nouvelle version de FrameShift Command s'ouvre donc sans mettre à jour Elite Intel.

---

## Activer ou désactiver le HUD tactique

FrameShift Command a son propre overlay en jeu, le [HUD tactique](FrameShift-Guide-Tactical-HUD). Vous pouvez le
désactiver, ou le faire revenir :

- *« Désactive le HUD FrameShift. »* / *« Masque le HUD tactique. »* / *« Cache le HUD FrameShift. »*
- *« Active le HUD FrameShift. »* / *« Affiche le HUD tactique. »* / *« Réaffiche le HUD FrameShift. »*

Cela revient à l'interrupteur **Activer le HUD tactique** de la page HUD tactique de FrameShift Command, et cet
interrupteur suit ce que vous avez dit. C'est le HUD entier : quelles cartes il affiche, et où, se règle dans
FrameShift Command. L'[overlay HUD](UI-HUD-Overlay) d'Elite Intel est séparé, et *« affiche l'overlay »* et
*« masque l'overlay »* n'agissent toujours que sur lui.

| Vous entendez | Ce que cela veut dire |
|---|---|
| HUD FrameShift activé | Il est activé et s'affiche. |
| HUD FrameShift activé. Il apparaîtra dès que cet écran le permettra | Il est activé, mais se cache sur cet écran, la carte galactique par exemple. Il revient quand vous en sortez. |
| Le masquage d'urgence le garde encore hors de l'écran | Activer le HUD lève aussi le masquage d'urgence de FrameShift Command, mais cette fois cela n'a pas marché. Appuyez sur **Reprendre dès que possible** sous **Visibilité** dans les réglages de son HUD tactique. |
| Le HUD de FrameShift n'est pas encore prêt | FrameShift Command est encore en train de démarrer. Réessayez dans un instant. |

![HUD tactique de FrameShift Command](images/fsc-tactical-hud.png)

---

## En cas de problème

| Vous entendez | Que faire |
|---|---|
| FrameShift n'est pas connecté | Lancez FrameShift Command et vérifiez **Paramètres → Intégrations → Elite Intel**. |
| FrameShift n'a pas répondu | FrameShift Command est occupé ou bloqué. Réessayez. Redémarrez-le si cela se répète. |
| FrameShift n'a pas cette page | La page ou l'onglet n'existe pas dans votre version de FrameShift Command. Regardez dans le tableau ci-dessus, ou dans l'appli. |
| FrameShift n'a pas pu ouvrir *[la page]* | FrameShift Command a refusé. Il explique pourquoi sur son propre écran. |

Pour que VEGA prononce les alertes de FrameShift Command, voir [Une seule voix pour les deux applis](FrameShift-Elite-Intel#une-seule-voix-pour-les-deux-applis).
