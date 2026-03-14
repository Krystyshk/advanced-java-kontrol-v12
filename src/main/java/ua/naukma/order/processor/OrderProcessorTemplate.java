package ua.naukma.order.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.naukma.order.domain.Money;
import ua.naukma.order.domain.Order;
import ua.naukma.order.exception.AppException;
import ua.naukma.order.exception.FraudCheckFailedException;
import ua.naukma.order.exception.InvalidOrderException;
import ua.naukma.order.exception.NotificationException;
import ua.naukma.order.exception.PaymentFailedException;
import ua.naukma.order.exception.RepositoryException;
import ua.naukma.order.payment.PaymentMethod;
import ua.naukma.order.repo.OrderRepository;
import ua.naukma.order.service.NotificationService;

public abstract class OrderProcessorTemplate {
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final OrderRepository repository;
    protected final NotificationService notificationService;

    protected OrderProcessorTemplate(OrderRepository repository, NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }

    public final void process(Order order, PaymentMethod paymentMethod) {
        log.info("Start processing order {}", order.getId());

        try {
            validate(order);
            fraudCheck(order);
            Money total = calculateTotal(order, paymentMethod);
            order.setTotal(total);
            pay(order, paymentMethod);
            finish(order);

            repository.save(order);
            notificationService.notifyOrderCompleted(order);

            log.info("Order {} processed successfully", order.getId());
        } catch (InvalidOrderException | FraudCheckFailedException | PaymentFailedException e) {
            log.warn("Business error while processing order {}: {}", order.getId(), e.getMessage());
            throw e;
        } catch (RepositoryException | NotificationException e) {
            log.error("Infrastructure error while processing order {}", order.getId(), e);
            throw new AppException("Infrastructure failure for order " + order.getId(), e);
        } catch (Exception e) {
            log.error("Unexpected error while processing order {}", order.getId(), e);
            throw new AppException("Unexpected failure for order " + order.getId(), e);
        }
    }

    protected abstract void validate(Order order);

    protected abstract void fraudCheck(Order order);

    protected abstract Money calculateTotal(Order order, PaymentMethod paymentMethod);

    protected void pay(Order order, PaymentMethod paymentMethod) {
        log.info("Payment step with {}", paymentMethod.name());
        paymentMethod.pay(order.getTotal());
        order.markPaid();
    }

    protected void finish(Order order) {
        log.info("Finishing order {}", order.getId());
    }
}