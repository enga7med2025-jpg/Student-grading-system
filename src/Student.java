import java.util.ArrayList;
import java.util.List;

public class Student extends Person {

    private List<Enrollment> enrollments;

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.enrollments = new ArrayList<>();
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
    }

    public void removeEnrollment(String courseCode) {
        for (int i = 0; i < enrollments.size(); i++) {
            if (enrollments.get(i).getCourse().getCourseCode().equals(courseCode)) {
                enrollments.remove(i);
                break;
            }
        }
    }

    public List<Course> getEnrolledCourses() {
        List<Course> courses = new ArrayList<>();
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
        return 0.0;
    }

    public double getTotalGrades() {
        double total = 0.0;
        for (Enrollment e : enrollments) {
            total += e.getTotalMark();
        }
        return total;
    }

    @Override
    public String getRole() {
        return "Student";
    }
}