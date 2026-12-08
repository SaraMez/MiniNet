package com.mininet.components;

import com.mininet.events.Event;
import com.mininet.ports.IPublish;
import com.mininet.ports.ISubscribe;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Composant «EventBus».
 * Fournit : IPublish, ISubscribe. Requiert : rien.
 *
 * Les événements sont distribués de façon asynchrone, dans un thread à part :
 * l'appelant de publish() n'attend pas que les abonnés aient fini.
 */
public final class EventBus implements Component, IPublish, ISubscribe {

    public static final String NAME = "EventBus";

    private final Map<Class<?>, List<Consumer<?>>> subscribers = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "event-bus");
        thread.setDaemon(true);
        return thread;
    });

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public <E extends Event> void subscribe(Class<E> type, Consumer<E> handler) {
        subscribers.computeIfAbsent(type, key -> new CopyOnWriteArrayList<>()).add(handler);
    }

    @Override
    public void publish(Event event) {
        executor.submit(() -> dispatch(event));
    }

    @SuppressWarnings("unchecked")
    private void dispatch(Event event) {
        for (Consumer<?> handler : subscribers.getOrDefault(event.getClass(), List.of())) {
            try {
                ((Consumer<Event>) handler).accept(event);
            } catch (RuntimeException e) {
                System.err.println("EventBus : un abonné a échoué : " + e);
            }
        }
    }

    /** Bloque jusqu'à ce que tous les événements déjà publiés aient été distribués (utile pour la démo). */
    public void awaitIdle() {
        try {
            executor.submit(() -> { }).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (java.util.concurrent.ExecutionException e) {
            throw new IllegalStateException(e);
        }
    }
}
