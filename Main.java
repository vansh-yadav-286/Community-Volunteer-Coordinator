import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main implements Reportable {
    private final Scanner input = new Scanner(System.in);
    private final Volunteer[] volunteers = new Volunteer[100];
    private final Event[] events = new Event[50];
    private final Assignment[] assignments = new Assignment[500];
    private int volunteerCount;
    private int eventCount;
    private int assignmentCount;
    private int nextVolunteerId = 1;

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        try {
            while (true) {
                System.out.println("\n===== Community Volunteer Coordinator =====");
                System.out.println("1. Register Volunteer\n2. View Volunteers\n3. Search Volunteer");
                System.out.println("4. Manage Volunteers\n5. Manage Events\n6. Assign Volunteer");
                System.out.println("7. Mark Attendance\n8. View Reports\n9. Exit");
                try {
                    switch (readInt("Enter your choice: ")) {
                        case 1: addVolunteer(); break;
                        case 2: showVolunteers(); break;
                        case 3: searchVolunteer(); break;
                        case 4: manageVolunteers(); break;
                        case 5: manageEvents(); break;
                        case 6: manageAssignments(); break;
                        case 7: manageAttendance(); break;
                        case 8: showReports(); break;
                        case 9: return;
                        default: System.out.println("Choose a number from 1 to 9.");
                    }
                } catch (InvalidInputException | CapacityExceededException
                         | DuplicateAssignmentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEnd of input.");
        } finally {
            input.close();
        }
    }

    private void addVolunteer() throws InvalidInputException, CapacityExceededException {
        if (volunteerCount == volunteers.length) {
            throw new CapacityExceededException("Volunteer storage is full.");
        }
        saveVolunteer(null);
    }

    private void saveVolunteer(Volunteer volunteer) throws InvalidInputException {
        String name = readRequired("Name");
        String phone = read("Phone (10 digits): ");
        if (!phone.matches("[0-9]{10}")) {
            throw new InvalidInputException("Enter a 10-digit phone number.");
        }
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i] != volunteer && volunteers[i].getPhone().equals(phone)) {
                throw new InvalidInputException("This phone number is already registered.");
            }
        }
        int age = readInt("Age: ");
        if (age < 16 || age > 100) {
            throw new InvalidInputException("Age must be between 16 and 100.");
        }
        String skills = readRequired("Skills (comma separated)");
        boolean available = readYesNo("Available (Y/N): ");

        if (volunteer == null) {
            volunteers[volunteerCount] = new Volunteer(nextVolunteerId, name, phone, age,
                    skills, available);
            System.out.printf("Volunteer registered as V%03d.%n", nextVolunteerId);
            volunteerCount++;
            nextVolunteerId++;
        } else {
            volunteer.update(name, phone, age, skills, available);
            System.out.println("Volunteer updated.");
        }
    }

    private void showVolunteers() {
        if (volunteerCount == 0) {
            System.out.println("No volunteers registered.");
        }
        for (int i = 0; i < volunteerCount; i++) {
            volunteers[i].show();
        }
    }

    private void searchVolunteer() throws InvalidInputException {
        System.out.println("1. Search by ID\n2. Search by name\n0. Back");
        switch (readInt("Choice: ")) {
            case 1:
                Person person = searchVolunteer(readInt("Volunteer ID (number only): "));
                person.show();
                break;
            case 2:
                searchVolunteer(readRequired("Full or partial name"));
                break;
            case 0: break;
            default: System.out.println("Invalid choice.");
        }
    }

    private Volunteer searchVolunteer(int id) throws InvalidInputException {
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i].getId() == id) {
                return volunteers[i];
            }
        }
        throw new InvalidInputException("Volunteer ID not found.");
    }

    private void searchVolunteer(String name) {
        boolean found = false;
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i].getName().toLowerCase().contains(name.toLowerCase())) {
                volunteers[i].show();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching volunteers.");
        }
    }

    private void manageVolunteers() throws InvalidInputException {
        System.out.println("1. Update volunteer\n2. Remove volunteer\n0. Back");
        switch (readInt("Choice: ")) {
            case 1: saveVolunteer(readVolunteer()); break;
            case 2: removeVolunteer(); break;
            case 0: break;
            default: System.out.println("Invalid choice.");
        }
    }

    private void removeVolunteer() throws InvalidInputException {
        Volunteer volunteer = readVolunteer();
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getVolunteer() == volunteer
                    && assignments[i].getEvent().getStatus() == EventStatus.COMPLETED) {
                throw new InvalidInputException("This volunteer has completed event history.");
            }
        }
        if (!readYesNo("Remove volunteer and their assignments (Y/N): ")) {
            return;
        }
        for (int i = assignmentCount - 1; i >= 0; i--) {
            if (assignments[i].getVolunteer() == volunteer) {
                removeAssignment(i);
            }
        }
        int index = 0;
        while (volunteers[index] != volunteer) {
            index++;
        }
        for (int i = index; i < volunteerCount - 1; i++) {
            volunteers[i] = volunteers[i + 1];
        }
        volunteerCount--;
        volunteers[volunteerCount] = null;
        System.out.println("Volunteer removed.");
    }

    private void manageEvents() throws InvalidInputException, CapacityExceededException {
        System.out.println("1. Add event\n2. View events\n3. Search by ID\n4. Search by name");
        System.out.println("5. Update event\n6. Cancel event\n0. Back");
        switch (readInt("Choice: ")) {
            case 1: addEvent(); break;
            case 2: showEvents(""); break;
            case 3: System.out.println(readEvent()); break;
            case 4: showEvents(readRequired("Full or partial event name")); break;
            case 5: saveEvent(readEvent()); break;
            case 6: cancelEvent(); break;
            case 0: break;
            default: System.out.println("Invalid choice.");
        }
    }

    private void addEvent() throws InvalidInputException, CapacityExceededException {
        if (eventCount == events.length) {
            throw new CapacityExceededException("Event storage is full.");
        }
        saveEvent(null);
    }

    private void saveEvent(Event event) throws InvalidInputException {
        if (event != null && event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Only scheduled events can be updated.");
        }
        String name = readRequired("Event name");
        String date = readRequired("Date (for example, 15-12-2026)");
        String location = readRequired("Location");
        String skill = readRequired("Required skill (or Any)");
        double hours = readHours();
        int capacity = readInt("Maximum volunteers: ");
        if (capacity < 1) {
            throw new InvalidInputException("Capacity must be greater than zero.");
        }
        if (event != null && capacity < countAssignments(event)) {
            throw new InvalidInputException("Capacity cannot be lower than the current roster size.");
        }
        for (int i = 0; i < eventCount; i++) {
            Event other = events[i];
            if (other != event && other.getName().equalsIgnoreCase(name)
                    && other.getDate().equalsIgnoreCase(date)
                    && other.getLocation().equalsIgnoreCase(location)) {
                throw new InvalidInputException("This event already exists at that date and location.");
            }
        }

        if (event == null) {
            int id = eventCount + 1;
            events[eventCount] = new Event(id, name, date, location, skill, hours, capacity);
            eventCount++;
            System.out.printf("Event created as E%03d.%n", id);
        } else {
            event.update(name, date, location, skill, hours, capacity);
            System.out.println("Event updated.");
        }
    }

    private void showEvents(String name) {
        boolean found = false;
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getName().toLowerCase().contains(name.toLowerCase())) {
                System.out.println(events[i]);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching events.");
        }
    }

    private void cancelEvent() throws InvalidInputException {
        Event event = readEvent();
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Only scheduled events can be cancelled.");
        }
        if (readYesNo("Cancel this event (Y/N): ")) {
            event.setStatus(EventStatus.CANCELLED);
            System.out.println("Event cancelled.");
        }
    }

    private void manageAssignments() throws InvalidInputException, CapacityExceededException,
            DuplicateAssignmentException {
        System.out.println("1. Assign volunteer\n2. Remove assignment\n3. View event roster\n0. Back");
        switch (readInt("Choice: ")) {
            case 1: assignVolunteer(); break;
            case 2: removeAssignment(); break;
            case 3: showRoster(); break;
            case 0: break;
            default: System.out.println("Invalid choice.");
        }
    }

    private void assignVolunteer() throws InvalidInputException, CapacityExceededException,
            DuplicateAssignmentException {
        Volunteer volunteer = readVolunteer();
        Event event = readEvent();
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Volunteers can only join scheduled events.");
        }
        if (!volunteer.isAvailable()) {
            throw new InvalidInputException("This volunteer is unavailable.");
        }
        if (!volunteer.hasSkill(event.getSkill())) {
            throw new InvalidInputException("Required skill: " + event.getSkill());
        }
        if (findAssignment(volunteer, event) >= 0) {
            throw new DuplicateAssignmentException("This volunteer is already assigned to the event.");
        }
        if (countAssignments(event) >= event.getCapacity()) {
            throw new CapacityExceededException("The event is full.");
        }
        if (assignmentCount == assignments.length) {
            throw new CapacityExceededException("Assignment storage is full.");
        }
        assignments[assignmentCount] = new Assignment(volunteer, event);
        assignmentCount++;
        System.out.println("Volunteer assigned.");
    }

    private void removeAssignment() throws InvalidInputException {
        Volunteer volunteer = readVolunteer();
        Event event = readEvent();
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new InvalidInputException("Completed assignments cannot be removed.");
        }
        int index = findAssignment(volunteer, event);
        if (index < 0) {
            throw new InvalidInputException("Assignment not found.");
        }
        removeAssignment(index);
        System.out.println("Assignment removed.");
    }

    private void removeAssignment(int index) {
        for (int i = index; i < assignmentCount - 1; i++) {
            assignments[i] = assignments[i + 1];
        }
        assignmentCount--;
        assignments[assignmentCount] = null;
    }

    private int findAssignment(Volunteer volunteer, Event event) {
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getVolunteer() == volunteer && assignments[i].getEvent() == event) {
                return i;
            }
        }
        return -1;
    }

    private int countAssignments(Event event) {
        int count = 0;
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getEvent() == event) {
                count++;
            }
        }
        return count;
    }

    private void manageAttendance() throws InvalidInputException {
        System.out.println("1. Mark attendance\n2. Complete event and credit hours");
        System.out.println("3. View participation history\n0. Back");
        switch (readInt("Choice: ")) {
            case 1: markAttendance(); break;
            case 2: completeEvent(); break;
            case 3: showHistory(); break;
            case 0: break;
            default: System.out.println("Invalid choice.");
        }
    }

    private void markAttendance() throws InvalidInputException {
        Volunteer volunteer = readVolunteer();
        Event event = readEvent();
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Attendance can only be marked for scheduled events.");
        }
        int index = findAssignment(volunteer, event);
        if (index < 0) {
            throw new InvalidInputException("This volunteer is not assigned to the event.");
        }
        int choice = readInt("1. Present  2. Absent: ");
        if (choice == 1) {
            assignments[index].setStatus(AttendanceStatus.PRESENT);
        } else if (choice == 2) {
            assignments[index].setStatus(AttendanceStatus.ABSENT);
        } else {
            throw new InvalidInputException("Choose 1 for present or 2 for absent.");
        }
        System.out.println("Attendance saved.");
    }

    private void completeEvent() throws InvalidInputException {
        Event event = readEvent();
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Only scheduled events can be completed.");
        }
        int count = 0;
        for (int i = 0; i < assignmentCount; i++) {
            Assignment assignment = assignments[i];
            if (assignment.getEvent() == event) {
                count++;
                if (assignment.getStatus() == AttendanceStatus.PENDING) {
                    throw new InvalidInputException("Record attendance for every volunteer first.");
                }
            }
        }
        if (count == 0) {
            throw new InvalidInputException("This event has no assigned volunteers.");
        }

        // Completing an event once prevents a second credit.
        for (int i = 0; i < assignmentCount; i++) {
            Assignment assignment = assignments[i];
            if (assignment.getEvent() == event && assignment.getStatus() == AttendanceStatus.PRESENT) {
                assignment.getVolunteer().addHours(event.getHours());
            }
        }
        event.setStatus(EventStatus.COMPLETED);
        System.out.println("Event completed. Hours credited to present volunteers.");
    }

    private void showReports() throws InvalidInputException {
        System.out.println("1. Summary\n2. Volunteer history\n3. Event roster\n0. Back");
        switch (readInt("Choice: ")) {
            case 1: generateReport(); break;
            case 2: showHistory(); break;
            case 3: showRoster(); break;
            case 0: break;
            default: System.out.println("Invalid choice.");
        }
    }

    private void showHistory() throws InvalidInputException {
        Volunteer volunteer = readVolunteer();
        System.out.println("Participation history for " + volunteer.getName());
        boolean found = false;
        for (int i = 0; i < assignmentCount; i++) {
            Assignment assignment = assignments[i];
            if (assignment.getVolunteer() == volunteer) {
                Event event = assignment.getEvent();
                double hours = 0;
                if (event.getStatus() == EventStatus.COMPLETED
                        && assignment.getStatus() == AttendanceStatus.PRESENT) {
                    hours = event.getHours();
                }
                System.out.printf("E%03d | %s | %s | %s | %.2f hours%n",
                        event.getId(), event.getName(), event.getStatus(), assignment.getStatus(), hours);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No assignments found.");
        }
        System.out.printf("Total credited hours: %.2f%n", volunteer.getHours());
    }

    private void showRoster() throws InvalidInputException {
        Event event = readEvent();
        System.out.println("Event roster for " + event.getName());
        boolean found = false;
        for (int i = 0; i < assignmentCount; i++) {
            Assignment assignment = assignments[i];
            if (assignment.getEvent() == event) {
                Volunteer volunteer = assignment.getVolunteer();
                System.out.printf("V%03d | %s | %s | %s%n", volunteer.getId(), volunteer.getName(),
                        volunteer.getPhone(), assignment.getStatus());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No volunteers assigned.");
        }
    }

    @Override
    public void generateReport() {
        int scheduled = 0, completed = 0, cancelled = 0;
        for (int i = 0; i < eventCount; i++) {
            switch (events[i].getStatus()) {
                case SCHEDULED: scheduled++; break;
                case COMPLETED: completed++; break;
                case CANCELLED: cancelled++; break;
            }
        }
        double hours = 0;
        Volunteer top = null;
        for (int i = 0; i < volunteerCount; i++) {
            Volunteer volunteer = volunteers[i];
            hours += volunteer.getHours();
            if (top == null || volunteer.getHours() > top.getHours()) {
                top = volunteer;
            }
        }
        System.out.println("\nSummary");
        System.out.println("Volunteers: " + volunteerCount);
        System.out.println("Events: " + eventCount);
        System.out.println("Scheduled: " + scheduled);
        System.out.println("Completed: " + completed);
        System.out.println("Cancelled: " + cancelled);
        System.out.println("Assignments: " + assignmentCount);
        System.out.printf("Total volunteering hours: %.2f%n", hours);
        if (top == null) {
            System.out.println("Highest contributor: None");
        } else {
            System.out.printf("Highest contributor: %s (%.2f hours)%n", top.getName(), top.getHours());
        }
    }

    private Volunteer readVolunteer() throws InvalidInputException {
        return searchVolunteer(readInt("Volunteer ID (number only): "));
    }

    private Event readEvent() throws InvalidInputException {
        int id = readInt("Event ID (number only): ");
        if (id < 1 || id > eventCount) {
            throw new InvalidInputException("Event ID not found.");
        }
        // Events are never deleted, so E001 is at index 0.
        return events[id - 1];
    }

    private String read(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private String readRequired(String label) throws InvalidInputException {
        String value = read(label + ": ");
        if (value.isEmpty()) {
            throw new InvalidInputException(label + " cannot be empty.");
        }
        return value;
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(read(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private double readHours() throws InvalidInputException {
        try {
            double hours = Double.parseDouble(read("Duration in hours: "));
            if (!Double.isFinite(hours) || hours <= 0) {
                throw new InvalidInputException("Enter a positive, finite duration.");
            }
            return hours;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Enter a number for the duration.");
        }
    }

    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = read(prompt);
            if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("Yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("N") || answer.equalsIgnoreCase("No")) {
                return false;
            }
            System.out.println("Enter Y or N.");
        }
    }
}

abstract class Person {
    private final int id;
    private String name;
    private String phone;

    Person(int id, String name, String phone) {
        this.id = id;
        setContact(name, phone);
    }

    int getId() { return id; }
    String getName() { return name; }
    String getPhone() { return phone; }

    final void setContact(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    abstract void show();
}

class Volunteer extends Person {
    private int age;
    private String skills;
    private boolean available;
    private double hours;

    Volunteer(int id, String name, String phone, int age, String skills, boolean available) {
        super(id, name, phone);
        this.age = age;
        this.skills = skills;
        this.available = available;
    }

    void update(String name, String phone, int age, String skills, boolean available) {
        setContact(name, phone);
        this.age = age;
        this.skills = skills;
        this.available = available;
    }

    boolean isAvailable() { return available; }
    double getHours() { return hours; }

    void addHours(double hours) {
        this.hours += hours;
    }

    boolean hasSkill(String skill) {
        if (skill.equalsIgnoreCase("Any")) {
            return true;
        }
        String[] items = skills.split(",");
        for (int i = 0; i < items.length; i++) {
            if (items[i].trim().equalsIgnoreCase(skill)) {
                return true;
            }
        }
        return false;
    }

    @Override
    void show() {
        System.out.printf("V%03d | %s | %s | Age %d | %s | Available: %s | %.2f hours%n",
                getId(), getName(), getPhone(), age, skills, available ? "Yes" : "No", hours);
    }
}

class Event {
    private final int id;
    private String name;
    private String date;
    private String location;
    private String skill;
    private double hours;
    private int capacity;
    private EventStatus status = EventStatus.SCHEDULED;

    Event(int id, String name, String date, String location, String skill, double hours, int capacity) {
        this.id = id;
        update(name, date, location, skill, hours, capacity);
    }

    final void update(String name, String date, String location, String skill, double hours, int capacity) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.skill = skill;
        this.hours = hours;
        this.capacity = capacity;
    }

    int getId() { return id; }
    String getName() { return name; }
    String getDate() { return date; }
    String getLocation() { return location; }
    String getSkill() { return skill; }
    double getHours() { return hours; }
    int getCapacity() { return capacity; }
    EventStatus getStatus() { return status; }

    void setStatus(EventStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("E%03d | %s | %s | %s | Skill: %s | %.2f hours | Seats: %d | %s",
                id, name, date, location, skill, hours, capacity, status);
    }
}

class Assignment {
    private final Volunteer volunteer;
    private final Event event;
    private AttendanceStatus status = AttendanceStatus.PENDING;

    Assignment(Volunteer volunteer, Event event) {
        this.volunteer = volunteer;
        this.event = event;
    }

    Volunteer getVolunteer() { return volunteer; }
    Event getEvent() { return event; }
    AttendanceStatus getStatus() { return status; }

    void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}

enum EventStatus {
    SCHEDULED, COMPLETED, CANCELLED
}

enum AttendanceStatus {
    PENDING, PRESENT, ABSENT
}

interface Reportable {
    void generateReport();
}

class InvalidInputException extends Exception {
    private static final long serialVersionUID = 1L;

    InvalidInputException(String message) {
        super(message);
    }
}

class CapacityExceededException extends Exception {
    private static final long serialVersionUID = 1L;

    CapacityExceededException(String message) {
        super(message);
    }
}

class DuplicateAssignmentException extends Exception {
    private static final long serialVersionUID = 1L;

    DuplicateAssignmentException(String message) {
        super(message);
    }
}
