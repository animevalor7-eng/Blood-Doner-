package com.example.blooddoner;

/**
 * Model representing a past blood donation record stored in SQLite.
 */
public class DonationHistory {
    private long historyId;
    private String donorName;
    private String hospitalName;
    private String bloodGroup;
    private int unitsDonated;
    private String donationDate;

    public DonationHistory(long historyId, String donorName, String hospitalName,
                           String bloodGroup, int unitsDonated, String donationDate) {
        this.historyId = historyId;
        this.donorName = donorName;
        this.hospitalName = hospitalName;
        this.bloodGroup = bloodGroup;
        this.unitsDonated = unitsDonated;
        this.donationDate = donationDate;
    }

    public long getHistoryId() { return historyId; }
    public String getDonorName() { return donorName; }
    public String getHospitalName() { return hospitalName; }
    public String getBloodGroup() { return bloodGroup; }
    public int getUnitsDonated() { return unitsDonated; }
    public String getDonationDate() { return donationDate; }
}
