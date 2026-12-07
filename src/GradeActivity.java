import java.awt.*;
import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;
import java.util.List;
import javax.swing.*;


// Main class for the grade activity
public class GradeActivity {
    private double score;
    private final JFrame frame = new JFrame("Mini Blackboard");
    private final List<Course> courses = new ArrayList<>();

    // courseString's purpose is to make sure duplicate courses are not added in enroll method
    private final List<String> courseString = new ArrayList<>();

    private final List<String> students = new ArrayList<>();

    private final Map<String, StudentAccount> studentAccounts = new LinkedHashMap<>();
    private final Map<String, StudentAccount> teacherAccounts = new LinkedHashMap<>();
    private String currentStudent = null;

    private final Map<String, Double> grades = new LinkedHashMap<>();
    public static Database db = new Database("jdbc:sqlite:blackboard.db");


// Inner classes for Course, Test, and Question
    static class Course implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
        String name;
        List<String> enrolled = new ArrayList<>();
        List<Test> tests = new ArrayList<>();
        Course(String name) { this.name = name; }
        public String toString() { return name; }
    }
    static class Test implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
        String name;
        List<Question> questions = new ArrayList<>();
        Test(String name) { this.name = name; }
        public String toString() { return name; }
    }
    static class Question implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
        String prompt, a, b;
        int correct;
        Question(String prompt, String a, String b, int correct) {
            this.prompt = prompt; this.a = a; this.b = b; this.correct = correct;
        }
    }


// Methods for GradeActivity such as setting score, getting score, and determining letter grade
    public GradeActivity() {
        score = 0.0; 

        // Try to start the database
        try {
        db = Database.production();
        DatabaseInitializer.initialize(db);

        // Error catching if unable to load (The message is printed to the user in a window. The database
        // needs this error catching to work)
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, e.getMessage(), "Startup Error", JOptionPane.ERROR_MESSAGE);
        }

        }

        
    public void setScore(double s) { score = s; }
    public double getScore() { return score; }
    public char getGrade() {
        if (score >= 90) return 'A';
        else if (score >= 80) return 'B';
        else if (score >= 70) return 'C';
        else if (score >= 60) return 'D';
        else return 'F';
    }


