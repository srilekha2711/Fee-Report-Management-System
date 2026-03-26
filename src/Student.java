public class Student {
    int rollNo;
    String name;
    String email;
    String course;
    String address;
    String city;
    String state;
    String contactNo;

    public Student(int rollNo, String name, String email, String course, String address, String city, String state, String contactNo) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.course = course;
        this.address = address;
        this.city = city;
        this.state = state;
        this.contactNo = contactNo;
    }

    @Override
    public String toString() {
        return "Roll No: " + rollNo + " | Name: " + name + " | Course: " + course + " | Contact: " + contactNo;
    }
}