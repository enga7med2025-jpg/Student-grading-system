public interface Gradable {
    double getTotalMark();// Method to get the total mark for the gradable entity
    double getPercentage();//  Method to get the percentage score for the gradable entity
    String getLetterGrade();// Method to get the letter grade for the gradable entity
    boolean isPassed();// Method to check if the gradable entity has passed based on its total mark
    boolean hasGrades();
    String getStatus();
    double getGradePoints();
}
