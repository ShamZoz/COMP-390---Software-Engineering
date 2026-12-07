import java.io.Serializable;
import java.util.*;

public class MiniBlackboardData implements Serializable {
    private static final long serialVersionUID = 1L;
    List<GradeActivity.Course> courses;
    List<String> students;
    List<String> courseString;
    Map<String, Double> grades;
    Map<String, StudentAccount> studentAccounts;
    Map<String, StudentAccount> teacherAccounts;

    public MiniBlackboardData(List<GradeActivity.Course> courses,
                              List<String> students,
                              List<String> courseString,
                              Map<String, Double> grades,
                              Map<String, StudentAccount> studentAccounts,
                              Map<String, StudentAccount> teacherAccounts) {
        this.courses = new ArrayList<>(courses);
        this.students = new ArrayList<>(students);
        this.courseString = new ArrayList<>(courseString);
        this.grades = new LinkedHashMap<>(grades);
        this.studentAccounts = new LinkedHashMap<>(studentAccounts);
        this.teacherAccounts = new LinkedHashMap<>(teacherAccounts);
    }
}