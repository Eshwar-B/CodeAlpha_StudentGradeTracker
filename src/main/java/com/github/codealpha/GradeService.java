package com.github.codealpha;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Pure business-logic layer for the Student Grade Tracker.
 * Manages students, grades, averages and class statistics. No console I/O &
 * mdash; reusable by console and web layers.
 */
public class GradeService {

    private final List<Student> students;
    private final GradeRepository repository;
    private int nextId = 1;

    public GradeService() {
        this(new GradeRepository());
    }

    public GradeService(GradeRepository repository) {
        this.students = new ArrayList<>();
        this.repository = repository;
        loadStudents();
        reseedId();
    }

    private void loadStudents() {
        List<Student> loaded = repository.loadStudents();
        if (loaded != null) {
            students.addAll(loaded);
        }
    }

    private void reseedId() {
        int max = 0;
        for (Student s : students) {
            try {
                int id = Integer.parseInt(s.getId());
                if (id > max) max = id;
            } catch (NumberFormatException ignored) {}
        }
        nextId = max + 1;
    }

    /* ---------------------------------------------------------------- students */

    public List<Student> getStudents() {
        return new ArrayList<>(students);
    }

    public Student findStudent(String id) {
        for (Student s : students) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }

    public Student findStudentByName(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    public ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return ValidationResult.error("Student name cannot be empty.");
        }
        return ValidationResult.ok(name.trim());
    }

    public ValidationResult validateGrade(double grade) {
        if (grade < 0 || grade > 100) {
            return ValidationResult.error("Grade must be between 0 and 100.");
        }
        return ValidationResult.ok(String.valueOf(grade));
    }

    /**
     * Add a new student. Returns the created student or an error result.
     */
    public Result<Student> addStudent(String name) {
        ValidationResult vr = validateName(name);
        if (!vr.ok) return Result.error(vr.message);
        if (findStudentByName(name) != null) {
            return Result.error("A student named \"" + name + "\" already exists.");
        }
        Student student = new Student(String.valueOf(nextId++), vr.value);
        students.add(student);
        persist();
        return Result.success(student);
    }

    /**
     * Update a student's name.
     */
    public Result<Student> updateStudent(String id, String newName) {
        ValidationResult vr = validateName(newName);
        if (!vr.ok) return Result.error(vr.message);
        Student s = findStudent(id);
        if (s == null) return Result.error("Student not found.");
        // check duplicate (excluding self)
        Student dup = findStudentByName(vr.value);
        if (dup != null && !dup.getId().equals(id)) {
            return Result.error("A student named \"" + vr.value + "\" already exists.");
        }
        s.setName(vr.value);
        persist();
        return Result.success(s);
    }

    /**
     * Remove a student and all their grades.
     */
    public Result<Boolean> removeStudent(String id) {
        Student s = findStudent(id);
        if (s == null) return Result.error("Student not found.");
        boolean removed = students.remove(s);
        if (removed) persist();
        return Result.success(removed);
    }

    /* ---------------------------------------------------------------- grades */

    public Result<Student> addGrade(String studentId, double grade) {
        ValidationResult vr = validateGrade(grade);
        if (!vr.ok) return Result.error(vr.message);
        Student s = findStudent(studentId);
        if (s == null) return Result.error("Student not found.");
        if (!s.addGrade(grade)) return Result.error("Invalid grade.");
        persist();
        return Result.success(s);
    }

    public Result<Student> editGrade(String studentId, int gradeIndex, double newGrade) {
        ValidationResult vr = validateGrade(newGrade);
        if (!vr.ok) return Result.error(vr.message);
        Student s = findStudent(studentId);
        if (s == null) return Result.error("Student not found.");
        if (!s.editGrade(gradeIndex, newGrade)) {
            return Result.error("Grade index out of range.");
        }
        persist();
        return Result.success(s);
    }

    public Result<Student> removeGrade(String studentId, int gradeIndex) {
        Student s = findStudent(studentId);
        if (s == null) return Result.error("Student not found.");
        if (!s.removeGrade(gradeIndex)) {
            return Result.error("Grade index out of range.");
        }
        persist();
        return Result.success(s);
    }

    /* ---------------------------------------------------------------- statistics */

    public double getClassAverage() {
        if (students.isEmpty()) return 0.0;
        double total = 0;
        int count = 0;
        for (Student s : students) {
            for (double g : s.getGrades()) {
                total += g;
                count++;
            }
        }
        return count == 0 ? 0.0 : total / count;
    }

    public int getTotalGradeCount() {
        int total = 0;
        for (Student s : students) total += s.gradeCount();
        return total;
    }

    public int getStudentsWithNoGrades() {
        int total = 0;
        for (Student s : students) if (s.gradeCount() == 0) total++;
        return total;
    }

    /**
     * Student with the highest average (among those with grades).
     */
    public Student getHighestPerforming() {
        Student best = null;
        double bestAvg = -1;
        for (Student s : students) {
            if (s.gradeCount() == 0) continue;
            double avg = s.getAverage();
            if (avg > bestAvg) {
                bestAvg = avg;
                best = s;
            }
        }
        return best;
    }

    /**
     * Student with the lowest average (among those with grades).
     */
    public Student getLowestPerforming() {
        Student worst = null;
        double worstAvg = 101;
        for (Student s : students) {
            if (s.gradeCount() == 0) continue;
            double avg = s.getAverage();
            if (avg < worstAvg) {
                worstAvg = avg;
                worst = s;
            }
        }
        return worst;
    }

    /**
     * Highest single grade across all students.
     */
    public double getHighestGrade() {
        double max = 0;
        boolean any = false;
        for (Student s : students) {
            for (double g : s.getGrades()) {
                if (!any || g > max) max = g;
                any = true;
            }
        }
        return any ? max : 0;
    }

    /**
     * Lowest single grade across all students.
     */
    public double getLowestGrade() {
        double min = 101;
        boolean any = false;
        for (Student s : students) {
            for (double g : s.getGrades()) {
                if (!any || g < min) min = g;
                any = true;
            }
        }
        return any ? min : 0;
    }

    public Stats getStats() {
        int totalStudents = students.size();
        int totalGrades = getTotalGradeCount();
        int noGrades = getStudentsWithNoGrades();
        double classAvg = getClassAverage();
        Student highest = getHighestPerforming();
        Student lowest = getLowestPerforming();
        return new Stats(totalStudents, totalGrades, noGrades, classAvg,
                highest == null ? null : highest.getName(),
                highest == null ? 0 : highest.getAverage(),
                lowest == null ? null : lowest.getName(),
                lowest == null ? 0 : lowest.getAverage(),
                getHighestGrade(), getLowestGrade());
    }

    /* ---------------------------------------------------------------- persistence */

    private void persist() {
        repository.saveStudents(new ArrayList<>(students));
    }

    public void forcePersist() {
        persist();
    }

    /* ---------------------------------------------------------------- result types */

    public static class ValidationResult {
        public final boolean ok;
        public final String message;
        public final String value;
        private ValidationResult(boolean ok, String message, String value) {
            this.ok = ok;
            this.message = message;
            this.value = value;
        }
        public static ValidationResult ok(String value) {
            return new ValidationResult(true, null, value);
        }
        public static ValidationResult error(String message) {
            return new ValidationResult(false, message, null);
        }
    }

    public static class Result<T> {
        public final boolean ok;
        public final T value;
        public final String error;
        private Result(boolean ok, T value, String error) {
            this.ok = ok;
            this.value = value;
            this.error = error;
        }
        public static <T> Result<T> success(T value) {
            return new Result<>(true, value, null);
        }
        public static <T> Result<T> error(String error) {
            return new Result<>(false, null, error);
        }
    }

    public static class Stats {
        public final int totalStudents;
        public final int totalGrades;
        public final int studentsWithNoGrades;
        public final double classAverage;
        public final String topStudentName;
        public final double topStudentAverage;
        public final String bottomStudentName;
        public final double bottomStudentAverage;
        public final double highestGrade;
        public final double lowestGrade;
        public Stats(int totalStudents, int totalGrades, int studentsWithNoGrades,
                     double classAverage, String topStudentName, double topStudentAverage,
                     String bottomStudentName, double bottomStudentAverage,
                     double highestGrade, double lowestGrade) {
            this.totalStudents = totalStudents;
            this.totalGrades = totalGrades;
            this.studentsWithNoGrades = studentsWithNoGrades;
            this.classAverage = classAverage;
            this.topStudentName = topStudentName;
            this.topStudentAverage = topStudentAverage;
            this.bottomStudentName = bottomStudentName;
            this.bottomStudentAverage = bottomStudentAverage;
            this.highestGrade = highestGrade;
            this.lowestGrade = lowestGrade;
        }
    }
}
