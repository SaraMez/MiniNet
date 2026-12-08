package com.mininet.ports;

import java.util.List;

/** Port fourni par NotificationService : lecture des notifications reçues. */
public interface INotification {

    /** Retourne les notifications en attente de l'utilisateur, puis les efface. */
    List<String> fetchNotifications(String username);
}
