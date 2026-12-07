package com.example.lakewatch.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.lakewatch.R;
import com.example.lakewatch.data.LakeWatchDatabase;
import com.example.lakewatch.model.Report;


public class ImpactFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_impact, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LakeWatchDatabase database = new LakeWatchDatabase(requireContext());
        ((TextView) view.findViewById(R.id.tv_stat_total)).setText(String.valueOf(database.countReports()));
        ((TextView) view.findViewById(R.id.tv_stat_critical)).setText(String.valueOf(database.countCritical()));
        ((TextView) view.findViewById(R.id.tv_stat_resolved)).setText(String.valueOf(database.countResolved()));

        LinearLayout container = view.findViewById(R.id.sdg_container);
        addSdgCard(container, "SDG 6", R.color.sdg_6,
                "Clean Water and Sanitation",
                "Target 6.3: improve water quality by reducing pollution and dumping",
                "Citizens flag froth, sewage inflow and dumping so polluted spots get noticed early.");
        addSdgCard(container, "SDG 11", R.color.sdg_11,
                "Sustainable Cities and Communities",
                "Targets 11.3 and 11.6: citizen participation and lower environmental impact of cities",
                "Residents take part in monitoring their city's lakes, giving authorities local, real-time data.");
        addSdgCard(container, "SDG 15", R.color.sdg_15,
                "Life on Land",
                "Target 15.1: conserve inland freshwater ecosystems",
                "Reporting encroachment and pollution helps protect lake habitats and the wildlife that depends on them.");
    }

    private void addSdgCard(LinearLayout container, String badge, @ColorRes int colorRes,
                            String title, String target, String how) {
        View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_sdg, container, false);

        TextView badgeView = card.findViewById(R.id.tv_sdg_badge);
        badgeView.setText(badge);
        badgeView.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), colorRes)));

        ((TextView) card.findViewById(R.id.tv_sdg_title)).setText(title);
        ((TextView) card.findViewById(R.id.tv_sdg_target)).setText(target);
        ((TextView) card.findViewById(R.id.tv_sdg_how)).setText(how);

        container.addView(card);
    }
}
