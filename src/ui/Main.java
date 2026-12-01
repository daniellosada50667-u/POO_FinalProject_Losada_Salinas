package ui;

import data.CsvExporter;
import data.StorageManager;
import domain.Customer;
import domain.Event;
import domain.Ticket;
import domain.TicketOffice;
import domain.Venue;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        runTest();
    }

    public static void runTest() {
        TicketOffice office = new TicketOffice();

        Venue venue = new Venue(1, "Teatro Central", 8);
        Event event = new Event(
                10,
                "Concierto de prueba",
                LocalDateTime.of(2026, 12, 20, 20, 0),
                venue,
                25.50);
        office.registerEvent(event);

        List<Customer> customers = new ArrayList<Customer>();
        customers.add(new Customer(100, "Pedro Martinez", "pedro.martinez@example.com"));
        customers.add(new Customer(101, "Carlos Perez", "carlos.perez@example.com"));
        customers.add(new Customer(102, "Maria Gomez", "maria.gomez@example.com"));
        customers.add(new Customer(103, "Luis Fernandez", "luis.fernandez@example.com"));
        customers.add(new Customer(104, "Sofia Ramirez", "sofia.ramirez@example.com"));

        List<Ticket> soldTickets = new ArrayList<Ticket>();
        for (Customer customer : customers) {
            if (event.isSoldOut()) {
                break;
            }
            Ticket ticket = office.sellTicket(event.getId(), customer);
            soldTickets.add(ticket);
            printCheck("Ticket vendido a: " + customer.getName(), ticket != null);
            printCheck("Puntos acumulados a: " + customer.getName(), customer.getPoints() == 1);
        }

        printCheck("Cantidad de tickets vendidos: " + soldTickets.size(), soldTickets.size() == venue.getMaxCapacity());
        printCheck("Cupo disponible: " + event.getAvailableTickets(), event.getAvailableTickets() == 0);

        boolean overflowRejected = false;
        try {
            office.sellTicket(event.getId(), customers.get(3));
        } catch (IllegalStateException exception) {
            overflowRejected = true;
        }
        printCheck("Rechazado por exceso de capacidad", overflowRejected);

        Ticket cancelledTicket = soldTickets.get(0);
        Customer firstCustomer = cancelledTicket.getCustomer();
        int availableBeforeCancellation = event.getAvailableTickets();

        office.cancelTicket(cancelledTicket.getId());
        int availableAfterCancellation = event.getAvailableTickets();
        printCheck("Ticket #" + cancelledTicket.getId() + " cancelado",
                cancelledTicket.isCancelled());
        printCheck("Puntos revertidos", firstCustomer.getPoints() == 0);
        printCheck("Cupo restaurado",
                availableAfterCancellation == availableBeforeCancellation + 1);

         try {
            StorageManager storage = new StorageManager("storage/test_ticketing_data.dat");
            storage.saveData(office);
            TicketOffice restoredOffice = storage.loadData();


            printCheck("Persistencia", restoredOffice.findEvent(event.getId()) != null);
            printCheck("Ticket restaurado",
                    restoredOffice.findTicket(cancelledTicket.getId()) != null);
        } catch (IOException | ClassNotFoundException exception) {
            printCheck("Persistencia", false);
            System.out.println("Error: " + exception.getMessage());
        }

        

        try {
            new CsvExporter().exportCustomersReport(
                    "reports/test_customers_report.csv",
                    customers);
            printCheck("Reporte CSV", true);
        } catch (IOException exception) {
            printCheck("Reporte CSV", false);
            System.out.println("Error: " + exception.getMessage());
        }

        System.out.println("Prueba finalizada.");
    }

    private static void printCheck(String description, boolean passed) {
        String result = passed ? "OK" : "FALLO";
        System.out.println("[" + result + "] " + description);
    }
}
