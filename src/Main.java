import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Fee Report System ---");
            System.out.println("1. Admin Login");
            System.out.println("2. Accountant Login");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            
            switch (choice) {
                case 1: adminLogin(); break;
                case 2: accountantLogin(); break;
                case 3: System.exit(0);
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void adminLogin() {
        sc.nextLine(); // consume newline
        System.out.print("Enter Admin username: ");
        String user = sc.nextLine();
        System.out.print("Enter Admin password: ");
        String pass = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM admin WHERE username=? AND password=?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Admin Login Successful!");
                adminMenu();
            } else {
                System.out.println("Invalid Admin credentials!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void adminMenu() {
        while (true) {
            System.out.println("\n--- Admin Section ---");
            System.out.println("1. Add Accountant");
            System.out.println("2. View Accountants");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            
            switch (choice) {
                case 1: addAccountant(); break;
                case 2: viewAccountants(); break;
                case 3: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void addAccountant() {
        sc.nextLine();
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter email: ");
        String email = sc.nextLine();
        System.out.print("Enter contact no: ");
        String contact = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("INSERT INTO accountant (name, email, contactNo, password) VALUES (?, ?, ?, ?)");
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, contact);
            ps.setString(4, password);
            ps.executeUpdate();
            System.out.println("Accountant Added Successfully!");
        } catch (Exception e) {
            System.out.println("Error adding accountant: " + e.getMessage());
        }
    }

    static void viewAccountants() {
        System.out.println("\n--- Accountant List ---");
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM accountant");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("accountantId") + 
                                   " | Name: " + rs.getString("name") + 
                                   " | Email: " + rs.getString("email") + 
                                   " | Contact: " + rs.getString("contactNo"));
            }
        } catch (Exception e) {
            System.out.println("Error viewing accountants: " + e.getMessage());
        }
    }

    static void accountantLogin() {
        sc.nextLine();
        System.out.print("Enter Accountant email: ");
        String email = sc.nextLine();
        System.out.print("Enter password: ");
        String pass = sc.nextLine();

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM accountant WHERE email=? AND password=?");
            ps.setString(1, email);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Accountant Login Successful!");
                accountantMenu();
            } else {
                System.out.println("Invalid Accountant credentials!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void accountantMenu() {
        while (true) {
            System.out.println("\n--- Accountant Section ---");
            System.out.println("1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Edit Student Payment");
            System.out.println("4. View Due Fee Students");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            
            switch (choice) {
                case 1: addStudent(); break;
                case 2: viewStudents(); break;
                case 3: editStudent(); break;
                case 4: dueStudents(); break;
                case 5: return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void addStudent() {
        sc.nextLine();
        System.out.print("Name: "); String name = sc.nextLine();
        System.out.print("Email: "); String email = sc.nextLine();
        System.out.print("Course: "); String course = sc.nextLine();
        System.out.print("Address: "); String address = sc.nextLine();
        System.out.print("City: "); String city = sc.nextLine();
        System.out.print("State: "); String state = sc.nextLine();
        System.out.print("Contact No: "); String contactNo = sc.nextLine();
        
        System.out.print("Total Fee: "); double totalFee = sc.nextDouble();
        System.out.print("Amount Paid: "); double paidAmount = sc.nextDouble();
        
        Fee feeObj = new Fee(totalFee, paidAmount, 0);
        feeObj.calculateDue(); 

        try (Connection con = DBConnection.getConnection()) {
            // 1. Insert Student and get the generated Roll No
            PreparedStatement psStudent = con.prepareStatement(
                "INSERT INTO student (name, email, course, address, city, state, contactNo) VALUES (?, ?, ?, ?, ?, ?, ?)", 
                Statement.RETURN_GENERATED_KEYS);
            
            psStudent.setString(1, name);
            psStudent.setString(2, email);
            psStudent.setString(3, course);
            psStudent.setString(4, address);
            psStudent.setString(5, city);
            psStudent.setString(6, state);
            psStudent.setString(7, contactNo);
            psStudent.executeUpdate();
            
            ResultSet rs = psStudent.getGeneratedKeys();
            if (rs.next()) {
                int rollNo = rs.getInt(1);
                
                // 2. Insert Fee record linked to that Roll No
                PreparedStatement psFee = con.prepareStatement("INSERT INTO fee (rollNo, totalFee, paidAmount, dueAmount) VALUES (?, ?, ?, ?)");
                psFee.setInt(1, rollNo);
                psFee.setDouble(2, feeObj.totalFee);
                psFee.setDouble(3, feeObj.paidAmount);
                psFee.setDouble(4, feeObj.dueAmount);
                psFee.executeUpdate();
                
                //System.out.println("Student and Fee Added Successfully!");
                System.out.println("Student and Fee Added Successfully! The assigned Roll Number is: " + rollNo);
            }
        } catch (Exception e) {
            System.out.println("Error adding student: " + e.getMessage());
        }
    }

    static void viewStudents() {
        System.out.println("\n--- Student List ---");
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT s.rollNo, s.name, s.course, f.totalFee, f.paidAmount, f.dueAmount " +
                "FROM student s JOIN fee f ON s.rollNo = f.rollNo");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println("RollNo: " + rs.getInt("rollNo") + 
                                   " | Name: " + rs.getString("name") + 
                                   " | Course: " + rs.getString("course") +
                                   " | Total: " + rs.getDouble("totalFee") +
                                   " | Paid: " + rs.getDouble("paidAmount") +
                                   " | Due: " + rs.getDouble("dueAmount"));
            }
        } catch (Exception e) {
            System.out.println("Error viewing students: " + e.getMessage());
        }
    }

    static void editStudent() {
        System.out.print("Enter Student Roll No to update payment: ");
        int rollNo = sc.nextInt();
        System.out.print("Enter new additional amount paid: ");
        double newPayment = sc.nextDouble();

        try (Connection con = DBConnection.getConnection()) {
            // First, get the current fee details
            PreparedStatement ps = con.prepareStatement("SELECT * FROM fee WHERE rollNo = ?");
            ps.setInt(1, rollNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double total = rs.getDouble("totalFee");
                double currentPaid = rs.getDouble("paidAmount");
                
                double updatedPaid = currentPaid + newPayment;
                double newDue = total - updatedPaid;

                // Update the database
                PreparedStatement psUpdate = con.prepareStatement("UPDATE fee SET paidAmount=?, dueAmount=? WHERE rollNo=?");
                psUpdate.setDouble(1, updatedPaid);
                psUpdate.setDouble(2, newDue);
                psUpdate.setInt(3, rollNo);
                psUpdate.executeUpdate();

                System.out.println("Payment Updated Successfully! New Due: " + newDue);
            } else {
                System.out.println("Student Roll No not found.");
            }
        } catch (Exception e) {
            System.out.println("Error updating payment: " + e.getMessage());
        }
    }

    static void dueStudents() {
        System.out.println("\n--- Students With Due Fee ---");
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT s.rollNo, s.name, s.contactNo, f.dueAmount " +
                "FROM student s JOIN fee f ON s.rollNo = f.rollNo WHERE f.dueAmount > 0");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println("RollNo: " + rs.getInt("rollNo") + 
                                   " | Name: " + rs.getString("name") + 
                                   " | Contact: " + rs.getString("contactNo") +
                                   " | Due Amount: " + rs.getDouble("dueAmount"));
            }
        } catch (Exception e) {
            System.out.println("Error viewing due students: " + e.getMessage());
        }
    }
}