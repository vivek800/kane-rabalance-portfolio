package kane.rebalance.assig.factory;

import kane.rebalance.assig.enums.NotificationType;
import kane.rebalance.assig.notification.Email;
import kane.rebalance.assig.notification.Notification;
import kane.rebalance.assig.notification.Sms;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NotificationFactory {

    private final Map<NotificationType, Notification> map =
            new EnumMap<>(NotificationType.class);

    @Autowired
    public NotificationFactory(Email email, Sms sms) {
        map.put(NotificationType.EMAIL, email);
        map.put(NotificationType.SMS, sms);
    }

    public Notification get(NotificationType type) {
        Notification notification = map.get(type);
        if (notification == null) {
            throw new IllegalArgumentException("No notification type: " + type);
        }
        return notification;
    }
}