// GUI methods for creating buttons
    private JButton button(String label, Runnable action) {
        JButton b = new JButton(label) {

            // Cosmetic styling only: keep every original button action.
            @Override
            protected void paintComponent(Graphics g) {
                // Paint rounded cards consistently, including on macOS.
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground();
                if (getModel().isPressed()) base = base.darker();
                else if (getModel().isRollover()) base = base.brighter();
                g2.setPaint(new GradientPaint(
                    0, 0, base, getWidth(), getHeight(), base.darker()
                ));
                g2.fillRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 24, 24);

                // Keep a visible focus outline for keyboard navigation.
                if (isFocusOwner()) {
                    g2.setColor(new Color(25, 30, 55));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(5, 5, getWidth() - 11,
                                     getHeight() - 11, 20, 20);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.addActionListener(e -> action.run());

        // Let the custom background show through the standard button label.
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setFont(new Font("SansSerif", Font.BOLD, 17));
        b.setForeground(new Color(24, 29, 48));
        b.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));
        b.setPreferredSize(new Dimension(280, 104));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public void page(String heading, JButton... buttons) {
        pageWithFooter(heading, null, buttons);
    }

// Page design
    // An optional footer button lets the teacher log out from the bottom center.
    protected  void pageWithFooter(String heading, JButton footerButton, JButton... buttons) {
        // Rainbow palette: dark labels stay readable on the bright cards.
        Color[] rainbow = {
            new Color(255, 139, 157), // Red
            new Color(255, 183, 105), // Orange
            new Color(255, 222, 104), // Yellow
            new Color(120, 222, 170), // Green
            new Color(116, 190, 255), // Blue
            new Color(167, 158, 255), // Indigo
            new Color(221, 155, 251)  // Violet
        };
        Color background = new Color(19, 23, 40);
        Color muted = new Color(177, 187, 212);
        JPanel p = new JPanel(new BorderLayout(0, 24));
        p.setBackground(background);
        p.setBorder(BorderFactory.createEmptyBorder(28, 30, 22, 30));

        // A full rainbow stripe gives every screen the same visual identity.
        JPanel stripe = new JPanel(new GridLayout(1, rainbow.length));
        stripe.setPreferredSize(new Dimension(1, 7));
        for (Color color : rainbow) {
            JPanel segment = new JPanel();
            segment.setBackground(color);
            stripe.add(segment);
        }
        JPanel headings = new JPanel();
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        headings.setOpaque(false);
        headings.setBorder(BorderFactory.createEmptyBorder(20, 0, 4, 0));

        JLabel brand = new JLabel("MINI BLACKBOARD / YOUR LEARNING SPACE");
        brand.setFont(new Font("SansSerif", Font.BOLD, 11));
        brand.setForeground(rainbow[6]);
        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Choose your next step. Make it a bright one.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(muted);
        headings.add(brand);
        headings.add(Box.createVerticalStrut(10));
        headings.add(title);
        headings.add(Box.createVerticalStrut(8));
        headings.add(subtitle);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(stripe, BorderLayout.NORTH);
        header.add(headings, BorderLayout.CENTER);
        p.add(header, BorderLayout.NORTH);

        // Two columns replace the long list; original button order is preserved.
        JPanel cards = new JPanel(new GridLayout(0, 2, 16, 20));
        cards.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBackground(rainbow[i % rainbow.length]);
            // Compact teacher buttons; other dashboards keep their original sizes.
            if (footerButton != null) {
                buttons[i].setPreferredSize(new Dimension(250, 76));
                buttons[i].setFont(new Font("SansSerif", Font.BOLD, 15));
                buttons[i].setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
            }
            cards.add(buttons[i]);
        }
        JPanel cardArea = new JPanel(new BorderLayout());
        cardArea.setOpaque(false);
        cardArea.add(cards, BorderLayout.NORTH);

        // Scrolling keeps actions reachable if the window is made smaller.
        JScrollPane scroll = new JScrollPane(cardArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        JPanel dashboard = new JPanel(new BorderLayout(0, 14));
        dashboard.setOpaque(false);
        JLabel section = new JLabel("YOUR DASHBOARD");
        section.setFont(new Font("SansSerif", Font.BOLD, 11));
        section.setForeground(muted);
        dashboard.add(section, BorderLayout.NORTH);
        dashboard.add(scroll, BorderLayout.CENTER);
        p.add(dashboard, BorderLayout.CENTER);

        JLabel footer = new JLabel("Learn. Create. Achieve. / Mini Blackboard");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.setForeground(muted);
        if (footerButton == null) {
            p.add(footer, BorderLayout.SOUTH);
        } else {
            footerButton.setBackground(rainbow[6]);
            footerButton.setPreferredSize(new Dimension(180, 54));
            footerButton.setFont(new Font("SansSerif", Font.BOLD, 15));
            footerButton.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            JPanel logoutRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            logoutRow.setOpaque(false);
            logoutRow.add(footerButton);
            JPanel bottom = new JPanel(new BorderLayout(0, 12));
            bottom.setOpaque(false);
            bottom.add(logoutRow, BorderLayout.CENTER);
            bottom.add(footer, BorderLayout.SOUTH);
            p.add(bottom, BorderLayout.SOUTH);
        }

        frame.setContentPane(p);
        frame.revalidate();
        frame.repaint();
    }
    


// Prompt the user for a message
    public String ask(String message) {
        String s = JOptionPane.showInputDialog(frame, message);
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

// Prompt the user for choices from a list
    private <T> T choose(String message, List<T> items) {
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Nothing available yet.");
            return null;
        }
        @SuppressWarnings("unchecked")
        T selected = (T) JOptionPane.showInputDialog(frame, message, "Mini Blackboard",
                JOptionPane.QUESTION_MESSAGE, null, items.toArray(), items.get(0));
        return selected;
    }
    private void message(String text) { JOptionPane.showMessageDialog(frame, text); }


// Main GUI methods for the application such as home, teacher, student, and their respective functionalities
    private void home() {
    page("Mini Blackboard",
        button("Teacher Dashboard", this::teacherLogin),
        button("Student Dashboard", this::student),
        button("Help Guide", this::showHelpGuide),
        button("Create Student Account", this::registerStudent),
        button("Create Teacher Account (Approval Required)", this::registerTeacher),
        button("Exit", frame::dispose)
    );
}

// Teacher methods
    private void teacher() {

    if (!teacherAuthenticated) {
        teacherLogin();
        return;
    }


    pageWithFooter("Teacher Dashboard", button("Log Out", this::teacherLogout),
            button("Add Class", this::addClass),
            //button("Add Student", this::addStudent),
            button("Enroll Student", this::enroll),
            button("Create Test", this::createTest),
            button("View Grades", this::viewGrades),
            button("View Class Average", this::viewClassAverage));
    }

private boolean teacherAuthenticated = false;

// Verify the teacher before allowing access
private void teacherLogin() {
    String[] choices = {"Existing Teacher Login", "Registered Teacher Login", "Cancel"};
    int choice = JOptionPane.showOptionDialog(frame, "Choose teacher login method:",
            "Teacher Login", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, choices, choices[0]);
    boolean verified = false;
    if (choice == 0) verified = TeacherLogin.verifyAccess(frame);
    else if (choice == 1) verified = StudentLogin.verifyAccess(frame, teacherAccounts, "Teacher Login") != null;
    if (verified) {
        currentStudent = null;
        teacherAuthenticated = true;
        teacher();
    } else if (choice == 2 || choice == JOptionPane.CLOSED_OPTION) home();
}

// Registration from the welcome screen requires approval from an existing teacher.
private void registerTeacher() {
    message("An existing teacher must approve new teacher accounts.");
    if (TeacherLogin.verifyAccess(frame)) {
        createTeacherAccountApproved();
    }
    home();
}

private void createTeacherAccount() {
    if (!requireTeacher()) return;
    createTeacherAccountApproved();
    teacher();
}

private void createTeacherAccountApproved() {
    String name = ask("New teacher username (unique):");
    if (name == null) return;
    if (teacherAccounts.containsKey(name) || students.contains(name)) {
        message("That username is already in use.");
        return;
    }
    char[] password = StudentLogin.askNewPassword(frame, name);
    if (password == null) return;
    try {
        teacherAccounts.put(name, StudentAccount.create(password));
        saveData();
        message("Teacher account created: " + name);
    } finally { Arrays.fill(password, '\0'); }
}

// This method registers a new student account while saving the student information to the database
protected void registerStudent() {

    // Prompt user for name (If none entered, cancel)
    String name = ask("Choose your student username:");
    if (name == null) { 
        message("Unable to create student account: Nothing was entered for name!");
        home(); 
        return; 
    }

    // Prompt user for email (If none entered, cancel)
    String email = ask("Student email:");
    if (email == null) { 
        message("Unable to create student account: Nothing was entered for email!");
        home(); 
        return; 
    }

    // If the name already exists, we can't add it
    if (students.contains(name) || teacherAccounts.containsKey(name)) {
        message("That username is already in use. Please choose another.");
        home(); return;
    }

    // Create the password
    char[] password = StudentLogin.askNewPassword(frame, name);
    if (password != null) {
        try {

            // Add to the database. Start by creating a query with ?, which serves as a way to insert data
            String query = "INSERT INTO students (student_id, student_name, email) VALUES (NULL,?,?)";

            // Establish a connection
            try (Connection conn = db.getConnection();) {

                // Create PreparedStatement. 
                // A preparedStatement allows for the query to be modified while
                // a regular statement lacks the .setString method
                PreparedStatement myStmt = conn.prepareStatement(query);

                // Set the parameters
                myStmt.setString(1, name);
                myStmt.setString(2, email);

                // Execute update
                // This was erroring for a long time, but it turns out executeQuery doesn't
                // work for updates
                myStmt.executeUpdate();

                // Close the statement
                myStmt.close();


            // Catch the error
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, e.getMessage(), "Unable to update database", JOptionPane.ERROR_MESSAGE);
            }


            // Add the created student information
            students.add(name);
            studentAccounts.put(name, StudentAccount.create(password));
            saveData();
            message("Student account created! You can now log in.");
        } finally { Arrays.fill(password, '\0'); }
    }
    home();
}

