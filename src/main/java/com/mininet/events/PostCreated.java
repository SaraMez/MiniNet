package com.mininet.events;

import java.util.Set;

/** Publié par PostManager : un post vient d'être créé. Les destinataires sont les amis de l'auteur. */
public record PostCreated(String author, long postId, Set<String> recipients) implements Event {
}
