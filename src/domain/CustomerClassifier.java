package domain;

/**
 * Classifies customers by their accumulated loyalty points.
 */
public final class CustomerClassifier {
    private static final int FREQUENT_CUSTOMER_MIN_POINTS = 5;
    private static final int VIP_CUSTOMER_MIN_POINTS = 10;

    public enum Category {
        REGULAR,
        FREQUENT,
        VIP
    }

    private CustomerClassifier() {
    }

    /**
     * Determines a customer's loyalty category.
     *
     * @param customer Customer to classify
     * @return The customer's category based on their points balance
     * @throws IllegalArgumentException if customer is null
     */
    public static Category classify(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }

        int points = customer.getPoints();
        if (points >= VIP_CUSTOMER_MIN_POINTS) {
            return Category.VIP;
        }
        if (points >= FREQUENT_CUSTOMER_MIN_POINTS) {
            return Category.FREQUENT;
        }
        return Category.REGULAR;
    }
}