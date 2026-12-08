package com.mininet;

import com.mininet.components.Component;
import com.mininet.components.EventBus;
import com.mininet.components.FriendManager;
import com.mininet.components.GuiClient;
import com.mininet.components.MessageService;
import com.mininet.components.NotificationService;
import com.mininet.components.PostManager;
import com.mininet.components.Storage;
import com.mininet.components.UserManager;
import com.mininet.connectors.CallConnector;
import com.mininet.connectors.Connector;
import com.mininet.connectors.EventConnector;
import com.mininet.ports.IAuthentication;
import com.mininet.ports.IFriendship;
import com.mininet.ports.IMessaging;
import com.mininet.ports.INotification;
import com.mininet.ports.IPersistence;
import com.mininet.ports.IPosting;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * La configuration de l'architecture : c'est ici (et seulement ici) que l'on instancie
 * les composants et que l'on crée les connecteurs qui les relient.
 * Cette classe est la traduction directe du diagramme de composants UML.
 */
public final class Configuration {

    private static final String PORTS_PACKAGE = "com.mininet.ports";

    private final Storage storage;
    private final EventBus bus;
    private final UserManager users;
    private final FriendManager friends;
    private final PostManager posts;
    private final MessageService messages;
    private final NotificationService notifications;
    private final GuiClient client;
    private final List<Component> components;

    /** @param dataFile fichier de persistance, ou null pour tout garder en mémoire */
    public Configuration(Path dataFile) {
        Connector.reset();

        // Composants d'infrastructure
        storage = new Storage(dataFile);
        bus = new EventBus();

        // Composants métier : chacun reçoit ses interfaces requises, fournies par un connecteur
        users = new UserManager(
                CallConnector.link(UserManager.NAME, IPersistence.class, storage));

        friends = new FriendManager(
                CallConnector.link(FriendManager.NAME, IPersistence.class, storage),
                EventConnector.publisher(FriendManager.NAME, bus));

        posts = new PostManager(
                CallConnector.link(PostManager.NAME, IPersistence.class, storage),
                EventConnector.publisher(PostManager.NAME, bus));

        messages = new MessageService(
                CallConnector.link(MessageService.NAME, IPersistence.class, storage),
                EventConnector.publisher(MessageService.NAME, bus));

        notifications = new NotificationService(
                EventConnector.subscriber(NotificationService.NAME, bus));

        // Client graphique : il n'atteint les services que par des connecteurs d'appel
        client = new GuiClient(
                CallConnector.link(GuiClient.NAME, IAuthentication.class, users),
                CallConnector.link(GuiClient.NAME, IFriendship.class, friends),
                CallConnector.link(GuiClient.NAME, IPosting.class, posts),
                CallConnector.link(GuiClient.NAME, IMessaging.class, messages),
                CallConnector.link(GuiClient.NAME, INotification.class, notifications),
                this::describe);

        components = List.of(client, users, friends, posts, messages, notifications, bus, storage);
    }

    public GuiClient client() { return client; }
    public UserManager users() { return users; }
    public FriendManager friends() { return friends; }
    public PostManager posts() { return posts; }
    public MessageService messages() { return messages; }
    public NotificationService notifications() { return notifications; }
    public EventBus bus() { return bus; }

    /**
     * Décrit l'architecture réellement instanciée. Les interfaces fournies et requises sont
     * lues dans le code (interfaces implémentées et paramètres du constructeur), les
     * connecteurs viennent du registre : la description ne peut pas diverger du code.
     */
    public String describe() {
        StringBuilder text = new StringBuilder();
        text.append("\nCOMPOSANTS\n");
        for (Component component : components) {
            text.append(String.format("  - %-20s fournit %-28s requiert %s%n",
                    component.name(),
                    portNames(component.getClass().getInterfaces()),
                    portNames(component.getClass().getConstructors()[0].getParameterTypes())));
        }
        text.append("\nCONNECTEURS\n");
        for (Connector connector : Connector.all()) {
            text.append("  - ").append(connector.describe()).append('\n');
        }
        return text.toString();
    }

    private static String portNames(Class<?>[] types) {
        String names = Arrays.stream(types)
                .filter(type -> type.getPackageName().equals(PORTS_PACKAGE))
                .map(Class::getSimpleName)
                .collect(Collectors.joining(", ", "[", "]"));
        return names.equals("[]") ? "-" : names;
    }
}
