package domain;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents an event hosted at a venue.
 */
public class Event implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String name;
    private final LocalDateTime dateTime;
    private final Venue venue;
    private final double ticketPrice;
    private int soldTickets;
    private boolean active;

    /**
     * Creates an event whose ticket capacity is determined by its venue.
     *
     * @param id         Unique positive event identifier
     * @param name       Event name
     * @param dateTime   Date and time when the event takes place
     * @param venue      Venue hosting the event
     * @param ticketPrice Non-negative price of one ticket
     */
    public Event(int id, String name, LocalDateTime dateTime, Venue venue, double ticketPrice) {
        if (id <= 0) {
            throw new IllegalArgumentException("Event ID must be greater than zero.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be null or empty.");
        }
        if (dateTime == null) {
            throw new IllegalArgumentException("Event date and time cannot be null.");
        }
        if (venue == null) {
            throw new IllegalArgumentException("Event venue cannot be null.");
        }
        if (!venue.isActive()) {
            throw new IllegalArgumentException("Cannot schedule an event in an inactive venue.");
}
        if (ticketPrice < 0 || Double.isNaN(ticketPrice) || Double.isInfinite(ticketPrice)) {
            throw new IllegalArgumentException("Ticket price must be a non-negative finite amount.");
        }
        this.id = id;
        this.name = name.trim();
        this.dateTime = dateTime;
        this.venue = venue;
        this.ticketPrice = ticketPrice;
        this.soldTickets = 0;
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public Venue getVenue() {
        return venue;
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public int getSoldTickets() {
        return soldTickets;
    }

    public int getAvailableTickets() {
        return Math.max(0, venue.getMaxCapacity() - soldTickets);
    }

    public boolean isActive() {
        return active;
    }

    public boolean isSoldOut() {
        return getAvailableTickets() == 0;
    }

    public void deactivate() {
        active = false;
    }

    void reserveTicket() {
        if (!active) {
            throw new IllegalStateException("Cannot sell tickets for an inactive event.");
        }
        if (!venue.isActive()) {
            throw new IllegalStateException("Cannot sell tickets for an event at an inactive venue.");
        }
        if (soldTickets >= venue.getMaxCapacity()) {
            throw new IllegalStateException("The venue has reached its maximum ticket capacity.");
        }
        soldTickets++;
    }

    void releaseTicket() {
        if (soldTickets <= 0) {
            throw new IllegalStateException("The event has no sold tickets to release.");
        }
        soldTickets--;
    }

    @Override
    public String toString() {
        return "Event [ID: " + id + ", Name: " + name + ", Date: " + dateTime
                + ", Venue: " + venue.getName() + ", Ticket Price: " + ticketPrice
                + ", Available Tickets: " + getAvailableTickets() + "]";
    }
}
