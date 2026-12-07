// This file creates the database that the system uses
// The code was modified from the example presented in the FindMyStudyPartner_Prototype1 app

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void initialize(Database database) throws SQLException {
        try (Connection conn = database.getConnection(); Statement st = conn.createStatement()) {

            // Create a student table
            st.execute("""
                CREATE TABLE IF NOT EXISTS students (
                    student_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE
                )
            """);

            // Create a course table
            st.execute("""
                CREATE TABLE IF NOT EXISTS courses (
                    course_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    course_title TEXT NOT NULL UNIQUE
                )
            """);

            // Create an assignment table
            st.execute("""
                CREATE TABLE IF NOT EXISTS assignments (
                    assignment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    assignment_title TEXT NOT NULL UNIQUE
                )
            """);

            // Fill example data into student table
            st.execute("""
                INSERT OR IGNORE INTO students(student_id, student_name, email) VALUES
                (1,'Cool Kid','coolkid@bridgew.edu'),
                (2, 'Joe Cool', 'joecool@msn.com')
            """);


            // Fill example data into course table
            st.execute("""
                INSERT OR IGNORE INTO courses(course_id, course_title) VALUES
                (1, 'Java or something')
            """);

            // Fill example data into assignment table
            st.execute("""
                INSERT OR IGNORE INTO assignments(assignment_id, assignment_title) VALUES
                ('1','Unit 3.14159265 Exam')
            """);

        }
    }
}
