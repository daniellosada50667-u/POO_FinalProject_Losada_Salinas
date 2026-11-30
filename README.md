# Event Ticketing System

A console-based **Event Ticketing and Venue Management System** developed in **Java 25 LTS** using exclusively the Java Standard Library. The application manages venues, scheduled events, customer loyalty tiers, ticket sales and cancellations, binary data persistence, and CSV tabular reporting under a strict three-layer architecture.

---

## Key Features

- **Actor Hierarchy & Authentication:** Models system actors under an abstract `Person` superclass (`Customer` and `Organizer`), supporting staff role management and password authentication.
- **Venue & Event Management:** Registers physical venues (`Venue`) with capacity limits and schedules events (`Event`) with real-time seat availability tracking and logical deactivation (`deactivate()`) to preserve historical integrity.
- **Ticket Lifecycle & Business Rules:** Issues immutable `Ticket` receipts, enforces capacity limits, and supports ticket cancellations that automatically release reserved seats and reverse loyalty points.
- **Automated Loyalty Classification:** Evaluates customer purchase history via `CustomerClassifier` (`REGULAR`, `FREQUENT`, `VIP`) to apply tier-based ticket discounts automatically.
- **Binary Persistence (`StorageManager`):** Serializes and restores the complete `TicketOffice` state using standard Java object streams (`.dat`).
- **CSV Reporting (`CsvExporter`):** Exports UTF-8 formatted reports for ticket transactions, event revenue/occupancy, and customer loyalty standings.

---

## Technical Stack & Constraints

- **Language:** Java 25 LTS
- **Dependencies:** None (100% Java Standard Library — `java.io`, `java.time`, `java.util`, `java.nio`)
- **Architecture:** Layered Architecture (`domain`, `data`, `ui`)
- **Version Control:** Git & GitHub

---

## Project Structure

```text
POO_FinalProject_Losada_Salinas/
├── src/
│   ├── domain/                     # Core entities, business rules, and domain services
│   │   ├── Person.java             # Abstract base class for system actors
│   │   ├── Customer.java           # Ticket buyer entity with loyalty points
│   │   ├── Organizer.java          # Authenticated staff operator
│   │   ├── Venue.java              # Physical event location with capacity rules
│   │   ├── Event.java              # Scheduled event linked to a Venue
│   │   ├── Ticket.java             # Historical ticket record with discounted pricing
│   │   ├── CustomerClassifier.java # Static utility & Category enum for loyalty tiers
│   │   └── TicketOffice.java       # Central domain service coordinating sales & cancellations
│   ├── data/                       # Persistence and file export layer
│   │   ├── StorageManager.java     # Binary serialization (.dat) handler
│   │   └── CsvExporter.java        # Tabular CSV report generator
│   └── ui/                         # Console presentation layer
│       └── Main.java               # Application entry point & integration runner
├── storage/                        # Runtime binary persistence files (ignored by Git)
├── reports/                        # Generated CSV reports (ignored by Git)
├── bin/                            # Compiled .class bytecode (ignored by Git)
├── .gitignore
└── README.md
```

---

## Architecture & UML Class Diagram

The design enforces **encapsulation** (using `package-private` modifiers on sensitive state transitions such as `Event.reserveTicket()`, `Ticket.cancel()`, and `Customer.removePoints()` so only `TicketOffice` can mutate transactional state), **inheritance**, and **polymorphism** (`Person.getDetails()`).

