import java.util.ArrayList;
import java.util.List;

public class Instructor extends Person {
    private String academicTitle;
    private String department;
    private final List<Course> courses;

    public Instructor(String id, String name, String email, String phone, String academicTitle, String department) {
        super(id, name, email, phone);
        this.academicTitle = academicTitle;
        this.department = department;
        this.courses = new ArrayList<>();
    }

    public String getAcademicTitle() {
        return academicTitle;
    }

    public void setAcademicTitle(String academicTitle) {
        // TODO: Update academicTitle
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        // TODO: Update department
    }

    public List<Course> getCourses() {
        // TODO: Return a read-only or copy list of assigned courses
        return new ArrayList<>();
    }

    public boolean teaches(String courseCode) {
        // TODO: Loop through courses and return true if any course matches courseCode (ignoring case)
        return false;
    }

    void assignCourseInternal(Course course) {
        // TODO: Check that course is not null and not already in courses, then add it
    }

    void unassignCourseInternal(String courseCode) {
        // TODO: Remove the course matching courseCode (ignoring case) from courses
    }

    @Override
    public String getRole() {
        // TODO: Return the role name ("Instructor")
        return "";
    }

    @Override
    public String toString() {
        // TODO: Return formatted string combining super.toString(), academicTitle, and department
        return "";
    }
}