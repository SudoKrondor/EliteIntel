# Pont LLM (expérimental)

> **Expérimental. Réservé aux utilisateurs avancés. À utiliser à vos risques et périls.**
> Le pont LLM permet à Elite Intel de parler à des modèles d'IA que nous ne prenons pas en charge.
> Son bon fonctionnement dépend entièrement du modèle que vous placez derrière. Il peut très bien
> fonctionner, il peut inventer des paramètres et des données, ou il peut ne pas fonctionner du tout.
> L'équipe Elite Intel ne peut pas vous aider pour les problèmes rencontrés pendant l'utilisation
> du pont.

[Elite Intel Bridge](https://github.com/ai4coo/EliteIntelBridge) est une petite application qui
tourne à côté d'Elite Intel sur votre ordinateur. Elite Intel croit parler à LM Studio, mais le pont
transmet chaque question à l'outil en ligne de commande d'un abonnement IA que vous avez déjà, et
renvoie la réponse.

C'est un projet à part, fait par un membre de la communauté, pas par l'équipe Elite Intel.

<img src="images/llm-bridge.png" width="400" alt="Elite Intel Bridge avec Claude choisi et des requêtes dans sa liste Activity">

---

## Pour qui

Le pont s'adresse aux joueurs qui paient déjà un abonnement IA, sont à l'aise avec une fenêtre de
commandes et veulent expérimenter. Si vous voulez simplement qu'Elite Intel fonctionne, utilisez
plutôt une des configurations prises en charge :

| Configuration prise en charge | Guide |
|-------------------------------|-------|
| **Local** : LM Studio avec `google/gemma-4-e4b` | [Choisir votre LLM](installing-local-llms) |
| **Cloud** : une clé API de xAI, OpenAI, Anthropic, Google ou DeepSeek | [LLM cloud](cloud-llm-options) |

Elite Intel est construit et testé autour d'elles. Ses instructions, ses commandes et sa façon de
lire les réponses sont réglées pour elles.

---

## Avant de commencer

Lisez tout ceci d'abord. Si quoi que ce soit vous pose problème, n'utilisez pas le pont.

**Les résultats varient d'un modèle à l'autre.** Elite Intel demande au modèle de choisir la bonne
commande et d'en remplir les détails : un nom de système, une marchandise, une distance. Un modèle
pour lequel il n'a pas été conçu peut :

| Ce qui peut arriver | À quoi ça ressemble |
|---------------------|---------------------|
| **Ça marche bien** | Vega répond et agit comme sur un modèle pris en charge |
| **Il invente des choses** | Mauvaises commandes, paramètres inventés, systèmes ou stations qui n'existent pas, prix ou distances absents de vos données |
| **Ça ne marche pas du tout** | Vega ne répond pas, répond en retard ou échoue à chaque tour |

Un modèle peut aussi bien se comporter un jour et mal le lendemain, quand son éditeur le met à jour.

**Vérifiez les conditions de votre abonnement.** Le pont pilote un abonnement IA grand public depuis
une autre application. Chaque fournisseur a ses propres règles à ce sujet, et certains ne le
permettent pas. C'est votre compte qui est en jeu.

**Chaque question compte dans votre abonnement.** Quand vous atteignez la limite d'utilisation de
votre forfait, Vega cesse de répondre jusqu'à ce que la limite soit réinitialisée.

**L'aide vient du pont, pas de nous.** Si Elite Intel se comporte mal alors qu'il est connecté au
pont, signalez-le sur la [page des tickets](https://github.com/ai4coo/EliteIntelBridge/issues) du
pont, en précisant l'outil d'IA et le modèle utilisés. Merci de ne pas le signaler à l'équipe Elite
Intel : nous ne pouvons pas distinguer une panne d'Elite Intel d'une panne d'un modèle pour lequel
nous ne l'avons pas conçu. Pour savoir si un problème vient de nous, revenez à une configuration
prise en charge et réessayez.

---

## Avec quoi ça marche

Le pont utilise l'outil en ligne de commande de votre abonnement IA, pas une clé API :

| IA | Outil en ligne de commande | Testé avec Elite Intel |
|----|----------------------------|------------------------|
| **Claude** (Pro, Max, Team ou Enterprise) | Claude Code | Oui. Le plus rapide, et la suggestion du pont lui-même |
| **ChatGPT** (Plus, Pro, Business, Edu ou Enterprise) | Codex CLI | Oui |
| **Grok** (un forfait qui inclut Grok Build) | Grok CLI | Oui |
| **Gemini** (un compte Google) | Antigravity CLI | Pas par nous |

« Testé » veut dire que le pont a été essayé avec cet outil et son modèle léger par défaut, pour
prouver que l'idée fonctionne. Cela ne veut pas dire que le modèle est pris en charge, et cela ne
dit rien des autres modèles.

Dans le pont, vous pouvez choisir un autre modèle pour chaque outil, ou taper n'importe quel nom de
modèle que l'outil accepte. Chaque modèle choisi est une expérience à part entière. Les modèles
légers et rapides avec lesquels le pont démarre sont le meilleur point de départ : Vega pose des
questions courtes, et vous attendez chaque réponse.

Il vous faut Windows 10 ou 11, ou Linux (Ubuntu 24.04 ou plus récent). Le pont doit tourner sur
**le même PC qu'Elite Intel** : il n'accepte pas les connexions venant d'autres ordinateurs.

---

## Mise en place

Le [guide du pont](https://github.com/ai4coo/EliteIntelBridge#quick-start) donne les étapes
complètes et à jour, avec les commandes d'installation de chaque outil d'IA. En bref :

1. **Installez un outil d'IA en ligne de commande et connectez-vous** avec le compte de votre abonnement.
2. **Installez Elite Intel Bridge** depuis sa [page des versions](https://github.com/ai4coo/EliteIntelBridge/releases).
3. **Lancez le pont, choisissez votre IA et cliquez sur Test.** Une ligne verte indique que l'IA a répondu.
4. **Copiez les deux lignes que le pont affiche pour Elite Intel** : **Address for EliteIntel** et
   **Model name for EliteIntel**. Chacune a un bouton **Copy**.
5. **Dans Elite Intel**, ouvrez **Services → Services IA → Modèle de langage (LLM)** et choisissez
   **LMStudio**. Collez l'adresse dans **Adresse** et le nom du modèle dans **Modèle**, puis cliquez
   sur **Enregistrer** :

| Champ | Valeur |
|-------|--------|
| **Adresse** | `http://127.0.0.1:18434/v1/chat/completions`, sauf si vous avez changé le port du pont |
| **Modèle** | Le nom de modèle donné par le pont. Il commence toujours par `eibridge/`, par exemple `eibridge/claude-haiku` |

6. **Démarrez ou redémarrez les services** dans l'onglet Vega.

Le `eibridge/` au début du nom de modèle est ce qui indique à Elite Intel qu'un pont est utilisé.
La première fois que les services démarrent avec lui, Vega vous dit une seule fois que vous êtes
connecté à un autre modèle d'IA par un pont, et que son comportement ne peut pas être prévu. C'est
normal. Vous ne l'entendrez plus. Elite Intel laisse aussi son propre LM Studio arrêté tant qu'un
pont est configuré, pour qu'il n'occupe pas la mémoire de votre carte graphique.

---

## Pendant le jeu

- **Lancez le pont avant de jouer** et laissez-le tourner. Vous pouvez le réduire. S'il ne tourne
  pas, Vega ne peut pas répondre.
- **Quand vous choisissez une autre IA ou un autre modèle dans le pont, son nom de modèle change.**
  Recopiez le nouveau nom dans le champ **Modèle** d'Elite Intel.
- **Chaque question apparaît dans la liste Activity du pont**, avec le temps de réponse. Si Vega se
  tait, regardez d'abord là.
- **Les phrases de commande exactes restent instantanées.** Elite Intel les reconnaît lui-même sans
  interroger l'IA, elles fonctionnent donc comme avec n'importe quelle autre configuration.

---

## Revenir en arrière

Pour revenir à une configuration prise en charge, remettez votre adresse LM Studio et
`google/gemma-4-e4b` dans **LMStudio**, ou choisissez **Configuration cloud** et configurez un
fournisseur comme dans [LLM cloud](cloud-llm-options). Cliquez sur **Enregistrer**, redémarrez les
services dans l'onglet Vega et fermez le pont. Rien d'autre n'est à défaire dans Elite Intel.
