import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student extends Person {
    private List<Enrollment> enrollments = new ArrayList<>();

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    public void addEnrollment(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null");
        }
        
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equalsIgnoreCase(enrollment.getCourse().getCourseCode())) {
                throw new IllegalArgumentException("Course already enrolled");
            }
        }
        
        enrollments.add(enrollment);
    }

    public void removeEnrollment(String courseCode) {
        if (courseCode == null) {
            return;
        }
        
        for (int i = 0; i < enrollments.size(); i++) {
            Enrollment e = enrollments.get(i);
            if (e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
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
        if (courseCode == null) {
            throw new IllegalArgumentException("Course code cannot be null");
        }
        
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                return e.getTotalMark();
            }
        }
        
        throw new IllegalArgumentException("Student is not enrolled in this course");
    }

    public double getTotalGrades() {
        double total = 0;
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