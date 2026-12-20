import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Map;
import java.util.Scanner;

public class CsvStorage {

    public static boolean exists(String folder) {
        return new File(folder, "students.csv").exists();
    }

    public static void save(GradingSystem gs, String folder) throws Exception {
        new File(folder).mkdirs();
        saveStudents(gs, folder);
        saveInstructors(gs, folder);
        saveCourses(gs, folder);
        saveAssessments(gs, folder);
        saveEnrollments(gs, folder);
        saveMarks(gs, folder);
    }

    public static void load(GradingSystem gs, String folder) throws Exception {
        loadStudents(gs, folder);
        loadInstructors(gs, folder);
        loadCourses(gs, folder);
        loadAssessments(gs, folder);
        loadEnrollments(gs, folder);
        loadMarks(gs, folder);
        loadOverrides(gs, folder);
    }

    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ");
    }

    private static void saveStudents(GradingSystem gs, String folder) throws Exception {
        PrintWriter out = new PrintWriter(new File(folder, "students.csv"), "UTF-8");
        out.println("id,name,email,phone");
        for (Student s : gs.getAllStudents()) {
            out.println(clean(s.getId()) + "," + clean(s.getName()) + ","
                    + clean(s.getEmail()) + "," + clean(s.getPhone()));
        }
        out.close();
    }

    private static void saveInstructors(GradingSystem gs, String folder) throws Exception {
        PrintWriter out = new PrintWriter(new File(folder, "instructors.csv"), "UTF-8");
        out.println("id,name,email,phone,academicTitle,department");
        for (Instructor i : gs.getAllInstructors()) {
            out.println(clean(i.getId()) + "," + clean(i.getName()) + ","
                    + clean(i.getEmail()) + "," + clean(i.getPhone()) + ","
                    + clean(i.getAcademicTitle()) + "," + clean(i.getDepartment()));
        }
        out.close();
    }

    private static void saveCourses(GradingSystem gs, String folder) throws Exception {
        PrintWriter out = new PrintWriter(new File(folder, "courses.csv"), "UTF-8");
        out.println("courseCode,title,creditHours,instructorId");
        for (Course c : gs.getAllCourses()) {
            String instructorId = "";
            if (c.getInstructor() != null) {
                instructorId = c.getInstructor().getId();
            }
            out.println(clean(c.getCourseCode()) + "," + clean(c.getTitle()) + ","
                    + c.getCreditHours() + "," + clean(instructorId));
        }
        out.close();
    }

    private static void saveAssessments(GradingSystem gs, String folder) throws Exception {
        PrintWriter out = new PrintWriter(new File(folder, "assessments.csv"), "UTF-8");
        out.println("courseCode,name,type,maxMark");
        for (Course c : gs.getAllCourses()) {
            for (Assessment a : c.getAssessments()) {
                out.println(clean(c.getCourseCode()) + "," + clean(a.getName()) + ","
                        + a.getType() + "," + a.getMaxMark());
            }
        }
        out.close();
    }

    private static void saveEnrollments(GradingSystem gs, String folder) throws Exception {
        PrintWriter out = new PrintWriter(new File(folder, "enrollments.csv"), "UTF-8");
        out.println("studentId,courseCode,enrolledOn,overrideTotal");
        for (Enrollment e : gs.getAllEnrollments()) {
            String override = "";
            if (e.getOverrideTotal() != null) {
                override = "" + e.getOverrideTotal();
            }
            out.println(clean(e.getStudent().getId()) + ","
                    + clean(e.getCourse().getCourseCode()) + ","
                    + e.getEnrolledOn() + "," + override);
        }
        out.close();
    }

    private static void saveMarks(GradingSystem gs, String folder) throws Exception {
        PrintWriter out = new PrintWriter(new File(folder, "marks.csv"), "UTF-8");
        out.println("studentId,courseCode,assessment,mark");
        for (Enrollment e : gs.getAllEnrollments()) {
            for (Map.Entry<String, Double> m : e.getMarks().entrySet()) {
                out.println(clean(e.getStudent().getId()) + ","
                        + clean(e.getCourse().getCourseCode()) + ","
                        + clean(m.getKey()) + "," + m.getValue());
            }
        }
        out.close();
    }

    private static void loadStudents(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "students.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            gs.addStudent(p[0], p[1], p[2], p[3]);
        }
        in.close();
    }

    private static void loadInstructors(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "instructors.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            gs.addInstructor(p[0], p[1], p[2], p[3], p[4], p[5]);
        }
        in.close();
    }

    private static void loadCourses(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "courses.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            gs.addCourse(p[0], p[1], Integer.parseInt(p[2]));
            if (!p[3].isEmpty()) {
                gs.assignInstructor(p[0], p[3]);
            }
        }
        in.close();
    }

    private static void loadAssessments(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "assessments.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            Course course = gs.getCourse(p[0]);
            course.addAssessment(p[1], AssessmentType.valueOf(p[2]), Double.parseDouble(p[3]));
        }
        in.close();
    }

    private static void loadEnrollments(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "enrollments.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            gs.enrollStudent(p[0], p[1], LocalDate.parse(p[2]));
        }
        in.close();
    }

    private static void loadMarks(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "marks.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            gs.recordMark(p[0], p[1], p[2], Double.parseDouble(p[3]));
        }
        in.close();
    }

    private static void loadOverrides(GradingSystem gs, String folder) throws Exception {
        Scanner in = new Scanner(new File(folder, "enrollments.csv"), "UTF-8");
        in.nextLine();
        while (in.hasNextLine()) {
            String line = in.nextLine();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(",", -1);
            if (!p[3].isEmpty()) {
                gs.recordMark(p[0], p[1], Double.parseDouble(p[3]));
            }
        }
        in.close();
    }
}