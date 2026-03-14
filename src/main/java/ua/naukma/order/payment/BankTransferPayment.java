package ua.naukma.order.payment;

import ua.naukma.order.domain.Money;

public class BankTransferPayment implements PaymentMethod {

    @Override
    public void pay(Money amount) {
    }

    public Money commissionFor(Money amount) {
        if (amount.isGreaterThanOrEqual(50000)) {
            return amount.multiply(0.005);
        }
        return amount.multiply(0.02);
    }

    @Override
    public String name() {
        return "BANK_TRANSFER";
    }
}