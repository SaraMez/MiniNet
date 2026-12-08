package com.mininet;

import com.mininet.connectors.CallConnector;
import com.mininet.connectors.Connector;
import com.mininet.model.MiniNetException;
import com.mininet.model.PostType;
import com.mininet.ports.IAuthentication;
import com.mininet.ports.IFriendship;
import com.mininet.ports.IMessaging;
import com.mininet.ports.INotification;
import com.mininet.ports.IPosting;

import java.util.List;

/**
 * Scénario automatique, pratique pour vérifier que tout fonctionne et pour la démo orale.
 * Le script joue le rôle d'un client : il passe lui aussi par des connecteurs d'appel, et la
 * trace montre chaque événement qui traverse le bus (publication puis livraison).
 */
final class Demo {

    private static final String CLIENT = "DemoScript";
    private static int checks = 0;

    private Demo() {
    }

    static void run() {
        Configuration config = new Configuration(null);
        System.out.println("ARCHITECTURE INSTANCIEE" + config.describe());

        Connector.setTracing(true);
        IAuthentication auth = CallConnector.link(CLIENT, IAuthentication.class, config.users());
        IFriendship friends = CallConnector.link(CLIENT, IFriendship.class, config.friends());
        IPosting posts = CallConnector.link(CLIENT, IPosting.class, config.posts());
        IMessaging messages = CallConnector.link(CLIENT, IMessaging.class, config.messages());
        INotification notifications = CallConnector.link(CLIENT, INotification.class, config.notifications());

        title("1. Inscription et authentification");
        auth.register("alice", "pass1");
        auth.register("bob", "pass2");
        auth.register("carol", "pass3");
        check(auth.login("alice", "pass1"), "alice se connecte avec le bon mot de passe");
        check(!auth.login("alice", "faux"), "un mauvais mot de passe est refusé");
        expectError(() -> auth.register("alice", "autre"), "un nom déjà pris est refusé");

        title("2. Amitié (FriendManager publie FriendAdded)");
        friends.addFriend("alice", "bob");
        config.bus().awaitIdle();
        check(friends.listFriends("alice").equals(List.of("bob")), "bob est dans les amis d'alice");
        check(friends.listFriends("bob").equals(List.of("alice")), "la relation est réciproque");
        check(notifications.fetchNotifications("bob").size() == 1, "bob est notifié de l'ajout");

        title("3. Post et notification asynchrone (PostManager -> EventBus -> NotificationService)");
        posts.createPost("alice", PostType.TEXT, "Hello MiniNet !");
        config.bus().awaitIdle();
        List<String> bobNotifications = notifications.fetchNotifications("bob");
        check(bobNotifications.size() == 1 && bobNotifications.get(0).contains("alice"),
                "bob est notifié du post d'alice : " + bobNotifications);
        check(notifications.fetchNotifications("carol").isEmpty(), "carol (pas amie) n'est pas notifiée");
        check(posts.feed("bob").size() == 1, "le post d'alice apparaît dans le fil de bob");
        check(posts.feed("carol").isEmpty(), "le fil de carol est vide");

        title("4. Messages privés");
        messages.send("bob", "alice", "Salut Alice !");
        config.bus().awaitIdle();
        check(messages.conversation("alice", "bob").size() == 1, "la conversation contient 1 message");
        check(notifications.fetchNotifications("alice").size() == 1, "alice est notifiée du message");

        title("5. Règles métier");
        expectError(() -> posts.createPost("alice", PostType.LINK, "pas-un-lien"), "un lien invalide est refusé");
        expectError(() -> messages.send("alice", "inconnu", "coucou"), "un destinataire inconnu est refusé");

        title("6. Suppression d'ami");
        friends.removeFriend("alice", "bob");
        check(friends.listFriends("alice").isEmpty(), "alice n'a plus d'amis");
        check(posts.feed("bob").isEmpty(), "bob ne voit plus les posts d'alice");

        System.out.println();
        System.out.println("Tous les contrôles sont passés (" + checks + ").");
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("== " + text);
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("ECHEC : " + description);
        }
        checks++;
        System.out.println("  [OK] " + description);
    }

    private static void expectError(Runnable action, String description) {
        try {
            action.run();
        } catch (MiniNetException e) {
            check(true, description + " (" + e.getMessage() + ")");
            return;
        }
        throw new AssertionError("ECHEC : aucune erreur levée pour : " + description);
    }
}
