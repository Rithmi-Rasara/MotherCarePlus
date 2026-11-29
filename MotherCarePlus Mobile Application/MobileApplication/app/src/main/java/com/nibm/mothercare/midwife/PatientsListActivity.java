package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientsListActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText edtSearch;
    private TextView txtPatientCount;
    private ProgressBar progressPatients;
    private LinearLayout patientsListContainer;

    private AppCompatButton chipAll, chipHighRisk, chipThirdTrimester, chipDueSoon;
    private String activeFilter = "ALL";
    private int midwifeUserId;
    private List<Map<String, Object>> allPatients = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patients_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        midwifeUserId = getIntent().getIntExtra("user_id", SessionManager.getUserId());
        if (midwifeUserId <= 0) {
            midwifeUserId = SessionManager.getUserId();
        }

        btnBack = findViewById(R.id.btnBack);
        edtSearch = findViewById(R.id.edtSearch);
        txtPatientCount = findViewById(R.id.txtPatientCount);
        progressPatients = findViewById(R.id.progressPatients);
        patientsListContainer = findViewById(R.id.patientsListContainer);

        chipAll = findViewById(R.id.chipAll);
        chipHighRisk = findViewById(R.id.chipHighRisk);
        chipThirdTrimester = findViewById(R.id.chipThirdTrimester);
        chipDueSoon = findViewById(R.id.chipDueSoon);

        btnBack.setOnClickListener(v -> finish());

        if (getIntent().getBooleanExtra("filter_high_risk", false)) {
            activeFilter = "HIGH_RISK";
        }
        updateFilterChipsUI();

        chipAll.setOnClickListener(v -> setFilter("ALL"));
        chipHighRisk.setOnClickListener(v -> setFilter("HIGH_RISK"));
        chipThirdTrimester.setOnClickListener(v -> setFilter("THIRD_TRIMESTER"));
        chipDueSoon.setOnClickListener(v -> setFilter("DUE_SOON"));

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int count, int after) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchPatientsFromDatabase();
    }

    private void setFilter(String filter) {
        activeFilter = filter;
        updateFilterChipsUI();
        applyFilters();
    }

    private void updateFilterChipsUI() {
        styleChip(chipAll, "ALL".equals(activeFilter));
        styleChip(chipHighRisk, "HIGH_RISK".equals(activeFilter));
        styleChip(chipThirdTrimester, "THIRD_TRIMESTER".equals(activeFilter));
        styleChip(chipDueSoon, "DUE_SOON".equals(activeFilter));
    }

    private void styleChip(AppCompatButton btn, boolean selected) {
        btn.setBackgroundResource(selected ? R.drawable.btn_primary_purple : R.drawable.quick_action_background);
        btn.setTextColor(selected ? 0xFFFFFFFF : 0xFF3D3045);
    }

    // Load assigned mothers from backend
    private void fetchPatientsFromDatabase() {
        patientsListContainer.removeAllViews();
        progressPatients.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().getAssignedPatients(midwifeUserId).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (isFinishing() || isDestroyed()) return;
                progressPatients.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    allPatients = response.body();
                    applyFilters();
                } else {
                    allPatients.clear();
                    showEmptyMessage("Unable to load assigned mothers (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                progressPatients.setVisibility(View.GONE);
                showEmptyMessage("Unable to connect to server.");
                ConnectionErrorDialog.show(PatientsListActivity.this, t.getMessage(), () -> fetchPatientsFromDatabase());
            }
        });
    }

    // Filter list by search text and chip
    private void applyFilters() {
        String query = edtSearch.getText() == null ? "" : edtSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> filtered = new ArrayList<>();

        for (Map<String, Object> p : allPatients) {
            String name = str(p.get("name"));
            String phone = str(p.get("phone"));
            String address = str(p.get("address"));
            String status = str(p.get("status")).toUpperCase(Locale.ROOT);
            int week = intVal(p.get("current_week"));
            boolean approaching = Boolean.TRUE.equals(p.get("approaching_delivery"));

            boolean matchesQuery = query.isEmpty()
                    || name.toLowerCase(Locale.ROOT).contains(query)
                    || phone.toLowerCase(Locale.ROOT).contains(query)
                    || address.toLowerCase(Locale.ROOT).contains(query);

            boolean matchesChip = true;
            if ("HIGH_RISK".equals(activeFilter)) {
                matchesChip = status.contains("HIGH");
            } else if ("THIRD_TRIMESTER".equals(activeFilter)) {
                matchesChip = week >= 28;
            } else if ("DUE_SOON".equals(activeFilter)) {
                matchesChip = approaching;
            }

            if (matchesQuery && matchesChip) {
                filtered.add(p);
            }
        }
        renderPatients(filtered);
    }

    private void renderPatients(List<Map<String, Object>> list) {
        patientsListContainer.removeAllViews();
        txtPatientCount.setText("Active Patient Register (" + list.size() + " Mothers)");
        if (list.isEmpty()) {
            showEmptyMessage("No assigned mothers match your current filter.");
            return;
        }
        for (Map<String, Object> p : list) {
            addPatientCard(p);
        }
    }

    private void showEmptyMessage(String msg) {
        patientsListContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 48, 24, 48);
        patientsListContainer.addView(tv);
    }

    private void addPatientCard(Map<String, Object> patient) {
        int motherId = intVal(patient.get("mother_id"));
        String name = str(patient.get("name"));
        if (name.isEmpty()) name = "Pregnant Mother";
        String phone = str(patient.get("phone"));
        String address = str(patient.get("address"));
        int week = intVal(patient.get("current_week"));
        String dueDate = str(patient.get("due_date"));
        String status = str(patient.get("status"));
        boolean isHighRisk = status.toUpperCase(Locale.ROOT).contains("HIGH");
        int unreviewedSymptoms = intVal(patient.get("unreviewed_symptoms_count"));

        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);
        card.setCardElevation(4);
        card.setRadius(24);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 26, 30, 24);

        // Top Row: Avatar Initials + Name + Risk Badge
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView avatar = new TextView(this);
        LinearLayout.LayoutParams avParams = new LinearLayout.LayoutParams(104, 104);
        avParams.setMargins(0, 0, 22, 0);
        avatar.setLayoutParams(avParams);
        avatar.setGravity(Gravity.CENTER);
        avatar.setText(getInitials(name));
        avatar.setTextColor(0xFF985AB5);
        avatar.setTextSize(16);
        avatar.setTypeface(null, Typeface.BOLD);
        avatar.setBackgroundResource(R.drawable.circle_background);
        topRow.addView(avatar);

        LinearLayout nameCol = new LinearLayout(this);
        nameCol.setOrientation(LinearLayout.VERTICAL);
        nameCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        RelativeLayout header = new RelativeLayout(this);
        TextView txtName = new TextView(this);
        txtName.setText(name);
        txtName.setTextColor(0xFF3D3045);
        txtName.setTextSize(16);
        txtName.setTypeface(null, Typeface.BOLD);
        header.addView(txtName);

        TextView txtRisk = new TextView(this);
        RelativeLayout.LayoutParams riskParams = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        riskParams.addRule(RelativeLayout.ALIGN_PARENT_END);
        txtRisk.setLayoutParams(riskParams);
        txtRisk.setText(isHighRisk ? " High Risk " : (" " + (status.isEmpty() ? "Active" : status) + " "));
        txtRisk.setTextColor(isHighRisk ? 0xFFE74C3C : 0xFF27AE60);
        txtRisk.setTextSize(11);
        txtRisk.setTypeface(null, Typeface.BOLD);
        txtRisk.setBackgroundResource(R.drawable.quick_action_background);
        header.addView(txtRisk);
        nameCol.addView(header);

        TextView txtWeek = new TextView(this);
        txtWeek.setText("Week " + (week > 0 ? week : "--")
                + (!dueDate.isEmpty() ? " • EDD: " + dueDate : ""));
        txtWeek.setTextColor(0xFF985AB5);
        txtWeek.setTextSize(12);
        txtWeek.setTypeface(null, Typeface.BOLD);
        txtWeek.setPadding(0, 6, 0, 0);
        nameCol.addView(txtWeek);

        TextView txtContact = new TextView(this);
        txtContact.setText((!phone.isEmpty() ? phone : "No phone") + " • " + (!address.isEmpty() ? address : "Area Clinic"));
        txtContact.setTextColor(0xFF756A7D);
        txtContact.setTextSize(12);
        txtContact.setPadding(0, 4, 0, 0);
        nameCol.addView(txtContact);

        if (unreviewedSymptoms > 0) {
            TextView txtSymAlert = new TextView(this);
            txtSymAlert.setText(unreviewedSymptoms + " pending symptom report(s)");
            txtSymAlert.setTextColor(0xFFD35400);
            txtSymAlert.setTextSize(11);
            txtSymAlert.setTypeface(null, Typeface.BOLD);
            txtSymAlert.setPadding(0, 4, 0, 0);
            nameCol.addView(txtSymAlert);
        }

        topRow.addView(nameCol);
        layout.addView(topRow);

        // Action Buttons Row
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setPadding(0, 18, 0, 0);

        final String finalName = name;

        MaterialButton btnProfile = new MaterialButton(this);
        LinearLayout.LayoutParams pParams = new LinearLayout.LayoutParams(0, 96, 1.1f);
        pParams.setMargins(0, 0, 6, 0);
        btnProfile.setLayoutParams(pParams);
        btnProfile.setText("Profile");
        btnProfile.setBackgroundColor(0xFF985AB5);
        btnProfile.setTextColor(0xFFFFFFFF);
        btnProfile.setTextSize(11);
        btnProfile.setCornerRadius(18);
        btnProfile.setOnClickListener(v -> openMotherProfile(motherId));
        btnRow.addView(btnProfile);

        MaterialButton btnVisit = new MaterialButton(this);
        LinearLayout.LayoutParams vParams = new LinearLayout.LayoutParams(0, 96, 1.0f);
        vParams.setMargins(4, 0, 4, 0);
        btnVisit.setLayoutParams(vParams);
        btnVisit.setText("Visit");
        btnVisit.setTextColor(0xFF985AB5);
        btnVisit.setBackgroundColor(0xFFF3EAF8);
        btnVisit.setTextSize(11);
        btnVisit.setCornerRadius(18);
        btnVisit.setOnClickListener(v -> {
            Intent intent = new Intent(PatientsListActivity.this, ScheduleVisitActivity.class);
            intent.putExtra("selected_patient", finalName);
            intent.putExtra("mother_id", motherId);
            startActivity(intent);
        });
        btnRow.addView(btnVisit);

        MaterialButton btnRecords = new MaterialButton(this);
        LinearLayout.LayoutParams rParams = new LinearLayout.LayoutParams(0, 96, 1.0f);
        rParams.setMargins(4, 0, 4, 0);
        btnRecords.setLayoutParams(rParams);
        btnRecords.setText("Records");
        btnRecords.setTextColor(0xFF6B2C91);
        btnRecords.setBackgroundColor(0xFFF3EAF8);
        btnRecords.setTextSize(11);
        btnRecords.setCornerRadius(18);
        btnRecords.setOnClickListener(v -> {
            Intent intent = new Intent(PatientsListActivity.this, MidwifeHealthRecordsActivity.class);
            intent.putExtra("mother_id", motherId);
            intent.putExtra("mother_name", finalName);
            startActivity(intent);
        });
        btnRow.addView(btnRecords);

        MaterialButton btnDel = new MaterialButton(this);
        LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 96);
        btnDel.setLayoutParams(delParams);
        btnDel.setText("Remove");
        btnDel.setTextColor(0xFFE74C3C);
        btnDel.setBackgroundColor(0x00000000);
        btnDel.setTextSize(11);
        btnDel.setOnClickListener(v -> confirmUnassign(motherId, finalName, patient, card));
        btnRow.addView(btnDel);

        layout.addView(btnRow);
        card.addView(layout);
        card.setOnClickListener(v -> openMotherProfile(motherId));
        patientsListContainer.addView(card);
    }

    private void openMotherProfile(int motherId) {
        if (motherId <= 0) return;
        Intent intent = new Intent(PatientsListActivity.this, MotherDetailActivity.class);
        intent.putExtra("mother_id", motherId);
        startActivity(intent);
    }

    // Ask confirmation before removing mother
    private void confirmUnassign(int motherId, String name, Map<String, Object> patient, CardView card) {
        MotherCareDialog.showConfirm(
                this,
                "👩",
                "Unassign Mother",
                "Active Care Register",
                "Remove " + name + " from your active care register?",
                "Remove",
                "Cancel",
                true,
                () -> RetrofitClient.getApiService().unassignMidwifePatient(motherId)
                        .enqueue(new Callback<Map<String, Object>>() {
                            @Override
                            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                if (isFinishing() || isDestroyed()) return;
                                if (response.isSuccessful()) {
                                    allPatients.remove(patient);
                                    applyFilters();
                                    Toast.makeText(PatientsListActivity.this,
                                            name + " unassigned from register.", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(PatientsListActivity.this,
                                            "Unable to unassign (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                if (isFinishing() || isDestroyed()) return;
                                Toast.makeText(PatientsListActivity.this,
                                        "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        })
        );
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "M";
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }

    private String str(Object o) {
        if (o == null) return "";
        String s = String.valueOf(o).trim();
        return "null".equalsIgnoreCase(s) ? "" : s;
    }

    private int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : 0; } catch (Exception e) { return 0; }
    }
}
