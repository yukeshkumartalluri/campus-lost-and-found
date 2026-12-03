package lostfound.model;

import lostfound.interfaces.Identifiable;

/**
 * Abstract parent of Student and Admin.
 * Demonstrates abstraction, encapsulation and polymorphism
 * (getRole() / getDashboardTitle() behave differently in each subclass).
 */
public abstract class User implements Identifiable {

    private final String id;
    private String name;
    private String email;
    private String passwordHash;   // never store plain-text passwords
    private String phone;

    protected User(String id, String name, String email, String passwordHash, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phone = phone;
    }

    /** "STUDENT" or "ADMIN" - stored in the database role column. */
    public abstract String getRole();

    /** Title shown at the top of this user's dashboard. */
    public abstract String getDashboardTitle();

    /** Extra role-specific detail (roll number or designation). */
    public abstract String getExtraInfo();

    @Override
    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}
