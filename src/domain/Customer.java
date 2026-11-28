package domain;

/**
 * Represents a ticket buyer in the event ticketing system.
 * Inherits common identity attributes from Person and tracks loyalty points.
 */
public class Customer extends Person {
    private static final long serialVersionUID = 1L;

    private String email;
    private int points;

    /**
     * Constructs a new Customer with validated contact details and zero initial points.
     *
     * @param id    Unique positive customer identifier
     * @param name  Full name of the customer
     * @param email Valid contact email address
     * @throws IllegalArgumentException if email is null or lacks a valid format
     */
    public Customer(int id, String name, String email) {
        super(id, name);
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("A valid customer email address is required.");
        }
        this.email = email.trim();
        this.points = 0;
    }

    /**
     * Retrieves the customer's contact email address.
     *
     * @return Email string
     */
    public String getEmail() {
        return email;
    }

    /**
     * Updates the customer's email address after validating its format.
     *
     * @param email New email address
     * @throws IllegalArgumentException if email is null or invalid
     */
    public void setEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("A valid customer email address is required.");
        }
        this.email = email.trim();
    }

    /**
     * Retrieves the customer's accumulated loyalty points.
     *
     * @return Current loyalty points balance
     */
    public int getPoints() {
        return points;
    }

    /**
     * Adds earned loyalty points to the customer's balance after a ticket purchase.
     *
     * @param earnedPoints Positive number of points to add
     * @throws IllegalArgumentException if earnedPoints is not positive
     */
    public void addPoints(int earnedPoints) {
        if (earnedPoints <= 0) {
            throw new IllegalArgumentException("Earned points must be greater than zero.");
        }
        this.points += earnedPoints;
    }

    /**
     * Removes loyalty points when a ticket purchase is cancelled.
     *
     * @param pointsToRemove Positive number of points to remove
     * @throws IllegalArgumentException if pointsToRemove is not positive or exceeds the balance
     */
    void removePoints(int pointsToRemove) {
        if (pointsToRemove <= 0 || pointsToRemove > points) {
            throw new IllegalArgumentException("Points to remove must be positive and within the current balance.");
        }
        this.points -= pointsToRemove;
    }

    /**
     * Validates basic email format requirements.
     *
     * @param email Email string to check
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < trimmed.length() - 1;
    }

    /**
     * Returns formatted customer details overriding the base Person behavior.
     *
     * @return String with customer ID, name, email, and loyalty points
     */
    @Override
    public String getDetails() {
        return "Customer [ID: " + getId() + ", Name: " + getName()
                + ", Email: " + email + ", Points: " + points + "]";
    }
}