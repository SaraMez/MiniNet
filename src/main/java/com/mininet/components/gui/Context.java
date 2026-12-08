package com.mininet.components.gui;

import com.mininet.model.MiniNetException;

/** Ce que la fenêtre met à la disposition des onglets : l'utilisateur courant et la barre d'état. */
public interface Context {

    /** Utilisateur connecté, ou null. */
    String user();

    void login(String username);

    void logout();

    /** Message d'information dans la barre d'état. */
    void info(String text);

    /** Message d'erreur (en rouge) dans la barre d'état. */
    void error(String text);

    /** Exécute une action et affiche l'erreur métier éventuelle dans la barre d'état. */
    default void attempt(Runnable action) {
        try {
            action.run();
        } catch (MiniNetException e) {
            error(e.getMessage());
        }
    }
}
