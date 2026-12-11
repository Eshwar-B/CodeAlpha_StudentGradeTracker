# CodeAlpha_GradeTracker

Java program to input and manage student grades, calculate statistics, and display summary reports.

## Features

- Add students with name and grade (0-100 validation)
- Display comprehensive summary report
- Calculate class average, highest, and lowest scores
- Remove students from the system
- Console-based interface

## Requirements

- Java 8 or higher

## Installation

1. Clone the repository
2. Navigate to the project directory
3. Compile: `javac src/com/github/codealpha/*.java`
4. Run: `java -cp src com.github.codealpha.GradeTracker`

## Usage

Run the program and follow the menu prompts:
1. **Add Student** - Enter student name and grade (0-100)
2. **Display Report** - View all students with class statistics
3. **Find Highest and Lowest** - Identify top and bottom performers
4. **Remove Student** - Delete a student by name
5. **Exit** - Quit the program

## Project Structure

```
src/com.github.codealpha/
├── Student.java      - Student data model
└── GradeTracker.java - Main application with CLI menu
```

## License

This project is for CodeAlpha internship purposes.