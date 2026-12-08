package com.mininet.ports;

import com.mininet.model.Message;

import java.util.List;

/** Port fourni par MessageService : messages privés. */
public interface IMessaging {

    Message send(String from, String to, String content);

    /** Conversation entre deux utilisateurs, du plus ancien au plus récent. */
    List<Message> conversation(String a, String b);
}
