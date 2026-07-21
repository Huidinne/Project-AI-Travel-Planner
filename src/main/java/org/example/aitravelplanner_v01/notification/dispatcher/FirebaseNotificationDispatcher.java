package org.example.aitravelplanner_v01.notification.dispatcher;

import lombok.extern.slf4j.Slf4j;
import org.example.aitravelplanner_v01.entity.Notification;
import org.springframework.stereotype.Component;

/**
 * Strategy implementation for mobile Firebase Cloud Messaging (FCM) push notifications.
 */
@Component("firebaseNotificationDispatcher")
@Slf4j
public class FirebaseNotificationDispatcher implements PushNotificationDispatcher {

    @Override
    public String getChannelName() {
        return "FIREBASE";
    }

    @Override
    public void dispatch(Notification notification) {
        log.info("[Firebase Push] Mobile push notification dispatched to user ID {}: {}", notification.getUser().getId(), notification.getTitle());
    }
}
