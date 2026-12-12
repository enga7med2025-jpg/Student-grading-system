import java.util.ArrayList;
import java.util.List;

public class Course {
    private final String courseCode;
    private String title;
    private int creditHours;
    private Instructor instructor;
    private final List<Assessment> assessments;

    public Course(String courseCode, String title, int creditHours) {
        // TODO: Validate that courseCode is not null or empty, and store it trimmed and uppercased
        this.courseCode = courseCode;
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
        // TODO: Update title
    }

    public int getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(int creditHours) {
        // TODO: Update creditHours
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        // TODO: Assign instructor to this course
    }

    public List<Assessment> getAssessments() {
        // TODO: Return a read-only or copy list of assessments
        return new ArrayList<>();
    }

    public void addAssessment(Assessment assessment) {
        // TODO: Check that assessment is not null and add it to assessments list
    }

    public double getTotalMaxMark() {
        // TODO: Loop through assessments and return the sum of their max marks
        return 0.0;
    }

    @Override
    public String toString() {
        // TODO: Return formatted course string (courseCode, title, creditHours, and instructor name or "Unassigned")
        return "";
    }
}