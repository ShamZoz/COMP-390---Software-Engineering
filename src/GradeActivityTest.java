// Needed imports for database
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;

// Imports for testing. 
// I found out I needed them through geeksForGeeks, so I added 'junit-jupiter-api-5.3.1' 
// and 'junit-platform-console-standalone-6.1.0' to the lib folder.
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class GradeActivityTest {
    
    // Database test method
    @Test
    private String readDatabase(String table) {       // The table being tested if it's there (Arrange)

        // Success or failure message
        String message;

        // The query is to read from a table to see if it exists
        String query = "SELECT * FROM ?";

        // Connect to database
        Database db = new Database("jdbc:sqlite:blackboard.db");

        try {
        db = Database.production();
        DatabaseInitializer.initialize(db);

        // If the database isn't here, the message becomes no
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, e.getMessage(), "Startup Error", JOptionPane.ERROR_MESSAGE);
            message = "no";
        }

        // If we can connect, the table will be read and the message becomes yes (Act)
        try (Connection conn = db.getConnection();) {
            PreparedStatement myStmt = conn.prepareStatement(query);
            myStmt.setString(1, table);
            myStmt.executeUpdate();
            myStmt.close();
            message = "yes";
        
        // If there is an error, the message becomes no
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, e.getMessage(), "Unable to open database", JOptionPane.ERROR_MESSAGE);
            message = "no";
        }


        // Does the message equal yes? 
        return message;
    }


    // Apply the test
    @Test
    void databaseTest(){

        String result1 = readDatabase("students");
        String result2 = readDatabase("courses");
        String result3 = readDatabase("assignments");

        // Does the message equal yes? (Assert)
        assertEquals("yes", result1);
        assertEquals("yes", result2);
        assertEquals("yes", result3);
    }
}
