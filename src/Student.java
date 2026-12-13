import java.util.ArrayList;
import java.util.List;

public class Student extends Person {
    private ArrayList<Enrollment> enrollments = new ArrayList<>();

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    public ArrayList<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
    }

    public void removeEnrollment(String courseCode) {
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equals(courseCode)) {
                enrollments.remove(e);
                break;
            }
        }
    }

    public ArrayList<Course> getEnrolledCourses() {
        ArrayList<Course> courses = new ArrayList<>();
        for (Enrollment e : enrollments) {
            courses.add(e.getCourse());
        }
        return courses;
    }

    public double getCourseGrade(String courseCode) {
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equals(courseCode)) {
                return e.getTotalMark();
            }
        }
        return 0;
    }

    public double getTotalGrades() {
        double total = 0;
        for (Enrollment e : enrollments) {
            total += e.getTotalMark();
        }
        return total;
    }
    
    public String getRole() {
        return "Student";
    }
}

