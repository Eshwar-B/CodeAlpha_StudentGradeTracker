package com.github.codealpha;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GradeTracker {
    private List<Student> students;
    private Scanner scanner;

    public GradeTracker() {
        this.students = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter student grade (0-100): ");
        double grade = 0;
        try {
            grade = Double.parseDouble(scanner.nextLine().trim());
            if (grade < 0 || grade > 100) {
                System.out.println("Error: Grade must be between 0 and 100. Setting to 0.");
                grade = 0;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid grade. Setting to 0.");
        }

        students.add(new Student(name, grade));
        System.out.println("Student added successfully!\n");
    }

    public void displayReport() {
        if (students.isEmpty()) {
            System.out.println("\nNo students found. Add students first.\n");
            return;
        }

        System.out.println("\n=== Student Grade Summary Report ===");
        System.out.printf("%-15s %-10s %-10s %-10s %-10s%n", "Name", "Grade", "Avg", "High", "Low");

        double total = 0;
        double highest = students.get(0).getGrade();
        double lowest = students.get(0).getGrade();

        for (Student s : students) {
            total += s.getGrade();
            if (s.getGrade() > highest) highest = s.getGrade();
            if (s.getGrade() < lowest) lowest = s.getGrade();
        }

        double average = total / students.size();

        for (Student s : students) {
            System.out.printf("%-15s %-10.2f%n", s.getName(), s.getGrade());
        }

        System.out.println("-----------------------------------");
        System.out.printf("Class Average:   %.2f%n", average);
        System.out.printf("Highest Score:   %.2f%n", highest);
        System.out.printf("Lowest Score:    %.2f%n", lowest);
        System.out.printf("Total Students:  %d%n", students.size());
        System.out.println("=====================================\n");
    }

    public void findHighestAndLowest() {
        if (students.isEmpty()) {
            System.out.println("No students in the system.\n");
            return;
        }

        Student highest = students.get(0);
        Student lowest = students.get(0);

        for (Student s : students) {
            if (s.getGrade() > highest.getGrade()) {
                highest = s;
            }
            if (s.getGrade() < lowest.getGrade()) {
                lowest = s;
            }
        }

        System.out.println("\n=== Highest and Lowest Scores ===");
        System.out.println("Highest: " + highest.getName() + " - " + String.format("%.2f", highest.getGrade()));
        System.out.println("Lowest:  " + lowest.getName() + " - " + String.format("%.2f", lowest.getGrade()) + "\n");
    }

    public void removeStudent() {
        System.out.print("Enter student name to remove: ");
        String name = scanner.nextLine().trim();

        boolean removed = students.removeIf(s -> s.getName().equalsIgnoreCase(name));

        if (removed) {
            System.out.println("Student removed successfully.\n");
        } else {
            System.out.println("Student not found.\n");
        }
    }

    public static void main(String[] args) {
        GradeTracker tracker = new GradeTracker();
        int choice = 0;

        do {
            System.out.println("=== Student Grade Tracker Menu ===");
            System.out.println("1. Add Student");
            System.out.println("2. Display Report");
            System.out.println("3. Find Highest and Lowest");
            System.out.println("4. Remove Student");
            System.out.println("5. Exit");
            System.out.print("Enter your choice (1-5): ");

            try {
                choice = Integer.parseInt(tracker.scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number 1-5.\n");
                continue;
            }

            switch (choice) {
                case 1:
                    tracker.addStudent();
                    break;
                case 2:
                    tracker.displayReport();
                    break;
                case 3:
                    tracker.findHighestAndLowest();
                    break;
                case 4:
                    tracker.removeStudent();
                    break;
                case 5:
                    System.out.println("Goodbye! Thank you for using Student Grade Tracker.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1-5.\n");
            }
        } while (choice != 5);
    }
}