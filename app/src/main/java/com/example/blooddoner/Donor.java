package com.example.blooddoner;

/**
 * Model representing a blood donor stored in SQLite.
 */
public class Donor {
    private long donorId;
    private String name;
    private String bloodGroup;
    private String city;
    private String phone;
    private String availability;

    public Donor(long donorId, String name, String bloodGroup, String city, String phone, String availability) {
        this.donorId = donorId;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.city = city;
        this.phone = phone;
        this.availability = availability;
    }

    public Donor(String name, String bloodGroup, String city, String phone, String availability) {
        this(-1, name, bloodGroup, city, phone, availability);
    }

    public long getDonorId() { return donorId; }
    public void setDonorId(long donorId) { this.donorId = donorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public boolean isAvailable() {
        return availability != null && availability.equalsIgnoreCase("Available");
    }
}
