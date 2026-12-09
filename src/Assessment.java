public class Assessment {
    private String name;
    private AssessmentType type;
    private double maxMark;

    public Assessment(String name, AssessmentType type, double maxMark) {
        if (maxMark <= 0) {
            throw new IllegalArgumentException("Max mark must be greater than 0.");
        }
        this.name = name;
        this.type = type;
        this.maxMark = maxMark;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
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
