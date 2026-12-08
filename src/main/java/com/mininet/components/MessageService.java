package com.mininet.components;

import com.mininet.events.MessageSent;
import com.mininet.model.Message;
import com.mininet.model.MiniNetException;
import com.mininet.ports.IMessaging;
import com.mininet.ports.IPersistence;
import com.mininet.ports.IPublish;

import java.time.Instant;
import java.util.List;

/**
 * Composant «MessageService».
 * Fournit : IMessaging. Requiert : IPersistence, IPublish.
 */
public final class MessageService implements Component, IMessaging {

    public static final String NAME = "MessageService";

    private final IPersistence persistence;
    private final IPublish bus;

    public MessageService(IPersistence persistence, IPublish bus) {
        this.persistence = persistence;
        this.bus = bus;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public Message send(String from, String to, String content) {
        if (from.equals(to)) {
            throw new MiniNetException("Vous ne pouvez pas vous écrire à vous-même");
        }
        if (persistence.findUser(to).isEmpty()) {
            throw new MiniNetException("Utilisateur inconnu : " + to);
        }
        if (content == null || content.isBlank()) {
            throw new MiniNetException("Le message ne peut pas être vide");
        }

        Message message = new Message(persistence.nextId(), from, to, content.trim(), Instant.now());
        persistence.saveMessage(message);
        bus.publish(new MessageSent(from, to));
        return message;
    }

    @Override
    public List<Message> conversation(String a, String b) {
        return persistence.conversation(a, b);
    }
}
