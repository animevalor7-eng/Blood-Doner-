package com.example.blooddoner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper managing local persistence for donors, blood requests, and donation history.
 */
public class BloodDonorDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "blood_donor_finder.db";
    public static final int DATABASE_VERSION = 1;

    // Donors table
    public static final String TABLE_DONORS = "donors";
    public static final String COL_DONOR_ID = "donor_id";
    public static final String COL_DONOR_NAME = "name";
    public static final String COL_DONOR_BLOOD = "blood_group";
    public static final String COL_DONOR_CITY = "city";
    public static final String COL_DONOR_PHONE = "phone";
    public static final String COL_DONOR_AVAILABILITY = "availability";

    // Blood Requests table
    public static final String TABLE_REQUESTS = "blood_requests";
    public static final String COL_REQ_ID = "request_id";
    public static final String COL_REQ_HOSPITAL = "hospital_name";
    public static final String COL_REQ_BLOOD = "blood_group";
    public static final String COL_REQ_UNITS = "units_required";
    public static final String COL_REQ_CITY = "city";
    public static final String COL_REQ_PRIORITY = "priority";
    public static final String COL_REQ_POSTED = "posted_ago";

    // Donation History table
    public static final String TABLE_HISTORY = "donation_history";
    public static final String COL_HIST_ID = "history_id";
    public static final String COL_HIST_DONOR = "donor_name";
    public static final String COL_HIST_HOSPITAL = "hospital_name";
    public static final String COL_HIST_BLOOD = "blood_group";
    public static final String COL_HIST_UNITS = "units_donated";
    public static final String COL_HIST_DATE = "donation_date";

    private static volatile BloodDonorDbHelper instance;

    public static synchronized BloodDonorDbHelper getInstance(Context context) {
        if (instance == null) {
            instance = new BloodDonorDbHelper(context.getApplicationContext());
        }
        return instance;
    }

    public BloodDonorDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_DONORS + " ("
                + COL_DONOR_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DONOR_NAME + " TEXT NOT NULL, "
                + COL_DONOR_BLOOD + " TEXT NOT NULL, "
                + COL_DONOR_CITY + " TEXT NOT NULL, "
                + COL_DONOR_PHONE + " TEXT NOT NULL, "
                + COL_DONOR_AVAILABILITY + " TEXT NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_REQUESTS + " ("
                + COL_REQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_REQ_HOSPITAL + " TEXT NOT NULL, "
                + COL_REQ_BLOOD + " TEXT NOT NULL, "
                + COL_REQ_UNITS + " INTEGER NOT NULL, "
                + COL_REQ_CITY + " TEXT NOT NULL, "
                + COL_REQ_PRIORITY + " TEXT NOT NULL, "
                + COL_REQ_POSTED + " TEXT NOT NULL"
                + ")");

        db.execSQL("CREATE TABLE " + TABLE_HISTORY + " ("
                + COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_HIST_DONOR + " TEXT NOT NULL, "
                + COL_HIST_HOSPITAL + " TEXT NOT NULL, "
                + COL_HIST_BLOOD + " TEXT NOT NULL, "
                + COL_HIST_UNITS + " INTEGER NOT NULL, "
                + COL_HIST_DATE + " TEXT NOT NULL"
                + ")");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REQUESTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DONORS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        seedDonor(db, "Areesha Aftab", "O+", "Rawalpindi", "+92 300 555 0101", "Available");
        seedDonor(db, "Hamza Malik", "O−", "Rawalpindi", "+92 312 555 0142", "Available");
        seedDonor(db, "Sana Tariq", "B+", "Islamabad", "+92 333 555 0189", "Available");
        seedDonor(db, "Bilal Ahmed", "A−", "Lahore", "+92 321 555 0175", "Busy");
        seedDonor(db, "Zainab Raza", "AB+", "Islamabad", "+92 301 555 0164", "Available");

        seedRequest(db, "Holy Family Hospital", "O−", 2, "Rawalpindi", "CRITICAL", "8 mins ago");
        seedRequest(db, "Benazir Bhutto Hospital", "B+", 1, "Rawalpindi", "URGENT", "14 mins ago");
        seedRequest(db, "PIMS Hospital", "A−", 3, "Islamabad", "URGENT", "28 mins ago");
        seedRequest(db, "Shifa International Hospital", "AB+", 1, "Islamabad", "NORMAL", "1 hr ago");

        seedHistory(db, "Areesha Aftab", "Holy Family Hospital", "O+", 1, "14 Sep 2026");
        seedHistory(db, "Areesha Aftab", "Shifa International", "O+", 1, "02 May 2026");
        seedHistory(db, "Hamza Malik", "Benazir Bhutto Hospital", "O−", 1, "19 Jan 2026");
    }

    private void seedDonor(SQLiteDatabase db, String name, String blood, String city, String phone, String status) {
        ContentValues cv = new ContentValues();
        cv.put(COL_DONOR_NAME, name);
        cv.put(COL_DONOR_BLOOD, blood);
        cv.put(COL_DONOR_CITY, city);
        cv.put(COL_DONOR_PHONE, phone);
        cv.put(COL_DONOR_AVAILABILITY, status);
        db.insert(TABLE_DONORS, null, cv);
    }

    private void seedRequest(SQLiteDatabase db, String hospital, String blood, int units, String city, String priority, String posted) {
        ContentValues cv = new ContentValues();
        cv.put(COL_REQ_HOSPITAL, hospital);
        cv.put(COL_REQ_BLOOD, blood);
        cv.put(COL_REQ_UNITS, units);
        cv.put(COL_REQ_CITY, city);
        cv.put(COL_REQ_PRIORITY, priority);
        cv.put(COL_REQ_POSTED, posted);
        db.insert(TABLE_REQUESTS, null, cv);
    }

    private void seedHistory(SQLiteDatabase db, String donor, String hospital, String blood, int units, String date) {
        ContentValues cv = new ContentValues();
        cv.put(COL_HIST_DONOR, donor);
        cv.put(COL_HIST_HOSPITAL, hospital);
        cv.put(COL_HIST_BLOOD, blood);
        cv.put(COL_HIST_UNITS, units);
        cv.put(COL_HIST_DATE, date);
        db.insert(TABLE_HISTORY, null, cv);
    }

    // ==================== DONOR CRUD ====================

    public long insertDonor(Donor donor) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DONOR_NAME, donor.getName().trim());
        cv.put(COL_DONOR_BLOOD, donor.getBloodGroup());
        cv.put(COL_DONOR_CITY, donor.getCity().trim());
        cv.put(COL_DONOR_PHONE, donor.getPhone().trim());
        cv.put(COL_DONOR_AVAILABILITY, donor.getAvailability());
        return db.insert(TABLE_DONORS, null, cv);
    }

    public List<Donor> getAllDonors() {
        List<Donor> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_DONORS, null, null, null, null, null, COL_DONOR_ID + " DESC")) {
            while (c.moveToNext()) {
                list.add(new Donor(
                        c.getLong(c.getColumnIndexOrThrow(COL_DONOR_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_DONOR_NAME)),
                        c.getString(c.getColumnIndexOrThrow(COL_DONOR_BLOOD)),
                        c.getString(c.getColumnIndexOrThrow(COL_DONOR_CITY)),
                        c.getString(c.getColumnIndexOrThrow(COL_DONOR_PHONE)),
                        c.getString(c.getColumnIndexOrThrow(COL_DONOR_AVAILABILITY))
                ));
            }
        }
        return list;
    }

    public int updateDonor(Donor donor) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DONOR_NAME, donor.getName().trim());
        cv.put(COL_DONOR_BLOOD, donor.getBloodGroup());
        cv.put(COL_DONOR_CITY, donor.getCity().trim());
        cv.put(COL_DONOR_PHONE, donor.getPhone().trim());
        cv.put(COL_DONOR_AVAILABILITY, donor.getAvailability());
        return db.update(TABLE_DONORS, cv, COL_DONOR_ID + " = ?",
                new String[]{String.valueOf(donor.getDonorId())});
    }

    public int deleteDonor(long donorId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_DONORS, COL_DONOR_ID + " = ?",
                new String[]{String.valueOf(donorId)});
    }

    public int getDonorCount() {
        return countRows(TABLE_DONORS);
    }

    // ==================== BLOOD REQUEST CRUD ====================

    public List<BloodRequest> getAllBloodRequests() {
        List<BloodRequest> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_REQUESTS, null, null, null, null, null, COL_REQ_ID + " ASC")) {
            while (c.moveToNext()) {
                list.add(new BloodRequest(
                        c.getLong(c.getColumnIndexOrThrow(COL_REQ_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_REQ_HOSPITAL)),
                        c.getString(c.getColumnIndexOrThrow(COL_REQ_BLOOD)),
                        c.getInt(c.getColumnIndexOrThrow(COL_REQ_UNITS)),
                        c.getString(c.getColumnIndexOrThrow(COL_REQ_CITY)),
                        c.getString(c.getColumnIndexOrThrow(COL_REQ_PRIORITY)),
                        c.getString(c.getColumnIndexOrThrow(COL_REQ_POSTED))
                ));
            }
        }
        return list;
    }

    public int deleteBloodRequest(long requestId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_REQUESTS, COL_REQ_ID + " = ?",
                new String[]{String.valueOf(requestId)});
    }

    public int getRequestCount() {
        return countRows(TABLE_REQUESTS);
    }

    // ==================== DONATION HISTORY ====================

    public List<DonationHistory> getAllHistory() {
        List<DonationHistory> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(TABLE_HISTORY, null, null, null, null, null, COL_HIST_ID + " DESC")) {
            while (c.moveToNext()) {
                list.add(new DonationHistory(
                        c.getLong(c.getColumnIndexOrThrow(COL_HIST_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_HIST_DONOR)),
                        c.getString(c.getColumnIndexOrThrow(COL_HIST_HOSPITAL)),
                        c.getString(c.getColumnIndexOrThrow(COL_HIST_BLOOD)),
                        c.getInt(c.getColumnIndexOrThrow(COL_HIST_UNITS)),
                        c.getString(c.getColumnIndexOrThrow(COL_HIST_DATE))
                ));
            }
        }
        return list;
    }

    public int getHistoryCount() {
        return countRows(TABLE_HISTORY);
    }

    private int countRows(String table) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        return 0;
    }
}
