package com.example.lakewatch.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lakewatch.LoginActivity;
import com.example.lakewatch.R;
import com.example.lakewatch.adapter.ReportAdapter;
import com.example.lakewatch.auth.AuthManager;
import com.example.lakewatch.data.LakeWatchDatabase;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.rv_reports);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setHasFixedSize(true);

        ReportAdapter adapter = new ReportAdapter();
        adapter.setOnReportClickListener(report ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container,
                                ReportDetailFragment.newInstance(report.getId()))
                        .addToBackStack(null)
                        .commit());
        recyclerView.setAdapter(adapter);
        adapter.submitList(new LakeWatchDatabase(requireContext()).getReports());

        showAccount(view);
    }

    private void showAccount(View view) {
        if (!AuthManager.isConfigured(requireContext())) return;

        boolean loggedIn = AuthManager.getUser(requireContext()) != null;
        TextView account = view.findViewById(R.id.tv_account);
        account.setText(loggedIn
                ? "Logged in as " + AuthManager.getReporterName(requireContext())
                : "Using as guest");

        TextView button = view.findViewById(R.id.btn_account);
        button.setText(loggedIn ? "Log out" : "Log in");
        button.setOnClickListener(v -> {
            AuthManager.signOut(requireContext());
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });
        view.findViewById(R.id.account_row).setVisibility(View.VISIBLE);
    }
}
