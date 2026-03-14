package ua.naukma.order.payment;

import ua.naukma.order.domain.Money;

public interface PaymentMethod {
    void pay(Money amount);
    String name();
}