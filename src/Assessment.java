// One graded item inside a course, e.g. "Final Exam" out of 60.
public class Assessment {

    private String name;
    private AssessmentType type;
    private double maxMark;

    public Assessment(String name, AssessmentType type, double maxMark) {
        // Reuse the setters so the validation is written only once.
        setName(name);
        setType(type);
        setMaxMark(maxMark);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Assessment name cannot be empty.");
        }
        this.name = name.trim();
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        if (type == null) {
            throw new IllegalArgumentException("Assessment type cannot be null.");
        }
        this.type = type;
    }

    public double getMaxMark() {
        return maxMark;
    }

    public void setMaxMark(double maxMark) {
        if (maxMark <= 0) {
            throw new IllegalArgumentException("Max mark must be greater than 0.");
        }
        this.maxMark = maxMark;
    }

    @Override
    public String toString() {
        return name + " (" + type + ", Max: " + maxMark + ")";
    }
}
