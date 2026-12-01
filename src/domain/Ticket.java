package domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a ticket purchased by a customer for an event.
 */
public class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final Event event;
    private final Customer customer;
    private final double price;
    private final LocalDateTime purchaseDate;
    private boolean cancelled;

    Ticket(int id, Event event, Customer customer) {
        if (id <= 0) {
            throw new IllegalArgumentException("Ticket ID must be greater than zero.");
        }

        if (event == null) {
            throw new IllegalArgumentException("Ticket event cannot be null.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Ticket customer cannot be null.");
        }
        this.id = id;
        this.event = event;
        this.customer = customer;
        this.price = calculateDiscountedPrice(event.getTicketPrice(), customer);
        this.purchaseDate = LocalDateTime.now();
        this.cancelled = false;
    }

    public int getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    void cancel() {
        if (cancelled) {
            throw new IllegalStateException("Ticket has already been cancelled.");
        }
        cancelled = true;
    }
    private double calculateDiscountedPrice(double basePrice, Customer customer) {
    CustomerClassifier.Category category = CustomerClassifier.classify(customer);
    switch (category) {
        case VIP:
            return basePrice * 0.80; // 20% discount
        case FREQUENT:
            return basePrice * 0.90; // 10% discount
        case REGULAR:
        default:
            return basePrice;
    }
}

    @Override
    public String toString() {
        return "Ticket [ID: " + id + ", Event: " + event.getName()
                + ", Customer: " + customer.getName() + ", Price: " + price
                + ", Status: " + (cancelled ? "CANCELLED" : "VALID") + "]";
    }
}
