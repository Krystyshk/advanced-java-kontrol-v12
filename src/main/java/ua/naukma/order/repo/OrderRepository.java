package ua.naukma.order.repo;

import ua.naukma.order.domain.Order;
import ua.naukma.order.domain.OrderId;
import ua.naukma.order.exception.RepositoryException;

import java.util.Optional;

public interface OrderRepository {
    void save(Order order) throws RepositoryException;
    Optional<Order> findById(OrderId id);
}