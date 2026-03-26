public class Accountant {
    int accountantId;
    String name;
    String email;
    String contactNo;
    String password;

    public Accountant(int accountantId, String name, String email, String contactNo, String password) {
        this.accountantId = accountantId;
        this.name = name;
        this.email = email;
        this.contactNo = contactNo;
        this.password = password;
    }

    @Override
    public String toString() {
        return "ID: " + accountantId + " | Name: " + name + " | Email: " + email + " | Contact: " + contactNo;
    }
}