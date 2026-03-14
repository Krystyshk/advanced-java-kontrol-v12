package ua.naukma.order.app;

import ua.naukma.order.domain.Email;
import ua.naukma.order.domain.Money;
import ua.naukma.order.domain.Order;
import ua.naukma.order.domain.OrderItem;

import ua.naukma.order.processor.StandardOrderProcessor;
import ua.naukma.order.repo.InMemoryOrderRepository;
import ua.naukma.order.service.ConsoleNotificationService;

import ua.naukma.order.payment.CardPayment;

public class DemoApp {

    public static void main(String[] args) {

        OrderItem item = new OrderItem("Laptop", 1, new Money(21000));

        Order order = new Order(
                new Email("user@example.com"),
                new OrderItem[]{item}
        );

        StandardOrderProcessor processor =
                new StandardOrderProcessor(
                        new InMemoryOrderRepository(),
                        new ConsoleNotificationService()
                );

        processor.process(order, new CardPayment());

        System.out.println(order);
    }
}