// Log out of the teacher dashboard
private void teacherLogout() {
    teacherAuthenticated = false;
    home();
}
private boolean requireTeacher() {
    if (!teacherAuthenticated) {
        message("Access Denied. Teacher login required.");
        home();
        return false;
    }
    return true;
}

///////////////////////////////////
// This method adds the course database
    private void addClass() {
        if (!requireTeacher()) return;
        String name = ask("Class name (e.g. COMP 101):");
        if (name != null) {

            // Insert data into database by turning the user input into an sql command
            // USED SOURCES:
            // https://www.w3schools.com/sql/sql_insert.asp   
            // https://www.geeksforgeeks.org/java/how-to-use-preparedstatement-in-java/ 

            // Create a query with ?. These ? serve as a way to insert data
            String query = "INSERT INTO courses (course_id, course_title) VALUES (NULL,?)";

            // Establish a connection
            try (Connection conn = db.getConnection();) {

                // Create PreparedStatement. 
                // A preparedStatement allows for the query to be modified while
                // a regular statement lacks the .setString method
                PreparedStatement myStmt = conn.prepareStatement(query);

                // Set the parameters
                myStmt.setString(1, name);

                // Execute update
                // This was erroring for a long time, but it turns out executeQuery doesn't
                // work for updates
                myStmt.executeUpdate();

                // Close the statement
                myStmt.close();

                // Print Success
                JOptionPane.showMessageDialog(frame, "Successfully updated data!");
                

            // Catch the error
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, e.getMessage(), "Unable to update database", JOptionPane.ERROR_MESSAGE);
            }

        }

        // Specific error handeling
        else if (name == null){
            message("Unable to add course: Nothing entered for name!");
        }


        teacher();
        

    }

