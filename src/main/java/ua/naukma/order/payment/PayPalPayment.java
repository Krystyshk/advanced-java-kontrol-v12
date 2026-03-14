package ua.naukma.order.payment;

import ua.naukma.order.domain.Money;
import ua.naukma.order.exception.PaymentFailedException;

public class PayPalPayment implements PaymentMethod {
    @Override
    public void pay(Money amount) {
        if (amount.isLessThan(600)) {
            throw new PaymentFailedException("PayPal accepts amount from 600");
        }
    }

    @Override
    public String name() {
        return "PAYPAL";
    }
}