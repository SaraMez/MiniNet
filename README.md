# MiniNet — mini réseau social à composants et connecteurs (ASA, ALMA M2)

Java 17+, aucune dépendance externe. Interface graphique Swing à trois onglets :
Connexion, Publications, Messages.

## Lancer dans IntelliJ

1. `File > Open...` puis choisir le dossier `mininet` (IntelliJ reconnaît le `pom.xml`).
2. Vérifier `File > Project Structure > Project SDK` : Java 17 ou plus.
3. Clic droit sur `src/main/java/com/mininet/Main.java` > **Run 'Main.main()'** : la fenêtre s'ouvre.
4. 4.Au premier lancement, aucun compte n'existe : créer au moins deux comptes dans l'onglet Connexion (par exemple alice et bob), puis se connecter.
5. Options (`Run > Edit Configurations > Program arguments`) :
   - `--trace` : affiche dans la console chaque événement publié et livré par le bus
   - `--demo` : scénario automatique de vérification (16 contrôles), sans fenêtre

En ligne de commande :

```
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out com.mininet.Main          # fenêtre
java -cp out com.mininet.Main --demo   # scénario automatique
```

Les données (comptes, amis, posts, messages) sont enregistrées dans `mininet-data.ser`
(supprimer ce fichier pour repartir de zéro). Les notifications restent en mémoire.

## L'interface

| Onglet | Contenu |
|---|---|
| Connexion | créer un compte, se connecter, se déconnecter |
| Publications | publier un texte, un lien ou une image ; fil d'actualité |
| Messages | liste d'amis (ajouter, retirer) et conversation avec l'ami sélectionné |

- Publications et Messages sont désactivés tant que personne n'est connecté.
- Le panneau **Notifications**, en bas, se met à jour tout seul (toutes les secondes).
- `Fichier > Nouvelle fenêtre` : connecter un deuxième utilisateur en même temps (pratique pour la démo).
- `Aide > Architecture` : composants, ports et connecteurs, lus dans le code.

## Architecture

| Composant | Fournit | Requiert |
|---|---|---|
| `GuiClient` | — | IAuthentication, IFriendship, IPosting, IMessaging, INotification |
| `UserManager` | IAuthentication | IPersistence |
| `FriendManager` | IFriendship | IPersistence, IPublish |
| `PostManager` | IPosting | IPersistence, IPublish |
| `MessageService` | IMessaging | IPersistence, IPublish |
| `NotificationService` | INotification | ISubscribe |
| `EventBus` | IPublish, ISubscribe | — |
| `Storage` | IPersistence | — |

| Connecteur | Type | Rôle |
|---|---|---|
| `CallConnector` | appel de procédure, synchrone | enregistre la liaison port requis → port fourni (9 instances) |
| `EventConnector` | publish / subscribe, asynchrone | relie un composant à l'EventBus, rôle publieur ou abonné (4 instances) |

`Configuration.java` est la seule classe qui crée les composants et les connecteurs :
c'est le diagramme de composants écrit en code.

## Documents

- `docs/MiniNet – Document d'architecture.pdf` : le rapport d'architecture
- `docs/uml/` : les 7 diagrammes UML (sources PlantUML `.puml` et images `.png`)
- `docs/captures/` : captures des trois onglets


## Structure

```
src/main/java/com/mininet/
├── Main.java, Configuration.java, Demo.java
├── components/   GuiClient, UserManager, FriendManager, PostManager,
│   │             MessageService, NotificationService, EventBus, Storage
│   └── gui/      LoginTab, PostsTab, MessagesTab, Services, Context, Ui
├── connectors/   Connector, CallConnector, EventConnector
├── ports/        IAuthentication, IFriendship, IPosting, IMessaging,
│                 INotification, IPersistence, IPublish, ISubscribe
├── events/       Event, PostCreated, MessageSent, FriendAdded
└── model/        User, Post, PostType, Message, MiniNetException
```
