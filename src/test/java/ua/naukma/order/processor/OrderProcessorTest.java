package ua.naukma.order.processor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ua.naukma.order.domain.Email;
import ua.naukma.order.domain.Money;
import ua.naukma.order.domain.Order;
import ua.naukma.order.domain.OrderId;
import ua.naukma.order.domain.OrderItem;
import ua.naukma.order.domain.OrderStatus;
import ua.naukma.order.exception.AppException;
import ua.naukma.order.exception.FraudCheckFailedException;
import ua.naukma.order.exception.PaymentFailedException;
import ua.naukma.order.payment.BankTransferPayment;
import ua.naukma.order.payment.CardPayment;
import ua.naukma.order.payment.PayPalPayment;
import ua.naukma.order.repo.InMemoryOrderRepository;
import ua.naukma.order.service.ConsoleNotificationService;

import static org.junit.jupiter.api.Assertions.*;

class OrderProcessorTest {

    private StandardOrderProcessor processor;
    private InMemoryOrderRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
        processor = new StandardOrderProcessor(repository, new ConsoleNotificationService());
    }

    private Order validOrder(double price) {
        return new Order(
                new Email("user@example.com"),
                new OrderItem[]{new OrderItem("Item", 1, new Money(price))}
        );
    }

    @Test
    void shouldProcessOrderWithCardPayment() {
        Order order = validOrder(1000);
        processor.process(order, new CardPayment());

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
        assertTrue(repository.findById(order.getId()).isPresent());
    }

    @Test
    void shouldApplyTenPercentDiscountFrom20000() {
        Order order = validOrder(20000);
        processor.process(order, new CardPayment());

        assertEquals(new Money(18000), order.getTotal());
    }

    @Test
    void shouldApplyTwoPercentBankTransferCommissionWhenLessThan50000() {
        Order order = validOrder(10000);
        processor.process(order, new BankTransferPayment());

        assertEquals(new Money(10200), order.getTotal());
    }

    @Test
    void shouldApplyHalfPercentBankTransferCommissionWhenAtLeast50000AfterDiscount() {
        Order order = validOrder(60000);
        processor.process(order, new BankTransferPayment());

        assertEquals(new Money(54270), order.getTotal());
    }

    @Test
    void shouldReturnFromDeliveredToReturned() {
        Order order = validOrder(1000);
        processor.process(order, new CardPayment());

        order.markReturned();

        assertEquals(OrderStatus.RETURNED, order.getStatus());
    }

    @Test
    void shouldFailFraudCheck() {
        Order order = new Order(
                new Email("fraud@example.com"),
                new OrderItem[]{new OrderItem("Item", 1, new Money(1000))}
        );

        assertThrows(FraudCheckFailedException.class,
                () -> processor.process(order, new CardPayment()));
    }

    @Test
    void shouldFailCardPaymentWhenAmountMoreThan45000() {
        Order order = validOrder(46000);

        assertThrows(PaymentFailedException.class,
                () -> processor.process(order, new CardPayment()));
    }

    @Test
    void shouldFailPayPalWhenAmountLessThan600() {
        Order order = validOrder(500);

        assertThrows(PaymentFailedException.class,
                () -> processor.process(order, new PayPalPayment()));
    }

    @Test
    void shouldFailOnInvalidQuantityTooHigh() {
        assertThrows(IllegalArgumentException.class, () ->
                new OrderItem("Item", 6, new Money(100)));
    }

    @Test
    void shouldWrapRepositoryExceptionIntoAppException() {
        StandardOrderProcessor brokenProcessor = new StandardOrderProcessor(
                new InMemoryOrderRepository(true),
                new ConsoleNotificationService()
        );

        Order order = validOrder(1000);

        AppException ex = assertThrows(AppException.class,
                () -> brokenProcessor.process(order, new CardPayment()));

        assertNotNull(ex.getCause());
    }

    @Test
    void shouldWrapNotificationExceptionIntoAppException() {
        StandardOrderProcessor brokenProcessor = new StandardOrderProcessor(
                new InMemoryOrderRepository(),
                new ConsoleNotificationService(true)
        );

        Order order = validOrder(1000);

        AppException ex = assertThrows(AppException.class,
                () -> brokenProcessor.process(order, new CardPayment()));

        assertNotNull(ex.getCause());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void shouldAllowValidQuantities(int qty) {
        OrderItem item = new OrderItem("Item", qty, new Money(100));
        assertEquals(qty, item.getQuantity());
    }

    @Test
    void shouldReturnOptionalEmptyWhenOrderNotFound() {
        assertTrue(repository.findById(new OrderId("missing")).isEmpty());
    }

    @Test
    void shouldProtectInternalArrayWithDefensiveCopy() {
        OrderItem[] items = {new OrderItem("Item", 1, new Money(100))};
        Order order = new Order(new Email("user@example.com"), items);

        OrderItem[] copy = order.getItems();
        copy[0] = new OrderItem("Changed", 1, new Money(999));

        assertEquals("Item", order.getItems()[0].getName());
    }
}