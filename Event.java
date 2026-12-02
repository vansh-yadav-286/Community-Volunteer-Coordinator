public class Event {
    private final int eventId;
    private String name;
    private String date;
    private String location;
    private String requiredSkill;
    private double duration;
    private int capacity;
    private EventStatus status;

    public Event(int eventId, String name, String date, String location,
                 String requiredSkill, double duration, int capacity) {
        this(eventId, name, date, location, requiredSkill, duration, capacity,
                EventStatus.SCHEDULED);
    }

    public Event(int eventId, String name, String date, String location,
                 String requiredSkill, double duration, int capacity,
                 EventStatus status) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.location = location;
        this.requiredSkill = requiredSkill;
        this.duration = duration;
        this.capacity = capacity;
        this.status = status;
    }

    public int getEventId() { return eventId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getRequiredSkill() { return requiredSkill; }
    public void setRequiredSkill(String requiredSkill) { this.requiredSkill = requiredSkill; }
    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("E%03d | %-22s | %-12s | %-16s | %-15s | %5.1f | %3d | %s",
                eventId, name, date, location, requiredSkill, duration, capacity, status);
    }
}
