package ua.naukma.order.processor;

import ua.naukma.order.domain.Money;
import ua.naukma.order.domain.Order;
import ua.naukma.order.domain.OrderItem;
import ua.naukma.order.exception.FraudCheckFailedException;
import ua.naukma.order.exception.InvalidOrderException;
import ua.naukma.order.payment.BankTransferPayment;
import ua.naukma.order.payment.PaymentMethod;
import ua.naukma.order.repo.OrderRepository;
import ua.naukma.order.service.NotificationService;

public class StandardOrderProcessor extends OrderProcessorTemplate {

    public StandardOrderProcessor(OrderRepository repository, NotificationService notificationService) {
        super(repository, notificationService);
    }

    @Override
    protected void validate(Order order) {
        OrderItem[] items = order.getItems();
        if (items.length == 0) {
            throw new InvalidOrderException("Order must have at least one item");
        }
        for (OrderItem item : items) {
            if (item.getQuantity() < 1 || item.getQuantity() > 5) {
                throw new InvalidOrderException("Item quantity must be in range 1..5");
            }
        }
    }

    @Override
    protected void fraudCheck(Order order) {
        if (order.getCustomerEmail().value().contains("fraud")) {
            throw new FraudCheckFailedException("Fraud check failed for " + order.getCustomerEmail());
        }
    }

    @Override
    protected Money calculateTotal(Order order, PaymentMethod paymentMethod) {
        Money total = Money.zero();

        for (OrderItem item : order.getItems()) {
            total = total.add(item.totalPrice());
        }

        if (total.isGreaterThanOrEqual(20000)) {
            total = total.multiply(0.90);
        }

        if (paymentMethod instanceof BankTransferPayment bankTransferPayment) {
            total = total.add(bankTransferPayment.commissionFor(total));
        }

        return total;
    }

    @Override
    protected void finish(Order order) {
        super.finish(order);
        order.markDelivered();
    }
}