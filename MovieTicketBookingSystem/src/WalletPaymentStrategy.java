// WalletPaymentStrategy is a concrete strategy for wallet based payments.
public class WalletPaymentStrategy implements PaymentStrategy {
    // walletProvider describes the wallet application (e.g., PayPal, Amazon Pay).
    private final String walletProvider;
    // walletToken uniquely identifies the user wallet session.
    private final String walletToken;

    // Constructor initializes the wallet credentials.
    public WalletPaymentStrategy(String walletProvider, String walletToken) {
        // store wallet provider name for downstream logging.
        this.walletProvider = walletProvider;
        // store wallet token for authorization checks.
        this.walletToken = walletToken;
    }

    // processPayment executes the wallet debit routine.
    @Override
    public boolean processPayment(String userId, double amount) {
        // simulate an API call to the wallet provider.
        System.out.printf("Debiting wallet %s token %s for user %s amount %.2f%n",
            walletProvider, walletToken, userId, amount);
        // signal success to the booking service.
        return true;
    }
}

