package com.github.codealpha;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface for the Student Grade Tracker.
 * Delegates all business logic to {@link GradeService}.
 */
public class GradeConsoleApp {

    private final GradeService service;
    private final Scanner scanner;

    public GradeConsoleApp() {
        this.service = new GradeService();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printWelcome();
        int choice;
        do {
            printMenu();
            System.out.print("\nEnter your choice (1-8): ");
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = 0;
            }
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> listStudents();
                case 3 -> addGrade();
                case 4 -> editGrade();
                case 5 -> removeGrade();
                case 6 -> viewStudent();
                case 7 -> viewClassSummary();
                case 8 -> printGoodbye();
                default -> printError("Invalid choice. Please enter 1-8.");
            }
        } while (choice != 8);
        scanner.close();
    }

    /* ---------------------------------------------------------------- actions */

    private void addStudent() {
        printHeader("ADD STUDENT");
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();
        GradeService.Result<Student> result = service.addStudent(name);
        if (result.ok) {
            printSuccess("Student added (ID: " + result.value.getId() + ").");
        } else {
            printError(result.error);
        }
    }

    private void listStudents() {
        printHeader("STUDENT LIST");
        List<Student> students = service.getStudents();
        if (students.isEmpty()) {
            printInfo("No students in the system.");
        } else {
            System.out.printf("%-6s %-25s %-10s %-10s %-10s%n",
                    "ID", "NAME", "GRADES", "AVG", "HIGH");
            printSeparator(66);
            for (Student s : students) {
                System.out.printf("%-6s %-25s %-10d %-10.2f %-10.2f%n",
                        s.getId(), truncate(s.getName(), 25), s.gradeCount(),
                        s.getAverage(), s.getHighest());
            }
        }
        printFooter();
    }

    private void addGrade() {
        printHeader("ADD GRADE");
        try {
            System.out.print("Enter student ID: ");
            String id = scanner.nextLine().trim();
            Student s = service.findStudent(id);
            if (s == null) {
                printError("Student not found.");
                return;
            }
            System.out.print("Enter grade (0-100): ");
            double grade = Double.parseDouble(scanner.nextLine().trim());
            GradeService.Result<Student> result = service.addGrade(id, grade);
            if (result.ok) {
                printSuccess("Grade " + grade + " added to " + s.getName());
            } else {
                printError(result.error);
            }
        } catch (NumberFormatException e) {
            printError("Invalid grade.");
        }
    }

    private void editGrade() {
        printHeader("EDIT GRADE");
        try {
            System.out.print("Enter student ID: ");
            String id = scanner.nextLine().trim();
            Student s = service.findStudent(id);
            if (s == null || s.gradeCount() == 0) {
                printError("Student not found or has no grades.");
                return;
            }
            System.out.print("Enter grade index to edit (0-based): ");
            int index = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter new grade (0-100): ");
            double newGrade = Double.parseDouble(scanner.nextLine().trim());
            GradeService.Result<Student> result = service.editGrade(id, index, newGrade);
            if (result.ok) {
                printSuccess("Grade updated.");
            } else {
                printError(result.error);
            }
        } catch (NumberFormatException e) {
            printError("Invalid input.");
        }
    }

    private void removeGrade() {
        printHeader("REMOVE GRADE");
        try {
            System.out.print("Enter student ID: ");
            String id = scanner.nextLine().trim();
            Student s = service.findStudent(id);
            if (s == null || s.gradeCount() == 0) {
                printError("Student not found or has no grades.");
                return;
            }
            System.out.print("Enter grade index to remove (0-based): ");
            int index = Integer.parseInt(scanner.nextLine().trim());
            GradeService.Result<Student> result = service.removeGrade(id, index);
            if (result.ok) {
                printSuccess("Grade removed.");
            } else {
                printError(result.error);
            }
        } catch (NumberFormatException e) {
            printError("Invalid input.");
        }
    }

    private void viewStudent() {
        printHeader("STUDENT DETAILS");
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine().trim();
        Student s = service.findStudent(id);
        if (s == null) {
            printError("Student not found.");
            return;
        }
        System.out.println("ID:        " + s.getId());
        System.out.println("Name:      " + s.getName());
        System.out.println("Grades:    " + (s.gradeCount() == 0 ? "none" : s.getGrades()));
        System.out.printf("Average:   %.2f%n", s.getAverage());
        System.out.printf("Highest:   %.2f%n", s.getHighest());
        System.out.printf("Lowest:    %.2f%n", s.getLowest());
        printFooter();
    }

    private void viewClassSummary() {
        printHeader("CLASS SUMMARY");
        GradeService.Stats st = service.getStats();
        System.out.println("Total students:   " + st.totalStudents);
        System.out.println("Total grades:     " + st.totalGrades);
        System.out.println("No grades yet:    " + st.studentsWithNoGrades);
        System.out.printf("Class average:    %.2f%n", st.classAverage);
        System.out.println("Highest grade:    " + st.highestGrade);
        System.out.println("Lowest grade:     " + st.lowestGrade);
        if (st.topStudentName != null) {
            System.out.println("Top student:      " + st.topStudentName + " (avg " +
                    String.format("%.2f", st.topStudentAverage) + ")");
        }
        if (st.bottomStudentName != null) {
            System.out.println("Lowest student:   " + st.bottomStudentName + " (avg " +
                    String.format("%.2f", st.bottomStudentAverage) + ")");
        }
        printFooter();
    }

    /* ---------------------------------------------------------------- printing */

    private void printWelcome() {
        System.out.println("\n+==========================================================+");
        System.out.println("|     STUDENT GRADE TRACKER v2.0                           |");
        System.out.println("|     Grades, averages & class performance                 |");
        System.out.println("+==========================================================+");
    }

    private void printMenu() {
        System.out.println("\n+----------------------------------------------------------+");
        System.out.println("|                  GRADE TRACKER MENU                     |");
        System.out.println("+----------------------------------------------------------+");
        System.out.println("|  1. Add Student                                          |");
        System.out.println("|  2. List Students                                        |");
        System.out.println("|  3. Add Grade                                            |");
        System.out.println("|  4. Edit Grade                                           |");
        System.out.println("|  5. Remove Grade                                         |");
        System.out.println("|  6. View Student Details                                 |");
        System.out.println("|  7. View Class Summary                                   |");
        System.out.println("|  8. Exit                                                 |");
        System.out.println("+----------------------------------------------------------+");
    }

    private void printHeader(String title) {
        System.out.println("\n+----------------------------------------------------------+");
        System.out.printf("| %-54s |%n", title);
        System.out.println("+----------------------------------------------------------+");
    }

    private void printFooter() {
        System.out.println("+----------------------------------------------------------+\n");
    }

    private void printSeparator(int length) {
        System.out.println("-".repeat(length));
    }

    private void printSuccess(String msg) {
        System.out.println("✅  " + msg);
    }

    private void printError(String msg) {
        System.out.println("❌  " + msg);
    }

    private void printInfo(String msg) {
        System.out.println("ℹ️   " + msg);
    }

    private void printGoodbye() {
        System.out.println("\n+==========================================================+");
        System.out.println("|  Thank you for using Student Grade Tracker!              |");
        System.out.println("|  Goodbye!                                                |");
        System.out.println("+==========================================================+\n");
    }

    private String truncate(String str, int maxLen) {
        if (str == null) return "";
        return str.length() > maxLen ? str.substring(0, maxLen - 3) + "..." : str;
    }

    public static void main(String[] args) {
        GradeConsoleApp app = new GradeConsoleApp();
        app.run();
    }
}
