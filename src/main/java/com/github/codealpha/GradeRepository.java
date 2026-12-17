package com.github.codealpha;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * File-based persistence for students using JSON (Gson). Changes survive
 * application restarts. The data directory can be customized for test isolation.
 */
public class GradeRepository {

    private String dataDir = "data";
    private String studentsFile;

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Type studentListType = new TypeToken<List<Student>>() {}.getType();

    public GradeRepository() {
        this("data");
    }

    public GradeRepository(String dataDir) {
        this.dataDir = dataDir;
        this.studentsFile = dataDir + "/students.json";
        ensureDataDir();
    }

    private void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(dataDir));
        } catch (IOException e) {
            System.err.println("Could not create data directory: " + e.getMessage());
        }
    }

    public List<Student> loadStudents() {
        Path path = Paths.get(studentsFile);
        if (!Files.exists(path)) return new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(path)) {
            List<Student> list = gson.fromJson(reader, studentListType);
            return list == null ? new ArrayList<>() : list;
        } catch (IOException e) {
            System.err.println("Could not load students: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void saveStudents(List<Student> students) {
        ensureDataDir();
        Path path = Paths.get(studentsFile);
        Path temp = Paths.get(studentsFile + ".tmp");
        try (Writer writer = Files.newBufferedWriter(temp)) {
            gson.toJson(students, studentListType, writer);
        } catch (IOException e) {
            System.err.println("Could not save students: " + e.getMessage());
            return;
        }
        moveAtomic(temp, path);
    }

    private void moveAtomic(Path temp, Path target) {
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                System.err.println("Could not finalize save: " + ex.getMessage());
            }
        }
    }
}
