package kane.rebalance.assig.service;

import kane.rebalance.assig.enums.NotificationType;

public interface NotificationService {
	void send(NotificationType type, String to, String message);
}
