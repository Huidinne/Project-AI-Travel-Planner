package org.example.aitravelplanner_v01.notification.dispatcher;

import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.entity.Notification;
import org.springframework.stereotype.Component;

/**
 * Strategy implementation for real-time WebSocket push notifications.
 */
@Component("webSocketNotificationDispatcher")
@Slf4j
public class WebSocketNotificationDispatcher implements PushNotificationDispatcher {

    @Override
    public String getChannelName() {
        return "WEBSOCKET";
    }

    @Override
    public void dispatch(Notification notification) {
        log.info("[WebSocket] Real-time notification dispatched to user ID {}: {}", notification.getUser().getId(), notification.getTitle());
    }
}
