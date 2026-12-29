package edvyro.students;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The rules for student records. No Scanner and no printing here: that keeps the rules easy to test.
 *
 * Rules (from the brief): ID like S001 and unique; name 2 to 50 characters; course B.Tech, BCA or B.Sc.;
 * year 1 to 4; marks 0 to 100.
 */
public class StudentService {
    public static final List<String> COURSES = List.of("B.Tech", "BCA", "B.Sc.");

    private final Map<String, Student> students = new LinkedHashMap<>(); // keeps the order students were added

    /** Check all the rules, then add. Throw ValidationException with a clear message when a rule fails. */
    public void add(Student s) {
        validate(s.getId(), s.getName(), s.getCourse(), s.getYear(), s.getMarks());
        if (students.containsKey(s.getId())) {
            throw new ValidationException("ID " + s.getId() + " already exists.");
        }
        s.setName(s.getName().trim());
        students.put(s.getId(), s);
    }

    /** All students in the order they were added. Return a copy so callers cannot change the map. */
    public List<Student> list() {
        return new ArrayList<>(students.values());
    }

    public Optional<Student> findById(String id) {
        return Optional.ofNullable(students.get(id));
    }

    /** Students whose name contains the text, ignoring upper and lower case. */
    public List<Student> searchByName(String text) {
        String wanted = text.toLowerCase();
        return students.values().stream()
                .filter(st -> st.getName().toLowerCase().contains(wanted))
                .toList();
    }

    /** Same rules as add. Unknown ID: ValidationException. The ID itself never changes. */
    public void update(String id, String name, String course, int year, int marks) {
        Student st = require(id);
        validate(id, name, course, year, marks);
        st.setName(name.trim());
        st.setCourse(course);
        st.setYear(year);
        st.setMarks(marks);
    }

    /** Unknown ID: ValidationException. */
    public void delete(String id) {
        require(id);
        students.remove(id);
    }

    public int count() {
        return students.size();
    }

    /** Average marks; 0.0 when there are no students. */
    public double average() {
        return students.values().stream().mapToInt(Student::getMarks).average().orElse(0.0);
    }

    /** Up to three students, highest marks first. Equal marks: lower ID first. */
    public List<Student> topThree() {
        return students.values().stream()
                .sorted(Comparator.comparingInt(Student::getMarks).reversed()
                        .thenComparing(Student::getId))
                .limit(3)
                .toList();
    }

    /** One place for every rule. */
    static void validate(String id, String name, String course, int year, int marks) {
        if (id == null || !id.matches("S\\d{3}")) {
            throw new ValidationException("ID must look like S001 (S and three digits).");
        }
        if (name == null || name.trim().length() < 2 || name.trim().length() > 50) {
            throw new ValidationException("Name must be 2-50 characters.");
        }
        if (course == null || !COURSES.contains(course)) {
            throw new ValidationException("Course must be B.Tech, BCA or B.Sc.");
        }
        if (year < 1 || year > 4) {
            throw new ValidationException("Year must be 1 to 4.");
        }
        if (marks < 0 || marks > 100) {
            throw new ValidationException("Marks must be 0 to 100.");
        }
    }

    private Student require(String id) {
        return findById(id).orElseThrow(() -> new ValidationException("No student with ID " + id));
    }
}
