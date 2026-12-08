package com.mininet.connectors;

import com.mininet.components.Component;

/**
 * Connecteur d'appel de procédure (synchrone).
 * Rôle « appelant » : le composant "from". Rôle « appelé » : le composant qui fournit le port.
 *
 * Dans une application locale, la glue d'un appel de procédure est un simple appel de méthode :
 * le connecteur enregistre la liaison (qui appelle qui, par quel port) et remet à l'appelant
 * le fournisseur vu uniquement à travers ce port.
 */
public final class CallConnector extends Connector {

    private CallConnector(String from, String to, Class<?> port) {
        super("CALL", from, to, port);
    }

    /**
     * Relie le composant nommé "from" au port "port" fourni par "provider".
     * Lève ClassCastException si le fournisseur n'offre pas ce port.
     */
    public static <T> T link(String from, Class<T> port, Component provider) {
        new CallConnector(from, provider.name(), port);
        return port.cast(provider);
    }
}
