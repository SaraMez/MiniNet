package com.mininet.connectors;

import com.mininet.components.Component;
import com.mininet.components.EventBus;
import com.mininet.events.Event;
import com.mininet.ports.IPublish;
import com.mininet.ports.ISubscribe;

import java.util.function.Consumer;

/**
 * Connecteur événementiel (publish / subscribe, asynchrone) : relie des composants à l'EventBus.
 * Le publieur ne connaît pas les abonnés, les abonnés ne connaissent pas le publieur.
 */
public final class EventConnector extends Connector {

    private EventConnector(String from, Component bus, Class<?> port) {
        super("EVENT", from, bus.name(), port);
    }

    /** Rôle "publieur" : le composant "from" publie ses événements sur le bus. */
    public static IPublish publisher(String from, EventBus bus) {
        EventConnector connector = new EventConnector(from, bus, IPublish.class);
        return event -> {
            connector.log(from, bus.name(), "publish(" + event.getClass().getSimpleName() + ")");
            bus.publish(event);
        };
    }

    /** Rôle "abonné" : le composant "from" reçoit du bus les événements auxquels il s'abonne. */
    public static ISubscribe subscriber(String from, EventBus bus) {
        EventConnector connector = new EventConnector(from, bus, ISubscribe.class);
        return new ISubscribe() {
            @Override
            public <E extends Event> void subscribe(Class<E> type, Consumer<E> handler) {
                connector.log(from, bus.name(), "subscribe(" + type.getSimpleName() + ")");
                bus.subscribe(type, event -> {
                    connector.log(bus.name(), from, "deliver(" + type.getSimpleName() + ")");
                    handler.accept(event);
                });
            }
        };
    }
}
