# Community Volunteer Coordinator

This is a Core Java console project for managing volunteers and community events. It uses one Java source file and runs in a terminal.

## Features

- Register, list, search, update, and remove volunteers. Each volunteer has a unique phone number.
- Create, list, search, update, and cancel events.
- Assign available volunteers to scheduled events that match their skills and have space. View the roster or remove assignments before completion.
- Mark each assigned volunteer present or absent. Completing an event adds its duration to each present volunteer's hours once.
- View event totals, total hours, the highest contributor, and individual participation history.

## Compile and run

Install a Java JDK. Open a terminal in the project folder and run these commands.

```sh
javac -d out Main.java
java -cp out Main
```

The compiler puts the class files in `out/`. Enter the numeric part of an ID at a prompt. For example, enter `1` for either `V001` or `E001` in the appropriate field.

## Try the project

1. Choose **Register Volunteer**. Enter a name, a unique 10-digit phone number, an age from 16 to 100, a skill such as `Teaching`, and availability `Y`.
2. Choose **Manage Events → Add event**. Set the required skill to `Teaching`, the duration to `3.5` hours, and the capacity to `5`.
3. Choose **Assign Volunteer → Assign volunteer** and enter the volunteer and event IDs.
4. Choose **Mark Attendance → Mark attendance** and mark the volunteer present. Open **Mark Attendance** again and choose **Complete event and credit hours**.
5. Choose **View Reports → Volunteer history** to see the 3.50 credited hours.

An event needs at least one assignment and an attendance mark for each assigned volunteer before it can be completed. A volunteer with completed event history cannot be deleted. A skill of `Any` allows volunteers with any skill.

## How the code works

- `Main` uses `Scanner`, loops, and switch statements to run the menus. It stores records in three object arrays and uses counters to track filled slots.
- `Volunteer` extends the abstract `Person` class and overrides `show()`. Searching by ID calls `show()` through a `Person` reference, which demonstrates polymorphism. The search methods are overloaded for ID and name.
- `Event` stores event details. `Assignment` links a volunteer to an event and keeps their attendance status. Both use enums for their status values.
- `Reportable` defines the summary report method. Custom exceptions handle invalid input, full capacity, and duplicate assignments.
- Completing an event checks the entire roster before adding any hours. Once its status becomes `COMPLETED`, it cannot be completed again.

## Folder structure

```text
Main.java     Application, model classes, enums, interface, and exceptions
README.md     Project guide
.gitignore    Excludes generated files
out/          Generated class files
```

## Limitations

- Records are cleared when the program exits.
- The arrays hold up to 100 volunteers, 50 events, and 500 assignments.
- Event dates are stored as text.
