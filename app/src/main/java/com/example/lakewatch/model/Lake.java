package com.example.lakewatch.model;

public class Lake {
    private final String name;
    private final String area;
    private final String health; // "Good", "Fair", "Poor"
    private final int reportCount;

    public Lake(String name, String area, String health, int reportCount) {
        this.name = name;
        this.area = area;
        this.health = health;
        this.reportCount = reportCount;
    }

    public String getName() { return name; }
    public String getArea() { return area; }
    public String getHealth() { return health; }
    public int getReportCount() { return reportCount; }
}