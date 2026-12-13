import java.util.ArrayList;
import java.util.List;

public class Student extends Person {

    private List<Enrollment> enrollments;

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.enrollments = new ArrayList<>();
    }

    public List<Enrollment> getEnrollments() {
<<<<<<< HEAD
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
=======
        // TODO: Return a read-only or copy list of the student's enrollments
        return new ArrayList<>();
    }

    public void addEnrollment(Enrollment enrollment) {
        // TODO: Check that enrollment is not null and not already present, then add it to enrollments
    }

    public void removeEnrollment(String courseCode) {
        // TODO: Remove the enrollment matching courseCode (ignoring case) from enrollments
>>>>>>> 1059a70e8cceed6fa94b2c8d9a1b7530e94f5b83
    }

    public List<Course> getEnrolledCourses() {
        // TODO: Iterate through enrollments, collect each Course into a list, and return it
        return new ArrayList<>();
    }

    public double getCourseGrade(String courseCode) {
<<<<<<< HEAD
        for (Enrollment e : enrollments) {
            if (e.getCourse().getCourseCode().equals(courseCode)) {
                return e.getTotalMark();
            }
        }
=======
        // TODO: Search enrollments for matching courseCode and return its total mark; throw IllegalArgumentException if not enrolled
>>>>>>> 1059a70e8cceed6fa94b2c8d9a1b7530e94f5b83
        return 0.0;
    }

    public double getTotalGrades() {
<<<<<<< HEAD
        double total = 0.0;
        for (Enrollment e : enrollments) {
            total += e.getTotalMark();
        }
        return total;
=======
        // TODO: Calculate and return the sum of total marks across all enrollments
        return 0.0;
>>>>>>> 1059a70e8cceed6fa94b2c8d9a1b7530e94f5b83
    }

    @Override
    public String getRole() {
        // TODO: Return the role name ("Student")
        return "";
    }
}