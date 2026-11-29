package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SymptomReport;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MidwifeSymptomsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView txtHeaderTitle;
    private ProgressBar progressSymptoms;
    private LinearLayout midwifeSymptomsContainer;

    private int filterMotherId = -1;
    private String filterMotherName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_midwife_symptoms);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBack = findViewById(R.id.btnBack);
        txtHeaderTitle = findViewById(R.id.txtHeaderTitle);
        progressSymptoms = findViewById(R.id.progressSymptoms);
        midwifeSymptomsContainer = findViewById(R.id.midwifeSymptomsContainer);

        btnBack.setOnClickListener(v -> finish());

        filterMotherId = getIntent().getIntExtra("mother_id", -1);
        filterMotherName = getIntent().getStringExtra("mother_name");

        if (filterMotherId > 0 && filterMotherName != null && !filterMotherName.trim().isEmpty()) {
            txtHeaderTitle.setText(filterMotherName + " • Symptoms");
        }

        loadAssignedSymptoms();
    }

    // Load symptom reports from assigned mothers
    private void loadAssignedSymptoms() {
        midwifeSymptomsContainer.removeAllViews();
        progressSymptoms.setVisibility(View.VISIBLE);

        Call<List<SymptomReport>> call = filterMotherId > 0
                ? RetrofitClient.getApiService().getMotherSymptoms(filterMotherId)
                : RetrofitClient.getApiService().getMidwifeAssignedSymptoms();

        call.enqueue(new Callback<List<SymptomReport>>() {
            @Override
            public void onResponse(Call<List<SymptomReport>> call, Response<List<SymptomReport>> response) {
                if (isFinishing() || isDestroyed()) return;
                progressSymptoms.setVisibility(View.GONE);
                midwifeSymptomsContainer.removeAllViews();

                if (response.isSuccessful() && response.body() != null) {
                    List<SymptomReport> list = response.body();
                    if (list.isEmpty()) {
                        showMessage("No pregnancy symptoms reported by assigned mothers yet.");
                        return;
                    }
                    for (SymptomReport item : list) {
                        addSymptomCard(item);
                    }
                } else if (response.code() == 403) {
                    showMessage("Access denied. You can only view symptom reports for mothers assigned to you.");
                } else {
                    showMessage("Unable to load symptom reports (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<SymptomReport>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                progressSymptoms.setVisibility(View.GONE);
                showMessage("Unable to connect to server.");
                ConnectionErrorDialog.show(MidwifeSymptomsActivity.this, t.getMessage(), () -> loadAssignedSymptoms());
            }
        });
    }

    private void showMessage(String msg) {
        midwifeSymptomsContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(32, 48, 32, 48);
        midwifeSymptomsContainer.addView(tv);
    }

    private void addSymptomCard(SymptomReport item) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 22);
        card.setLayoutParams(params);
        card.setRadius(22);
        card.setCardElevation(4);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 26, 30, 26);

        // Top row: Mother Name (or symptom) + Severity badge
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        String displayTitle = item.getMotherName() != null && !item.getMotherName().isEmpty()
                ? item.getMotherName()
                : (filterMotherName != null ? filterMotherName : "Assigned Mother");
        if (item.getCurrentWeek() != null) {
            displayTitle += " (" + item.getCurrentWeek() + "w)";
        }

        TextView txtMother = new TextView(this);
        txtMother.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        txtMother.setText(displayTitle);
        txtMother.setTextColor(0xFF3D3045);
        txtMother.setTextSize(15);
        txtMother.setTypeface(null, Typeface.BOLD);
        header.addView(txtMother);

        String sev = item.getSeverity() != null ? item.getSeverity() : "Mild";
        TextView txtSeverity = new TextView(this);
        txtSeverity.setText(sev);
        txtSeverity.setTextSize(11);
        txtSeverity.setTypeface(null, Typeface.BOLD);
        txtSeverity.setPadding(18, 8, 18, 8);
        if ("Severe".equalsIgnoreCase(sev)) {
            txtSeverity.setTextColor(0xFFFFFFFF);
            txtSeverity.setBackgroundResource(R.drawable.emergency_background);
        } else if ("Moderate".equalsIgnoreCase(sev)) {
            txtSeverity.setTextColor(0xFFD35400);
            txtSeverity.setBackgroundColor(0xFFFFF3E0);
        } else {
            txtSeverity.setTextColor(0xFF27AE60);
            txtSeverity.setBackgroundColor(0xFFE9F7EF);
        }
        header.addView(txtSeverity);
        layout.addView(header);

        TextView txtSymptom = new TextView(this);
        txtSymptom.setText(item.getSymptomName() != null ? item.getSymptomName() : "Symptom");
        txtSymptom.setTextColor(0xFF985AB5);
        txtSymptom.setTextSize(14);
        txtSymptom.setTypeface(null, Typeface.BOLD);
        txtSymptom.setPadding(0, 10, 0, 0);
        layout.addView(txtSymptom);

        TextView txtMeta = new TextView(this);
        String status = item.getStatus() != null ? item.getStatus() : "Submitted";
        txtMeta.setText("Reported: " + item.getReportedDate() + " • Status: " + status);
        txtMeta.setTextColor(0xFF756A7D);
        txtMeta.setTextSize(12);
        txtMeta.setPadding(0, 4, 0, 0);
        layout.addView(txtMeta);

        if (item.getDescription() != null && !item.getDescription().trim().isEmpty()) {
            TextView txtDesc = new TextView(this);
            txtDesc.setText(item.getDescription().trim());
            txtDesc.setTextColor(0xFF5A4E63);
            txtDesc.setTextSize(13);
            txtDesc.setPadding(0, 8, 0, 0);
            layout.addView(txtDesc);
        }

        if (item.getMidwifeNotes() != null && !item.getMidwifeNotes().trim().isEmpty()) {
            TextView txtNotes = new TextView(this);
            txtNotes.setText("Midwife Note: " + item.getMidwifeNotes().trim());
            txtNotes.setTextColor(0xFF27AE60);
            txtNotes.setTextSize(12);
            txtNotes.setTypeface(null, Typeface.BOLD);
            txtNotes.setPadding(0, 8, 0, 0);
            layout.addView(txtNotes);
        }

        // Action row: Call Mother (if phone available) & Mark Reviewed
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, 16, 0, 0);

        if (item.getMotherPhone() != null && !item.getMotherPhone().trim().isEmpty()) {
            TextView btnCall = new TextView(this);
            LinearLayout.LayoutParams callParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            callParams.setMargins(0, 0, 10, 0);
            btnCall.setLayoutParams(callParams);
            btnCall.setText("Call Mother");
            btnCall.setGravity(Gravity.CENTER);
            btnCall.setTextColor(0xFF6B2C91);
            btnCall.setTextSize(12);
            btnCall.setTypeface(null, Typeface.BOLD);
            btnCall.setPadding(16, 18, 16, 18);
            btnCall.setBackgroundResource(R.drawable.quick_action_background);
            btnCall.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + item.getMotherPhone().trim())));
                } catch (Exception ignored) {}
            });
            actions.addView(btnCall);
        }

        if (!"Reviewed".equalsIgnoreCase(status)) {
            TextView btnReview = new TextView(this);
            btnReview.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
            btnReview.setText("Mark Reviewed");
            btnReview.setGravity(Gravity.CENTER);
            btnReview.setTextColor(0xFFFFFFFF);
            btnReview.setTextSize(12);
            btnReview.setTypeface(null, Typeface.BOLD);
            btnReview.setPadding(16, 18, 16, 18);
            btnReview.setBackgroundResource(R.drawable.btn_primary_purple);
            btnReview.setOnClickListener(v -> showReviewDialog(item));
            actions.addView(btnReview);
        }

        if (actions.getChildCount() > 0) {
            layout.addView(actions);
        }

        card.addView(layout);
        midwifeSymptomsContainer.addView(card);
    }

    // Show dialog to mark symptom as reviewed
    private void showReviewDialog(SymptomReport item) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);

        TextView txtSummary = new TextView(this);
        txtSummary.setText("Symptom: " + item.getSymptomName() + " (" + item.getSeverity() + ")");
        txtSummary.setTextColor(0xFF3D3045);
        txtSummary.setTextSize(14);
        txtSummary.setTypeface(null, Typeface.BOLD);
        txtSummary.setPadding(0, 0, 0, MotherCareDialog.dp(this, 10));
        form.addView(txtSummary);

        EditText edtNotes = MotherCareDialog.addLabeledInput(
                this,
                form,
                "Clinical / Follow-up Notes",
                "Optional notes for mother...",
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                false
        );
        edtNotes.setSingleLine(false);
        edtNotes.setMinLines(3);
        edtNotes.setGravity(Gravity.TOP | Gravity.START);
        MotherCareDialog.styleInput(this, edtNotes, MotherCareDialog.dp(this, 90));

        MotherCareDialog.showForm(
                this,
                "🩺",
                "Mark Symptom as Reviewed",
                "Midwife Clinical Review",
                form,
                "Confirm Review",
                "Cancel",
                dialog -> {
                    dialog.dismiss();
                    Map<String, String> body = new HashMap<>();
                    body.put("notes", edtNotes.getText().toString().trim());
                    progressSymptoms.setVisibility(View.VISIBLE);
                    RetrofitClient.getApiService().reviewSymptom(item.getSymptomId(), body)
                            .enqueue(new Callback<SymptomReport>() {
                                @Override
                                public void onResponse(Call<SymptomReport> call, Response<SymptomReport> response) {
                                    progressSymptoms.setVisibility(View.GONE);
                                    if (response.isSuccessful()) {
                                        Toast.makeText(MidwifeSymptomsActivity.this, "Marked as reviewed.", Toast.LENGTH_SHORT).show();
                                        loadAssignedSymptoms();
                                    } else {
                                        Toast.makeText(MidwifeSymptomsActivity.this, "Update failed (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<SymptomReport> call, Throwable t) {
                                    progressSymptoms.setVisibility(View.GONE);
                                    Toast.makeText(MidwifeSymptomsActivity.this, "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
        );
    }
}
