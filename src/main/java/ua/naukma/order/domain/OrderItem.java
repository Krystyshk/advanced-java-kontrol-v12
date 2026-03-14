package ua.naukma.order.domain;

import java.util.Objects;

public final class OrderItem {
    private final String name;
    private final int quantity;
    private final Money unitPrice;

    public OrderItem(String name, int quantity, Money unitPrice) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name cannot be blank");
        }
        if (quantity < 1 || quantity > 5) {
            throw new IllegalArgumentException("Quantity must be in range 1..5");
        }
        if (unitPrice == null) {
            throw new IllegalArgumentException("Unit price cannot be null");
        }
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Money totalPrice() {
        return unitPrice.multiply(quantity);
    }

    @Override
    public String toString() {
        return "OrderItem{name='%s', quantity=%d, unitPrice=%s}".formatted(name, quantity, unitPrice);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem orderItem)) return false;
        return quantity == orderItem.quantity &&
                Objects.equals(name, orderItem.name) &&
                Objects.equals(unitPrice, orderItem.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, quantity, unitPrice);
    }
}