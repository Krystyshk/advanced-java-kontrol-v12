package ua.naukma.order.service;

import ua.naukma.order.domain.Order;
import ua.naukma.order.exception.NotificationException;

import java.io.IOException;

public class ConsoleNotificationService implements NotificationService {
    private final boolean fail;

    public ConsoleNotificationService() {
        this(false);
    }

    public ConsoleNotificationService(boolean fail) {
        this.fail = fail;
    }

    @Override
    public void notifyOrderCompleted(Order order) throws NotificationException {
        if (fail) {
            throw new NotificationException(
                    "Cannot notify customer",
                    new IOException("SMTP not available")
            );
        }
        System.out.println("Notification sent to " + order.getCustomerEmail());
    }
}