package com.mininet.components;

import com.mininet.events.FriendAdded;
import com.mininet.events.MessageSent;
import com.mininet.events.PostCreated;
import com.mininet.ports.INotification;
import com.mininet.ports.ISubscribe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Composant «NotificationService».
 * Fournit : INotification. Requiert : ISubscribe.
 *
 * Il s'abonne aux événements du bus et range une notification dans la boîte du destinataire.
 */
public final class NotificationService implements Component, INotification {

    public static final String NAME = "NotificationService";

    private final Map<String, Queue<String>> inboxes = new ConcurrentHashMap<>();

    public NotificationService(ISubscribe bus) {
        bus.subscribe(PostCreated.class, event -> event.recipients().forEach(recipient ->
                add(recipient, event.author() + " a publié un post (#" + event.postId() + ")")));
        bus.subscribe(MessageSent.class, event ->
                add(event.to(), "Nouveau message privé de " + event.from()));
        bus.subscribe(FriendAdded.class, event ->
                add(event.friend(), event.user() + " vous a ajouté en ami"));
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public List<String> fetchNotifications(String username) {
        Queue<String> inbox = inboxes.get(username);
        List<String> result = new ArrayList<>();
        if (inbox != null) {
            String notification;
            while ((notification = inbox.poll()) != null) {
                result.add(notification);
            }
        }
        return result;
    }

    private void add(String username, String text) {
        inboxes.computeIfAbsent(username, key -> new ConcurrentLinkedQueue<>()).add(text);
    }
}
