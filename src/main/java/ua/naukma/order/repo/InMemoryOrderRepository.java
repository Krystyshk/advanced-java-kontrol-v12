package ua.naukma.order.repo;

import ua.naukma.order.domain.Order;
import ua.naukma.order.domain.OrderId;
import ua.naukma.order.exception.RepositoryException;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<OrderId, Order> storage = new HashMap<>();
    private final boolean failOnSave;

    public InMemoryOrderRepository() {
        this(false);
    }

    public InMemoryOrderRepository(boolean failOnSave) {
        this.failOnSave = failOnSave;
    }

    @Override
    public void save(Order order) throws RepositoryException {
        if (failOnSave) {
            IOException cause = new IOException("Simulated DB/network issue");
            throw new RepositoryException("Cannot save order " + order.getId(), cause);
        }
        storage.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return Optional.ofNullable(storage.get(id));
    }
}