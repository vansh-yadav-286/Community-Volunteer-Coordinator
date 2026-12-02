public class Volunteer extends Person {
    private int age;
    private String skills;
    private boolean available;
    private double totalVolunteeringHours;

    public Volunteer(int id, String name, String phoneNumber, int age,
                     String skills, boolean available) {
        super(id, name, phoneNumber);
        this.age = age;
        this.skills = skills;
        this.available = available;
        this.totalVolunteeringHours = 0.0;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public double getTotalVolunteeringHours() {
        return totalVolunteeringHours;
    }

    public void addVolunteeringHours(double hours) {
        if (hours > 0) {
            totalVolunteeringHours += hours;
        }
    }

    public boolean hasSkill(String requiredSkill) {
        if (requiredSkill == null || requiredSkill.trim().isEmpty()
                || requiredSkill.equalsIgnoreCase("Any")) {
            return true;
        }

        String[] skillList = skills.split(",");
        for (int i = 0; i < skillList.length; i++) {
            if (skillList[i].trim().equalsIgnoreCase(requiredSkill.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void displayDetails() {
        System.out.println(toString());
    }

    @Override
    public String toString() {
        return String.format("ID: V%03d | Name: %s | Phone: %s | Age: %d | Skills: %s | Available: %s | Hours: %.1f",
                getId(), getName(), getPhoneNumber(), age, skills,
                available ? "Yes" : "No", totalVolunteeringHours);
    }
}
