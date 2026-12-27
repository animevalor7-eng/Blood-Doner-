package com.example.blooddoner;

/**
 * Model representing a hospital blood request stored in SQLite.
 */
public class BloodRequest {
    private long requestId;
    private String hospitalName;
    private String bloodGroup;
    private int unitsRequired;
    private String city;
    private String priority;
    private String postedAgo;

    public BloodRequest(long requestId, String hospitalName, String bloodGroup,
                        int unitsRequired, String city, String priority, String postedAgo) {
        this.requestId = requestId;
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
        this.unitsRequired = unitsRequired;
        this.city = city;
        this.priority = priority;
        this.postedAgo = postedAgo;
    }

    public long getRequestId() { return requestId; }
    public String getHospitalName() { return hospitalName; }
    public String getBloodGroup() { return bloodGroup; }
    public int getUnitsRequired() { return unitsRequired; }
    public String getCity() { return city; }
    public String getPriority() { return priority; }
    public String getPostedAgo() { return postedAgo; }

    public String getUnitsLabel() {
        return unitsRequired == 1 ? "1 Unit" : unitsRequired + " Units";
    }
}
