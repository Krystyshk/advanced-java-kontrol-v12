package ua.naukma.order.service;

import ua.naukma.order.domain.Order;
import ua.naukma.order.exception.NotificationException;

public interface NotificationService {
    void notifyOrderCompleted(Order order) throws NotificationException;
}