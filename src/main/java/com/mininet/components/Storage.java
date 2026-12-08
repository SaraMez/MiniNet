package com.mininet.components;

import com.mininet.model.Message;
import com.mininet.model.MiniNetException;
import com.mininet.model.Post;
import com.mininet.model.User;
import com.mininet.ports.IPersistence;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Composant «Storage».
 * Fournit : IPersistence. Requiert : rien.
 *
 * Les données sont gardées en mémoire et réécrites dans un fichier à chaque modification
 * (sérialisation Java). Avec un chemin null, tout reste en mémoire (mode démo).
 */
public final class Storage implements Component, IPersistence {

    public static final String NAME = "Storage";

    private static final class Data implements Serializable {
        private static final long serialVersionUID = 1L;
        final Map<String, User> users = new HashMap<>();
        final Map<String, Set<String>> friends = new HashMap<>();
        final List<Post> posts = new ArrayList<>();
        final List<Message> messages = new ArrayList<>();
        long lastId = 0;
    }

    private final Path file;
    private final Data data;

    public Storage(Path file) {
        this.file = file;
        this.data = load();
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public synchronized long nextId() {
        return ++data.lastId;
    }

    @Override
    public synchronized void saveUser(User user) {
        data.users.put(user.username(), user);
        save();
    }

    @Override
    public synchronized Optional<User> findUser(String username) {
        return Optional.ofNullable(data.users.get(username));
    }

    @Override
    public synchronized void addFriendship(String a, String b) {
        data.friends.computeIfAbsent(a, key -> new HashSet<>()).add(b);
        data.friends.computeIfAbsent(b, key -> new HashSet<>()).add(a);
        save();
    }

    @Override
    public synchronized void removeFriendship(String a, String b) {
        data.friends.getOrDefault(a, new HashSet<>()).remove(b);
        data.friends.getOrDefault(b, new HashSet<>()).remove(a);
        save();
    }

    @Override
    public synchronized Set<String> friendsOf(String username) {
        return new TreeSet<>(data.friends.getOrDefault(username, Set.of()));
    }

    @Override
    public synchronized void savePost(Post post) {
        data.posts.add(post);
        save();
    }

    @Override
    public synchronized List<Post> postsByAuthors(Collection<String> authors) {
        return data.posts.stream()
                .filter(post -> authors.contains(post.author()))
                .sorted(Comparator.comparing(Post::createdAt).thenComparing(Post::id).reversed())
                .toList();
    }

    @Override
    public synchronized void saveMessage(Message message) {
        data.messages.add(message);
        save();
    }

    @Override
    public synchronized List<Message> conversation(String a, String b) {
        return data.messages.stream()
                .filter(m -> (m.from().equals(a) && m.to().equals(b))
                        || (m.from().equals(b) && m.to().equals(a)))
                .toList();
    }

    private Data load() {
        if (file == null || !Files.exists(file)) {
            return new Data();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (Data) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Storage : fichier illisible, démarrage à vide (" + e.getMessage() + ")");
            return new Data();
        }
    }

    private void save() {
        if (file == null) {
            return;
        }
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(data);
        } catch (IOException e) {
            throw new MiniNetException("Écriture impossible : " + e.getMessage());
        }
    }
}
