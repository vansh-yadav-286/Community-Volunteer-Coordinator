<p align="center">
  <img width="100%" alt="" src="https://capsule-render.vercel.app/api?type=waving&amp;section=header&amp;height=156&amp;color=0:0B2033,100:087F72&amp;text=Community%20Volunteer%20Coordinator&amp;fontSize=42&amp;fontColor=FFFFFF&amp;fontAlignY=36&amp;animation=fadeIn">
</p>

<h1 align="center">Community Volunteer Coordinator</h1>

<p align="center"><strong>Match volunteers to community events and turn attendance into service hours.</strong></p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://readme-typing-svg.demolab.com?font=Fira+Code&amp;size=16&amp;duration=2100&amp;pause=500&amp;color=5EEAD4&amp;center=true&amp;vCenter=true&amp;repeat=false&amp;width=320&amp;height=34&amp;lines=Register+volunteers;Coordinate+community+events;Track+service+hours">
    <img width="320" alt="Register volunteers. Coordinate community events. Track service hours." src="https://readme-typing-svg.demolab.com?font=Fira+Code&amp;size=16&amp;duration=2100&amp;pause=500&amp;color=087F72&amp;center=true&amp;vCenter=true&amp;repeat=false&amp;width=320&amp;height=34&amp;lines=Register+volunteers;Coordinate+community+events;Track+service+hours">
  </picture>
</p>

<p align="center">
  <img alt="Language: Core Java" src="https://img.shields.io/badge/Language-Core%20Java-087F72?style=flat-square">
  <img alt="Interface: Console" src="https://img.shields.io/badge/Interface-Console-245770?style=flat-square">
  <img alt="Storage: In memory" src="https://img.shields.io/badge/Storage-In%20memory-087F72?style=flat-square">
  <img alt="Project: Academic" src="https://img.shields.io/badge/Project-Academic-245770?style=flat-square">
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> ·
  <a href="#console-demo">Console demo</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#contributing">Contributing</a>
</p>

## Overview

Community Volunteer Coordinator is a menu-driven Core Java project for college coursework and viva demonstrations. It follows a community event from volunteer registration through assignment, attendance, completion, and reporting. Fixed-capacity arrays hold up to **100 volunteers**, **50 events**, and **500 assignments**. All records are cleared when the program exits.

## Key features

- 👥 **Volunteers** — Register, list, search by ID or name, update, and remove eligible records. Phone numbers must be unique.
- 📅 **Events** — Create, list, search, update scheduled events, and cancel events before completion.
- 🤝 **Assignments** — Check availability, skill fit, event status, capacity, and duplicate assignments. Review an event roster or remove an assignment before completion.
- ✅ **Attendance and hours** — Mark volunteers present or absent. Complete the event to credit its duration once per present volunteer.
- 📊 **Reports** — View event and assignment totals, total service hours, the highest contributor, individual participation history, and event rosters.

<p align="center">
  <img width="240" alt="" src="https://readme-typing-svg.demolab.com?font=Fira+Code&amp;size=16&amp;duration=1200&amp;pause=1000&amp;color=087F72&amp;center=true&amp;vCenter=true&amp;repeat=false&amp;width=240&amp;height=22&amp;lines=%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81%E2%94%81">
</p>

## Quick start

Install a JDK that provides both `javac` and `java`. Open a terminal in the project folder and run:

```sh
javac *.java
java Main
```

On Windows, if your shell does not expand `*.java`, compile with `javac Main.java` from the same folder, then run `java Main`.

> [!TIP]
> Enter the numeric part of an ID at a prompt. Both `V001` and `E001` are entered as `1` in their respective fields.

## Console demo

Start with a fresh session and follow these menu choices to reproduce the example.

1. Under **Volunteer Management → Register volunteer**, enter `Asha Verma`, `9876543210`, age `20`, skills `Teaching, First Aid`, and availability `Y`.
2. Under **Event Management → Create event**, enter `Literacy Camp`, `15-12-2026`, `Community Hall`, required skill `Teaching`, duration `3.5`, and capacity `5`.
3. Under **Volunteer Assignment → Assign volunteer to event**, enter volunteer ID `1` and event ID `1`.
4. Under **Attendance and Volunteer Hours**, mark volunteer `1` as present for event `1`, then select **Complete event and credit hours**.
5. Open the volunteer participation history or use **Reports and Statistics → Overall summary report**.

