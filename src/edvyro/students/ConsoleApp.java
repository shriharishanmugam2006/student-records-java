package edvyro.students;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/** Everything the user sees: the menu, the questions and the printing. */
public class ConsoleApp {
    private final StudentService service;
    private final Scanner in;
    private final PrintStream out;

    public ConsoleApp(StudentService service, Scanner in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.println();
            out.println("1) Add  2) List  3) Search  4) Update  5) Delete  6) Summary  0) Exit");
            int choice = readInt("Choose: ", 0, 6);
            try {
                switch (choice) {
                    case 1 -> addStudent();
                    case 2 -> printList(service.list());
                    case 3 -> searchStudents();
                    case 4 -> updateStudent();
                    case 5 -> deleteStudent();
                    case 6 -> printSummary();
                    default -> {
                        out.println("Goodbye.");
                        return;
                    }
                }
            } catch (ValidationException e) {
                out.println("Not saved: " + e.getMessage());
            }
        }
    }

    private void addStudent() {
        String id = readLine("ID (like S001): ").toUpperCase();
        String name = readLine("Name: ");
        String course = readLine("Course (" + String.join(", ", StudentService.COURSES) + "): ");
        int year = readInt("Year (1-4): ", 1, 4);
        int marks = readInt("Marks (0-100): ", 0, 100);
        service.add(new Student(id, name, course, year, marks));
        out.println("Saved " + id + ".");
    }

    private void searchStudents() {
        printList(service.searchByName(readLine("Name contains: ")));
    }

    private void updateStudent() {
        String id = readLine("ID to update: ").toUpperCase();
        var found = service.findById(id);
        if (found.isEmpty()) {
            out.println("No student with ID " + id);
            return;
        }
        printList(List.of(found.get()));
        String name = readLine("New name: ");
        String course = readLine("New course (" + String.join(", ", StudentService.COURSES) + "): ");
        int year = readInt("New year (1-4): ", 1, 4);
        int marks = readInt("New marks (0-100): ", 0, 100);
        service.update(id, name, course, year, marks);
        out.println("Updated " + id + ".");
    }

    private void deleteStudent() {
        String id = readLine("ID to delete: ").toUpperCase();
        if (service.findById(id).isEmpty()) {
            out.println("No student with ID " + id);
            return;
        }
        if (readLine("Delete " + id + "? (y/n): ").equalsIgnoreCase("y")) {
            service.delete(id);
            out.println("Deleted.");
        } else {
            out.println("Nothing deleted.");
        }
    }

    private void printSummary() {
        out.println("Students: " + service.count());
        out.printf("Class average: %.2f%n", service.average());
        out.println("Top three:");
        printList(service.topThree());
    }

    private void printList(List<Student> students) {
        if (students.isEmpty()) {
            out.println("No students.");
            return;
        }
        out.println(String.format("%-5s %-22s %-7s %s  %s", "ID", "Name", "Course", "Y", "Marks"));
        students.forEach(out::println);
    }

    /** Keeps asking until the user types a whole number in range. Typing "abc" never crashes the program. */
    int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the message
            }
            out.println("Please type a whole number from " + min + " to " + max + ".");
        }
    }

    String readLine(String prompt) {
        out.print(prompt);
        if (!in.hasNextLine()) {
            throw new IllegalStateException("Input ended.");
        }
        return in.nextLine().trim();
    }
}
