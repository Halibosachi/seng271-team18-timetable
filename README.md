# Department Course Timetable Management System

A Java console application for department coordinators. It builds a weekly timetable for four year groups and explains why a session could not be scheduled.

**[Watch Demo Video (4 min 51 sec)](docs/SENG271-Team18-Demo-Final.mp4)**

[Code v6 release](https://github.com/Halibosachi/seng271-team18-timetable/releases/tag/code-v6) · [Final project report](docs/Final-Project-Report.pdf) · [Test results](docs/testing/Test-Results.pdf) · [Sample timetable](output/timetable.txt)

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

### First run

1. Choose **1** to load 12 courses, 7 instructors, 4 rooms and 5 special requests.
2. Choose **2** to generate the timetable. The 12 courses produce 17 sessions. The scheduler reports **16 scheduled sessions, 1 unscheduled session and 1 soft warning**.
3. Choose **3** and enter **2** to see the Year 2 timetable shown in the final report.
4. Choose **5** to [review the room shortage and the instructor preference warning](#sample-results).

## Input Files

| File | Format | Content |
|---|---|---|
| `data/courses.csv` | CSV | Course information, student counts, and theory and laboratory hours |
| `data/instructors.txt` | TXT | Instructor information, availability, and preferred teaching times |
| `data/rooms.csv` | CSV | Room types, capacities, and availability |
| `data/constraints.txt` | TXT | Special requests such as `FIXED_TIME`, `SPECIFIC_ROOM`, and `LAB_BEFORE_THEORY` |

Use whole hours such as `9` or `09:00`. For a `FIXED_TIME` request, a start time alone uses the session’s duration. An explicit range must match that duration. For example, `Friday 10:00` and `Friday 10:00-12:00` both specify the same two-hour slot for `SENG271-L`.

See [Section 5 of the final SRS](docs/requirements/SRS-final.pdf) for input formats and validation rules.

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

Option **5** shows two findings with the supplied data. Only the first prevents an assignment.

| Session | Result | Explanation |
|---|---|---|
| `SENG101-T` | Unscheduled · `NO ROOM` (HC-05) | The theory session needs 80 seats. C104 seats 45 and C105 seats 70. B202 seats 85 but is a laboratory. |
| `SENG315-T` | Scheduled · warning (SC-02) | The session runs on Monday from 09:00 to 12:00. The instructor prefers Wednesday or Thursday from 09:00 to 12:00. |

Option **7** lists only `SENG101-T` in this example. Select **1** to display the email draft and save a local copy. The application does not send email.

### Try a rejected move and a valid alternative

Start with the automatically generated timetable. Choose **6**, select `SENG315-T` and choose **1** to modify it.

| Day | Start hour | Room | Expected result |
|---|---|---|---|
| Monday | `9` | `2` (C105) | The application rejects the move because `SENG201-T` already uses C105. The original assignment in C104 stays in place. |
| Wednesday | `9` | `2` (C105) | The application moves the session to Wednesday 09:00–12:00 in C105. The SC-02 warning clears. |

Repeat the selection in option **6** for the second attempt. Choose **3** and enter **3** to check the Year 3 timetable. Option **5** now shows the same room shortage and no soft warnings.

## Scheduling Algorithm

[Scheduler](src/Scheduler.java) uses **Greedy First-Fit**. [ConstraintChecker](src/ConstraintChecker.java) checks each candidate time and room. The scheduler enforces nine hard constraints and reports four types of soft warnings.

1. Create a theory session, a lab session or both, depending on each course’s teaching hours.
2. Apply [special requests](src/model/SpecialRequest.java). If the same session requires two different fixed times or two different rooms, mark it as `CONSTRAINT` and skip the search. Option **5** explains the conflict. Identical input warnings for failed requests appear only once.
3. Process fixed-time sessions first, preserving input order within each group. Try only the requested slot for a fixed session. For other sessions, try hourly starts from Monday through Friday, keeping the entire session between 09:00 and 17:00.
4. For each valid time, try rooms in file order. If the session requires a specific room, consider only that room. Accept the first assignment that satisfies all nine hard constraints.
5. Record a reason for each unassigned session, then evaluate the scheduled sessions for soft warnings.

| Soft constraint | When a warning appears |
|---|---|
| SC-01 | A laboratory session precedes its theory session without an approved exception. |
| SC-02 | The instructor has listed preferred times, but no single preferred interval covers the entire session. |
| SC-03 | The last session of a year group's day can move earlier in the same room to close a gap. |
| SC-04 | A course's theory and laboratory sessions are not consecutive. |

## Outputs

| Menu option | File | Contents |
|---|---|---|
| 7 | `output/classroom_request_<sessionId>.txt` | Classroom request draft for the selected session |
| 8 | `output/timetable.txt` | Scheduled sessions, weekly timetables by year group, unscheduled sessions, and soft warnings |

Compare the [original timetable](output/timetable.txt) with the [timetable after the Wednesday move](output/timetable-after-edit.txt), or open the [sample classroom request](output/classroom_request_SENG101-T.txt). Option **8** overwrites `output/timetable.txt`. To keep both versions, save a separate copy before exporting again.

## Testing

The [test report](docs/testing/Test-Results.pdf) records 24 passing scenarios, including 13 that the team also checked manually. The three programs below use their own sample data.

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

## Repository Structure

```text
data/                 Sample input files
docs/
    Final-Project-Report.pdf
    requirements/     SRS documents
    design/           SDD documents, class diagrams and scheduling flowchart
    testing/          Test evidence and screenshots
    checkpoints/      Checkpoint reports
src/                  Application and service classes
src/model/            Domain model classes
tests/                Scheduler tests and demo
output/               Generated reports and email drafts
```

## Version History

| Version | Tag | Date | Summary |
|---|---|---|---|
| Code v1 | `code-v1` | 09.11.2026 | Initial Java class skeleton, domain models, and console menu |
| Code v2 | `code-v2` | 01.12.2026 | Implementation of all nine hard constraints |
| Code v3 | `code-v3` | 01.12.2026 | Greedy First-Fit scheduling, initial tests, and demonstration |
| Code v4 | `code-v4` | 01.12.2026 | Integrated input processing, scheduling, reporting, and application testing |
| Code v5 | `code-v5` | 20.12.2026 | Manual assignment changes and removals, soft warnings, detailed failure reasons, and hour validation |
| Code v6 | `code-v6` | 26.12.2026 | Sample data for all four year groups, detection of conflicting requests, stricter time and preference checks, and corrected report alignment |

[Compare Code v5 and v6](https://github.com/Halibosachi/seng271-team18-timetable/compare/code-v5...code-v6) · [All releases](https://github.com/Halibosachi/seng271-team18-timetable/releases)

## Known Limitations

- Greedy First-Fit does not revisit earlier assignments. Input order can affect how many sessions fit.
- Gap detection only checks whether moving the day's last session earlier in its current room would close the entire gap.
- Soft warnings highlight possible improvements. The coordinator can use option 6 to make adjustments manually.

## Documents

- [Final project report](docs/Final-Project-Report.pdf)
- Software Requirements Specification (final) · [PDF](docs/requirements/SRS-final.pdf) · [Word](docs/requirements/SRS-final.docx)
- Software Design Document (final) · [PDF](docs/design/SDD-final.pdf) · [Word](docs/design/SDD-final.docx)
- [UML class diagram](docs/design/class-diagram-final.drawio)
- [Scheduling flowchart](docs/design/scheduling-flowchart-final.drawio)
- Test results and screenshots · [PDF](docs/testing/Test-Results.pdf) · [Word](docs/testing/Test-Results.docx)
- [Checkpoint reports](docs/checkpoints/)
