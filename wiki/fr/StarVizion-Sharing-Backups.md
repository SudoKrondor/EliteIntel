# StarVizion: Partage, sauvegardes et réglages

Donnez un Vizlet à un ami, gardez vos créations en sécurité, et réglez StarVizion à votre goût.

---

## Partager ce que vous avez créé

**Pour donner :** choisissez **Export…** (exporter) dans le menu **···** d'un Vizlet ou d'un HoloFrame, ou dans le menu
du clic droit d'un nœud ou d'un Cortex. Vous obtenez un seul fichier, sons compris.

**Pour recevoir :** appuyez sur **Import…** (importer) dans **LIBRARY**, ou déposez le fichier sur la fenêtre de
StarVizion.

![Le bouton Import… et un Vizlet importé, éteint](images/sv-import.png)

| Vous partagez | Le fichier se termine par |
|---|---|
| Un Vizlet | `.svvizlet` |
| Un HoloFrame avec ses Vizlets | `.svholoframe` |
| Un Cortex | `.svcortex` |
| Un seul nœud | `.svengram`, `.svsynapse`, `.svkinesis`, `.svglia` |

- Un Vizlet ou un HoloFrame importé est sur **OFF** (éteint). Regardez-le d'abord, puis allumez-le.
- S'il a été créé pour un contrôleur, [choisissez le vôtre](StarVizion-Controllers#choisir-un-autre-appareil).
- Le numéro de série de vos contrôleurs n'est **pas** dans le fichier, pas plus que votre clé YouTube ni votre connexion
  Twitch.
- Un fichier ne peut pas lancer de programme. Il ne contient que des formes, des réglages et des formules.

---

## Sauvegardes

StarVizion fait une sauvegarde au premier démarrage de chaque jour, et garde les sept dernières. Changez ce nombre dans
**Settings → Backups → Automatic** (réglages, sauvegardes, automatique). **Back up now** (sauvegarder maintenant) en
crée une qui reste jusqu'à ce que vous supprimiez son fichier.

![Une sauvegarde ouverte dans Settings](images/sv-backup.png)

Cliquez sur une sauvegarde pour voir ce qu'elle contient, puis :

- **Put back** (restaurer) ramène un élément que vous n'avez plus. Si vous l'avez encore, le bouton dit **Put back a copy** (restaurer une copie), et celui de la sauvegarde se place à côté du vôtre.
- **Put everything back…** (tout restaurer) remet tout dans l'état d'alors. Ce que vous avez maintenant est d'abord
  sauvegardé. **Undo** (annuler) ne peut pas revenir sur cette opération.

Une sauvegarde ne contient ni votre thème, ni la disposition de la fenêtre, ni votre clé YouTube, ni votre connexion
Twitch.

Les sauvegardes sont dans un dossier à côté de vos données, dont le nom est indiqué sous **Backups**. Un disque en panne
emporte les deux : copiez-en donc une ailleurs de temps en temps.

---

## Réglages

L'engrenage de la barre du haut les ouvre.

![La fenêtre Settings](images/sv-settings.png)

| Réglage | À quoi il sert |
|---|---|
| **Theme** | Thème : **Dark** (sombre), **Light** (clair), **Colour-blind friendly** (adapté au daltonisme) ou **High contrast** (contraste élevé). Il change StarVizion, jamais vos Vizlets. |
| **Text size** | Taille du texte, de 90 à 150 %. **Ctrl** avec **+** ou **−** la change aussi, et **Ctrl+0** la rétablit. |
| **Moving dashes on Signal wires** | Des tirets mobiles montrent sur les fils dans quel sens vont les données. |
| **Volume** | Le volume de tous les sons. |
| **Updates** | Voir [Mises à jour](StarVizion-Getting-Started#mises-à-jour). |
| **Backups** | Voir ci-dessus. |

---

## Où sont vos données

| | Windows | Linux |
|---|---|---|
| Vos créations | `%APPDATA%\StarVizion` | `~/.local/share/StarVizion` |
| Réglages | `%APPDATA%\StarVizion` | `~/.config/StarVizion` |

Lancez StarVizion avec `--data-folder` et un dossier pour garder un deuxième ensemble, séparé :

```bash
./StarVizion-x86_64.AppImage --data-folder ~/StarVizion-test
```

---

## Ce qui quitte votre ordinateur

| Quand | Quoi | Vers qui |
|---|---|---|
| Au démarrage, si vous ne l'avez pas désactivé | Une demande pour connaître la dernière version. GitHub voit votre adresse IP, comme tout site web, et rien de ce que vous faites. | GitHub |
| Une fois par jour, si vous ne l'avez pas désactivé | La version, et s'il s'agit de Windows ou de Linux, sous un identifiant aléatoire qui ne dit rien de vous, pour savoir combien de personnes utilisent StarVizion. Google voit votre adresse IP, comme tout site web. | Google (Firebase) |
| Pendant que YouTube est connecté | Votre clé API et l'identifiant de votre stream | Google |
| Pendant que Twitch est connecté | Votre connexion | Twitch |

C'est tout. Ce que vous faites et ce que vous créez n'est jamais compté ni envoyé chez nous, et il n'y a ni compte chez
nous, ni publicité. Pour désactiver le décompte quotidien, ouvrez **Settings** (réglages) et décochez **Count this
installation** (compter cette installation).

La clé et la connexion sont enregistrées dans
des fichiers sur votre ordinateur, et jamais écrites dans le journal. Elles ne sont pas chiffrées : ne donnez donc votre
dossier de données à personne.
