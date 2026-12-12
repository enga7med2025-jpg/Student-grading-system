import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student extends Person {
    private final List<Enrollment> enrollments;// List to hold the student's enrollments

    public Student(String id, String name, String email, String phone) {// Call the superclass constructor to initialize the Person fields
        super(id, name, email, phone);
        this.enrollments = new ArrayList<>();
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);//return read-only list to prevent external modification
    }

    public void addEnrollment(Enrollment enrollment) {
        if (enrollment != null && !enrollments.contains(enrollment)) {// Check for null and duplicates
            enrollments.add(enrollment);// Add the enrollment to the list if it's valid and not already present
        }
    }

    public void removeEnrollment(String courseCode) {
        enrollments.removeIf(e -> e.getCourse().getCourseCode().equalsIgnoreCase(courseCode));// Remove enrollment by course code, ignoring case
    }

    public List<Course> getEnrolledCourses() {
        List<Course> courses = new ArrayList<>();
        for (Enrollment e : enrollments) {// Iterate through enrollments and collect courses
            courses.add(e.getCourse());
        }
        return courses;
    }

    public double getCourseGrade(String courseCode) {// Get the grade for a specific course
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                return e.getTotalMark();
            }
        }
        throw new IllegalArgumentException("Student " + getId() + " is not enrolled in course " + courseCode);// Throw exception if not enrolled
    }

    public double getTotalGrades() {// Calculate the total grades across all enrollments
        double sum = 0.0;
        for (Enrollment e : enrollments) {
            sum += e.getTotalMark();
        }
        return sum;
    }

    @Override
    public String getRole() {// Return the role of the person, which is "Student" for this class
        return "Student";
    }
}