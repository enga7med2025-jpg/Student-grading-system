import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;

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
       
        return Collections.unmodifiableMap(marks);
    }

    public void setMark(String assessmentName, double mark) {
        
        this.overrideTotal = null;
        this.marks.put(assessmentName, mark);
    }

    public void setOverrideTotal(Double overrideTotal) {
        
        this.overrideTotal = overrideTotal;
    }

        public Double getOverrideTotal() {
        return overrideTotal;
    }

public boolean isFullyGraded() {
    if (overrideTotal != null) {
        return true;
    }
    if (course.getAssessments().isEmpty()) {
        return false;
    }
    for (Assessment assessment : course.getAssessments()) {
        if (!marks.containsKey(assessment.getName())) {
            return false;
        }
    }
    return true;
}
    @Override
        public boolean hasGrades() {
        return overrideTotal != null || !marks.isEmpty();
    }
    @Override
    public String getStatus() {
        if (!isFullyGraded()) {
            return "IN PROGRESS";
        }
        return isPassed() ? "PASSED" : "FAILED";
    }
    @Override
    public double getGradePoints() {
        switch (getLetterGrade()) {
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            default:  return 0.0;
        }
    }
    @Override
    public double getTotalMark() {
      
        if (overrideTotal != null) {
            return overrideTotal;
        }
        double total = 0.0;
        for (double mark : marks.values()) {
            total += mark;
        }
        return total;
    }

    @Override
    public double getPercentage() {
       
        double maxMark = course.getTotalMaxMark();
        if (maxMark <= 0) {
            return 0.0;
        }
        return (getTotalMark() / maxMark) * 100.0;
    }

    @Override
    public String getLetterGrade() {
        if (!isFullyGraded()) {
            return "IP";
        }
        double pct = getPercentage();
        if (pct >= 90.0) return "A";
        if (pct >= 80.0) return "B";
        if (pct >= 70.0) return "C";
        if (pct >= 50.0) return "D";
        return "F";
    }
    
    @Override
    public boolean isPassed() {
        if (!isFullyGraded()) {
            return false;
        }
        return getPercentage() >= 50.0;
    }
    
    @Override
    public String toString() {
        if (!isFullyGraded()) {
            return student.getName() + " -> " + course.getCourseCode() + " | Status: IN PROGRESS";
        }
        return student.getName() + " -> " + course.getCourseCode()
                + " | Total: " + String.format("%.2f", getTotalMark())
                + " (" + String.format("%.1f", getPercentage())
                + "%, Grade: " + getLetterGrade() + ")";
    }
}