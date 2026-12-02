public class VolunteerCoordinator implements Reportable {
    public static final int MAX_VOLUNTEERS = 100;
    public static final int MAX_EVENTS = 50;
    public static final int MAX_ASSIGNMENTS = 500;

    private final Volunteer[] volunteers = new Volunteer[MAX_VOLUNTEERS];
    private final Event[] events = new Event[MAX_EVENTS];
    private final Assignment[] assignments = new Assignment[MAX_ASSIGNMENTS];
    private int volunteerCount;
    private int eventCount;
    private int assignmentCount;
    private static int nextVolunteerId = 1;
    private static int nextEventId = 1;

    public Volunteer registerVolunteer(String name, String phone, int age,
                                        String skills, boolean available)
            throws InvalidInputException, CapacityExceededException {
        validateVolunteerData(name, phone, age, skills);
        if (volunteerCount >= MAX_VOLUNTEERS) {
            throw new CapacityExceededException("Volunteer storage is full.");
        }
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i].getPhoneNumber().equals(phone)
                    || (volunteers[i].getName().equalsIgnoreCase(name.trim())
                    && volunteers[i].getPhoneNumber().equals(phone))) {
                throw new InvalidInputException("A volunteer with this phone number is already registered.");
            }
        }
        Volunteer volunteer = new Volunteer(nextVolunteerId++, name.trim(), phone,
                age, skills.trim(), available);
        volunteers[volunteerCount++] = volunteer;
        return volunteer;
    }

    public Volunteer searchVolunteer(int id) {
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i].getId() == id) return volunteers[i];
        }
        return null;
    }

    public Volunteer[] searchVolunteer(String name) {
        Volunteer[] matches = new Volunteer[MAX_VOLUNTEERS];
        int matchCount = 0;
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i].getName().toLowerCase().contains(name.trim().toLowerCase())) {
                matches[matchCount++] = volunteers[i];
            }
        }
        return matches;
    }

    public void updateVolunteer(int id, String name, String phone, int age,
                                String skills, boolean available)
            throws InvalidInputException {
        Volunteer volunteer = requireVolunteer(id);
        validateVolunteerData(name, phone, age, skills);
        for (int i = 0; i < volunteerCount; i++) {
            if (volunteers[i].getId() != id && volunteers[i].getPhoneNumber().equals(phone)) {
                throw new InvalidInputException("Another volunteer already uses this phone number.");
            }
        }
        volunteer.setName(name.trim());
        volunteer.setPhoneNumber(phone);
        volunteer.setAge(age);
        volunteer.setSkills(skills.trim());
        volunteer.setAvailable(available);
    }

    public void removeVolunteer(int id) throws InvalidInputException {
        int volunteerIndex = indexOfVolunteer(id);
        if (volunteerIndex == -1) throw new InvalidInputException("Volunteer ID not found.");

        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getVolunteer().getId() == id
                    && assignments[i].getEvent().getStatus() == EventStatus.COMPLETED) {
                throw new InvalidInputException("Cannot remove this volunteer because completed participation history exists.");
            }
        }
        for (int i = assignmentCount - 1; i >= 0; i--) {
            if (assignments[i].getVolunteer().getId() == id) removeAssignmentAt(i);
        }
        for (int i = volunteerIndex; i < volunteerCount - 1; i++) {
            volunteers[i] = volunteers[i + 1];
        }
        volunteers[--volunteerCount] = null;
    }

    public Event createEvent(String name, String date, String location,
                             String requiredSkill, double duration, int capacity)
            throws InvalidInputException, CapacityExceededException {
        validateEventData(name, date, location, requiredSkill, duration, capacity);
        if (eventCount >= MAX_EVENTS) throw new CapacityExceededException("Event storage is full.");
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getName().equalsIgnoreCase(name.trim())
                    && events[i].getDate().equalsIgnoreCase(date.trim())
                    && events[i].getLocation().equalsIgnoreCase(location.trim())) {
                throw new InvalidInputException("The same event is already registered for this date and location.");
            }
        }
        Event event = new Event(nextEventId++, name.trim(), date.trim(), location.trim(),
                requiredSkill.trim(), duration, capacity);
        events[eventCount++] = event;
        return event;
    }

    public Event searchEvent(int id) {
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getEventId() == id) return events[i];
        }
        return null;
    }

    public Event[] searchEvent(String name) {
        Event[] matches = new Event[MAX_EVENTS];
        int matchCount = 0;
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getName().toLowerCase().contains(name.trim().toLowerCase())) {
                matches[matchCount++] = events[i];
            }
        }
        return matches;
    }

    public void updateEvent(int id, String name, String date, String location,
                            String skill, double duration, int capacity)
            throws InvalidInputException {
        Event event = requireEvent(id);
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Only scheduled events can be updated.");
        }
        validateEventData(name, date, location, skill, duration, capacity);
        if (capacity < countAssignmentsForEvent(id)) {
            throw new InvalidInputException("Capacity cannot be lower than the current assignment count.");
        }
        event.setName(name.trim());
        event.setDate(date.trim());
        event.setLocation(location.trim());
        event.setRequiredSkill(skill.trim());
        event.setDuration(duration);
        event.setCapacity(capacity);
    }

    public void cancelEvent(int id) throws InvalidInputException {
        Event event = requireEvent(id);
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new InvalidInputException("A completed event cannot be cancelled.");
        }
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new InvalidInputException("This event is already cancelled.");
        }
        event.setStatus(EventStatus.CANCELLED);
    }

    public Assignment assignVolunteer(int volunteerId, int eventId)
            throws InvalidInputException, CapacityExceededException, DuplicateAssignmentException {
        Volunteer volunteer = requireVolunteer(volunteerId);
        Event event = requireEvent(eventId);
        if (assignmentCount >= MAX_ASSIGNMENTS) {
            throw new CapacityExceededException("Assignment storage is full.");
        }
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Volunteers can only be assigned to scheduled events.");
        }
        if (!volunteer.isAvailable()) throw new InvalidInputException("The volunteer is unavailable.");
        if (!volunteer.hasSkill(event.getRequiredSkill())) {
            throw new InvalidInputException("The volunteer does not have the required skill: " + event.getRequiredSkill());
        }
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getVolunteer().getId() == volunteerId
                    && assignments[i].getEvent().getEventId() == eventId) {
                throw new DuplicateAssignmentException("This volunteer is already assigned to the event.");
            }
        }
        if (countAssignmentsForEvent(eventId) >= event.getCapacity()) {
            throw new CapacityExceededException("The event has reached its volunteer capacity.");
        }
        Assignment assignment = new Assignment(volunteer, event);
        assignments[assignmentCount++] = assignment;
        return assignment;
    }

    public void removeAssignment(int volunteerId, int eventId) throws InvalidInputException {
        Event event = requireEvent(eventId);
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new InvalidInputException("Assignments cannot be removed after event completion.");
        }
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getVolunteer().getId() == volunteerId
                    && assignments[i].getEvent().getEventId() == eventId) {
                removeAssignmentAt(i);
                return;
            }
        }
        throw new InvalidInputException("Assignment not found.");
    }

    public void markAttendance(int volunteerId, int eventId, AttendanceStatus status)
            throws InvalidInputException {
        Event event = requireEvent(eventId);
        if (event.getStatus() != EventStatus.SCHEDULED) {
            throw new InvalidInputException("Attendance can only be recorded for a scheduled event.");
        }
        if (status == AttendanceStatus.PENDING) {
            throw new InvalidInputException("Attendance must be PRESENT or ABSENT.");
        }
        Assignment assignment = findAssignment(volunteerId, eventId);
        if (assignment == null) throw new InvalidInputException("Volunteer is not assigned to this event.");
        assignment.setAttendanceStatus(status);
    }

    public void completeEvent(int eventId) throws InvalidInputException {
        Event event = requireEvent(eventId);
        if (event.getStatus() == EventStatus.COMPLETED) {
            throw new InvalidInputException("This event has already been completed.");
        }
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new InvalidInputException("A cancelled event cannot be completed.");
        }
        int eventAssignments = 0;
        for (int i = 0; i < assignmentCount; i++) {
            Assignment assignment = assignments[i];
            if (assignment.getEvent().getEventId() == eventId) {
                eventAssignments++;
                if (assignment.getAttendanceStatus() == AttendanceStatus.PENDING) {
                    throw new InvalidInputException("Record attendance for every assigned volunteer first.");
                }
            }
        }
        if (eventAssignments == 0) {
            throw new InvalidInputException("The event has no assigned volunteers.");
        }
        event.setStatus(EventStatus.COMPLETED);
        for (int i = 0; i < assignmentCount; i++) {
            Assignment assignment = assignments[i];
            if (assignment.getEvent().getEventId() == eventId
                    && assignment.getAttendanceStatus() == AttendanceStatus.PRESENT
                    && !assignment.isHoursCredited()) {
                assignment.getVolunteer().addVolunteeringHours(event.getDuration());
                assignment.setHoursCredited(true);
            }
        }
    }

    public void displayAllVolunteers() {
        if (volunteerCount == 0) {
            System.out.println("No volunteers registered.");
            return;
        }
        System.out.printf("%-6s %-22s %-14s %-5s %-24s %-10s %-8s%n",
                "ID", "Name", "Phone", "Age", "Skills", "Available", "Hours");
        printLine(100);
        for (int i = 0; i < volunteerCount; i++) printVolunteerRow(volunteers[i]);
    }

    public void displayAllEvents() {
        if (eventCount == 0) {
            System.out.println("No events created.");
            return;
        }
        System.out.printf("%-6s %-22s %-12s %-16s %-15s %-7s %-5s %-10s%n",
                "ID", "Event", "Date", "Location", "Skill", "Hours", "Cap.", "Status");
        printLine(105);
        for (int i = 0; i < eventCount; i++) printEventRow(events[i]);
    }

    public void displayAssignedVolunteers(int eventId) throws InvalidInputException {
        Event event = requireEvent(eventId);
        System.out.println("Assignments for " + event.getName() + " (E" + formatId(eventId) + ")");
        int shown = 0;
        System.out.printf("%-6s %-22s %-14s %-12s%n", "ID", "Volunteer", "Phone", "Attendance");
        printLine(60);
        for (int i = 0; i < assignmentCount; i++) {
            Assignment a = assignments[i];
            if (a.getEvent().getEventId() == eventId) {
                Volunteer v = a.getVolunteer();
                System.out.printf("V%-5s %-22s %-14s %-12s%n", formatId(v.getId()),
                        shorten(v.getName(), 22), v.getPhoneNumber(), a.getAttendanceStatus());
                shown++;
            }
        }
        if (shown == 0) System.out.println("No volunteers are assigned.");
    }

    public void displayVolunteerHistory(int volunteerId) throws InvalidInputException {
        Volunteer volunteer = requireVolunteer(volunteerId);
        System.out.println("Participation report for " + volunteer.getName()
                + " (V" + formatId(volunteerId) + ")");
        System.out.printf("%-6s %-22s %-12s %-12s %-9s%n",
                "ID", "Event", "Status", "Attendance", "Credited");
        printLine(70);
        int shown = 0;
        for (int i = 0; i < assignmentCount; i++) {
            Assignment a = assignments[i];
            if (a.getVolunteer().getId() == volunteerId) {
                Event e = a.getEvent();
                System.out.printf("E%-5s %-22s %-12s %-12s %-9s%n", formatId(e.getEventId()),
                        shorten(e.getName(), 22), e.getStatus(), a.getAttendanceStatus(),
                        a.isHoursCredited() ? "Yes" : "No");
                shown++;
            }
        }
        if (shown == 0) System.out.println("No participation history found.");
        System.out.printf("Total credited hours: %.1f%n", volunteer.getTotalVolunteeringHours());
    }

    @Override
    public void generateReport() {
        int scheduled = 0, completed = 0, cancelled = 0;
        double totalHours = 0;
        Volunteer highest = null;
        for (int i = 0; i < eventCount; i++) {
            if (events[i].getStatus() == EventStatus.SCHEDULED) scheduled++;
            else if (events[i].getStatus() == EventStatus.COMPLETED) completed++;
            else cancelled++;
        }
        for (int i = 0; i < volunteerCount; i++) {
            totalHours += volunteers[i].getTotalVolunteeringHours();
            if (highest == null || volunteers[i].getTotalVolunteeringHours()
                    > highest.getTotalVolunteeringHours()) highest = volunteers[i];
        }
        System.out.println("\n=============== SUMMARY REPORT ===============");
        System.out.printf("%-38s %d%n", "Total registered volunteers:", volunteerCount);
        System.out.printf("%-38s %d%n", "Total community events:", eventCount);
        System.out.printf("%-38s %d%n", "Scheduled events:", scheduled);
        System.out.printf("%-38s %d%n", "Completed events:", completed);
        System.out.printf("%-38s %d%n", "Cancelled events:", cancelled);
        System.out.printf("%-38s %d%n", "Total volunteer assignments:", assignmentCount);
        System.out.printf("%-38s %.1f%n", "Total volunteering hours:", totalHours);
        if (highest == null) {
            System.out.println("Highest contributing volunteer:        None");
        } else {
            System.out.printf("%-38s %s (%.1f hours)%n", "Highest contributing volunteer:",
                    highest.getName(), highest.getTotalVolunteeringHours());
        }
        printLine(48);
    }

    private Volunteer requireVolunteer(int id) throws InvalidInputException {
        Volunteer volunteer = searchVolunteer(id);
        if (volunteer == null) throw new InvalidInputException("Volunteer ID not found.");
        return volunteer;
    }

    private Event requireEvent(int id) throws InvalidInputException {
        Event event = searchEvent(id);
        if (event == null) throw new InvalidInputException("Event ID not found.");
        return event;
    }

    private void validateVolunteerData(String name, String phone, int age, String skills)
            throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Name cannot be empty.");
        if (phone == null || !phone.matches("[0-9]{10}")) {
            throw new InvalidInputException("Phone number must contain exactly 10 digits.");
        }
        if (age < 16 || age > 100) throw new InvalidInputException("Age must be between 16 and 100.");
        if (skills == null || skills.trim().isEmpty()) throw new InvalidInputException("Skills cannot be empty.");
    }

    private void validateEventData(String name, String date, String location,
                                   String skill, double duration, int capacity)
            throws InvalidInputException {
        if (name == null || name.trim().isEmpty()) throw new InvalidInputException("Event name cannot be empty.");
        if (date == null || date.trim().isEmpty()) throw new InvalidInputException("Event date cannot be empty.");
        if (location == null || location.trim().isEmpty()) throw new InvalidInputException("Location cannot be empty.");
        if (skill == null || skill.trim().isEmpty()) throw new InvalidInputException("Required skill cannot be empty.");
        if (duration <= 0) throw new InvalidInputException("Duration must be greater than zero.");
        if (capacity <= 0) throw new InvalidInputException("Capacity must be greater than zero.");
    }

    private int indexOfVolunteer(int id) {
        for (int i = 0; i < volunteerCount; i++) if (volunteers[i].getId() == id) return i;
        return -1;
    }

    private Assignment findAssignment(int volunteerId, int eventId) {
        for (int i = 0; i < assignmentCount; i++) {
            Assignment a = assignments[i];
            if (a.getVolunteer().getId() == volunteerId && a.getEvent().getEventId() == eventId) return a;
        }
        return null;
    }

    private int countAssignmentsForEvent(int eventId) {
        int count = 0;
        for (int i = 0; i < assignmentCount; i++) {
            if (assignments[i].getEvent().getEventId() == eventId) count++;
        }
        return count;
    }

    private void removeAssignmentAt(int index) {
        for (int i = index; i < assignmentCount - 1; i++) assignments[i] = assignments[i + 1];
        assignments[--assignmentCount] = null;
    }

    private void printVolunteerRow(Volunteer v) {
        System.out.printf("V%-5s %-22s %-14s %-5d %-24s %-10s %-8.1f%n",
                formatId(v.getId()), shorten(v.getName(), 22), v.getPhoneNumber(), v.getAge(),
                shorten(v.getSkills(), 24), v.isAvailable() ? "Yes" : "No", v.getTotalVolunteeringHours());
    }

    private void printEventRow(Event e) {
        System.out.printf("E%-5s %-22s %-12s %-16s %-15s %-7.1f %-5d %-10s%n",
                formatId(e.getEventId()), shorten(e.getName(), 22), shorten(e.getDate(), 12),
                shorten(e.getLocation(), 16), shorten(e.getRequiredSkill(), 15),
                e.getDuration(), e.getCapacity(), e.getStatus());
    }

    private String shorten(String text, int length) {
        if (text.length() <= length) return text;
        return text.substring(0, length - 3) + "...";
    }

    private String formatId(int id) { return String.format("%03d", id); }

    private void printLine(int length) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < length; i++) line.append('-');
        System.out.println(line);
    }
}
