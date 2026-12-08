package com.mininet.ports;

import com.mininet.events.Event;

/** Port fourni par EventBus : publier un événement, sans savoir qui l'écoute. */
public interface IPublish {

    void publish(Event event);
}
