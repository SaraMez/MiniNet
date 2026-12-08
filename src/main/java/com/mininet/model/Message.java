package com.mininet.model;

import java.io.Serializable;
import java.time.Instant;

/** Un message privé entre deux utilisateurs. */
public record Message(long id, String from, String to, String content, Instant sentAt)
        implements Serializable {
}
