import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        Connection con = null;
        try {
            // 1. This explicitly hunts for the Driver inside the JAR file
            Class.forName("com.mysql.cj.jdbc.Driver"); 
            
            // 2. Make the connection (Leave password blank "" if your root has no password)
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/feems_db", "root", "root");
            
        } catch (ClassNotFoundException e) {
            System.out.println("CRITICAL ERROR: The MySQL JAR file is still not attached to the project Libraries!");
        } catch (Exception e) {
            System.out.println("Database Connection Error: " + e.getMessage());
        }
        return con;
    }
}