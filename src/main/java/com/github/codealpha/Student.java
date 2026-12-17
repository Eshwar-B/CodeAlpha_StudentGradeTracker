package com.github.codealpha;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a student with a name and a list of grades (0&ndash;100).
 * Provides per-student average calculation and grade management.
 */
public class Student {
    private String id;
    private String name;
    private final List<Double> grades;

    public Student() {
        this.id = "";
        this.name = "";
        this.grades = new ArrayList<>();
    }

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
        this.grades = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? "" : name.trim(); }

    public List<Double> getGrades() { return new ArrayList<>(grades); }

    public void setGrades(List<Double> grades) {
        this.grades.clear();
        if (grades != null) this.grades.addAll(grades);
    }

    /**
     * Adds a grade after validating it is in the 0&ndash;100 range.
     * @return true if added, false if invalid
     */
    public boolean addGrade(double grade) {
        if (grade < 0 || grade > 100) return false;
        grades.add(grade);
        return true;
    }

    /**
     * Replaces the grade at the given index after validation.
     * @return true if replaced, false if index invalid or grade invalid
     */
    public boolean editGrade(int index, double grade) {
        if (index < 0 || index >= grades.size()) return false;
        if (grade < 0 || grade > 100) return false;
        grades.set(index, grade);
        return true;
    }

    /**
     * Removes the grade at the given index.
     * @return true if removed, false if index invalid
     */
    public boolean removeGrade(int index) {
        if (index < 0 || index >= grades.size()) return false;
        grades.remove(index);
        return true;
    }

    public int gradeCount() { return grades.size(); }

    /**
     * Average of all grades, or 0 if no grades.
     */
    public double getAverage() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (double g : grades) sum += g;
        return sum / grades.size();
    }

    /**
     * Highest grade, or 0 if no grades.
     */
    public double getHighest() {
        if (grades.isEmpty()) return 0.0;
        double max = grades.get(0);
        for (double g : grades) if (g > max) max = g;
        return max;
    }

    /**
     * Lowest grade, or 0 if no grades.
     */
    public double getLowest() {
        if (grades.isEmpty()) return 0.0;
        double min = grades.get(0);
        for (double g : grades) if (g < min) min = g;
        return min;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(id, student.id) &&
               Objects.equals(name, student.name) &&
               Objects.equals(grades, student.grades);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, grades);
    }

    @Override
    public String toString() {
        return "Student{id='" + id + "', name='" + name + "', grades=" + grades +
               ", average=" + String.format("%.2f", getAverage()) + "}";
    }
}
