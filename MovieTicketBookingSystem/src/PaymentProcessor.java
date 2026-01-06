// PaymentProcessor acts as the context in the Strategy pattern.
public class PaymentProcessor {
    // strategy holds the dynamic payment algorithm implementation.
    private PaymentStrategy strategy;

    // setStrategy allows clients to switch payment strategies at runtime.
    public void setStrategy(PaymentStrategy strategy) {
        // replace the current strategy with the provided one.
        this.strategy = strategy;
    }

    // pay delegates the payment execution to the currently configured strategy.
    public boolean pay(String userId, double amount) {
        // guard against missing strategy configuration.
        if (strategy == null) {
            throw new IllegalStateException("Payment strategy must be set");
        }
        // invoke the strategy to process the payment request.
        return strategy.processPayment(userId, amount);
    }
}

