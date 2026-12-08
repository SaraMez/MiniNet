package com.mininet.components;

import com.mininet.events.PostCreated;
import com.mininet.model.MiniNetException;
import com.mininet.model.Post;
import com.mininet.model.PostType;
import com.mininet.ports.IPersistence;
import com.mininet.ports.IPosting;
import com.mininet.ports.IPublish;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Composant «PostManager».
 * Fournit : IPosting. Requiert : IPersistence, IPublish.
 *
 * PostManager ne connaît pas NotificationService : il publie seulement PostCreated.
 */
public final class PostManager implements Component, IPosting {

    public static final String NAME = "PostManager";
    private static final int MAX_LENGTH = 280;

    private final IPersistence persistence;
    private final IPublish bus;

    public PostManager(IPersistence persistence, IPublish bus) {
        this.persistence = persistence;
        this.bus = bus;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public Post createPost(String author, PostType type, String content) {
        if (persistence.findUser(author).isEmpty()) {
            throw new MiniNetException("Utilisateur inconnu : " + author);
        }
        if (content == null || content.isBlank()) {
            throw new MiniNetException("Le contenu ne peut pas être vide");
        }
        String text = content.trim();
        if (text.length() > MAX_LENGTH) {
            throw new MiniNetException("Post trop long (" + MAX_LENGTH + " caractères maximum)");
        }
        if (type == PostType.LINK && !(text.startsWith("http://") || text.startsWith("https://"))) {
            throw new MiniNetException("Un lien doit commencer par http:// ou https://");
        }

        Post post = new Post(persistence.nextId(), author, type, text, Instant.now());
        persistence.savePost(post);
        bus.publish(new PostCreated(author, post.id(), persistence.friendsOf(author)));
        return post;
    }

    @Override
    public List<Post> feed(String username) {
        Set<String> authors = new HashSet<>(persistence.friendsOf(username));
        authors.add(username);
        return persistence.postsByAuthors(authors);
    }
}
