import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Course {
    private final String courseCode;
    private String title;
    private int creditHours;
    private Instructor instructor;
    private final List<Assessment> assessments;

    public Course(String courseCode, String title, int creditHours) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be null or empty.");
        }
        this.courseCode = courseCode.trim().toUpperCase();
        this.title = title;
        this.creditHours = creditHours;
        this.assessments = new ArrayList<>();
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

    public List<Assessment> getAssessments() {
        return Collections.unmodifiableList(assessments);
    }

    public void addAssessment(Assessment assessment) {
        if (assessment != null) {
            assessments.add(assessment);
        }
    }

    public double getTotalMaxMark() {
        double total = 0.0;
        for (Assessment a : assessments) {
            total += a.getMaxMark();
        }
        return total;
    }

    @Override
    public String toString() {
        String instName = (instructor != null) ? instructor.getName() : "Unassigned";
        return courseCode + " - " + title + " (" + creditHours + " CH) | Instructor: " + instName;
    }
}
