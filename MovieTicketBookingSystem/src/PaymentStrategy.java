// PaymentStrategy defines the Strategy pattern contract for processing payments.
public interface PaymentStrategy {
    // processPayment executes the payment logic and returns true on success.
    boolean processPayment(String userId, double amount);
}

