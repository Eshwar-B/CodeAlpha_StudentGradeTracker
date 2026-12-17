# CodeAlpha_StudentGradeTracker

Student Grade Tracker — CodeAlpha Java Programming Internship Project

A console + web student grade management application that lets users register
students, add/edit/remove grades (0–100), calculate individual and class
averages, identify highest and lowest performing students, and view a class
summary report. All student data and grades are persisted to disk so data
survives application restarts.

Built as a single self-contained Java application with an embedded HTTP server
and a vanilla HTML/CSS/JS frontend — no external application server or database
required.

---

## Features

| Feature | Description |
|---------|-------------|
| 👨‍🎓 Add student | Register a new student (duplicate names rejected) |
| 📋 List students | View all students with grade counts, average, highest, lowest |
| ➕ Add grade | Add a grade (0–100) to a student |
| ✏️ Edit grade | Replace an existing grade by index |
| ➖ Remove grade | Remove a grade by index |
| 🧮 Individual average | Per-student average grade (0 if no grades) |
| 📊 Class average | Overall average across all students and grades |
| 🏆 Highest / lowest | Top and bottom performing students by average |
| 🎯 Highest / lowest grade | Single highest and lowest grade across the class |
| ⚠️ Grade validation | Marks must be 0–100; invalid scores rejected |
| 📭 Empty-state handling | Students with no grades and empty class handled gracefully |
| 💾 File persistence | Students saved to `data/students.json`; survives restarts |
| 💻 Console UI | Original menu-driven console application still works |
| 🌐 Web UI | Modern responsive browser interface |

---

## Technologies used

- **Java 21** (compiles/runs on Java 24)
- **Maven 3.9.9** (build)
- **Gson 2.10.1** — JSON file persistence
- **JUnit 5 (junit-jupiter 5.10.0)** — unit testing
- **`com.sun.net.httpserver.HttpServer`** — embedded HTTP server (built into the JDK)
- **Frontend:** vanilla HTML5 / CSS3 / JavaScript (no framework)

---

## Architecture overview

```
+---------------------+      HTTP/JSON API      +---------------------+
|  Browser (HTML/JS)  | <=====================> |  GradeServer        |
|  (webapp/)          |                         |  (embedded HttpServer)|
+---------------------+                         +---------------------+
                                                          |
                                                          v
                                                  +---------------------+
                                                  |  GradeService       |
                                                  |  (students, grades, |
                                                  |   averages, stats)  |
                                                  +---------------------+
                                                          |
                                                          v
                                                  +---------------------+
                                                  |  GradeRepository    |
                                                  |  (JSON file I/O)    |
                                                  +---------------------+
                                                          |
                                                          v
                                                  data/students.json
```

- `Student` — name + list of grades (0–100), with average/highest/lowest
- `GradeService` — add/update/remove students, add/edit/remove grades, class
  statistics (no console I/O)
- `GradeRepository` — JSON persistence via Gson
- `GradeServer` — REST API + static frontend server
- `GradeConsoleApp` / `GradeTracker` — original console menu

---

## Project structure

```
student_grade_tracker/
├── pom.xml
├── README.md
├── start.sh                  # POSIX startup script
├── start.bat                 # Windows startup script
├── src/
│   ├── main/
│   │   ├── java/com/github/codealpha/
│   │   │   ├── Student.java
│   │   │   ├── GradeService.java      # grade business logic
│   │   │   ├── GradeRepository.java   # JSON persistence
│   │   │   ├── GradeServer.java       # embedded HTTP server + REST API
│   │   │   ├── GradeConsoleApp.java   # console menu UI
│   │   │   └── GradeTracker.java      # original entry point (thin wrapper)
│   │   └── resources/
│   │       └── webapp/
│   │           ├── index.html
│   │           ├── style.css
│   │           └── app.js
│   └── test/
│       └── java/com/github/codealpha/
│           └── GradeServiceTest.java  # 16 unit tests
└── data/                     # created at runtime: students.json
```

---

## Prerequisites

- **Java JDK 21 or newer** (tested with Java 24)
- **Maven 3.9.9** (or any recent Maven) — for building and running tests
- Network access is required only the first time to download Maven dependencies (Gson, JUnit)

No external database or application server is required.

---

## Installation

From the project root:

```bash
# 1. Build (compiles, runs tests, packages a JAR)
mvn -q package

# 2. Run the web server
java -cp "target/classes;<gson-jar-path>" com.github.codealpha.GradeServer 8090

# 3. Open the frontend
#    http://localhost:8090/
```

The provided `start.bat` / `start.sh` scripts locate Java, Maven, and Gson
automatically and handle the build + startup:

```bash
# POSIX (Git Bash / macOS / Linux)
./start.sh              # default port 8090
./start.sh 9090         # custom port

# Windows
start.bat               # default port 8090
start.bat 9090          # custom port
```

