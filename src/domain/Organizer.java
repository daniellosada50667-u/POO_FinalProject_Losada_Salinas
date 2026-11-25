package domain;

/**
 * Represents internal staff authorized to operate the event ticketing system.
 * Inherits shared identity fields from Person and manages role-based authentication.
 */
public class Organizer extends Person {
    private static final long serialVersionUID = 1L;

    private String role;
    private String pass;

    /**
     * Constructs a new Organizer with validated operational role and password.
     *
     * @param id   Unique positive staff identifier
     * @param name Full name of the organizer
     * @param role Operational role (e.g., Administrator, BoxOffice)
     * @param pass Access password (must be at least 4 characters)
     * @throws IllegalArgumentException if role is blank or password is too short
     */
    public Organizer(int id, String name, String role, String pass) {
        super(id, name);
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Organizer role cannot be null or empty.");
        }
        if (pass == null || pass.trim().length() < 4) {
            throw new IllegalArgumentException("Password must contain at least 4 characters.");
        }
        this.role = role.trim();
        this.pass = pass;
    }

    /**
     * Retrieves the organizer's operational role.
     *
     * @return Role title string
     */
    public String getRole() {
        return role;
    }

    /**
     * Updates the organizer's operational role after validating it is not blank.
     *
     * @param role New operational role
     * @throws IllegalArgumentException if role is null or empty
     */
    public void setRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Organizer role cannot be null or empty.");
        }
        this.role = role.trim();
    }

    /**
     * Updates the organizer's access password if the current password matches.
     *
     * @param currentPass Current password for verification
     * @param newPass     New password (minimum 4 characters)
     * @return true if password was updated, false if verification failed
     */
    public boolean changePassword(String currentPass, String newPass) {
        if (!authenticate(currentPass)) {
            return false;
        }
        if (newPass == null || newPass.trim().length() < 4) {
            throw new IllegalArgumentException("New password must contain at least 4 characters.");
        }
        this.pass = newPass;
        return true;
    }

    /**
     * Verifies whether the provided password matches the organizer's stored credentials.
     *
     * @param inputPass Password entered by the operator
     * @return true if credentials match, false otherwise
     */
    public boolean authenticate(String inputPass) {
        return this.pass != null && this.pass.equals(inputPass);
    }

    /**
     * Returns formatted organizer details overriding the base Person behavior.
     *
     * @return String with organizer ID, name, and operational role
     */
    @Override
    public String getDetails() {
        return "Organizer [ID: " + getId() + ", Name: " + getName() + ", Role: " + role + "]";
    }
}