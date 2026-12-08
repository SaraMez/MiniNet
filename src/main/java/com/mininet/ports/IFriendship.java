package com.mininet.ports;

import java.util.List;

/** Port fourni par FriendManager : gestion des amis (relation réciproque). */
public interface IFriendship {

    void addFriend(String username, String friend);

    void removeFriend(String username, String friend);

    /** Liste des amis, triée par ordre alphabétique. */
    List<String> listFriends(String username);
}
