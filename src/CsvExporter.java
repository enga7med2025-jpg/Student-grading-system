import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CsvExporter {

    public void exportAll(String folderPath,
                          Map<String, Administrator> admins,
                          Map<String, Instructor> instructors,
                          Map<String, Student> students,
                          Map<String, Course> courses,
                          List<Enrollment> enrollments) throws IOException {
        Path dir = Path.of(folderPath);
        Files.createDirectories(dir);

        writeAdmins(dir.resolve("admins.csv"), admins);
        writeInstructors(dir.resolve("instructors.csv"), instructors);
        writeStudents(dir.resolve("students.csv"), students);
        writeCourses(dir.resolve("courses.csv"), courses);
        writeAssessments(dir.resolve("assessments.csv"), courses);
        writeEnrollments(dir.resolve("enrollments.csv"), enrollments);
        writeMarks(dir.resolve("marks.csv"), enrollments);
    }

    public void exportCoursesSummary(String filePath,
                                     Map<String, Course> courses,
                                     List<Enrollment> enrollments) throws IOException {
        Path path = Path.of(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write("CourseCode,Title,CreditHours,InstructorID,InstructorName,TotalMaxMark,EnrolledStudents");
            bw.newLine();
            for (Course c : courses.values()) {
                String instId = (c.getInstructor() != null) ? clean(c.getInstructor().getId()) : "N/A";
                String instName = (c.getInstructor() != null) ? clean(c.getInstructor().getName()) : "Unassigned";
                int enrolledCount = 0;
                for (Enrollment e : enrollments) {
                    if (e.getCourse().getCourseCode().equals(c.getCourseCode())) {
                        enrolledCount++;
                    }
                }
                bw.write(String.join(",",
                        clean(c.getCourseCode()),
                        clean(c.getTitle()),
                        String.valueOf(c.getCreditHours()),
                        instId,
                        instName,
                        String.format(Locale.US, "%.2f", c.getTotalMaxMark()),
                        String.valueOf(enrolledCount)));
                bw.newLine();
            }
        }
    }

    private void writeAdmins(Path file, Map<String, Administrator> admins) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("id,name,email,phone");
            bw.newLine();
            for (Administrator a : admins.values()) {
                bw.write(String.join(",",
                        clean(a.getId()), clean(a.getName()), clean(a.getEmail()), clean(a.getPhone())));
                bw.newLine();
            }
        }
    }

    private void writeInstructors(Path file, Map<String, Instructor> instructors) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("id,name,email,phone,academicTitle,department");
            bw.newLine();
            for (Instructor i : instructors.values()) {
                bw.write(String.join(",",
                        clean(i.getId()), clean(i.getName()), clean(i.getEmail()), clean(i.getPhone()),
                        clean(i.getAcademicTitle()), clean(i.getDepartment())));
                bw.newLine();
            }
        }
    }

    private void writeStudents(Path file, Map<String, Student> students) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("id,name,email,phone");
            bw.newLine();
            for (Student s : students.values()) {
                bw.write(String.join(",",
                        clean(s.getId()), clean(s.getName()), clean(s.getEmail()), clean(s.getPhone())));
                bw.newLine();
            }
        }
    }

    private void writeCourses(Path file, Map<String, Course> courses) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("courseCode,title,creditHours,instructorId");
            bw.newLine();
            for (Course c : courses.values()) {
                String instId = (c.getInstructor() != null) ? clean(c.getInstructor().getId()) : "";
                bw.write(String.join(",",
                        clean(c.getCourseCode()), clean(c.getTitle()),
                        String.valueOf(c.getCreditHours()), instId));
                bw.newLine();
            }
        }
    }

    private void writeAssessments(Path file, Map<String, Course> courses) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("courseCode,name,type,maxMark");
            bw.newLine();
            for (Course c : courses.values()) {
                for (Assessment a : c.getAssessments()) {
                    bw.write(String.join(",",
                            clean(c.getCourseCode()), clean(a.getName()),
                            a.getType().name(), String.valueOf(a.getMaxMark())));
                    bw.newLine();
                }
            }
        }
    }

    private void writeEnrollments(Path file, List<Enrollment> enrollments) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("studentId,courseCode,enrolledOn,overrideTotal");
            bw.newLine();
            for (Enrollment e : enrollments) {
                String override = (e.getOverrideTotal() != null) ? String.valueOf(e.getOverrideTotal()) : "";
                bw.write(String.join(",",
                        clean(e.getStudent().getId()),
                        clean(e.getCourse().getCourseCode()),
                        e.getEnrolledOn().toString(),
                        override));
                bw.newLine();
            }
        }
    }

    private void writeMarks(Path file, List<Enrollment> enrollments) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            bw.write("studentId,courseCode,assessmentName,mark");
            bw.newLine();
            for (Enrollment e : enrollments) {
                for (Map.Entry<String, Double> m : e.getMarks().entrySet()) {
                    bw.write(String.join(",",
                            clean(e.getStudent().getId()),
                            clean(e.getCourse().getCourseCode()),
                            clean(m.getKey()),
                            String.valueOf(m.getValue())));
                    bw.newLine();
                }
            }
        }
    }

    private String clean(String value) {
        if (value == null) return "";
        return value.replace(",", " ").replace("\n", " ").replace("\r", " ").trim();
    }
}