# Politique de confidentialité d'Elite Intel HUD

Cette politique concerne **Elite Intel HUD**, l'appli Android qui affiche le HUD d'Elite Intel sur un téléphone ou
une tablette. L'application de bureau a [sa propre politique](Privacy).

*Dernière mise à jour : 6 décembre 2026*

## En bref

L'appli n'envoie rien, ni à nous ni à personne. Elle ne parle qu'à Elite Intel sur votre propre PC, sur votre propre
réseau. Elle donne à votre PC quelques informations sur le téléphone et sa connexion, pour que le rapport
d'assistance d'Elite Intel puisse expliquer pourquoi un téléphone ne s'est pas connecté. Ce rapport ne quitte votre
PC que si vous nous l'envoyez.

## À qui parle l'appli

Uniquement au PC avec lequel vous l'avez appairée, par votre réseau local, chiffré en TLS. Elle compare le
certificat du PC à celui vu lors de l'appairage, et ne parle donc à aucun autre ordinateur. Elle n'a ni compte, ni
service de statistiques ou de publicité, ni rapports de plantage, et n'utilise aucun service sur Internet.

Pour retrouver votre PC quand son adresse change, elle demande au réseau local le PC d'Elite Intel par son
certificat (mDNS). Cette question ne quitte jamais votre réseau.

## Ce que l'appli garde sur le téléphone

- **L'appairage** : les adresses réseau de votre PC, son port, son nom et l'empreinte de son certificat, et le
  jeton que le PC a donné à ce téléphone.
- **L'apparence du PC la dernière fois** : la langue d'Elite Intel et les couleurs de l'overlay, pour que l'appli
  ait le bon aspect avant que le PC réponde.
- **Votre réglage de luminosité.**

Tout cela reste dans le stockage privé de l'appli sur le téléphone. C'est exclu des sauvegardes du téléphone et des
transferts vers un autre appareil. **Oublier ce PC** dans le menu de l'appli efface l'appairage, la langue et les
couleurs ; désinstaller l'appli efface tout.

## Ce que reçoit le PC

À l'appairage, le téléphone donne à votre PC le nom qu'il porte dans ses propres réglages, ou à défaut son modèle (par exemple « Pixel 7 »), pour que vous distinguiez vos
téléphones dans la liste d'Elite Intel. Elite Intel garde ce nom, une empreinte (hash) du jeton du téléphone et les
dates de son appairage et de sa dernière connexion, sur votre PC seulement. **Oublier** dans la section Appli mobile d'Elite Intel les
efface.

À chaque connexion, le téléphone indique aussi à votre PC son modèle, sa version d'Android et son niveau d'API, la
taille de son écran, la façon dont il dessine le HUD, le type de réseau sur lequel il se trouve (Wi-Fi, données
mobiles, VPN), s'il a l'autorisation réseau local, quelle adresse du PC a répondu et comment il l'a trouvée, et
combien de tentatives de connexion ont échoué depuis la dernière réussie, et pourquoi. Elite Intel garde les plus
récentes de ces informations pour chaque téléphone, sur votre PC, et les met dans son rapport d'assistance, le
téléphone y étant numéroté et non nommé. Le rapport ne quitte votre PC que si vous nous l'envoyez (**Send Report**
dans Elite Intel) ; nous ne l'utilisons que pour corriger le problème, puis nous le supprimons. **Oublier** les efface aussi.

<a id="delete"></a>
## Supprimer vos données

- **Sur le téléphone :** **Oublier ce PC** dans le menu de l'appli efface l'appairage, la langue et les couleurs. Désinstaller l'appli efface tout ce qu'elle gardait.
- **Sur votre PC :** **Oublier**, à côté du téléphone dans la section Appli mobile d'Elite Intel, efface tout ce que le PC gardait sur lui : son nom, l'empreinte (hash) de son jeton, les dates de son appairage et de sa dernière connexion, et ses informations de diagnostic.
- **Un rapport d'assistance que vous nous avez envoyé :** nous ne le gardons que jusqu'à ce que le problème signalé soit résolu, puis nous le supprimons, avec les messages qui s'y rapportent. Pour le faire supprimer plus tôt, demandez sur le [chat Matrix](https://app.element.io/#/room/#krondor:matrix.org) ou ouvrez un ticket sur [GitHub](https://github.com/SudoKrondor/EliteIntel/issues), en indiquant le jour de l'envoi. Nous ne gardons rien d'autre sur vous.

## Autorisations

- **Appareil photo** : uniquement pour lire le QR code d'appairage. L'image est lue sur le téléphone, jamais
  enregistrée ni envoyée.
- **Réseau local** (Android 17 et plus récent), **accès au réseau** et **état du réseau** : pour joindre votre PC
  sur votre propre réseau, et vous dire quand le téléphone n'est pas en Wi-Fi.

## Enfants

L'appli ne nous envoie rien de personne, enfants compris. Seul un rapport d'assistance que vous choisissez
d'envoyer nous parvient.

## Modifications de cette politique

Les modifications sont indiquées ici avec une nouvelle date, et dans le dépôt GitHub :
[github.com/SudoKrondor/EliteIntel](https://github.com/SudoKrondor/EliteIntel).

## Questions

Ouvrez un ticket sur GitHub, ou demandez sur le [chat Matrix](https://app.element.io/#/room/#krondor:matrix.org).
