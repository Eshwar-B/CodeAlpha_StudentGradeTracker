package com.github.codealpha;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GradeService}: student CRUD, grade add/edit/remove,
 * averages, highest/lowest, and class statistics. Each test uses an isolated
 * temporary data directory.
 */
class GradeServiceTest {

    private GradeService service;

    @BeforeEach
    void setUp(@TempDir Path tmpDir) {
        service = new GradeService(new GradeRepository(tmpDir.toString()));
    }

    /* ---------------------------------------------------------------- students */

    @Test
    void addStudentSucceeds() {
        GradeService.Result<Student> r = service.addStudent("Alice");
        assertTrue(r.ok);
        assertNotNull(r.value);
        assertEquals("Alice", r.value.getName());
        assertNotNull(r.value.getId());
    }

    @Test
    void addStudentRejectsEmptyName() {
        GradeService.Result<Student> r = service.addStudent("   ");
        assertFalse(r.ok);
        assertNotNull(r.error);
    }

    @Test
    void addStudentRejectsDuplicate() {
        service.addStudent("Bob");
        GradeService.Result<Student> r = service.addStudent("Bob");
        assertFalse(r.ok);
    }

    @Test
    void updateStudentName() {
        GradeService.Result<Student> add = service.addStudent("Carol");
        GradeService.Result<Student> upd = service.updateStudent(add.value.getId(), "Caroline");
        assertTrue(upd.ok);
        assertEquals("Caroline", service.findStudent(add.value.getId()).getName());
    }

    @Test
    void removeStudent() {
        GradeService.Result<Student> add = service.addStudent("Dan");
        GradeService.Result<Boolean> rem = service.removeStudent(add.value.getId());
        assertTrue(rem.ok);
        assertNull(service.findStudent(add.value.getId()));
    }

    /* ---------------------------------------------------------------- grades */

    @Test
    void addGradeValid() {
        GradeService.Result<Student> add = service.addStudent("Eve");
        GradeService.Result<Student> g = service.addGrade(add.value.getId(), 85.5);
        assertTrue(g.ok);
        Student s = service.findStudent(add.value.getId());
        assertEquals(1, s.gradeCount());
        assertTrue(s.getGrades().contains(85.5));
    }

    @Test
    void addGradeRejectsOutOfRange() {
        GradeService.Result<Student> add = service.addStudent("Eve");
        assertFalse(service.addGrade(add.value.getId(), -5).ok);
        assertFalse(service.addGrade(add.value.getId(), 101).ok);
    }

    @Test
    void editGradeReplaces() {
        GradeService.Result<Student> add = service.addStudent("Frank");
        service.addGrade(add.value.getId(), 70.0);
        GradeService.Result<Student> g = service.editGrade(add.value.getId(), 0, 90.0);
        assertTrue(g.ok);
        Student s = service.findStudent(add.value.getId());
        assertEquals(1, s.gradeCount());
        assertEquals(90.0, s.getGrades().get(0));
    }

    @Test
    void editGradeRejectsBadIndex() {
        GradeService.Result<Student> add = service.addStudent("Frank");
        service.addGrade(add.value.getId(), 70.0);
        assertFalse(service.editGrade(add.value.getId(), 5, 80.0).ok);
    }

    @Test
    void removeGrade() {
        GradeService.Result<Student> add = service.addStudent("Grace");
        service.addGrade(add.value.getId(), 80.0);
        service.addGrade(add.value.getId(), 90.0);
        GradeService.Result<Student> g = service.removeGrade(add.value.getId(), 0);
        assertTrue(g.ok);
        Student s = service.findStudent(add.value.getId());
        assertEquals(1, s.gradeCount());
        assertEquals(90.0, s.getGrades().get(0));
    }

    /* ---------------------------------------------------------------- averages */

    @Test
    void studentAverage() {
        GradeService.Result<Student> add = service.addStudent("Heidi");
        service.addGrade(add.value.getId(), 80.0);
        service.addGrade(add.value.getId(), 100.0);
        Student s = service.findStudent(add.value.getId());
        assertEquals(90.0, s.getAverage());
    }

    @Test
    void studentWithNoGradesAverageIsZero() {
        GradeService.Result<Student> add = service.addStudent("Ivan");
        Student s = service.findStudent(add.value.getId());
        assertEquals(0, s.gradeCount());
        assertEquals(0.0, s.getAverage());
    }

    /* ---------------------------------------------------------------- class stats */

    @Test
    void classAverageAndCounts() {
        service.addStudent("A");
        service.addStudent("B");
        service.addGrade(findId("A"), 80.0);
        service.addGrade(findId("B"), 100.0);
        GradeService.Stats st = service.getStats();
        assertEquals(2, st.totalStudents);
        assertEquals(2, st.totalGrades);
        assertEquals(90.0, st.classAverage);
    }

    @Test
    void highestAndLowestPerforming() {
        service.addStudent("X");
        service.addStudent("Y");
        service.addGrade(findId("X"), 50.0);
        service.addGrade(findId("Y"), 90.0);
        GradeService.Stats st = service.getStats();
        assertEquals("Y", st.topStudentName);
        assertEquals("X", st.bottomStudentName);
    }

    @Test
    void highestAndLowestSingleGrade() {
        service.addStudent("P");
        service.addGrade(findId("P"), 30.0);
        service.addGrade(findId("P"), 70.0);
        GradeService.Stats st = service.getStats();
        assertEquals(70.0, st.highestGrade);
        assertEquals(30.0, st.lowestGrade);
    }

    @Test
    void emptyClassStats() {
        GradeService.Stats st = service.getStats();
        assertEquals(0, st.totalStudents);
        assertEquals(0, st.totalGrades);
        assertEquals(0.0, st.classAverage);
    }

    /* ---------------------------------------------------------------- helpers */

    private String findId(String name) {
        for (Student s : service.getStudents()) {
            if (s.getName().equals(name)) return s.getId();
        }
        return null;
    }
}
