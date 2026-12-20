# Department Course Timetable Management System

A Java console application that helps department coordinators generate weekly course timetables, adjust assignments, and review scheduling conflicts.

## Team 18

| Name | GitHub |
|---|---|
| Halil İbrahim Demir | [@Halibosachi](https://github.com/Halibosachi) |
| Egemen Aslan Emiroğlu | [@emirogluegemen](https://github.com/emirogluegemen) |

## Requirements

- JDK 21 or later
- No external libraries required

## How to Compile and Run

Run both commands from the repository root so the application can find the `data/` directory.

```bash
javac -d out src/*.java src/model/*.java
java -cp out Main
```

Alternatively, open the project folder in a Java-compatible IDE such as VS Code and run `src/Main.java` with the repository root as the working directory.

**First run** — Select **1** to load the sample data, then **2** to generate the timetable. With the Code v5 sample files, expect **6 scheduled sessions, 2 unscheduled sessions, and 0 soft warnings**.

## Input Files

| File | Format | Content |
|---|---|---|
| `data/courses.csv` | CSV | Course information, student counts, and theory and laboratory hours |
| `data/instructors.txt` | TXT | Instructor information, availability, and preferred teaching times |
| `data/rooms.csv` | CSV | Room types, capacities, and availability |
| `data/constraints.txt` | TXT | Special requests such as `FIXED_TIME`, `SPECIFIC_ROOM`, and `LAB_BEFORE_THEORY` |

Use whole hours such as `9` or `09:00`. The application reports input warnings for invalid records. See [SRS v3, Section 5](docs/requirements/SRS-v3.pdf) for file formats.

## Using the Application

| Menu option | What it does |
|---|---|
| 1 | Load input data |
| 2 | Generate a weekly timetable |
| 3 | View the timetable for a year group (1–4) |
| 4 | View all scheduled sessions |
| 5 | Review unscheduled sessions, reasons, and warnings |
| 6 | Change the day, start time, or room of a scheduled session, or remove its assignment |
| 7 | Generate and save a classroom request email draft for a session marked `NO ROOM` |
| 8 | Save the current timetable and reports to a text file |
| 0 | Exit |

Option **6** preserves the original assignment if a proposed change violates a hard constraint. Successful changes and removals refresh the soft warnings. A removed session appears under `MANUAL_REMOVAL` in option **5**.

### Sample results

After generating the timetable with the supplied data, choose **5** to see why two sessions remain unscheduled.

| Session | Status | Reason |
|---|---|---|
| `SENG271-T` | `CONSTRAINT` | The instructor is unavailable on Monday, the required day (HC-07). |
| `SENG101-T` | `NO ROOM` | The session has 80 students, but the only classroom seats 70 (HC-05). |

Only `SENG101-T` appears in option **7** for this sample. The application displays the email draft and saves a copy locally. It does not send email.

## Scheduling Algorithm

The application uses Greedy First-Fit scheduling.

1. Split each course into theory and laboratory sessions according to its teaching hours.
2. Process fixed-time sessions first, preserving input order within each group.
3. For each remaining session, try hourly start times from Monday through Friday. Sessions must fit between 09:00 and 17:00.
4. For each valid time, try rooms in input order. Accept the first assignment that meets all nine hard constraints and any specific room requirement.
5. Record a reason for each unscheduled session, then evaluate soft constraints.

[Scheduler.java](src/Scheduler.java) searches for assignments. [ConstraintChecker.java](src/ConstraintChecker.java) checks conflicts, working hours, room capacity and type, instructor and room availability, and fixed times.

| Soft constraint | When a warning appears |
|---|---|
| SC-01 | A laboratory session precedes its theory session without an approved exception. |
| SC-02 | A session falls outside the instructor's preferred hours. |
| SC-03 | The last session of a year group's day can move earlier in the same room to close a gap. |
| SC-04 | A course's theory and laboratory sessions are not consecutive. |

## Outputs

| Menu option | File | Contents |
|---|---|---|
| 7 | `output/classroom_request_<sessionId>.txt` | Classroom request draft for the selected session |
| 8 | `output/timetable.txt` | Scheduled sessions, weekly timetables by year group, unscheduled sessions, and soft warnings |

## Testing

From the repository root, compile the application and tests together once.

```bash
javac -d out src/*.java src/model/*.java tests/*.java
```

Run each command separately and compare the console output with the expected result.

| Command | Expected result |
|---|---|
| `java -cp out SchedulerTest` | Both initial checks print `PASS`. Tests 1–5 print `true`, and the instructor preference warning clears after the valid change. |
| `java -cp out SchedulerAssignmentTest` | The final line reads `All 15 checks passed.` |
| `java -cp out SchedulerDemo` | The demo schedules 3 sessions and leaves 1 unscheduled. The warning count changes from 0 to 2 after a move, returns to 0 after restoration, and reaches 1 with the exception enabled. |

The tests and demo use their own sample sessions. Their counts differ from the main application's sample run.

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
output/               Generated reports and email drafts
```

## Versions

| Version | Tag | Date | Summary |
|---|---|---|---|
| Code v1 | `code-v1` | 09.11.2026 | Initial Java class skeleton, domain models, and console menu |
| Code v2 | `code-v2` | 01.12.2026 | Implementation of all nine hard constraints |
| Code v3 | `code-v3` | 01.12.2026 | Greedy First-Fit scheduling, initial tests, and demonstration |
| Code v4 | `code-v4` | 01.12.2026 | Integrated input processing, scheduling, reporting, and application testing |
| Code v5 | `code-v5` | 20.12.2026 | Manual assignment changes and removals, soft warnings, detailed failure reasons, and hour validation |

See [GitHub Releases](https://github.com/Halibosachi/seng271-team18-timetable/releases) for release notes.

## Known Limitations

- Greedy First-Fit does not revisit earlier assignments. Input order can affect how many sessions fit.
- Gap detection only checks whether moving the day's last session earlier in its current room would close the entire gap.
- Soft warnings highlight possible improvements. The coordinator can use option 6 to make adjustments manually.

## Documents

- [Software Requirements Specification v3](docs/requirements/SRS-v3.pdf)
- [Software Design Document v3](docs/design/SDD-v3.pdf)
- [UML class diagram v3](docs/design/class-diagram-v3.drawio)
- [Test evidence and screenshots](docs/testing/)
- [Checkpoint reports](docs/checkpoints/)
