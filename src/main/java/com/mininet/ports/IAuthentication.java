package com.mininet.ports;

/** Port fourni par UserManager : inscription et authentification. */
public interface IAuthentication {

    /** Crée un compte. Lève MiniNetException si le nom est invalide ou déjà pris. */
    void register(String username, String password);

    /** Retourne true si le couple nom / mot de passe est correct. */
    boolean login(String username, String password);
}
