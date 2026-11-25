package domain;

import java.io.Serializable;

/**
 * Abstract base class representing a person within the event ticketing system.
 * Provides shared identity attributes, state validation, and polymorphic behavior.
 */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;

    /**
     * Constructs a new Person with a validated positive identifier and non-empty name.
     *
     * @param id   Unique positive integer identifier
     * @param name Full name of the person
     * @throws IllegalArgumentException if id is not positive or name is null/blank
     */
    public Person(int id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("Person ID must be greater than zero.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be null or empty.");
        }
        this.id = id;
        this.name = name.trim();
    }

    /**
     * Retrieves the unique identifier of the person.
     *
     * @return The person's integer ID
     */
    public int getId() {
        return id;
    }

    /**
     * Retrieves the full name of the person.
     *
     * @return The person's name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the person's full name after validating it is not null or empty.
     *
     * @param name New full name
     * @throws IllegalArgumentException if name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Person name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    /**
     * Returns a formatted summary of the person's specific role and attributes.
     * Must be overridden by concrete subclasses to support polymorphism.
     *
     * @return Detailed string representation of the person
     */
    public abstract String getDetails();
}