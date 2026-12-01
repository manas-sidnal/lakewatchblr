package com.example.lakewatch.data;

import com.example.lakewatch.model.Lake;
import com.example.lakewatch.model.Report;

import java.util.ArrayList;
import java.util.List;

public class DummyData {

    private DummyData() {}

    public static List<Lake> getLakes() {
        List<Lake> lakes = new ArrayList<>();
        lakes.add(new Lake("Bellandur Lake", "Bellandur", "Poor", 14));
        lakes.add(new Lake("Varthur Lake", "Varthur", "Poor", 11));
        lakes.add(new Lake("Ulsoor Lake", "Halasuru", "Fair", 5));
        lakes.add(new Lake("Hebbal Lake", "Hebbal", "Fair", 6));
        lakes.add(new Lake("Jakkur Lake", "Jakkur", "Good", 3));
        lakes.add(new Lake("Sankey Tank", "Sadashivanagar", "Good", 2));
        return lakes;
    }

    public static List<Report> getReports() {
        List<Report> reports = new ArrayList<>();
        reports.add(new Report(1, "Bellandur Lake", "Froth",
                Report.SEVERITY_CRITICAL,
                "Thick white froth covering the surface near the outlet bund.",
                "2h ago", Report.STATUS_VERIFIED, "Anjali R."));
        reports.add(new Report(2, "Varthur Lake", "Sewage inflow",
                Report.SEVERITY_CRITICAL,
                "Untreated sewage entering through the northern drain, strong smell.",
                "5h ago", Report.STATUS_REPORTED, "Rahul K."));
        reports.add(new Report(3, "Hebbal Lake", "Dumping",
                Report.SEVERITY_MEDIUM,
                "Construction debris dumped near the walking path entrance.",
                "1d ago", Report.STATUS_VERIFIED, "Meera S."));
        reports.add(new Report(4, "Ulsoor Lake", "Dumping",
                Report.SEVERITY_LOW,
                "Plastic waste collecting along the boating area edge.",
                "2d ago", Report.STATUS_RESOLVED, "Karthik N."));
        reports.add(new Report(5, "Jakkur Lake", "Encroachment",
                Report.SEVERITY_MEDIUM,
                "Temporary fencing extending into the lake buffer zone.",
                "3d ago", Report.STATUS_REPORTED, "Divya P."));
        reports.add(new Report(6, "Bellandur Lake", "Sewage inflow",
                Report.SEVERITY_CRITICAL,
                "Dark discharge entering from the eastern channel after rain.",
                "3d ago", Report.STATUS_VERIFIED, "Suresh M."));
        reports.add(new Report(7, "Sankey Tank", "Dumping",
                Report.SEVERITY_LOW,
                "Food waste and bottles left near the jogging track.",
                "4d ago", Report.STATUS_RESOLVED, "Priya L."));
        reports.add(new Report(8, "Varthur Lake", "Froth",
                Report.SEVERITY_MEDIUM,
                "Patches of foam drifting towards the road-side edge.",
                "5d ago", Report.STATUS_REPORTED, "Arjun T."));
        return reports;
    }
}