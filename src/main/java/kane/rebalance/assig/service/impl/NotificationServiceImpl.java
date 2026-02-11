package kane.rebalance.assig.service.impl;

import org.springframework.stereotype.Service;

import kane.rebalance.assig.enums.NotificationType;
import kane.rebalance.assig.factory.NotificationFactory;
import kane.rebalance.assig.notification.Notification;
import kane.rebalance.assig.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
@Slf4j

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationFactory factory;

    public NotificationServiceImpl(NotificationFactory factory) {
        this.factory = factory;
    }

    @Override
    public void send(NotificationType type, String to, String message) {
        Notification notification = factory.get(type);
        notification.send(to, message);
    }
}
