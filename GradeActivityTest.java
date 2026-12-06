import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;

public class GradeActivityTest {

    //GradeActivity Tests 

    @Test
    public void testGetGradeAllBranches() {
        GradeActivity gradeActivity = new GradeActivity();

        gradeActivity.setScore(90);
        assertEquals('A', gradeActivity.getGrade());

        gradeActivity.setScore(85);
        assertEquals('B', gradeActivity.getGrade());

        gradeActivity.setScore(75);
        assertEquals('C', gradeActivity.getGrade());

        gradeActivity.setScore(60);
        assertEquals('D', gradeActivity.getGrade());

        gradeActivity.setScore(59);
        assertEquals('F', gradeActivity.getGrade());
    }

    @Test
    public void testSetAndGetScore() {
        GradeActivity gradeActivity = new GradeActivity();
        gradeActivity.setScore(92.5);
        assertEquals(92.5, gradeActivity.getScore());
    }

    @Test
    public void testCourseAndQuestionModels() {
        GradeActivity.Course course = new GradeActivity.Course("CS 101");
        assertEquals("CS 101", course.toString());

        GradeActivity.Test quiz = new GradeActivity.Test("Midterm");
        assertEquals("Midterm", quiz.toString());

        GradeActivity.Question question = new GradeActivity.Question("Java is OOP?", "True", "False", 0);
        assertEquals(0, question.correct);
    }

    // PasswordSecurity Tests

    @Test
    public void testGenerateSaltIsRandomAndCorrectSize() {
        byte[] salt1 = PasswordSecurity.generateSalt();
        byte[] salt2 = PasswordSecurity.generateSalt();

        assertEquals(16, salt1.length, "Salt should be 16 bytes");
        assertFalse(Arrays.equals(salt1, salt2), "Two generated salts should not be identical");
    }

    @Test
    public void testHashPasswordProduces256BitHash() {
        byte[] salt = PasswordSecurity.generateSalt();
        char[] password = "SecurePassword123!".toCharArray();

        byte[] hash = PasswordSecurity.hashPassword(password, salt);

        assertNotNull(hash);
        assertEquals(32, hash.length, "256-bit key should be 32 bytes");
    }

    @Test
    public void testVerifyPasswordValidAndInvalid() {
        byte[] salt = PasswordSecurity.generateSalt();
        byte[] storedHash = PasswordSecurity.hashPassword("CorrectPass1!".toCharArray(), salt);

        assertTrue(PasswordSecurity.verifyPassword("CorrectPass1!".toCharArray(), salt, storedHash));
        assertFalse(PasswordSecurity.verifyPassword("WrongPass1!".toCharArray(), salt, storedHash));
    }

    // Database test
    @Test
    public void databaseTest(){

        String result1 = readDatabase("students");

        // Does the message equal yes? (Assert)
        assertEquals("yes", result1);
    }

    // Database test method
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
}