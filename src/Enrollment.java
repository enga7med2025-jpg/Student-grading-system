import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class Enrollment implements Gradable {
    private final Student student;
    private final Course course;
    private final LocalDate enrolledOn;
    private final Map<String, Double> marks;
    private Double overrideTotal;

    public Enrollment(Student student, Course course, LocalDate enrolledOn) {
        this.student = student;
        this.course = course;
        this.enrolledOn = (enrolledOn != null) ? enrolledOn : LocalDate.now();
        this.marks = new LinkedHashMap<>();
        this.overrideTotal = null;
    }

    public Student getStudent() {
        return student;
    }

    public Course getCourse() {
        return course;
    }

    public LocalDate getEnrolledOn() {
        return enrolledOn;
    }

    public Map<String, Double> getMarks() {
        // TODO: Return a read-only or copy map of the recorded assessment marks
        return new LinkedHashMap<>();
    }

    public void setMark(String assessmentName, double mark) {
        // TODO: Reset overrideTotal to null and put assessmentName with mark into the marks map
    }

    public void setOverrideTotal(Double overrideTotal) {
        // TODO: Update overrideTotal with the provided value
    }

    public boolean isFullyGraded() {
        // TODO: Return true if overrideTotal != null, or if course has assessments and every assessment name exists in marks
        return false;
    }

    @Override
    public double getTotalMark() {
        // TODO: Return overrideTotal if not null; otherwise calculate and return the sum of all marks
        return 0.0;
    }

    @Override
    public double getPercentage() {
        // TODO: Calculate (getTotalMark() / course.getTotalMaxMark()) * 100.0 (handle max <= 0 case)
        return 0.0;
    }

    @Override
    public String getLetterGrade() {
        // TODO: Map getPercentage() to letter grade (A >= 90, B >= 80, C >= 70, D >= 50, F < 50)
        return "";
    }

    @Override
    public boolean isPassed() {
        // TODO: Return true if getPercentage() >= 50.0
        return false;
    }

    @Override
    public String toString() {
        // TODO: Return formatted string containing student name, course code, total mark, percentage, and letter grade
        return "";
    }
}