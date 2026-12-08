package com.mininet.components.gui;

import com.mininet.ports.IAuthentication;
import com.mininet.ports.IFriendship;
import com.mininet.ports.IMessaging;
import com.mininet.ports.INotification;
import com.mininet.ports.IPosting;

/**
 * Les interfaces requises par le client graphique, regroupées pour les passer aux onglets.
 * Ce sont des ports : l'interface ne connaît jamais les classes concrètes des services.
 */
public record Services(IAuthentication auth,
                       IFriendship friends,
                       IPosting posts,
                       IMessaging messages,
                       INotification notifications) {
}
