package data;

import domain.Customer;
import domain.CustomerClassifier;
import domain.Event;
import domain.Person;
import domain.Ticket;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generates plain-text CSV reports for tickets, events, and customers
 * using only the Java standard library.
 */
public class CsvExporter {
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Exports all issued and cancelled tickets to a CSV file.
     *
     * @param filePath Destination file path (e.g., "reports/tickets_report.csv")
     * @param tickets  List of tickets to export
     * @throws IOException if the file cannot be written
     */
    public void exportTicketsReport(String filePath, List<Ticket> tickets) throws IOException {
        if (tickets == null) {
            throw new IllegalArgumentException("Tickets list cannot be null.");
        }

        File targetFile = prepareTargetFile(filePath);
        try (PrintWriter writer = createUtf8Writer(targetFile)) {
            writer.println("Ticket ID,Purchase Date,Event ID,Event Name,Venue,Customer ID,Customer Name,Customer Email,Price Paid,Status");

            for (Ticket ticket : tickets) {
                Event event = ticket.getEvent();
                Customer customer = ticket.getCustomer();
                String status = ticket.isCancelled() ? "CANCELLED" : "VALID";

                writer.printf(Locale.US, "%d,%s,%d,%s,%s,%d,%s,%s,%.2f,%s%n",
                        ticket.getId(),
                        escapeCsv(ticket.getPurchaseDate().format(DATE_TIME_FORMAT)),
                        event.getId(),
                        escapeCsv(event.getName()),
                        escapeCsv(event.getVenue().getName()),
                        customer.getId(),
                        escapeCsv(customer.getName()),
                        escapeCsv(customer.getEmail()),
                        ticket.getPrice(),
                        status);
            }
        }
    }

    /**
     * Exports all events with capacity metrics and gross base value to a CSV file.
     *
     * @param filePath Destination file path (e.g., "reports/events_report.csv")
     * @param events   List of events to export
     * @throws IOException if the file cannot be written
     */
    public void exportEventsReport(String filePath, List<Event> events) throws IOException {
        exportEventsReport(filePath, events, null);
    }

    /**
     * Exports all events with capacity metrics and net revenue calculated from active tickets.
     *
     * @param filePath Destination file path (e.g., "reports/events_report.csv")
     * @param events   List of events to export
     * @param tickets  Optional list of all tickets to compute exact net revenue after discounts
     * @throws IOException if the file cannot be written
     */
    public void exportEventsReport(String filePath, List<Event> events, List<Ticket> tickets) throws IOException {
        if (events == null) {
            throw new IllegalArgumentException("Events list cannot be null.");
        }

        File targetFile = prepareTargetFile(filePath);
        try (PrintWriter writer = createUtf8Writer(targetFile)) {
            writer.println("Event ID,Event Name,Date Time,Venue,Ticket Price,Max Capacity,Sold Tickets,Available Tickets,Net Revenue,Status");

            for (Event event : events) {
                double revenue = calculateEventRevenue(event, tickets);
                String status;
                if (!event.isActive()) {
                    status = "CANCELLED";
                } else if (event.isSoldOut()) {
                    status = "SOLD OUT";
                } else {
                    status = "OPEN";
                }

                writer.printf(Locale.US, "%d,%s,%s,%s,%.2f,%d,%d,%d,%.2f,%s%n",
                        event.getId(),
                        escapeCsv(event.getName()),
                        escapeCsv(event.getDateTime().format(DATE_TIME_FORMAT)),
                        escapeCsv(event.getVenue().getName()),
                        event.getTicketPrice(),
                        event.getVenue().getMaxCapacity(),
                        event.getSoldTickets(),
                        event.getAvailableTickets(),
                        revenue,
                        status);
            }
        }
    }

    /**
     * Exports all registered customers along with their loyalty points and tier classification.
     *
     * @param filePath  Destination file path (e.g., "reports/customers_report.csv")
     * @param customers List of customers to export
     * @throws IOException if the file cannot be written
     */
    public void exportCustomersReport(String filePath, List<Customer> customers) throws IOException {
        if (customers == null) {
            throw new IllegalArgumentException("Customers list cannot be null.");
        }

        File targetFile = prepareTargetFile(filePath);
        try (PrintWriter writer = createUtf8Writer(targetFile)) {
            writer.println("Customer ID,Name,Email,Loyalty Points,Loyalty Category");

            for (Customer customer : customers) {
                CustomerClassifier.Category category = CustomerClassifier.classify(customer);
                writer.printf(Locale.US, "%d,%s,%s,%d,%s%n",
                        customer.getId(),
                        escapeCsv(customer.getName()),
                        escapeCsv(customer.getEmail()),
                        customer.getPoints(),
                        category.name());
            }
        }
    }

    /**
     * Convenience overload that filters Customer instances from a mixed Person list.
     *
     * @param filePath Destination file path
     * @param people   Mixed list of Person objects
     * @throws IOException if the file cannot be written
     */
    public void exportCustomersFromPeople(String filePath, List<Person> people) throws IOException {
        if (people == null) {
            throw new IllegalArgumentException("People list cannot be null.");
        }

        List<Customer> customers = new ArrayList<Customer>();
        for (Person person : people) {
            if (person instanceof Customer) {
                customers.add((Customer) person);
            }
        }
        exportCustomersReport(filePath, customers);
    }

    private double calculateEventRevenue(Event event, List<Ticket> tickets) {
        if (tickets == null) {
            return event.getSoldTickets() * event.getTicketPrice();
        }
        double total = 0.0;
        for (Ticket ticket : tickets) {
            if (!ticket.isCancelled() && ticket.getEvent().getId() == event.getId()) {
                total += ticket.getPrice();
            }
        }
        return total;
    }

    private File prepareTargetFile(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Target CSV file path cannot be empty.");
        }
        File file = new File(filePath.trim());
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        return file;
    }

    private PrintWriter createUtf8Writer(File file) throws IOException {
        return new PrintWriter(new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)));
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean hasSpecialChars = value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r");
        if (!hasSpecialChars) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}