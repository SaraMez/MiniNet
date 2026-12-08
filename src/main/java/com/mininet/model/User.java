package com.mininet.model;

import java.io.Serializable;

/** Un utilisateur : le mot de passe n'est jamais stocké en clair (hash SHA-256). */
public record User(String username, String passwordHash) implements Serializable {
}
