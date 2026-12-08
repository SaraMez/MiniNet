package com.mininet.model;

import java.io.Serializable;
import java.time.Instant;

/** Un post court. Pour le type IMAGE, le contenu est le chemin ou l'URL de l'image. */
public record Post(long id, String author, PostType type, String content, Instant createdAt)
        implements Serializable {
}
