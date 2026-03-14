package ua.naukma.order.payment;

import ua.naukma.order.domain.Money;
import ua.naukma.order.exception.PaymentFailedException;

public class CardPayment implements PaymentMethod {
    @Override
    public void pay(Money amount) {
        if (amount.isGreaterThanOrEqual(45000.01)) {
            throw new PaymentFailedException("Card payment allows amount up to 45000");
        }
    }

    @Override
    public String name() {
        return "CARD";
    }
}