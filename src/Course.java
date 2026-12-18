import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// A course has a code, a title, credit hours, one instructor,
// and a list of assessments (exam, assignment, project...).
public class Course {

    private final String courseCode;               // never changes
    private String title;
    private int creditHours;
    private Instructor instructor;                 // null until one is assigned
    private final List<Assessment> assessments = new ArrayList<>();

    public Course(String courseCode, String title, int creditHours) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        // "sbeg107 " and "SBEG107" must be the same course
        this.courseCode = courseCode.trim().toUpperCase();
        this.title = title;
        this.creditHours = creditHours;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    // Read-only view: others can look at the list but cannot add/remove directly.
    public List<Assessment> getAssessments() {
        return Collections.unmodifiableList(assessments);
    }

    // The only way to add an assessment.
    public void addAssessment(String name, AssessmentType type, double maxMark) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Assessment name cannot be empty.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Assessment type cannot be null.");
        }
        if (maxMark < 0) {
            throw new IllegalArgumentException("Assessment max mark cannot be negative.");
        }
        Assessment assessment = new Assessment(name, type, maxMark);
        if (assessment != null) {
            assessments.add(assessment);
        }
    }

    // Sum of all max marks (e.g. 60 + 20 + 20 = 100).
    public double getTotalMaxMark() {
        double total = 0;
        for (Assessment a : assessments) {
            total += a.getMaxMark();
        }
        return total;
    }

    @Override
    public String toString() {
        String instructorName = (instructor != null) ? instructor.getName() : "Unassigned";
        return courseCode + " - " + title + " (" + creditHours + " CH) | Instructor: " + instructorName;
    }
}
