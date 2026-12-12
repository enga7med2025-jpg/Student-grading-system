import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Enrollment implements Gradable {//interface Gradable is implemented to provide grading functionalities for the Enrollment class
    private final Student student;
    private final Course course;
    private final LocalDate enrolledOn;//datatype LocalDate is used to represent the date when the student enrolled in the course
    private final Map<String, Double> marks;// LinkedHashMap is used to maintain the order of assessments and their corresponding marks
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
        return Collections.unmodifiableMap(marks);
    }

    public void setMark(String assessmentName, double mark) {
        this.overrideTotal = null;
        this.marks.put(assessmentName, mark);//add mark for the specified assessment to the marks map, replacing any existing mark for that assessment
    }

    public void setOverrideTotal(Double overrideTotal) {
        this.overrideTotal = overrideTotal;
    }

    public boolean isFullyGraded() {// Check if the enrollment has been fully graded, either by having an override total or by having marks for all assessments in the course
        if (overrideTotal != null) {// If an override total is set, consider the enrollment fully graded
            return true;
        }
        if (course.getAssessments().isEmpty()) {
            return false;
        }
        for (Assessment a : course.getAssessments()) {//بيشيك لو في اسيسمنت في الكورس مش موجودة في الماركس بتاعت ال انرولمنت
            if (!marks.containsKey(a.getName())) {//لو حصل هترجع false لان ده معناه ان ال انرولمنت مش متقيم بالكامل
                return false;
            }
        }
        return true;
    }

    @Override
    public double getTotalMark() {
        if (overrideTotal != null) {
            return overrideTotal;
        }
        double sum = 0.0;
        for (double m : marks.values()) {
            sum += m;
        }
        return sum;
    }

    @Override
    public double getPercentage() {
        double max = course.getTotalMaxMark();
        if (max <= 0) {
            return (overrideTotal != null) ? overrideTotal : 0.0;
        }
        return (getTotalMark() / max) * 100.0;
    }

    @Override
    public String getLetterGrade() {
        double pct = getPercentage();
        if (pct >= 90.0) return "A";
        if (pct >= 80.0) return "B";
        if (pct >= 70.0) return "C";
        if (pct >= 50.0) return "D";
        return "F";
    }

    @Override
    public boolean isPassed() {
        return getPercentage() >= 50.0;
    }

    @Override
    public String toString() {//return a string representation of the enrollment, including student name, course code, total mark, percentage, and letter grade
        return student.getName() + " -> " + course.getCourseCode()
                + " | Total: " + String.format("%.2f", getTotalMark())
                + " (" + String.format("%.1f", getPercentage()) + "%, Grade: " + getLetterGrade() + ")";
    }
}
