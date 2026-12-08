package com.mininet.connectors;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Connecteur explicite : un élément d'architecture à part entière, avec ses deux rôles
 * (from = appelant ou publieur, to = fournisseur), le port qu'il relie et son type (CALL ou EVENT).
 *
 * Chaque connecteur créé est enregistré : la liste de tous les connecteurs est la
 * configuration réellement instanciée, que le programme peut afficher.
 */
public abstract class Connector {

    private static final List<Connector> REGISTRY = new CopyOnWriteArrayList<>();
    private static volatile boolean tracing = false;

    private final String kind;
    private final String from;
    private final String to;
    private final Class<?> port;

    protected Connector(String kind, String from, String to, Class<?> port) {
        this.kind = kind;
        this.from = from;
        this.to = to;
        this.port = port;
        REGISTRY.add(this);
    }

    /** Active ou non l'affichage des événements qui traversent le bus (option --trace). */
    public static void setTracing(boolean enabled) {
        tracing = enabled;
    }

    /** Tous les connecteurs créés depuis le dernier reset. */
    public static List<Connector> all() {
        return List.copyOf(REGISTRY);
    }

    public static void reset() {
        REGISTRY.clear();
    }

    public String describe() {
        return String.format("[%-5s] %-20s --%s--> %s", kind, from, port.getSimpleName(), to);
    }

    /** Affiche une interaction si la trace est activée. */
    protected void log(String source, String target, String what) {
        if (tracing) {
            System.out.println("      -> [" + kind + "] " + source + " => " + target + " : " + what);
        }
    }
}
