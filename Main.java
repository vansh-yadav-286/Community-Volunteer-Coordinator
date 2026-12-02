import java.util.Scanner;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final VolunteerCoordinator COORDINATOR = new VolunteerCoordinator();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1:
                        volunteerMenu();
                        break;
                    case 2:
                        eventMenu();
                        break;
                    case 3:
                        assignmentMenu();
                        break;
                    case 4:
                        attendanceMenu();
                        break;
                    case 5:
                        reportMenu();
                        break;
                    case 6:
                        running = false;
                        System.out.println("Thank you for using Community Volunteer Coordinator.");
                        break;
                    default:
                        System.out.println("Invalid selection. Choose a number from 1 to 6.");
                }
            } catch (InvalidInputException | CapacityExceededException
                     | DuplicateAssignmentException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (Exception exception) {
                System.out.println("Unexpected input error: " + exception.getMessage());
            } finally {
                if (running) System.out.println();
            }
        }
        INPUT.close();
    }

    private static void volunteerMenu()
            throws InvalidInputException, CapacityExceededException {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------- VOLUNTEER MANAGEMENT -----------");
            System.out.println("1. Register volunteer");
            System.out.println("2. Display all volunteers");
            System.out.println("3. Search volunteer by ID");
            System.out.println("4. Search volunteer by name");
            System.out.println("5. Update volunteer");
            System.out.println("6. Remove volunteer");
            System.out.println("7. Back to main menu");
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1: registerVolunteer(); break;
                    case 2: COORDINATOR.displayAllVolunteers(); break;
                    case 3: searchVolunteerById(); break;
                    case 4: searchVolunteerByName(); break;
                    case 5: updateVolunteer(); break;
                    case 6: removeVolunteer(); break;
                    case 7: back = true; break;
                    default: System.out.println("Invalid selection. Choose 1 to 7.");
                }
            } catch (InvalidInputException | CapacityExceededException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static void eventMenu() throws InvalidInputException, CapacityExceededException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--------------- EVENT MANAGEMENT ---------------");
            System.out.println("1. Create event");
            System.out.println("2. Display all events");
            System.out.println("3. Search event by ID");
            System.out.println("4. Search event by name");
            System.out.println("5. Update event");
            System.out.println("6. Cancel event");
            System.out.println("7. Back to main menu");
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1: createEvent(); break;
                    case 2: COORDINATOR.displayAllEvents(); break;
                    case 3: searchEventById(); break;
                    case 4: searchEventByName(); break;
                    case 5: updateEvent(); break;
                    case 6: cancelEvent(); break;
                    case 7: back = true; break;
                    default: System.out.println("Invalid selection. Choose 1 to 7.");
                }
            } catch (InvalidInputException | CapacityExceededException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static void assignmentMenu()
            throws InvalidInputException, CapacityExceededException, DuplicateAssignmentException {
        boolean back = false;
        while (!back) {
            System.out.println("\n------------ VOLUNTEER ASSIGNMENT ------------");
            System.out.println("1. Assign volunteer to event");
            System.out.println("2. Remove assignment");
            System.out.println("3. Display volunteers assigned to event");
            System.out.println("4. Back to main menu");
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1:
                        int volunteerId = readInt("Volunteer ID (number only): ");
                        int eventId = readInt("Event ID (number only): ");
                        COORDINATOR.assignVolunteer(volunteerId, eventId);
                        System.out.println("Volunteer assigned successfully.");
                        break;
                    case 2:
                        volunteerId = readInt("Volunteer ID (number only): ");
                        eventId = readInt("Event ID (number only): ");
                        COORDINATOR.removeAssignment(volunteerId, eventId);
                        System.out.println("Assignment removed successfully.");
                        break;
                    case 3:
                        eventId = readInt("Event ID (number only): ");
                        COORDINATOR.displayAssignedVolunteers(eventId);
                        break;
                    case 4: back = true; break;
                    default: System.out.println("Invalid selection. Choose 1 to 4.");
                }
            } catch (InvalidInputException | CapacityExceededException
                     | DuplicateAssignmentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static void attendanceMenu() throws InvalidInputException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--------- ATTENDANCE AND VOLUNTEER HOURS ---------");
            System.out.println("1. Mark attendance");
            System.out.println("2. Complete event and credit hours");
            System.out.println("3. Display volunteer participation history");
            System.out.println("4. Back to main menu");
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1:
                        int volunteerId = readInt("Volunteer ID (number only): ");
                        int eventId = readInt("Event ID (number only): ");
                        int attendance = readInt("Enter 1 for PRESENT or 2 for ABSENT: ");
                        if (attendance != 1 && attendance != 2) {
                            throw new InvalidInputException("Attendance selection must be 1 or 2.");
                        }
                        COORDINATOR.markAttendance(volunteerId, eventId,
                                attendance == 1 ? AttendanceStatus.PRESENT : AttendanceStatus.ABSENT);
                        System.out.println("Attendance recorded successfully.");
                        break;
                    case 2:
                        eventId = readInt("Event ID (number only): ");
                        COORDINATOR.completeEvent(eventId);
                        System.out.println("Event completed and eligible hours credited.");
                        break;
                    case 3:
                        volunteerId = readInt("Volunteer ID (number only): ");
                        COORDINATOR.displayVolunteerHistory(volunteerId);
                        break;
                    case 4: back = true; break;
                    default: System.out.println("Invalid selection. Choose 1 to 4.");
                }
            } catch (InvalidInputException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static void reportMenu() throws InvalidInputException {
        boolean back = false;
        while (!back) {
            System.out.println("\n--------------- REPORTS AND STATISTICS ---------------");
            System.out.println("1. Overall summary report");
            System.out.println("2. Individual volunteer participation report");
            System.out.println("3. Volunteers assigned to a specific event");
            System.out.println("4. Back to main menu");
            int choice = readInt("Enter your choice: ");
            try {
                switch (choice) {
                    case 1: COORDINATOR.generateReport(); break;
                    case 2:
                        COORDINATOR.displayVolunteerHistory(readInt("Volunteer ID (number only): "));
                        break;
                    case 3:
                        COORDINATOR.displayAssignedVolunteers(readInt("Event ID (number only): "));
                        break;
                    case 4: back = true; break;
                    default: System.out.println("Invalid selection. Choose 1 to 4.");
                }
            } catch (InvalidInputException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static void registerVolunteer()
            throws InvalidInputException, CapacityExceededException {
        String name = readText("Name: ");
        String phone = readText("Phone (10 digits): ");
        int age = readInt("Age: ");
        String skills = readText("Skills (comma separated): ");
        boolean available = readYesNo("Currently available (Y/N): ");
        Volunteer volunteer = COORDINATOR.registerVolunteer(name, phone, age, skills, available);
        System.out.printf("Volunteer registered successfully with ID V%03d.%n", volunteer.getId());
    }

    private static void searchVolunteerById() throws InvalidInputException {
        int id = readInt("Volunteer ID (number only): ");
        Volunteer volunteer = COORDINATOR.searchVolunteer(id);
        if (volunteer == null) throw new InvalidInputException("Volunteer ID not found.");
        Person person = volunteer;
        person.displayDetails();
    }

    private static void searchVolunteerByName() throws InvalidInputException {
        String name = readText("Enter full or partial name: ");
        if (name.trim().isEmpty()) throw new InvalidInputException("Search name cannot be empty.");
        Volunteer[] results = COORDINATOR.searchVolunteer(name);
        int found = 0;
        for (int i = 0; i < results.length && results[i] != null; i++) {
            results[i].displayDetails();
            found++;
        }
        if (found == 0) System.out.println("No matching volunteers found.");
    }

    private static void updateVolunteer() throws InvalidInputException {
        int id = readInt("Volunteer ID (number only): ");
        if (COORDINATOR.searchVolunteer(id) == null) throw new InvalidInputException("Volunteer ID not found.");
        String name = readText("New name: ");
        String phone = readText("New phone (10 digits): ");
        int age = readInt("New age: ");
        String skills = readText("New skills (comma separated): ");
        boolean available = readYesNo("Currently available (Y/N): ");
        COORDINATOR.updateVolunteer(id, name, phone, age, skills, available);
        System.out.println("Volunteer updated successfully.");
    }

    private static void removeVolunteer() throws InvalidInputException {
        int id = readInt("Volunteer ID (number only): ");
        if (!readYesNo("Remove this volunteer (Y/N): ")) {
            System.out.println("Removal cancelled.");
            return;
        }
        COORDINATOR.removeVolunteer(id);
        System.out.println("Volunteer and non-completed assignments removed successfully.");
    }

    private static void createEvent() throws InvalidInputException, CapacityExceededException {
        String name = readText("Event name: ");
        String date = readText("Date (for example, 15-12-2026): ");
        String location = readText("Location: ");
        String skill = readText("Required skill (or Any): ");
        double duration = readDouble("Duration in hours: ");
        int capacity = readInt("Maximum volunteer capacity: ");
        Event event = COORDINATOR.createEvent(name, date, location, skill, duration, capacity);
        System.out.printf("Event created successfully with ID E%03d.%n", event.getEventId());
    }

    private static void searchEventById() throws InvalidInputException {
        Event event = COORDINATOR.searchEvent(readInt("Event ID (number only): "));
        if (event == null) throw new InvalidInputException("Event ID not found.");
        System.out.println(event);
    }

    private static void searchEventByName() throws InvalidInputException {
        String name = readText("Enter full or partial event name: ");
        if (name.trim().isEmpty()) throw new InvalidInputException("Search name cannot be empty.");
        Event[] results = COORDINATOR.searchEvent(name);
        int found = 0;
        for (int i = 0; i < results.length && results[i] != null; i++) {
            System.out.println(results[i]);
            found++;
        }
        if (found == 0) System.out.println("No matching events found.");
    }

    private static void updateEvent() throws InvalidInputException {
        int id = readInt("Event ID (number only): ");
        if (COORDINATOR.searchEvent(id) == null) throw new InvalidInputException("Event ID not found.");
        String name = readText("New event name: ");
        String date = readText("New date: ");
        String location = readText("New location: ");
        String skill = readText("New required skill (or Any): ");
        double duration = readDouble("New duration in hours: ");
        int capacity = readInt("New capacity: ");
        COORDINATOR.updateEvent(id, name, date, location, skill, duration, capacity);
        System.out.println("Event updated successfully.");
    }

    private static void cancelEvent() throws InvalidInputException {
        int id = readInt("Event ID (number only): ");
        if (!readYesNo("Cancel this event (Y/N): ")) {
            System.out.println("Cancellation stopped.");
            return;
        }
        COORDINATOR.cancelEvent(id);
        System.out.println("Event cancelled successfully.");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Invalid input. Enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException exception) {
                System.out.println("Invalid input. Enter a numeric value.");
            }
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (value.equalsIgnoreCase("Y") || value.equalsIgnoreCase("Yes")) return true;
            if (value.equalsIgnoreCase("N") || value.equalsIgnoreCase("No")) return false;
            System.out.println("Invalid input. Enter Y or N.");
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return INPUT.nextLine();
    }

    private static void printMainMenu() {
        System.out.println("================================================");
        System.out.println("       COMMUNITY VOLUNTEER COORDINATOR");
        System.out.println("================================================");
        System.out.println("1. Volunteer Management");
        System.out.println("2. Event Management");
        System.out.println("3. Volunteer Assignment");
        System.out.println("4. Attendance and Volunteer Hours");
        System.out.println("5. Reports and Statistics");
        System.out.println("6. Exit");
        System.out.println("================================================");
    }
}
