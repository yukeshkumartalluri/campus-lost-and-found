package lostfound.model;

/** A student who reports lost/found items and claims items. */
public class Student extends User {

    private String rollNumber;

    public Student(String id, String name, String email, String passwordHash,
                   String phone, String rollNumber) {
        super(id, name, email, passwordHash, phone);
        this.rollNumber = rollNumber;
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }

    @Override
    public String getDashboardTitle() {
        return "Student Dashboard - " + getName();
    }

    @Override
    public String getExtraInfo() {
        return rollNumber;
    }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
}
