import java.util.List;

/**
 * Abstraction for retrieving co-purchase information.
 * Implementations can back this with in-memory maps, files, databases, or network calls.
 * The recommendation engine depends on this interface rather than concrete storage.
 */
public interface CoPurchaseDataSource {

    /**
     * Returns the list of products frequently bought together with {@code productId}.
     * The method must never return {@code null}; an empty list signals no known co-purchases.
     *
     * @param productId product identifier whose co-purchase list is requested.
     * @return list of related products (possibly empty).
     */
    List<String> getCoPurchasedProducts(String productId);
}


