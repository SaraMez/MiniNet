package com.mininet.components;

import com.mininet.events.FriendAdded;
import com.mininet.model.MiniNetException;
import com.mininet.ports.IFriendship;
import com.mininet.ports.IPersistence;
import com.mininet.ports.IPublish;

import java.util.List;

/**
 * Composant «FriendManager».
 * Fournit : IFriendship. Requiert : IPersistence, IPublish.
 */
public final class FriendManager implements Component, IFriendship {

    public static final String NAME = "FriendManager";

    private final IPersistence persistence;
    private final IPublish bus;

    public FriendManager(IPersistence persistence, IPublish bus) {
        this.persistence = persistence;
        this.bus = bus;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public void addFriend(String username, String friend) {
        if (username.equals(friend)) {
            throw new MiniNetException("Vous ne pouvez pas vous ajouter vous-même");
        }
        requireUser(friend);
        if (persistence.friendsOf(username).contains(friend)) {
            throw new MiniNetException(friend + " est déjà votre ami");
        }
        persistence.addFriendship(username, friend);
        bus.publish(new FriendAdded(username, friend));
    }

    @Override
    public void removeFriend(String username, String friend) {
        if (!persistence.friendsOf(username).contains(friend)) {
            throw new MiniNetException(friend + " n'est pas dans vos amis");
        }
        persistence.removeFriendship(username, friend);
    }

    @Override
    public List<String> listFriends(String username) {
        return List.copyOf(persistence.friendsOf(username));
    }

    private void requireUser(String username) {
        if (persistence.findUser(username).isEmpty()) {
            throw new MiniNetException("Utilisateur inconnu : " + username);
        }
    }
}
