package com.mininet.events;

/** Publié par FriendManager : "user" vient d'ajouter "friend" comme ami. */
public record FriendAdded(String user, String friend) implements Event {
}
