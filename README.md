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

Alternatively, open the project folder in a Java-compatible IDE such as VS Code and run `src/Main.java`.

## Input Files

| File | Format | Content |
|---|---|---|
| `data/courses.csv` | CSV | Course information, student counts, and theory/lab hours |
| `data/instructors.txt` | TXT | Instructor information and availability |
| `data/rooms.csv` | CSV | Room types, capacities, and availability |
| `data/constraints.txt` | TXT | Special scheduling requests |

The application loads and validates input files, creates the corresponding objects, and reports warnings for invalid records.

Detailed input formats are documented in the SRS under `docs/requirements/`.

## Using the Application

| Menu option | What it does |
|---|---|
| 1 | Load input data |
| 2 | Generate timetable automatically |
| 3 | View timetable by year group |
| 4 | View all scheduled sessions |
| 5 | View unscheduled sessions and warnings |
| 6 | Modify or remove an assignment (not yet implemented) |
| 7 | Generate classroom request email |
| 8 | Save timetable to file |
| 0 | Exit |

## Scheduling Algorithm

The application uses a Greedy First-Fit scheduling algorithm.

- Courses are divided into theory and laboratory sessions.
- Sessions with mandatory fixed-time requirements are processed first.
- Remaining sessions are processed in input order.
- The Scheduler searches for valid time slots and rooms.
- All nine hard constraints are checked before accepting an assignment.
- Sessions that cannot be placed are recorded as unscheduled.

The scheduling algorithm is implemented in `Scheduler.java`, while hard-constraint validation is handled by `ConstraintChecker.java`.

## Outputs

The application provides:

- Weekly timetables by year group
- Scheduled and unscheduled session reports
- Input validation warnings
- Classroom request email drafts
- Timetable export to `output/timetable.txt`

Generated output files are stored in the `output/` directory.

## Testing

Basic Scheduler tests and a standalone demonstration are available in the `tests/` directory.

### Compile the Tests

From the repository root, compile the application and test files together:

```bash
javac -d out src/*.java src/model/*.java tests/*.java
```

### Run Scheduler Tests

Run the automated scheduling tests:

```bash
java -cp out SchedulerTest
```

### Run Scheduler Demo

Run the standalone demonstration with scheduling constraints:

```bash
java -cp out SchedulerDemo
```

Test screenshots and integration evidence are stored in `docs/testing/`.

## Repository Structure

```text
data/                 Sample input files
docs/
    requirements/     SRS documents
    design/           SDD documents and UML diagrams
    testing/          Test evidence and screenshots
    checkpoints/      Checkpoint reports
src/                  Application and service classes
src/model/            Domain model classes
tests/                Scheduler tests and demo
output/               Generated reports
```


## Versions

| Version | Tag | Date | Summary |
|---|---|---|---|
| Code v1 | `code-v1` | 09.11.2026 | Initial Java class skeleton, domain models, and console menu |
| Code v2 | `code-v2` | 01.12.2026 | Implementation of all nine hard constraints |
| Code v3 | `code-v3` | 01.12.2026 | Greedy First-Fit scheduling, initial tests, and demonstration |
| Code v4 | `code-v4` | 01.12.2026 | Integrated input processing, scheduling, reporting, and application testing |

Release notes for each version are available on the [GitHub Releases page](https://github.com/Halibosachi/seng271-team18-timetable/releases).


## Known Limitations

- Manual assignment modification and removal are not yet implemented.
- Soft-constraint evaluation is not yet implemented.
- Unscheduled sessions currently receive generic failure reasons.
- Room-type requirements need further clarification.
- The Greedy First-Fit algorithm does not use backtracking and does not guarantee an optimal timetable.

## Documents

- SRS: `docs/requirements/`
- SDD and UML: `docs/design/`
- Test evidence: `docs/testing/`
- Checkpoint reports: `docs/checkpoints/`
