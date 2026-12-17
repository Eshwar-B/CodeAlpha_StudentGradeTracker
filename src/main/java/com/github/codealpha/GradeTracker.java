package com.github.codealpha;

/**
 * Original entry-point class preserved for backwards compatibility.
 * Delegates to {@link GradeConsoleApp}, which uses the refactored
 * {@link GradeService} business-logic layer.
 */
public class GradeTracker {
    public static void main(String[] args) {
        GradeConsoleApp app = new GradeConsoleApp();
        app.run();
    }
}
