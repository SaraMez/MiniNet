package com.mininet.ports;

import com.mininet.model.Post;
import com.mininet.model.PostType;

import java.util.List;

/** Port fourni par PostManager : publier et consulter des posts. */
public interface IPosting {

    Post createPost(String author, PostType type, String content);

    /** Fil d'actualité : posts de l'utilisateur et de ses amis, du plus récent au plus ancien. */
    List<Post> feed(String username);
}
