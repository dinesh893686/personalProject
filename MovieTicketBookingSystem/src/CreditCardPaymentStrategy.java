// CreditCardPaymentStrategy is a concrete strategy that charges a credit card.
public class CreditCardPaymentStrategy implements PaymentStrategy {
    // cardNumber holds the masked card number representation.
    private final String cardNumber;
    // cvv stores the security code used for validation.
    private final String cvv;
    // cardHolderName captures the owner of the card.
    private final String cardHolderName;

    // Constructor wires the card details into the strategy instance.
    public CreditCardPaymentStrategy(String cardNumber, String cvv, String cardHolderName) {
        // store the provided card number
        this.cardNumber = cardNumber;
        // store the provided cvv
        this.cvv = cvv;
        // store the provided card holder name
        this.cardHolderName = cardHolderName;
    }

    // processPayment performs the credit card authorization and capture flow.
    @Override
    public boolean processPayment(String userId, double amount) {
        // In a real system we would invoke a payment gateway SDK here.
        // log the simulated charge to the console to visualize payment flow
        System.out.printf("Charging credit card %s belonging to %s for user %s amount %.2f%n",
            cardNumber, cardHolderName, userId, amount);
        // Assume charge success and return true to the caller.
        return true;
    }
}