Selected lines from the console run:

```text
Participation report for Asha Verma (V001)
ID     Event                  Status       Attendance   Credited
----------------------------------------------------------------------
E001   Literacy Camp          COMPLETED    PRESENT      Yes
Total credited hours: 3.5
```

<details>
<summary>View the overall summary from the same session</summary>

```text
=============== SUMMARY REPORT ===============
Total registered volunteers:           1
Total community events:                1
Scheduled events:                      0
Completed events:                      1
Cancelled events:                      0
Total volunteer assignments:           1
Total volunteering hours:              3.5
Highest contributing volunteer:        Asha Verma (3.5 hours)
------------------------------------------------
```

</details>

### Rules to know

- Skills are comma-separated and matched as whole values, ignoring case. An event with required skill `Any` accepts any skill.
- An event needs at least one assignment to be completed. Record attendance for every assigned volunteer first. Only present volunteers receive hours.
- Completed participation history protects a volunteer from deletion. Removing an eligible volunteer also removes their remaining assignment records.

## Technology stack

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://skillicons.dev/icons?i=java&amp;theme=dark">
  <img width="48" height="48" alt="Java" src="https://skillicons.dev/icons?i=java&amp;theme=light">
</picture>

**Core Java** powers the console menus and business rules. `Scanner` reads input, and fixed-size object arrays and counters manage records. The application runs with the JDK alone.

## Architecture

`Main` handles menu input. `VolunteerCoordinator` validates operations, maintains the arrays, and generates reports. Each `Assignment` connects a volunteer and an event and records attendance and hour-credit status.

```mermaid
flowchart TD
    Main["Main · console menus"] --> Coordinator["VolunteerCoordinator · rules and storage"]
    Coordinator --> Volunteers["Volunteer array"]
    Coordinator --> Events["Event array"]
    Coordinator --> Assignments["Assignment array"]
    Assignments -->|"references a volunteer"| Volunteers
    Assignments -->|"references an event"| Events
    Coordinator --> Reports["Participation and summary reports"]
```

<details>
<summary>Core Java concepts for the viva</summary>

- **Abstraction** — `Person` is abstract, and `Reportable` defines the reporting contract.
- **Encapsulation** — Private fields are accessed through methods.
- **Inheritance** — `Volunteer` extends `Person` and calls its constructor with `super(...)`.
- **Polymorphism** — The ID search invokes the overridden `displayDetails()` through a `Person` reference.
- **Overloading** — Coordinator searches accept either an integer ID or a name.
- **Enums** — `EventStatus` and `AttendanceStatus` represent lifecycle and attendance values.
- **Exceptions** — Checked custom exceptions cover invalid inputs, capacity, and duplicate assignments. Numeric parsing catches the unchecked `NumberFormatException`.
- **Arrays** — Volunteers, events, assignments, and search results use fixed arrays.

</details>

## Project structure

The source files share a flat directory.

```text
Community Volunteer Coordinator/
├── Main.java
├── VolunteerCoordinator.java
├── Reportable.java
├── Person.java
├── Volunteer.java
├── Event.java
├── Assignment.java
├── EventStatus.java
├── AttendanceStatus.java
├── InvalidInputException.java
├── CapacityExceededException.java
├── DuplicateAssignmentException.java
└── README.md
```

## Roadmap

Ideas for future work within the Core Java coursework scope:

- Document reproducible checks for full capacity, duplicate assignments, and repeated completion.
- Add a recorded terminal walkthrough if demo assets are added to the repository.
- Improve input feedback based on classroom demonstrations.

## Contributing

- Keep changes within the console-based, array-backed Core Java design.
- Describe the affected menu flow and provide exact inputs for reproducing the behavior.
- Compile with `javac -Xlint:all *.java` and exercise the affected workflow before submitting a change.

## License

This project has no license file. Contact the project owner for permission to reuse or redistribute the code.

<p align="center">
  <img width="100%" alt="" src="https://capsule-render.vercel.app/api?type=waving&amp;section=footer&amp;height=100&amp;color=0:0B2033,100:087F72&amp;text=Community%20service%20in%20action&amp;fontSize=21&amp;fontColor=FFFFFF&amp;fontAlignY=73&amp;animation=fadeIn">
</p>
