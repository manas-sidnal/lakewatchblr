package com.example.lakewatch.model;

public class Report {
    public static final String SEVERITY_LOW = "Low";
    public static final String SEVERITY_MEDIUM = "Medium";
    public static final String SEVERITY_CRITICAL = "Critical";

    public static final int STATUS_REPORTED = 0;
    public static final int STATUS_VERIFIED = 1;
    public static final int STATUS_RESOLVED = 2;

    private final int id;
    private final String lakeName;
    private final String issueType; // Froth, Sewage inflow, Dumping, Encroachment
    private final String severity;
    private final String description;
    private final String timeAgo;
    private final int status;
    private final String reporter;

    public Report(int id, String lakeName, String issueType, String severity,
                  String description, String timeAgo, int status, String reporter) {
        this.id = id;
        this.lakeName = lakeName;
        this.issueType = issueType;
        this.severity = severity;
        this.description = description;
        this.timeAgo = timeAgo;
        this.status = status;
        this.reporter = reporter;
    }

    public int getId() { return id; }
    public String getLakeName() { return lakeName; }
    public String getIssueType() { return issueType; }
    public String getSeverity() { return severity; }
    public String getDescription() { return description; }
    public String getTimeAgo() { return timeAgo; }
    public int getStatus() { return status; }
    public String getReporter() { return reporter; }
}