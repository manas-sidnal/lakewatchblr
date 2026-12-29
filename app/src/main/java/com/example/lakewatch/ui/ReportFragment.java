package com.example.lakewatch.ui;

import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.lakewatch.R;
import com.example.lakewatch.auth.AuthManager;
import com.example.lakewatch.data.LakeWatchDatabase;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;


public class ReportFragment extends Fragment {

    private TextInputLayout lakeLayout;
    private TextInputLayout descLayout;
    private AutoCompleteTextView lakeInput;
    private TextInputEditText descInput;
    private ChipGroup issueGroup;
    private ChipGroup severityGroup;
    private ImageView previewImage;
    private View photoPlaceholder;
    private Uri selectedPhotoUri;

    // Modern system photo picker (no permissions needed)
    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    showPreview(uri);
                }
            });

    // Fallback: classic file chooser
    private final ActivityResultLauncher<String> legacyPicker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    showPreview(uri);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        lakeLayout = view.findViewById(R.id.til_lake);
        descLayout = view.findViewById(R.id.til_description);
        lakeInput = view.findViewById(R.id.actv_lake);
        descInput = view.findViewById(R.id.et_description);
        issueGroup = view.findViewById(R.id.cg_issue);
        severityGroup = view.findViewById(R.id.cg_severity);
        previewImage = view.findViewById(R.id.iv_preview);
        photoPlaceholder = view.findViewById(R.id.photo_placeholder);

        List<String> lakeNames = new LakeWatchDatabase(requireContext()).getLakeNames();
        lakeInput.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, lakeNames));

        view.findViewById(R.id.card_photo).setOnClickListener(v -> openPicker(view));

        view.findViewById(R.id.btn_submit).setOnClickListener(v -> submit(view));
    }

    private void openPicker(View root) {
        try {
            photoPicker.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        } catch (ActivityNotFoundException e) {
            try {
                legacyPicker.launch("image/*");
            } catch (ActivityNotFoundException e2) {
                Snackbar.make(root, "No photo picker available on this device",
                        Snackbar.LENGTH_SHORT).show();
            }
        }
    }

    private void showPreview(Uri uri) {
        selectedPhotoUri = uri;
        previewImage.setImageURI(uri);
        previewImage.setVisibility(View.VISIBLE);
        photoPlaceholder.setVisibility(View.GONE);
    }

    private void clearPreview() {
        selectedPhotoUri = null;
        previewImage.setImageDrawable(null);
        previewImage.setVisibility(View.GONE);
        photoPlaceholder.setVisibility(View.VISIBLE);
    }

    private void submit(View root) {
        lakeLayout.setError(null);
        descLayout.setError(null);

        String lake = lakeInput.getText() == null ? "" : lakeInput.getText().toString().trim();
        if (lake.isEmpty()) {
            lakeLayout.setError("Please select a lake");
            return;
        }
        if (issueGroup.getCheckedChipId() == View.NO_ID) {
            Snackbar.make(root, "Please choose an issue type", Snackbar.LENGTH_SHORT).show();
            return;
        }
        if (severityGroup.getCheckedChipId() == View.NO_ID) {
            Snackbar.make(root, "Please choose a severity", Snackbar.LENGTH_SHORT).show();
            return;
        }
        String desc = descInput.getText() == null ? "" : descInput.getText().toString().trim();
        if (desc.isEmpty()) {
            descLayout.setError("Please add a short description");
            return;
        }

        String issue = ((com.google.android.material.chip.Chip)
                issueGroup.findViewById(issueGroup.getCheckedChipId())).getText().toString();
        String severity = ((com.google.android.material.chip.Chip)
                severityGroup.findViewById(severityGroup.getCheckedChipId())).getText().toString();
        long id = new LakeWatchDatabase(requireContext()).addReport(lake, issue, severity,
                desc, AuthManager.getReporterName(requireContext()), selectedPhotoUri == null ? null : selectedPhotoUri.toString());
        if (id < 0) {
            Snackbar.make(root, "Could not save your report. Please try again.", Snackbar.LENGTH_LONG).show();
            return;
        }

        Snackbar.make(root, "Report saved on this device. Thank you for protecting our lakes!",
                Snackbar.LENGTH_LONG).show();

        lakeInput.setText("", false);
        issueGroup.clearCheck();
        severityGroup.clearCheck();
        descInput.setText("");
        clearPreview();
    }
}
