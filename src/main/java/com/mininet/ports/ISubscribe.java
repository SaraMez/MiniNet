package com.mininet.ports;

import com.mininet.events.Event;

import java.util.function.Consumer;

/** Port fourni par EventBus : s'abonner à un type d'événement. */
public interface ISubscribe {

    <E extends Event> void subscribe(Class<E> type, Consumer<E> handler);
}
