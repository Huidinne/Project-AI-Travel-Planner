package org.example.aitravelplanner_v01.notification.dispatcher;

import org.example.aitravelplanner_v01.entity.Notification;

/**
 * Strategy interface for multi-channel push notification dispatchers (e.g., WebSocket, Firebase FCM).
 */
public interface PushNotificationDispatcher {

    /**
     * Unique dispatcher channel name (e.g. "WEBSOCKET", "FIREBASE").
     *
     * @return channel key
     */
    String getChannelName();

    /**
     * Dispatches notification to destination channel.
     *
     * @param notification notification entity
     */
    void dispatch(Notification notification);
}