```mermaid
classDiagram
    direction TB

    namespace ui {
        class Main {
            +main(String[] args)$ void
            +runTest()$ void
        }
    }

    namespace domain {
        class Person {
            <<abstract>>
            -id: int
            -name: String
            +Person(int, String)
            +getId() int
            +getName() String
            +setName(String) void
            +getDetails()* String
        }

        class Customer {
            -email: String
            -points: int
            +Customer(int, String, String)
            +getEmail() String
            +setEmail(String) void
            +getPoints() int
            +addPoints(int) void
            ~removePoints(int) void
            -isValidEmail(String) boolean
            +getDetails() String
        }

        class Organizer {
            -role: String
            -pass: String
            +Organizer(int, String, String, String)
            +getRole() String
            +setRole(String) void
            +changePassword(String, String) boolean
            +authenticate(String) boolean
            +getDetails() String
        }

        class Venue {
            -id: int
            -name: String
            -maxCapacity: int
            -active: boolean
            +Venue(int, String, int)
            +getId() int
            +getName() String
            +setName(String) void
            +getMaxCapacity() int
            +setMaxCapacity(int) void
            +isActive() boolean
            +deactivate() void
            +toString() String
        }

        class Event {
            -id: int
            -name: String
            -dateTime: LocalDateTime
            -venue: Venue
            -ticketPrice: double
            -soldTickets: int
            -active: boolean
            +Event(int, String, LocalDateTime, Venue, double)
            +getId() int
            +getName() String
            +getDateTime() LocalDateTime
            +getVenue() Venue
            +getTicketPrice() double
            +getSoldTickets() int
            +getAvailableTickets() int
            +isActive() boolean
            +isSoldOut() boolean
            +deactivate() void
            ~reserveTicket() void
            ~releaseTicket() void
            +toString() String
        }

        class Ticket {
            -id: int
            -event: Event
            -customer: Customer
            -price: double
            -purchaseDate: LocalDateTime
            -cancelled: boolean
            ~Ticket(int, Event, Customer)
            +getId() int
            +getEvent() Event
            +getCustomer() Customer
            +getPrice() double
            +getPurchaseDate() LocalDateTime
            +isCancelled() boolean
            ~cancel() void
            -calculateDiscountedPrice(double, Customer) double
            +toString() String
        }

        class Category {
            <<enumeration>>
            REGULAR
            FREQUENT
            VIP
        }

        class CustomerClassifier {
            -FREQUENT_CUSTOMER_MIN_POINTS: int$
            -VIP_CUSTOMER_MIN_POINTS: int$
            -CustomerClassifier()
            +classify(Customer)$ Category
        }

        class TicketOffice {
            -LOYALTY_POINTS_PER_TICKET: int$
            -events: Map~Integer, Event~
            -tickets: Map~Integer, Ticket~
            -nextTicketId: int
            +TicketOffice()
            +registerEvent(Event) void
            +sellTicket(int, Customer) Ticket
            +cancelTicket(int) void
            +findEvent(int) Event
            +findTicket(int) Ticket
            +getEvents() List~Event~
            +getTickets() List~Ticket~
            +getTicketsForEvent(int) List~Ticket~
        }
    }

    namespace data {
        class StorageManager {
            -DEFAULT_FILE_PATH: String$
            -filePath: String
            +StorageManager()
            +StorageManager(String)
            +saveData(TicketOffice) void
            +loadData() TicketOffice
            +hasSavedData() boolean
            +getFilePath() String
        }

        class CsvExporter {
            -DATE_TIME_FORMAT: DateTimeFormatter$
            +exportTicketsReport(String, List~Ticket~) void
            +exportEventsReport(String, List~Event~) void
            +exportEventsReport(String, List~Event~, List~Ticket~) void
            +exportCustomersReport(String, List~Customer~) void
            +exportCustomersFromPeople(String, List~Person~) void
        }
    }

    %% Inheritance
    Person <|-- Customer
    Person <|-- Organizer

    %% Composition (dependent lifecycle)
    TicketOffice "1" *-- "0..*" Event : manages
    TicketOffice "1" *-- "0..*" Ticket : issues

    %% Aggregation (independent lifecycle)
    Event "0..*" o-- "1" Venue : hosted at

    %% Directed Association
    Ticket "0..*" --> "1" Event : valid for
    Ticket "0..*" --> "1" Customer : purchased by

    %% Dependencies
    CustomerClassifier ..> Customer : evaluates
    CustomerClassifier ..> Category : returns
    Ticket ..> CustomerClassifier : calculates discount via
    Main ..> TicketOffice : operates
    Main ..> StorageManager : persists via
    Main ..> CsvExporter : exports via
    StorageManager ..> TicketOffice : serializes
    CsvExporter ..> Ticket : formats
    CsvExporter ..> Event : formats
    CsvExporter ..> Customer : formats
```

---

## Business Rules & Loyalty System

| Category | Required Points | Description |
| :--- | :---: | :--- |
| **`REGULAR`** | `0 – 4` | Standard base ticket pricing. |
| **`FREQUENT`** | `5 – 9` | Preferred tier discount applied automatically upon ticket issuance. |
| **`VIP`** | `10+` | Maximum tier discount applied automatically upon ticket issuance. |

- Customers earn **1 loyalty point** per purchased ticket (`LOYALTY_POINTS_PER_TICKET = 1`).
- Discounts are evaluated **before** adding the points from the current transaction.
- Cancelling a valid ticket restores 1 available seat to the event and deducts 1 point from the customer's balance.

---

## How to Compile and Run

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/daniellosada50667-u/POO_FinalProject_Losada_Salinas.git](https://github.com/daniellosada50667-u/POO_FinalProject_Losada_Salinas.git)
   cd POO_FinalProject_Losada_Salinas
   ```

2. **Compile all packages into `bin/`:**
   ```bash
   mkdir -p bin
   javac -d bin src/domain/*.java src/data/*.java src/ui/*.java
   ```

3. **Run the application:**
   ```bash
   java -cp bin ui.Main
   ```

---

## Authors

- **Daniel Santiago Losada Cogua** — Code: `50667`
- **Juan Sebastian Salinas Ramirez** — Code: `65503`