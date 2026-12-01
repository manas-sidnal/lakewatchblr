package com.example.lakewatch.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lakewatch.R;
import com.example.lakewatch.model.Lake;

public class LakeAdapter extends ListAdapter<Lake, LakeAdapter.LakeViewHolder> {

    public LakeAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Lake> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Lake>() {
                @Override
                public boolean areItemsTheSame(@NonNull Lake oldItem, @NonNull Lake newItem) {
                    return oldItem.getName().equals(newItem.getName());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Lake oldItem, @NonNull Lake newItem) {
                    return oldItem.getHealth().equals(newItem.getHealth())
                            && oldItem.getReportCount() == newItem.getReportCount()
                            && oldItem.getArea().equals(newItem.getArea());
                }
            };

    @NonNull
    @Override
    public LakeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lake, parent, false);
        return new LakeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LakeViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class LakeViewHolder extends RecyclerView.ViewHolder {
        private final TextView name;
        private final TextView area;
        private final TextView reportCount;
        private final TextView health;

        LakeViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_lake_name);
            area = itemView.findViewById(R.id.tv_lake_area);
            reportCount = itemView.findViewById(R.id.tv_report_count);
            health = itemView.findViewById(R.id.tv_health);
        }

        void bind(Lake lake) {
            name.setText(lake.getName());
            area.setText(lake.getArea());
            reportCount.setText(lake.getReportCount() + " reports");
            health.setText(lake.getHealth());

            int colorRes;
            switch (lake.getHealth()) {
                case "Poor":
                    colorRes = R.color.severity_critical;
                    break;
                case "Fair":
                    colorRes = R.color.severity_medium;
                    break;
                default:
                    colorRes = R.color.severity_low;
                    break;
            }
            int color = ContextCompat.getColor(itemView.getContext(), colorRes);
            health.setBackgroundTintList(ColorStateList.valueOf(color));
        }
    }
}