package com.example.lakewatch.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lakewatch.R;
import com.example.lakewatch.model.Report;

public class ReportAdapter extends ListAdapter<Report, ReportAdapter.ReportViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(Report report);
    }

    @Nullable
    private OnReportClickListener clickListener;

    public ReportAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnReportClickListener(@Nullable OnReportClickListener listener) {
        this.clickListener = listener;
    }

    private static final DiffUtil.ItemCallback<Report> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Report>() {
                @Override
                public boolean areItemsTheSame(@NonNull Report oldItem, @NonNull Report newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Report oldItem, @NonNull Report newItem) {
                    return oldItem.getStatus() == newItem.getStatus()
                            && oldItem.getSeverity().equals(newItem.getSeverity())
                            && oldItem.getDescription().equals(newItem.getDescription())
                            && oldItem.getTimeAgo().equals(newItem.getTimeAgo());
                }
            };

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        holder.bind(getItem(position), clickListener);
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        private final TextView lakeName;
        private final TextView issueType;
        private final TextView description;
        private final TextView severity;
        private final TextView time;

        ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            lakeName = itemView.findViewById(R.id.tv_lake_name);
            issueType = itemView.findViewById(R.id.tv_issue_type);
            description = itemView.findViewById(R.id.tv_description);
            severity = itemView.findViewById(R.id.tv_severity);
            time = itemView.findViewById(R.id.tv_time);
        }

        void bind(Report report, @Nullable OnReportClickListener listener) {
            lakeName.setText(report.getLakeName());
            issueType.setText(report.getIssueType());
            description.setText(report.getDescription());
            severity.setText(report.getSeverity());
            time.setText(report.getTimeAgo());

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
            int color = ContextCompat.getColor(itemView.getContext(), colorRes);
            severity.setBackgroundTintList(ColorStateList.valueOf(color));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReportClick(report);
                }
            });
        }
    }
}