import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student extends Person {
    private final List<Enrollment> enrollments;

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.enrollments = new ArrayList<>();
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    public void addEnrollment(Enrollment enrollment) {
        if (enrollment != null && !enrollments.contains(enrollment)) {
            enrollments.add(enrollment);
        }
    }

    public void removeEnrollment(String courseCode) {
        enrollments.removeIf(e -> e.getCourse().getCourseCode().equalsIgnoreCase(courseCode));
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
            if (e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                return e.getTotalMark();
            }
        }
        throw new IllegalArgumentException("Student " + getId() + " is not enrolled in course " + courseCode);
    }

    public double getTotalGrades() {
        double sum = 0.0;
        for (Enrollment e : enrollments) {
            sum += e.getTotalMark();
        }
        return sum;
    }

    @Override
    public String getRole() {
        return "Student";
    }
}