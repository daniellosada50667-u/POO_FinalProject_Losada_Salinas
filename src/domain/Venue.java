package domain;

import java.io.Serializable;

/**
 * Represents a physical stage or venue where events are hosted.
 */
public class Venue implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private int maxCapacity;
    private boolean active;

    /**
     * Constructs a new active Venue with validated parameters.
     *
     * @param id          Unique venue identifier
     * @param name        Venue name
     * @param maxCapacity Maximum allowed audience capacity (must be positive)
     */
    public Venue(int id, String name, int maxCapacity) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Venue name cannot be empty.");
        }
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Maximum capacity must be greater than zero.");
        }
        this.id = id;
        this.name = name.trim();
        this.maxCapacity = maxCapacity;
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Venue name cannot be empty.");
        }
        this.name = name.trim();
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Maximum capacity must be greater than zero.");
        }
        this.maxCapacity = maxCapacity;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Deactivates the venue instead of deleting it when historical events exist.
     */
    public void deactivate() {
        this.active = false;
    }

    @Override
    public String toString() {
        String status = active ? "ACTIVE" : "INACTIVE";
        return "Venue [ID: " + id + ", Name: " + name
                + ", Max Capacity: " + maxCapacity + ", Status: " + status + "]";
    }
}