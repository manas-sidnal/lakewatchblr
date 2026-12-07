package com.example.lakewatch.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.lakewatch.R;
import com.example.lakewatch.data.LakeWatchDatabase;
import com.example.lakewatch.model.Report;

public class ReportDetailFragment extends Fragment {

    private static final String ARG_REPORT_ID = "report_id";

    public static ReportDetailFragment newInstance(int reportId) {
        ReportDetailFragment fragment = new ReportDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_REPORT_ID, reportId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_back).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        int reportId = getArguments() != null ? getArguments().getInt(ARG_REPORT_ID, -1) : -1;
        Report report = new LakeWatchDatabase(requireContext()).getReport(reportId);
        if (report == null) {
            ((TextView) view.findViewById(R.id.tv_lake_name)).setText("Report unavailable");
            ((TextView) view.findViewById(R.id.tv_description)).setText("This report may have been removed from local storage.");
            return;
        }

        ((TextView) view.findViewById(R.id.tv_lake_name)).setText(report.getLakeName());
        ((TextView) view.findViewById(R.id.tv_issue_type)).setText(report.getIssueType());
        ((TextView) view.findViewById(R.id.tv_meta))
                .setText("Reported by " + report.getReporter() + " · " + report.getTimeAgo());
        ((TextView) view.findViewById(R.id.tv_description)).setText(report.getDescription());

        TextView severity = (TextView) view.findViewById(R.id.tv_severity);
        severity.setText(report.getSeverity());
        int colorRes;
        switch (report.getSeverity()) {
            case Report.SEVERITY_CRITICAL:
                colorRes = R.color.severity_critical;
                break;
            case Report.SEVERITY_MEDIUM:
                colorRes = R.color.severity_medium;
                break;
            default:
                colorRes = R.color.severity_low;
                break;
        }
        severity.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), colorRes)));

        LinearLayout timeline = view.findViewById(R.id.timeline_container);
        addStep(timeline, "Reported", "Issue submitted by a citizen",
                report.getStatus() >= Report.STATUS_REPORTED, false);
        addStep(timeline, "Verified", "Confirmed on site by volunteers or authorities",
                report.getStatus() >= Report.STATUS_VERIFIED, false);
        addStep(timeline, "Resolved", "Issue cleared and lake health updated",
                report.getStatus() >= Report.STATUS_RESOLVED, true);
    }

    private void addStep(LinearLayout container, String title, String sub,
                         boolean done, boolean isLast) {
        View step = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_timeline_step, container, false);

        ((TextView) step.findViewById(R.id.tv_step_title)).setText(title);
        ((TextView) step.findViewById(R.id.tv_step_sub)).setText(sub);

        int dotColor = ContextCompat.getColor(requireContext(),
                done ? R.color.lake_primary : R.color.lake_outline);
        step.findViewById(R.id.view_dot).setBackgroundTintList(ColorStateList.valueOf(dotColor));

        if (isLast) {
            step.findViewById(R.id.view_line).setVisibility(View.INVISIBLE);
        } else {
            step.findViewById(R.id.view_line).setBackgroundColor(dotColor);
        }

        container.addView(step);
    }
}