---

## Configuration

No configuration file is required. Defaults:

| Item | Default |
|------|---------|
| Server port | 8090 |
| Data directory | `data/` |
| Grade range | 0 – 100 (inclusive) |

---

## Database setup

Persistence is file-based (JSON), so there is no database to install or
configure. On first startup, `data/students.json` is created automatically.

- To **reset all data** (empty student list), delete the `data/` folder and
  restart the application.
- To **back up**, copy `data/students.json`.

---

## Startup commands

```bash
# Build and run tests
mvn test

# Package
mvn package

# Start the web server (default port 8090)
java -cp "target/classes;<gson-jar>" com.github.codealpha.GradeServer

# Or use the convenience script
./start.sh            # POSIX
start.bat             # Windows
```

**Application URL:** http://localhost:8090/

---

## Test commands

```bash
mvn test
```

**Result (verified):** 16 tests run, 0 failures, 0 errors.

Tests cover: student add/update/remove, duplicate-name rejection, grade
add/edit/remove, out-of-range grade rejection, student average, students with
no grades, class average and counts, highest/lowest performing student, and
highest/lowest single grade.

---

## Feature usage instructions

1. **Open the app:** http://localhost:8090/
2. **Dashboard:** student count, total grades, class average, highest/lowest
   grade, and count of students with no grades.
3. **Students:** register a new student; view the student list with each
   student's grades, average, highest, and lowest.
4. **Class Summary:** manage grades (add / edit by index / remove by index)
   for any student by ID; see class-wide averages and top/bottom students.
5. **Console mode:** run `GradeConsoleApp` / `GradeTracker` for the original
   menu-driven terminal application.

---

## Sample demonstration workflow

1. `./start.sh` → opens http://localhost:8090/
2. Dashboard shows 0 students. Go to **Students**.
3. **Register a Student** → "Alice Smith" → student created (ID: 1).
4. Go to **Class Summary** → Manage Grades → student ID "1", action "Add
   Grade", grade "92.5" → Apply.
5. Add more grades for Alice (e.g. 88, 76). Her average updates.
6. Register a second student "Bob" and give him grades.
7. Class Summary shows class average, top student, bottom student, highest
   and lowest grade.
8. Use **Edit Grade** to change one of Alice's grades, or **Remove Grade** to
   delete one; watch the average and class stats update.

---

## Troubleshooting

| Problem | Likely cause | Fix |
|---------|--------------|-----|
| `Could not find java` | Java not on PATH / JAVA_HOME not set | Set JAVA_HOME or install JDK 21+ |
| `Could not find maven (mvn)` | Maven not installed | Install Maven or use the wrapper under `~/.m2/wrapper/...` |
| `Could not find gson jar` | Dependencies not downloaded | Run `mvn package` once to fetch Gson |
| `Grade must be between 0 and 100` | Invalid grade entered | Enter a grade in the 0–100 range |
| `Grade index out of range` | Index doesn't exist for that student | Use a valid 0-based grade index |
| Port already in use | Another app on 8090 | Use `./start.sh <other-port>` |

---

## Known limitations

- Single-user demo: one shared student list, no authentication or multi-user
  support.
- Student IDs are sequential; deleting a student does not reuse its ID.
- Grades are identified by 0-based index in the edit/remove UI.
- No export/import of grade data beyond the JSON file.

---

## Deployment instructions

This is a localhost demonstration application. To make it reachable on a
network, bind the server to `0.0.0.0` instead of localhost (modify
`GradeServer`) and open the chosen port on the firewall. Do **not** expose it
to the internet without authentication — there is no access control.

No paid services or subscriptions are required. Do not deploy to paid tiers
or create paid resources.

---

## API documentation

All endpoints return JSON. Base path: `/api`.

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/students` | GET | List all students |
| `/api/students` | POST | Add a student (body: name) |
| `/api/student?id=...` | GET | Get a student by ID |
| `/api/student?id=...` | PUT | Update a student's name (body: name) |
| `/api/student?id=...` | DELETE | Remove a student |
| `/api/grade` | POST | Add/edit/remove a grade (body: studentId, grade, index, action) |
| `/api/stats` | GET | Class statistics |

Example add-student request:

```json
POST /api/students
{
  "name": "Alice Smith"
}
```

Example add-grade request:

```json
POST /api/grade
{
  "studentId": "1",
  "grade": 92.5,
  "action": "add"
}
```

---

## Screenshot section

> Genuine screenshots of the running application can be captured by starting
> the server (`./start.sh`) and opening http://localhost:8090/ in a browser.
> The dashboard shows student/grade counts and class average; the Students
> page lists each student with averages; the Class Summary page lets you add,
> edit, and remove grades and shows top/bottom students and highest/lowest
> grades.

---

## License

Created for the CodeAlpha Java Programming Internship as a learning example.
