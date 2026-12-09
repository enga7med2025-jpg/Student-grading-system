import java.util.ArrayList;
import java.util.Collections;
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
        this.academicTitle = academicTitle;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public boolean teaches(String courseCode) {
        for (Course c : courses) {
            if (c.getCourseCode().equalsIgnoreCase(courseCode)) {
                return true;
            }
        }
        return false;
    }

    void assignCourseInternal(Course course) {
        if (course != null && !courses.contains(course)) {
            courses.add(course);
        }
    }

    void unassignCourseInternal(String courseCode) {
        courses.removeIf(c -> c.getCourseCode().equalsIgnoreCase(courseCode));
    }

    @Override
    public String getRole() {
        return "Instructor";
    }

    @Override
    public String toString() {
        return super.toString() + " | Title: " + academicTitle + " | Dept: " + department;
    }
}
