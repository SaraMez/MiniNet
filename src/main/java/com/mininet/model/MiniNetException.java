package com.mininet.model;

/** Erreur métier (nom déjà pris, ami inconnu, contenu invalide...). */
public final class MiniNetException extends RuntimeException {
    public MiniNetException(String message) {
        super(message);
    }
}
