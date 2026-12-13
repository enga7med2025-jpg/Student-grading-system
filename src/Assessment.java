// One graded item inside a course, e.g. "Final Exam" out of 60.
public class Assessment {

    // final = set once in the constructor and never changed after that
    private final String name;
    private final AssessmentType type;
    private final double maxMark;

    public Assessment(String name, AssessmentType type, double maxMark) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Assessment name cannot be empty.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Assessment type cannot be null.");
        }
        if (maxMark <= 0) {
            throw new IllegalArgumentException("Max mark must be greater than 0.");
        }
        this.name = name.trim();
        this.type = type;
        this.maxMark = maxMark;
    }

    public String getName() {
        return name;
    }

    public AssessmentType getType() {
        return type;
    }

    public double getMaxMark() {
        return maxMark;
    }

    @Override
    public String toString() {
        return name + " (" + type + ", Max: " + maxMark + ")";
    }
}
