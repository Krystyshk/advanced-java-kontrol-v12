package ua.naukma.order.domain;

import java.util.Arrays;

public class Order {
    private final OrderId id;
    private final Email customerEmail;
    private final OrderItem[] items;
    private Money total;
    private OrderStatus status;

    public Order(Email customerEmail, OrderItem[] items) {
        this(new OrderId(), customerEmail, items);
    }

    public Order(OrderId id, Email customerEmail, OrderItem[] items) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        if (customerEmail == null) {
            throw new IllegalArgumentException("Customer email cannot be null");
        }
        if (items == null || items.length == 0) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        this.id = id;
        this.customerEmail = customerEmail;
        this.items = Arrays.copyOf(items, items.length);
        this.total = Money.zero();
        this.status = OrderStatus.NEW;
    }

    public OrderId getId() {
        return id;
    }

    public Email getCustomerEmail() {
        return customerEmail;
    }

    public OrderItem[] getItems() {
        return Arrays.copyOf(items, items.length);
    }

    public Money getTotal() {
        return total;
    }

    public void setTotal(Money total) {
        if (total == null) {
            throw new IllegalArgumentException("Total cannot be null");
        }
        this.total = total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void markPaid() {
        this.status = OrderStatus.PAID;
    }

    public void markDelivered() {
        this.status = OrderStatus.DELIVERED;
    }

    public void markReturned() {
        if (this.status != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Only DELIVERED order can be returned");
        }
        this.status = OrderStatus.RETURNED;
    }

    @Override
    public String toString() {
        return "Order{id=%s, email=%s, total=%s, status=%s}".formatted(id, customerEmail, total, status);
    }
}