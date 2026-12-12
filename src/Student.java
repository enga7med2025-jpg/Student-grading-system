import java.util.ArrayList;
import java.util.List;

public class Student extends Person {
    private final List<Enrollment> enrollments;

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.enrollments = new ArrayList<>();
    }

    public List<Enrollment> getEnrollments() {
        // TODO: Return a read-only or copy list of the student's enrollments
        return new ArrayList<>();
    }

    public void addEnrollment(Enrollment enrollment) {
        // TODO: Check that enrollment is not null and not already present, then add it to enrollments
    }

    public void removeEnrollment(String courseCode) {
        // TODO: Remove the enrollment matching courseCode (ignoring case) from enrollments
    }

    public List<Course> getEnrolledCourses() {
        // TODO: Iterate through enrollments, collect each Course into a list, and return it
        return new ArrayList<>();
    }

    public double getCourseGrade(String courseCode) {
        // TODO: Search enrollments for matching courseCode and return its total mark; throw IllegalArgumentException if not enrolled
        return 0.0;
    }

    public double getTotalGrades() {
        // TODO: Calculate and return the sum of total marks across all enrollments
        return 0.0;
    }

    @Override
    public String getRole() {
        // TODO: Return the role name ("Student")
        return "";
    }
}