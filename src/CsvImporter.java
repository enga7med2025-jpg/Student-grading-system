import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvImporter {

    public void importAll(String folderPath,
                          Map<String, Administrator> admins,
                          Map<String, Instructor> instructors,
                          Map<String, Student> students,
                          Map<String, Course> courses,
                          List<Enrollment> enrollments) throws IOException {
        Path dir = Path.of(folderPath);
        if (!Files.exists(dir.resolve("admins.csv"))
                || !Files.exists(dir.resolve("instructors.csv"))
                || !Files.exists(dir.resolve("students.csv"))
                || !Files.exists(dir.resolve("courses.csv"))) {
            throw new IOException("Required CSV files are missing in folder: " + folderPath);
        }

        // Load into fresh temporary collections first so live data stays safe on error
        Map<String, Administrator> tempAdmins = new LinkedHashMap<>();
        Map<String, Instructor> tempInstructors = new LinkedHashMap<>();
        Map<String, Student> tempStudents = new LinkedHashMap<>();
        Map<String, Course> tempCourses = new LinkedHashMap<>();
        List<Enrollment> tempEnrollments = new ArrayList<>();
        Map<Enrollment, Double> pendingOverrides = new LinkedHashMap<>();

        try {
            readAdmins(dir.resolve("admins.csv"), tempAdmins);
            readInstructors(dir.resolve("instructors.csv"), tempInstructors);
            readStudents(dir.resolve("students.csv"), tempStudents);
            readCourses(dir.resolve("courses.csv"), tempCourses, tempInstructors);
            readAssessments(dir.resolve("assessments.csv"), tempCourses);
            readEnrollments(dir.resolve("enrollments.csv"), tempEnrollments, tempStudents, tempCourses, pendingOverrides);
            readMarks(dir.resolve("marks.csv"), tempEnrollments);

            // Apply overrides after individual marks so setMark() does not clear them
            for (Map.Entry<Enrollment, Double> entry : pendingOverrides.entrySet()) {
                entry.getKey().setOverrideTotal(entry.getValue());
            }
        } catch (RuntimeException ex) {
            throw new IOException("Invalid CSV data: " + ex.getMessage(), ex);
        }

        admins.clear();
        admins.putAll(tempAdmins);

        instructors.clear();
        instructors.putAll(tempInstructors);

        students.clear();
        students.putAll(tempStudents);

        courses.clear();
        courses.putAll(tempCourses);

        enrollments.clear();
        enrollments.addAll(tempEnrollments);
    }

    private void readAdmins(Path file, Map<String, Administrator> admins) throws IOException {
        for (String[] p : readRows(file, 4)) {
            Administrator a = new Administrator(p[0].trim(), p[1], p[2], p[3]);
            admins.put(a.getId(), a);
        }
    }

    private void readInstructors(Path file, Map<String, Instructor> instructors) throws IOException {
        for (String[] p : readRows(file, 6)) {
            Instructor i = new Instructor(p[0].trim(), p[1], p[2], p[3], p[4], p[5]);
            instructors.put(i.getId(), i);
        }
    }

    private void readStudents(Path file, Map<String, Student> students) throws IOException {
        for (String[] p : readRows(file, 4)) {
            Student s = new Student(p[0].trim(), p[1], p[2], p[3]);
            students.put(s.getId(), s);
        }
    }

    private void readCourses(Path file,
                             Map<String, Course> courses,
                             Map<String, Instructor> instructors) throws IOException {
        for (String[] p : readRows(file, 4)) {
            String code = p[0].trim().toUpperCase();
            Course c = new Course(code, p[1], Integer.parseInt(p[2].trim()));
            String instId = p[3].trim();
            if (!instId.isEmpty()) {
                Instructor inst = instructors.get(instId);
                if (inst != null) {
                    c.setInstructor(inst);
                    inst.assignCourseInternal(c);
                }
            }
            courses.put(c.getCourseCode(), c);
        }
    }

    private void readAssessments(Path file, Map<String, Course> courses) throws IOException {
        if (!Files.exists(file)) return;
        for (String[] p : readRows(file, 4)) {
            Course c = courses.get(p[0].trim().toUpperCase());
            if (c != null) {
                c.addAssessment(p[1], AssessmentType.valueOf(p[2].trim().toUpperCase()),
                        Double.parseDouble(p[3].trim()));
            }
        }
    }

    private void readEnrollments(Path file,
                                 List<Enrollment> enrollments,
                                 Map<String, Student> students,
                                 Map<String, Course> courses,
                                 Map<Enrollment, Double> pendingOverrides) throws IOException {
        if (!Files.exists(file)) return;
        for (String[] p : readRows(file, 4)) {
            Student s = students.get(p[0].trim());
            Course c = courses.get(p[1].trim().toUpperCase());
            if (s != null && c != null) {
                Enrollment en = new Enrollment(s, c, LocalDate.parse(p[2].trim()));
                enrollments.add(en);
                s.addEnrollment(en);
                if (!p[3].trim().isEmpty()) {
                    pendingOverrides.put(en, Double.parseDouble(p[3].trim()));
                }
            }
        }
    }

    private void readMarks(Path file, List<Enrollment> enrollments) throws IOException {
        if (!Files.exists(file)) return;
        for (String[] p : readRows(file, 4)) {
            Enrollment en = findEnrollment(enrollments, p[0].trim(), p[1].trim());
            if (en != null) {
                en.setMark(p[2], Double.parseDouble(p[3].trim()));
            }
        }
    }

    private List<String[]> readRows(Path file, int minColumns) throws IOException {
        List<String[]> rows = new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) { // skip header row
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",", -1);
            if (parts.length < minColumns) {
                throw new IOException("Malformed row in " + file.getFileName() + " at line " + (i + 1));
            }
            rows.add(parts);
        }
        return rows;
    }

    private Enrollment findEnrollment(List<Enrollment> enrollments, String studentId, String courseCode) {
        for (Enrollment e : enrollments) {
            if (e.getStudent().getId().equalsIgnoreCase(studentId)
                    && e.getCourse().getCourseCode().equalsIgnoreCase(courseCode)) {
                return e;
            }
        }
        return null;
    }
}