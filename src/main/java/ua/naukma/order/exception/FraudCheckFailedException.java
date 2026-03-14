package ua.naukma.order.exception;

public class FraudCheckFailedException extends AppException {
    public FraudCheckFailedException(String message) {
        super(message);
    }
}