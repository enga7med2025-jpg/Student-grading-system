import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        GradingSystem system = new GradingSystem();
        preloadSampleData(system);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n========= Student Grading System =========");
            System.out.println("1. View All Courses");
            System.out.println("2. Add New Course (Admin)");
            System.out.println("3. Assign Instructor to Course (Admin)");
            System.out.println("4. Enroll Student in Course");
            System.out.println("5. Withdraw Student from Course");
            System.out.println("6. Record Assessment Mark (Instructor)");
            System.out.println("7. View Student Transcript");
            System.out.println("8. View Course Statistics & Top Students");
            System.out.println("9. View Students At Risk (Grade <= 50%)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        for (Course c : system.getAllCourses()) {
                            System.out.println(c);
                        }
                        break;
                    case 2:
                        System.out.print("Course Code: ");
                        String code = scanner.nextLine();
                        System.out.print("Course Title: ");
                        String title = scanner.nextLine();
                        System.out.print("Credit Hours: ");
                        int ch = scanner.nextInt();
                        scanner.nextLine();
                        Course created = system.addCourse(code, title, ch);
                        created.addAssessment(new Assessment("Final Exam", AssessmentType.EXAM, 60));
                        created.addAssessment(new Assessment("Assignment 1", AssessmentType.ASSIGNMENT, 20));
                        created.addAssessment(new Assessment("Course Project", AssessmentType.PROJECT, 20));
                        System.out.println("Course added successfully.");
                        break;
                    case 3:
                        System.out.print("Course Code: ");
                        String cCode = scanner.nextLine();
                        System.out.print("Instructor ID: ");
                        String instId = scanner.nextLine();
                        system.assignInstructor(cCode, instId);
                        System.out.println("Instructor assigned successfully.");
                        break;
                    case 4:
                        System.out.print("Student ID: ");
                        String sId = scanner.nextLine();
                        System.out.print("Course Code: ");
                        String regCode = scanner.nextLine();
                        system.enrollStudent(sId, regCode);
                        System.out.println("Student enrolled successfully.");
                        break;
                    case 5:
                        System.out.print("Student ID: ");
                        String wStudentId = scanner.nextLine();
                        System.out.print("Course Code: ");
                        String wCourseCode = scanner.nextLine();
                        system.withdrawStudent(wStudentId, wCourseCode);
                        System.out.println("Student withdrawn successfully.");
                        break;
                    case 6:
                        System.out.print("Student ID: ");
                        String gStudentId = scanner.nextLine();
                        System.out.print("Course Code: ");
                        String gCourseCode = scanner.nextLine();
                        System.out.print("Assessment Name (e.g., Final Exam, Assignment 1, Course Project): ");
                        String aName = scanner.nextLine();
                        System.out.print("Mark: ");
                        double mark = scanner.nextDouble();
                        scanner.nextLine();
                        system.recordMark(gStudentId, gCourseCode, aName, mark);
                        System.out.println("Mark recorded successfully.");
                        break;
                    case 7:
                        System.out.print("Student ID: ");
                        String tStudentId = scanner.nextLine();
                        System.out.println(system.getStudentTranscript(tStudentId));
                        break;
                    case 8:
                        System.out.print("Course Code: ");
                        String statCode = scanner.nextLine();
                        System.out.println(system.getCourseStatistics(statCode));
                        List<Student> top = system.getTopStudents(statCode, 3);
                        System.out.println("Top 3 Students:");
                        for (Student st : top) {
                            System.out.println("  * " + st.getName() + " (" + st.getId() + ") -> "
                                    + st.getCourseGrade(statCode));
                        }
                        break;
                    case 9:
                        List<Student> atRisk = system.getStudentsAtRisk();
                        System.out.println("Students At Risk (<= 50%):");
                        for (Student st : atRisk) {
                            System.out.println("  * " + st);
                        }
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (StudentNotFoundException | CourseNotFoundException | InvalidMarkException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Input Error: Please enter a valid number.");
                scanner.nextLine(); // clear invalid token
            }
        }
        scanner.close();
    }

    private static void preloadSampleData(GradingSystem system) {
        try {
            // 3 Instructors
            system.addInstructor("I01", "Dr. Tarek Hassan", "tarek@eng.cu.edu.eg", "0100000001", "Professor", "SBME");
            system.addInstructor("I02", "Dr. Mona Adel", "mona@eng.cu.edu.eg", "0100000002", "Lecturer", "SBME");
            system.addInstructor("I03", "Eng. Kareem Nabil", "kareem@eng.cu.edu.eg", "0100000003", "Teaching Assistant", "SBME");

            // 3 Courses (each with 1 Exam, 1 Assignment, 1 Project)
            Course oop = system.addCourse("SBEG107", "Object-Oriented Programming", 3);
            oop.addAssessment(new Assessment("Final Exam", AssessmentType.EXAM, 60));
            oop.addAssessment(new Assessment("Assignment 1", AssessmentType.ASSIGNMENT, 20));
            oop.addAssessment(new Assessment("Course Project", AssessmentType.PROJECT, 20));
            system.assignInstructor("SBEG107", "I01");

            Course phys = system.addCourse("SBEG201", "Engineering Physiology", 3);
            phys.addAssessment(new Assessment("Final Exam", AssessmentType.EXAM, 60));
            phys.addAssessment(new Assessment("Assignment 1", AssessmentType.ASSIGNMENT, 20));
            phys.addAssessment(new Assessment("Course Project", AssessmentType.PROJECT, 20));
            system.assignInstructor("SBEG201", "I02");

            Course circ = system.addCourse("ELCN102", "Circuit Analysis", 3);
            circ.addAssessment(new Assessment("Final Exam", AssessmentType.EXAM, 60));
            circ.addAssessment(new Assessment("Assignment 1", AssessmentType.ASSIGNMENT, 20));
            circ.addAssessment(new Assessment("Course Project", AssessmentType.PROJECT, 20));
            system.assignInstructor("ELCN102", "I03");

            // 10 Students
            for (int i = 1; i <= 10; i++) {
                String id = String.format("S%02d", i);
                system.addStudent(id, "Student " + i, "s" + i + "@std.eng.cu.edu.eg", "01100000" + String.format("%02d", i));
                system.enrollStudent(id, "SBEG107");
                system.recordMark(id, "SBEG107", "Final Exam", 25 + i * 3);
                system.recordMark(id, "SBEG107", "Assignment 1", 10 + i);
                system.recordMark(id, "SBEG107", "Course Project", 10 + i);
            }
        } catch (Exception e) {
            System.out.println("Initialization warning: " + e.getMessage());
        }
    }
}
