package com.mininet.ports;

import com.mininet.model.Message;
import com.mininet.model.Post;
import com.mininet.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Port fourni par Storage : tout ce dont les composants métier ont besoin pour stocker et relire. */
public interface IPersistence {

    /** Identifiant unique, partagé par les posts et les messages. */
    long nextId();

    void saveUser(User user);

    Optional<User> findUser(String username);

    void addFriendship(String a, String b);

    void removeFriendship(String a, String b);

    Set<String> friendsOf(String username);

    void savePost(Post post);

    /** Posts des auteurs donnés, du plus récent au plus ancien. */
    List<Post> postsByAuthors(Collection<String> authors);

    void saveMessage(Message message);

    /** Messages échangés entre a et b, du plus ancien au plus récent. */
    List<Message> conversation(String a, String b);
}