// OLD METHOD (THE NEW ONE IS registerStudent()
/* This method adds a student to the database
    private void addStudent() {
     if (!requireTeacher()) return;

        // Ask the user for the student's name and email
        String name = ask("Student name:");
        String email = ask("Student email:");

        // If there is valid information...
        if (name != null && !students.contains(name) && email != null) {


            // Insert data into database by turning the user input into an sql command
            // USED SOURCES:
            // https://www.w3schools.com/sql/sql_insert.asp   
            // https://www.geeksforgeeks.org/java/how-to-use-preparedstatement-in-java/ 

            // Create a query with ?. These ? serve as a way to insert data
            String query = "INSERT INTO students (student_id, student_name, email) VALUES (NULL,?,?)";

            // Establish a connection
            try (Connection conn = db.getConnection();) {

                // Create PreparedStatement. 
                // A preparedStatement allows for the query to be modified while
                // a regular statement lacks the .setString method
                PreparedStatement myStmt = conn.prepareStatement(query);

                // Set the parameters
                myStmt.setString(1, name);
                myStmt.setString(2, email);

                // Execute update
                // This was erroring for a long time, but it turns out executeQuery doesn't
                // work for updates
                myStmt.executeUpdate();

                // Close the statement
                myStmt.close();

                // Print Success
                JOptionPane.showMessageDialog(frame, "Successfully updated data!");

            // Catch the error
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, e.getMessage(), "Unable to update database", JOptionPane.ERROR_MESSAGE);
            }

        }

        // Error handeling. If unable to add student, say why
        else if (name == null){
            message("Unable to add student: Nothing entered for name!");
        }
        else if (students.contains(name)) {
            message("Unable to add student: Student already exists");
        }
        else if (email == null){
            message("Unable to add student: Nothing entered for email!");
        }

        //teacher();
    }

    */
//////////////////////////////

