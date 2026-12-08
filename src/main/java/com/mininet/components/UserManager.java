package com.mininet.components;

import com.mininet.model.MiniNetException;
import com.mininet.model.User;
import com.mininet.ports.IAuthentication;
import com.mininet.ports.IPersistence;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Composant «UserManager».
 * Fournit : IAuthentication. Requiert : IPersistence.
 */
public final class UserManager implements Component, IAuthentication {

    public static final String NAME = "UserManager";

    private final IPersistence persistence;

    public UserManager(IPersistence persistence) {
        this.persistence = persistence;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public void register(String username, String password) {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}")) {
            throw new MiniNetException("Nom invalide : 3 à 20 caractères (lettres, chiffres, _)");
        }
        if (password == null || password.length() < 4) {
            throw new MiniNetException("Mot de passe trop court (4 caractères minimum)");
        }
        if (persistence.findUser(username).isPresent()) {
            throw new MiniNetException("Ce nom d'utilisateur est déjà pris");
        }
        persistence.saveUser(new User(username, hash(password)));
    }

    @Override
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return persistence.findUser(username)
                .map(user -> user.passwordHash().equals(hash(password)))
                .orElse(false);
    }

    private static String hash(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
