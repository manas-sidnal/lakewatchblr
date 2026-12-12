package com.example.lakewatch.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.lakewatch.model.Lake;
import com.example.lakewatch.model.Report;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Local persistence layer for lake data and citizen reports. */
public class LakeWatchDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "lakewatch.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_LAKES = "lakes";
    private static final String TABLE_REPORTS = "reports";

    public LakeWatchDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE lakes (name TEXT PRIMARY KEY, area TEXT NOT NULL, health TEXT NOT NULL)");
        db.execSQL("CREATE TABLE reports (id INTEGER PRIMARY KEY AUTOINCREMENT, lake_name TEXT NOT NULL, issue_type TEXT NOT NULL, severity TEXT NOT NULL, description TEXT NOT NULL, created_at INTEGER NOT NULL, status INTEGER NOT NULL, reporter TEXT NOT NULL, photo_uri TEXT)");
        db.execSQL("CREATE INDEX reports_lake_idx ON reports(lake_name)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Preserve user reports when future schema changes are introduced.
    }

    private void seed(SQLiteDatabase db) {
        for (Lake lake : DummyData.getLakes()) {
            ContentValues values = new ContentValues();
            values.put("name", lake.getName());
            values.put("area", lake.getArea());
            values.put("health", lake.getHealth());
            db.insertWithOnConflict(TABLE_LAKES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
        for (Report report : DummyData.getReports()) {
            ContentValues values = new ContentValues();
            values.put("id", report.getId());
            values.put("lake_name", report.getLakeName());
            values.put("issue_type", report.getIssueType());
            values.put("severity", report.getSeverity());
            values.put("description", report.getDescription());
            values.put("created_at", System.currentTimeMillis() - ageMillis(report.getTimeAgo()));
            values.put("status", report.getStatus());
            values.put("reporter", report.getReporter());
            db.insertWithOnConflict(TABLE_REPORTS, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    // Converts text like "2h ago" or "3d ago" into milliseconds.
    private long ageMillis(String age) {
        if (age == null) return 0L;
        String token = age.trim().split(" ")[0]; // e.g. "2h" or "3d"
        String digits = token.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0L;
        long value = Long.parseLong(digits);
        if (token.endsWith("h")) return value * 60L * 60L * 1000L;
        if (token.endsWith("d")) return value * 24L * 60L * 60L * 1000L;
        return 0L;
    }

    public List<Lake> getLakes() {
        SQLiteDatabase db = getReadableDatabase();
        List<Lake> result = new ArrayList<>();
        String query = "SELECT l.name, l.area, l.health, COUNT(r.id) FROM lakes l LEFT JOIN reports r ON r.lake_name=l.name GROUP BY l.name ORDER BY l.name";
        try (Cursor c = db.rawQuery(query, null)) {
            while (c.moveToNext()) result.add(new Lake(c.getString(0), c.getString(1), c.getString(2), c.getInt(3)));
        }
        return result;
    }

    public List<String> getLakeNames() {
        List<String> names = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name FROM lakes ORDER BY name", null)) {
            while (c.moveToNext()) names.add(c.getString(0));
        }
        return names;
    }

    public List<Report> getReports() {
        List<Report> result = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id,lake_name,issue_type,severity,description,created_at,status,reporter FROM reports ORDER BY created_at DESC", null)) {
            while (c.moveToNext()) result.add(new Report(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), formatAge(c.getLong(5)), c.getInt(6), c.getString(7)));
        }
        return result;
    }

    public Report getReport(int id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT id,lake_name,issue_type,severity,description,created_at,status,reporter FROM reports WHERE id=?", new String[]{String.valueOf(id)})) {
            if (c.moveToFirst()) return new Report(c.getInt(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), formatAge(c.getLong(5)), c.getInt(6), c.getString(7));
        }
        return null;
    }

    public long addReport(String lake, String issue, String severity, String description, String reporter, String photoUri) {
        ContentValues values = new ContentValues();
        values.put("lake_name", lake);
        values.put("issue_type", issue);
        values.put("severity", severity);
        values.put("description", description);
        values.put("created_at", System.currentTimeMillis());
        values.put("status", Report.STATUS_REPORTED);
        values.put("reporter", reporter);
        values.put("photo_uri", photoUri);
        return getWritableDatabase().insert(TABLE_REPORTS, null, values);
    }

    public int countReports() { return scalar("SELECT COUNT(*) FROM reports"); }
    public int countCritical() { return scalar("SELECT COUNT(*) FROM reports WHERE severity=?", Report.SEVERITY_CRITICAL); }
    public int countResolved() { return scalar("SELECT COUNT(*) FROM reports WHERE status=?", String.valueOf(Report.STATUS_RESOLVED)); }

    private int scalar(String query, String... args) {
        try (Cursor c = getReadableDatabase().rawQuery(query, args)) { return c.moveToFirst() ? c.getInt(0) : 0; }
    }

    private String formatAge(long timestamp) {
        long elapsed = Math.max(0, System.currentTimeMillis() - timestamp);
        if (elapsed < 60L * 60L * 1000L) return Math.max(1, elapsed / 60000L) + "m ago";
        if (elapsed < 24L * 60L * 60L * 1000L) return (elapsed / (60L * 60L * 1000L)) + "h ago";
        if (elapsed < 7L * 24L * 60L * 60L * 1000L) return (elapsed / (24L * 60L * 60L * 1000L)) + "d ago";
        return new SimpleDateFormat("dd MMM", Locale.getDefault()).format(new Date(timestamp));
    }
}