// Also lets teachers activate older student names loaded from blackboard.dat.
    private void setStudentPassword() {
        if (!requireTeacher()) return;
        String name = choose("Choose student:", students);
        if (name == null) { teacher(); return; }
        char[] password = StudentLogin.askNewPassword(frame, name);
        if (password != null) {
            try {
                studentAccounts.put(name, StudentAccount.create(password));
                saveData();
                message("Password set for " + name);
            } finally {
                Arrays.fill(password, '\0');
            }
        }
        teacher();
    }

// This method enrolls students in classes
    private void enroll() {
     if (!requireTeacher()) return;

        // Fill the arrayLists in GradeActivity with the information from the database so that
        // it can be selected by the user

        // SOURCE: https://stackoverflow.com/questions/54599010/storing-one-column-of-a-database-table-into-an-arraylist
        // Additional Source: https://docs.oracle.com/javase/8/docs/api/java/sql/ResultSet.html

        // Select from the student and courses table
        String query = "SELECT * FROM students";
        String query2 = "SELECT * FROM courses";

        // Connect to database
        try (Connection conn = db.getConnection();) {

            // Apply query with prepared statement
            PreparedStatement myStmt = conn.prepareStatement(query);

            PreparedStatement myStmt2 = conn.prepareStatement(query2);

            // Create a table of the returned data (result set)
            ResultSet myRst = myStmt.executeQuery();

            ResultSet myRst2 = myStmt2.executeQuery();

            // Add students/courses while there are still students/courses to add to the display
            while (myRst.next()){
                // Add to student list each name IF IT ISN'T ALREADY THERE! Otherwise, continue
                if (!students.contains(myRst.getString("student_name"))){
                    students.add(myRst.getString("student_name"));
                }
            }


            while (myRst2.next()) {


                // Get the name of the course, add it to the list
                String courseName = myRst2.getString("course_title");
                System.out.println(courseName);

                // Check if the course list name is already there. If it isn't, add it
                if (!courseString.contains(myRst2.getString("course_title"))){
                    Course c = new Course(courseName);
                    courses.add(c);

                    // Add the course to courseString so it isn't added a second time.
                    courseString.add(courseName);
                }

            }   

        } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, e.getMessage(), "Unable to open database", JOptionPane.ERROR_MESSAGE);
        }


        // The rest of the method and adding the student happens here
        String name = choose("Select student:", students);
        if (name != null) {
            Course c = choose("Select class:", courses);
            if (c != null) {
                if (!c.enrolled.contains(name)) c.enrolled.add(name);
                saveData();
                message(name + " enrolled in " + c.name);
            }
        }

        teacher();
    }

    private void createTest() {
     if (!requireTeacher()) return;
        Course c = choose("Choose class:", courses);
        if (c == null) { teacher(); return; }
        String name = ask("Test name:");
        if (name == null) { teacher(); return; }
        Test test = new Test(name);
        while (true) {
            String prompt = ask("Enter a question (Cancel to finish):");
            if (prompt == null) break;
            String a = ask("Answer A:");
            if (a == null) break;
            String b = ask("Answer B:");
            if (b == null) break;
            String correct = ask("Correct answer (A or B):");
            if (correct == null) break;
            if (!correct.equalsIgnoreCase("A") && !correct.equalsIgnoreCase("B")) {
                message("Please enter A or B. Question not added.");
                continue;
            }
            test.questions.add(new Question(prompt, a, b, correct.equalsIgnoreCase("A") ? 0 : 1));
        }
        if (!test.questions.isEmpty()) {
            c.tests.add(test);

            // Save assignment to database
            String query = "INSERT INTO assignments (assignment_id, assignment_title) VALUES (NULL,?)";
            // Establish a connection
            try (Connection conn = db.getConnection();) {
                PreparedStatement myStmt = conn.prepareStatement(query);
                myStmt.setString(1,name);
                myStmt.executeUpdate();
                myStmt.close();
            // Catch the error
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, e.getMessage(), "Unable to update database", JOptionPane.ERROR_MESSAGE);
            }

            saveData();
            message("Test created with " + test.questions.size() + " questions!");
        } else message("No questions added; test was not saved.");
        teacher();
    }
    private void viewGrades() {
        if (!requireTeacher()) return;  
        if (grades.isEmpty()) { message("No grades yet."); return; }
        StringBuilder sb = new StringBuilder("Grades:\n\n");
        grades.forEach((key, value) -> {
            setScore(value);
            sb.append(key).append(": ").append(String.format("%.1f", value))
              .append("% (").append(getGrade()).append(")\n");
        });
        JTextArea area = new JTextArea(sb.toString(), 15, 40);
        area.setEditable(false);
        JOptionPane.showMessageDialog(frame, new JScrollPane(area), "Gradebook", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewClassAverage() {
        if (!requireTeacher()) return;
        if (courses.isEmpty()) {
            message("No classes available yet.");
            return;
        }

        JComboBox<Course> classDropdown = new JComboBox<>(courses.toArray(new Course[0]));
        JLabel averageLabel = new JLabel("", SwingConstants.CENTER);
        averageLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        ClassAveragePieChart chart = new ClassAveragePieChart();

        // Recalculate and redraw whenever the professor selects another class.
        Runnable updateAverage = () -> {
            Course selected = (Course) classDropdown.getSelectedItem();
            if (selected == null) return;
            double average = calculateClassAverage(selected);
            averageLabel.setText(average < 0 ? "No grades yet for this class."
                    : String.format("Class average: %.1f%%", average));
            chart.setAverage(average);
        };
        classDropdown.addActionListener(e -> updateAverage.run());
        updateAverage.run();

        JPanel selection = new JPanel(new BorderLayout(10, 0));
        selection.add(new JLabel("Select class:"), BorderLayout.WEST);
        selection.add(classDropdown, BorderLayout.CENTER);
        JPanel heading = new JPanel(new BorderLayout(0, 14));
        heading.add(selection, BorderLayout.NORTH);
        heading.add(averageLabel, BorderLayout.CENTER);

        JLabel averageLegend = new JLabel("Average score");
        averageLegend.setForeground(ClassAveragePieChart.SCORE_COLOR.darker());
        JLabel remainingLegend = new JLabel("Remaining to 100%");
        remainingLegend.setForeground(ClassAveragePieChart.REMAINING_COLOR.darker());
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        legend.add(averageLegend);
        legend.add(remainingLegend);
        JPanel notes = new JPanel(new BorderLayout(0, 10));
        notes.add(legend, BorderLayout.NORTH);
        notes.add(new JLabel("Based on submitted tests; missing tests are excluded.",
                SwingConstants.CENTER), BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(heading, BorderLayout.NORTH);
        content.add(chart, BorderLayout.CENTER);
        content.add(notes, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(frame, content, "View Class Average",
                JOptionPane.PLAIN_MESSAGE);
    }

    // Java2D draws the pie chart, so no extra chart libraries are needed.
    private static class ClassAveragePieChart extends JPanel {
        private static final Color SCORE_COLOR = new Color(50, 155, 105);
        private static final Color REMAINING_COLOR = new Color(150, 161, 185);
        private double average = -1.0;

        ClassAveragePieChart() {
            setPreferredSize(new Dimension(420, 280));
        }

        void setAverage(double value) {
            average = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int diameter = Math.max(0, Math.min(getWidth(), getHeight()) - 24);
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;
                g2.setColor(REMAINING_COLOR);
                g2.fillOval(x, y, diameter, diameter);
                if (average >= 0) {
                    g2.setColor(SCORE_COLOR);
                    g2.fill(new java.awt.geom.Arc2D.Double(x, y, diameter, diameter,
                            90, -Math.max(0, Math.min(100, average)) * 3.6,
                            java.awt.geom.Arc2D.PIE));
                } else {
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                    String text = "No grades yet";
                    FontMetrics metrics = g2.getFontMetrics();
                    g2.drawString(text, (getWidth() - metrics.stringWidth(text)) / 2,
                            (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    // Read existing saved grades without changing scores or how tests are stored.
    private double calculateClassAverage(Course course) {
        double total = 0.0;
        int count = 0;
        Set<String> countedKeys = new HashSet<>();
        for (String student : course.enrolled) {
            for (Test test : course.tests) {
                String key = student + " | " + course.name + " | " + test.name;
                Double grade = grades.get(key);
                // Each saved submission counts once, even if test names repeat.
                if (grade != null && countedKeys.add(key)) {
                    total += grade;
                    count++;
                }
            }
        }
        // A negative result means no submissions; a real 0% is still a grade.
        return count == 0 ? -1.0 : total / count;
    }


    private void student() {
        String name = StudentLogin.verifyAccess(frame, studentAccounts);
        //String name = choose("Select your student name:", students);
        if (name == null) { home(); return; }
        currentStudent = name;
        studentDashboard(name);
    }

    // Help guide method
    protected void showHelpGuide() { message("Help guide is not available."); }

    protected boolean checkStudentPassword(String name) { return true; }

    private boolean requireStudent(String name) {
        if (currentStudent == null || !currentStudent.equals(name)) {
            message("Student login required.");
            home();
            return false;
        }
        return true;
    }

    private void studentLogout() {
        currentStudent = null;
        home();
    }

    private void studentDashboard(String name) {
        page("Student: " + name,
                button("View My Classes", () -> viewClasses(name)),
                button("Take Test", () -> selectTest(name)),
                button("My Grades", () -> myGrades(name)),
                button("What's My Average?", () -> compareGradeAverage(name)),
                button("Back", this::home));
    }

    private void compareGradeAverage(String name) {
    Course course = choose("Choose your class:", enrolledCourses(name));
    if (course == null) return;

    double total = 0.0;
    Set<String> countedKeys = new HashSet<>();

    for (Test test : course.tests) {
        String key = name + " | " + course.name + " | " + test.name;
        Double grade = grades.get(key);

        if (grade != null && countedKeys.add(key)) {
            total += grade;
        }
    }

    String myAverage = countedKeys.isEmpty()
            ? "No submitted grades yet"
            : String.format("%.1f%%", total / countedKeys.size());

    double classAverage = calculateClassAverage(course);
    String classResult = classAverage < 0
            ? "No grades yet"
            : String.format("%.1f%%", classAverage);

    ClassAveragePieChart chart = new ClassAveragePieChart();
    chart.setAverage(classAverage);

    JPanel labels = new JPanel(new GridLayout(0, 1, 0, 4));
    labels.add(new JLabel("Your average: " + myAverage, SwingConstants.CENTER));
    labels.add(new JLabel("Class average: " + classResult, SwingConstants.CENTER));

    JPanel content = new JPanel(new BorderLayout(0, 10));
    content.add(labels, BorderLayout.NORTH);
    content.add(chart, BorderLayout.CENTER);

    if (classAverage >= 0) {
        content.add(new JLabel("Green = class average. Gray = rest out of 100%.",
                SwingConstants.CENTER), BorderLayout.SOUTH);
    }

    JOptionPane.showMessageDialog(frame, content, course.name + " Grade Comparison",
            JOptionPane.PLAIN_MESSAGE);
}
    private List<Course> enrolledCourses(String name) {
        List<Course> result = new ArrayList<>();
        for (Course c : courses) if (c.enrolled.contains(name)) result.add(c);
        return result;
    }
    private void viewClasses(String name) {
        List<Course> list = enrolledCourses(name);
        if (list.isEmpty()) message("You are not enrolled in any classes.");
        else {
            StringBuilder sb = new StringBuilder("Your classes:\n");
            for (Course c : list) sb.append("- ").append(c.name).append("\n");
            message(sb.toString());
        }
        studentDashboard(name);
    }
    private void selectTest(String name) {
        Course c = choose("Choose your class:", enrolledCourses(name));
        if (c == null) { studentDashboard(name); return; }
        Test t = choose("Choose a test:", c.tests);
        if (t == null) { studentDashboard(name); return; }
        takeTest(name, c, t);
    }
    private void takeTest(String student, Course course, Test test) {
        String key = student + " | " + course.name + " | " + test.name;
        if (grades.containsKey(key)) {
            message("You have already submitted this test.");
            studentDashboard(student);
            return;
        }
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        List<ButtonGroup> groups = new ArrayList<>();
        List<JRadioButton> correctButtons = new ArrayList<>();
        int number = 1;
        for (Question q : test.questions) {
            panel.add(new JLabel(number++ + ". " + q.prompt));
            JRadioButton a = new JRadioButton("A. " + q.a);
            JRadioButton b = new JRadioButton("B. " + q.b);
            ButtonGroup group = new ButtonGroup();
            group.add(a); group.add(b);
            groups.add(group);
            correctButtons.add(q.correct == 0 ? a : b);
            panel.add(a); panel.add(b);
            panel.add(Box.createVerticalStrut(10));
        }
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setPreferredSize(new Dimension(460, 320));
        while (true) {
            int result = JOptionPane.showConfirmDialog(frame, scroll, test.name,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) break;
            boolean incomplete = false;
            for (ButtonGroup g : groups) if (g.getSelection() == null) incomplete = true;
            if (incomplete) { message("Please answer all questions."); continue; }
            int correct = 0;
            for (JRadioButton b : correctButtons) if (b.isSelected()) correct++;
            setScore(100.0 * correct / test.questions.size());
            grades.put(key, getScore());
            saveData();
            message("Exam submitted!\nCorrect: " + correct + "/" + test.questions.size()
                    + "\nScore: " + String.format("%.1f", getScore()) + "%\nGrade: " + getGrade());
            break;
        }
        studentDashboard(student);
    }
    private void myGrades(String name) {
        StringBuilder sb = new StringBuilder("Your grades:\n\n");
        boolean found = false;
        for (Map.Entry<String, Double> entry : grades.entrySet()) {
            if (entry.getKey().startsWith(name + " | ")) {
                found = true;
                setScore(entry.getValue());
                sb.append(entry.getKey().substring(name.length() + 3)).append(": ")
                  .append(String.format("%.1f", getScore())).append("% (")
                  .append(getGrade()).append(")\n");
            }
        }
        message(found ? sb.toString() : "No grades yet.");
        studentDashboard(name);
    }
    public void showExam() {
        frame.setSize(520, 460);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        loadData();

        home();
        frame.setVisible(true);
    }



    // Mini Blackboard Data to keep and store all information
    private static final String DATA_FILE = "blackboard.dat";

    // Save all application data
    private void saveData() {
        MiniBlackboardData data =
             new MiniBlackboardData(courses, students, courseString, grades, studentAccounts, teacherAccounts);

        try (ObjectOutputStream out =
                new ObjectOutputStream(
                    new FileOutputStream(DATA_FILE))) {

            out.writeObject(data);
            System.out.println("Data saved successfully.");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                frame, "Error saving data: " + e.getMessage()
            );
        }
    }

    // Load previously saved data
    private void loadData() {
        File file = new File(DATA_FILE);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in =
                new ObjectInputStream(
                    new FileInputStream(file))) {

            MiniBlackboardData data =
                (MiniBlackboardData) in.readObject();

            courses.clear();
            courses.addAll(data.courses);

            students.clear();
            students.addAll(data.students);

            courseString.clear();
            if (data.courseString != null) {
                courseString.addAll(data.courseString);
            }

            grades.clear();
            grades.putAll(data.grades);

            studentAccounts.clear();
            if (data.studentAccounts != null) {
                studentAccounts.putAll(data.studentAccounts);
            }
            teacherAccounts.clear();
            if (data.teacherAccounts != null) teacherAccounts.putAll(data.teacherAccounts);

            System.out.println("Data loaded successfully.");

        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(
                frame, "Error loading data: " + e.getMessage()
            );
        }
    }

    // Run the program
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GradeActivity().showExam());

    }
    protected JFrame getFrame() { return frame; }
    protected List<String> getStudents() { return students; }
    protected List<Course> getCourses() { return courses; }
    protected Map<String, Double> getGrades() { return grades; }
}
