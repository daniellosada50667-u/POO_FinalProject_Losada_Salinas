package domain;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Domain service for event registration and ticket sales.
 */
public class TicketOffice implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int LOYALTY_POINTS_PER_TICKET = 1;

    private final Map<Integer, Event> events;
    private final Map<Integer, Ticket> tickets;
    private int nextTicketId;

    public TicketOffice() {
        this.events = new LinkedHashMap<Integer, Event>();
        this.tickets = new LinkedHashMap<Integer, Ticket>();
        this.nextTicketId = 1;
    }


    /**
     * Adds an event to the ticket office catalog.
     *
     * @param event Event to register
     * @throws IllegalArgumentException if event is null or its ID is already registered
     */
    public void registerEvent(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null.");
        }
        if (events.containsKey(event.getId())) {
            throw new IllegalArgumentException("An event with this ID is already registered.");
        }
        events.put(event.getId(), event);
    }

    /**
     * Sells one ticket to a customer for a registered event.
     *
     * @param eventId   ID of the registered event
     * @param customer  Customer buying the ticket
     * @return The newly issued ticket
     * @throws IllegalArgumentException if the event is not registered or customer is null
     * @throws IllegalStateException if the event cannot accept another sale
     */
    public Ticket sellTicket(int eventId, Customer customer) {
        Event event = events.get(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event is not registered with this ticket office.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (nextTicketId <= 0) {
            throw new IllegalStateException("No more ticket IDs are available.");
        }
        if (event.isSoldOut()) {
            throw new IllegalStateException("The venue has reached its maximum ticket capacity.");
        }

        event.reserveTicket();
        Ticket ticket = new Ticket(nextTicketId, event, customer);
        tickets.put(nextTicketId, ticket);
        nextTicketId++;
        customer.addPoints(LOYALTY_POINTS_PER_TICKET);
        return ticket;
    }

    /**
     * Cancels a ticket and releases its seat for resale.
     *
     * @param ticketId ID of the ticket to cancel
     * @throws IllegalArgumentException if the ticket does not exist
     * @throws IllegalStateException if the ticket was already cancelled
     */
    public void cancelTicket(int ticketId) {
        Ticket ticket = tickets.get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket was not found.");
        }
        if (ticket.isCancelled()) {
            throw new IllegalStateException("Ticket has already been cancelled.");
        }
        if (ticket.getCustomer().getPoints() < LOYALTY_POINTS_PER_TICKET) {
            throw new IllegalStateException("Customer does not have enough points to reverse this ticket reward.");
        }

        ticket.getEvent().releaseTicket();
        ticket.getCustomer().removePoints(LOYALTY_POINTS_PER_TICKET);
        ticket.cancel();
    }

    public Event findEvent(int eventId) {
        return events.get(eventId);
    }

    public Ticket findTicket(int ticketId) {
        return tickets.get(ticketId);
    }

    public List<Event> getEvents() {
        return Collections.unmodifiableList(new ArrayList<Event>(events.values()));
    }

    public List<Ticket> getTickets() {
        return Collections.unmodifiableList(new ArrayList<Ticket>(tickets.values()));
    }

    /**
     * Returns all tickets issued for an event, including cancelled tickets.
     *
     * @param eventId ID of a registered event
     * @return Unmodifiable list of tickets for the event
     * @throws IllegalArgumentException if the event is not registered
     */
    public List<Ticket> getTicketsForEvent(int eventId) {
        Event event = events.get(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event is not registered with this ticket office.");
        }
        List<Ticket> eventTickets = new ArrayList<Ticket>();
        for (Ticket ticket : tickets.values()) {
            if (ticket.getEvent().getId() == eventId) {
                eventTickets.add(ticket);
            }
        }
        return Collections.unmodifiableList(eventTickets);
    }
}
