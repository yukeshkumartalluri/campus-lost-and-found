package lostfound.model;

import lostfound.interfaces.Manageable;

/**
 * Campus staff (e.g. Security Office) who verify claims.
 * Inherits from User AND implements Manageable.
 */
public class Admin extends User implements Manageable {

    private String designation;

    public Admin(String id, String name, String email, String passwordHash,
                 String phone, String designation) {
        super(id, name, email, passwordHash, phone);
        this.designation = designation;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Dashboard - " + getName() + " (" + designation + ")";
    }

    @Override
    public String getExtraInfo() {
        return designation;
    }

    @Override
    public boolean canVerifyClaims() {
        return true;
    }

    @Override
    public boolean canDeleteItems() {
        return true;
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
}
