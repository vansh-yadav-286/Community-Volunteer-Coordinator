public class Assignment {
    private final Volunteer volunteer;
    private final Event event;
    private AttendanceStatus attendanceStatus;
    private boolean hoursCredited;

    public Assignment(Volunteer volunteer, Event event) {
        this.volunteer = volunteer;
        this.event = event;
        this.attendanceStatus = AttendanceStatus.PENDING;
        this.hoursCredited = false;
    }

    public Volunteer getVolunteer() { return volunteer; }
    public Event getEvent() { return event; }
    public AttendanceStatus getAttendanceStatus() { return attendanceStatus; }
    public void setAttendanceStatus(AttendanceStatus attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }
    public boolean isHoursCredited() { return hoursCredited; }
    public void setHoursCredited(boolean hoursCredited) { this.hoursCredited = hoursCredited; }
}
