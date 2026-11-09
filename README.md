# Department Course Timetable Management System

A Java console application designed to help department coordinators generate and manage weekly course timetables while considering instructor availability, room availability, and scheduling constraints.

## Team

| Name | GitHub |
|---|---|
| Halil İbrahim Demir | [@Halibosachi](https://github.com/Halibosachi) |
| Egemen Aslan Emiroğlu | [@emirogluegemen](https://github.com/emirogluegemen) |

## Requirements

- Java 21 or later (JDK)
- External libraries: None

## How to Compile and Run

From the repository root:

```bash
javac -d out src/*.java src/model/*.java
java -cp out Main
```

Alternatively, open the project folder in a Java-compatible IDE such as VS Code and run `src/Main.java` with the Java development tools configured.

## Input Files

| File | Format | Content |
|---|---|---|
| `data/courses.csv` | CSV | Course information and curriculum |
| `data/instructors.txt` | TXT | Instructor availability and preferences |
| `data/rooms.csv` | CSV | Classrooms, laboratories, capacity, and availability |
| `data/constraints.txt` | TXT | Special scheduling requests |

The expected file formats are described in Section 5 of `SRS-v2`.

**Code v1 note:** Input files are included as examples. Complete parsing and validation are planned for later code versions.

## Using the Application

The application displays the following console menu:

| Menu option | What it does |
|---|---|
| 1 | Load input data |
| 2 | Generate timetable automatically |
| 3 | View timetable by year group |
| 4 | View all scheduled sessions |
| 5 | View unscheduled sessions and warnings |
| 6 | Modify or remove an assignment |
| 7 | Generate classroom request email |
| 8 | Save timetable to file |
| 0 | Exit |

**Code v1 note:** The menu is operational, but most scheduling, data-loading, modification, and reporting features are currently placeholders or incomplete implementations.

## Outputs

The system is designed to save generated files in the `output/` directory, including:

- Weekly timetables
- Scheduled and unscheduled session reports
- Scheduling warnings
- Classroom request email drafts

Complete output generation is planned for later versions.

## Repository Structure

```text
docs/requirements/   SRS versions
docs/design/         SDD versions and diagram source files
docs/testing/        Test results (planned)
docs/checkpoints/    Checkpoint reports
data/                Sample input files
src/                 Main application and service classes
src/model/           Domain model classes
output/              Generated timetables and reports
```

## Versions

| Version | Tag | Date | Summary |
|---|---|---|---|
| Code v1 | `code-v1` (pending release) | Pending | Initial Java class skeleton, domain models, and runnable console menu |

The version table will be updated as new code versions are released.

## Known Limitations

- Automatic timetable generation is not yet implemented.
- Hard and soft constraint-checking methods are currently stubs.
- CSV/TXT parsing and validation are not yet complete.
- Conflict reports and timetable modifications are not fully implemented.
- Sample input formats require final synchronization with the SRS.
- The planned greedy first-fit algorithm does not guarantee an optimal timetable.

## Documents

- SRS: `docs/requirements/`
- SDD and UML diagrams: `docs/design/`
- Test results (planned): `docs/testing/Test-Results.pdf`
- Checkpoint reports: `docs/checkpoints/`
