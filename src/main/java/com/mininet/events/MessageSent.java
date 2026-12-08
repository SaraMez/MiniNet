package com.mininet.events;

/** Publié par MessageService : un message privé vient d'être envoyé. */
public record MessageSent(String from, String to) implements Event {
}
