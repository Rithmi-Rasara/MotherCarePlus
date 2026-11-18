package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.HealthAdviceActivity;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MotherDetailActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ProgressBar progressMotherDetail;
    private LinearLayout layoutDetailContent;
    private TextView txtHeaderMotherName, txtMotherInitials, txtDetailName, txtDetailStatus;
    private TextView txtDetailContact, txtDetailPregnancy, txtDetailVitals;
    private ProgressBar progressGestation;
    private AppCompatButton btnCallMother;
    private AppCompatButton btnActionProgress, btnActionVisits, btnActionRecords,
            btnActionAdvice, btnActionSymptoms, btnActionDelivery;

    private int motherId;
    private String motherName = "Mother";
    private String motherPhone = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        motherId = getIntent().getIntExtra("mother_id", -1);
        initializeViews();

        btnBack.setOnClickListener(v -> finish());
        btnCallMother.setOnClickListener(v -> dialMother());

        setupActionButtons();

        if (motherId <= 0) {
            Toast.makeText(this, "Invalid mother ID", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (motherId > 0) {
            loadMotherDetail();
        }
    }

    // Connect XML views
    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        progressMotherDetail = findViewById(R.id.progressMotherDetail);
        layoutDetailContent = findViewById(R.id.layoutDetailContent);
        txtHeaderMotherName = findViewById(R.id.txtHeaderMotherName);
        txtMotherInitials = findViewById(R.id.txtMotherInitials);
        txtDetailName = findViewById(R.id.txtDetailName);
        txtDetailStatus = findViewById(R.id.txtDetailStatus);
        txtDetailContact = findViewById(R.id.txtDetailContact);
        txtDetailPregnancy = findViewById(R.id.txtDetailPregnancy);
        txtDetailVitals = findViewById(R.id.txtDetailVitals);
        progressGestation = findViewById(R.id.progressGestation);
        btnCallMother = findViewById(R.id.btnCallMother);

        btnActionProgress = findViewById(R.id.btnActionProgress);
        btnActionVisits = findViewById(R.id.btnActionVisits);
        btnActionRecords = findViewById(R.id.btnActionRecords);
        btnActionAdvice = findViewById(R.id.btnActionAdvice);
        btnActionSymptoms = findViewById(R.id.btnActionSymptoms);
        btnActionDelivery = findViewById(R.id.btnActionDelivery);
    }

    // Setup action buttons
    private void setupActionButtons() {
        btnActionProgress.setOnClickListener(v -> {
            Intent i = new Intent(this, PregnancyProgressActivity.class);
            i.putExtra("mother_id", motherId);
            i.putExtra("mother_name", motherName);
            startActivity(i);
        });

        btnActionVisits.setOnClickListener(v -> {
            Intent i = new Intent(this, ScheduleVisitActivity.class);
            i.putExtra("mother_id", motherId);
            i.putExtra("selected_patient", motherName);
            startActivity(i);
        });

        btnActionRecords.setOnClickListener(v -> {
            Intent i = new Intent(this, MidwifeHealthRecordsActivity.class);
            i.putExtra("mother_id", motherId);
            i.putExtra("mother_name", motherName);
            startActivity(i);
        });

        btnActionAdvice.setOnClickListener(v -> {
            Intent i = new Intent(this, HealthAdviceActivity.class);
            i.putExtra("role", "MIDWIFE");
            i.putExtra("mother_id", motherId);
            i.putExtra("mother_name", motherName);
            startActivity(i);
        });

        btnActionSymptoms.setOnClickListener(v -> {
            Intent i = new Intent(this, MidwifeSymptomsActivity.class);
            i.putExtra("mother_id", motherId);
            i.putExtra("mother_name", motherName);
            startActivity(i);
        });

        btnActionDelivery.setOnClickListener(v -> {
            Intent i = new Intent(this, MidwifeDeliveriesActivity.class);
            i.putExtra("mother_id", motherId);
            startActivity(i);
        });
    }

    // Load mother details from API
    private void loadMotherDetail() {
        progressMotherDetail.setVisibility(View.VISIBLE);
        layoutDetailContent.setVisibility(View.GONE);

        RetrofitClient.getApiService()
                .getMidwifePatientDetail(motherId)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMotherDetail.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            bindDetail(response.body());
                        } else if (response.code() == 403) {
                            Toast.makeText(MotherDetailActivity.this,
                                    "Access denied: mother is not assigned to you.", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(MotherDetailActivity.this,
                                    "Unable to load mother profile (HTTP " + response.code() + ")",
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMotherDetail.setVisibility(View.GONE);
                        ConnectionErrorDialog.show(MotherDetailActivity.this, t.getMessage(), () -> loadMotherDetail());
                    }
                });
    }

    private void bindDetail(Map<String, Object> d) {
        layoutDetailContent.setVisibility(View.VISIBLE);

        motherName = str(d.get("name"), "Mother");
        motherPhone = str(d.get("phone"), "");
        String email = str(d.get("email"), "Not provided");
        String address = str(d.get("address"), "Not provided");
        String dob = str(d.get("dateOfBirth"), "Not provided");
        String status = str(d.get("pregnancyStatus"), "Active");
        int week = intVal(d.get("currentWeek"));
        String dueDate = str(d.get("dueDate"), "TBD");

        txtHeaderMotherName.setText(motherName);
        txtDetailName.setText(motherName);
        txtMotherInitials.setText(getInitials(motherName));

        boolean highRisk = status.toUpperCase(Locale.ROOT).contains("HIGH");
        txtDetailStatus.setText("Status: " + status);
        txtDetailStatus.setTextColor(highRisk ? 0xFFE74C3C : 0xFF27AE60);

        txtDetailContact.setText(
                "Phone: " + (motherPhone.isEmpty() ? "Not available" : motherPhone)
                        + "\nEmail: " + email
                        + "\nAddress: " + address
                        + "\nDOB: " + dob
        );

        btnCallMother.setEnabled(!motherPhone.isEmpty());
        btnCallMother.setAlpha(motherPhone.isEmpty() ? 0.5f : 1.0f);
        btnCallMother.setText(motherPhone.isEmpty() ? "Phone Unavailable" : "Call " + motherName);

        String trimester = week <= 12 ? "1st Trimester" : (week <= 27 ? "2nd Trimester" : "3rd Trimester");
        String daysText = "";
        Object daysObj = d.get("daysRemaining");
        if (daysObj instanceof Number) {
            long days = ((Number) daysObj).longValue();
            daysText = days >= 0 ? " (" + days + " days remaining)" : " (" + Math.abs(days) + " days past EDD)";
        }

        txtDetailPregnancy.setText("Week " + week + " • " + trimester + "\nExpected Delivery: " + dueDate + daysText);
        progressGestation.setProgress(Math.min(Math.max(week, 0), 40));

        String bp = str(d.get("latestBloodPressure"), "--");
        String weight = d.get("latestWeight") instanceof Number
                ? String.format(Locale.US, "%.1f kg", ((Number) d.get("latestWeight")).doubleValue())
                : "--";
        String sugar = d.get("latestBloodSugar") instanceof Number
                ? String.format(Locale.US, "%.1f mg/dL", ((Number) d.get("latestBloodSugar")).doubleValue())
                : "--";
        int visitsCount = intVal(d.get("visitsCount"));
        int reportsCount = intVal(d.get("medicalReportsCount"));
        int symptomsCount = intVal(d.get("symptomsCount"));

        txtDetailVitals.setText(
                "BP: " + bp + "  •  Weight: " + weight + "  •  Sugar: " + sugar
                        + "\nVisits: " + visitsCount + "  •  Medical Reports: " + reportsCount
                        + "  •  Symptoms: " + symptomsCount
        );
    }

    private void dialMother() {
        if (motherPhone.isEmpty()) return;
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + motherPhone)));
        } catch (Exception e) {
            Toast.makeText(this, "Phone: " + motherPhone, Toast.LENGTH_SHORT).show();
        }
    }

    private String getInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "M";
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }

    private String str(Object o, String def) {
        if (o == null) return def;
        String s = String.valueOf(o).trim();
        return s.isEmpty() || "null".equalsIgnoreCase(s) ? def : s;
    }

    private int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : 0; } catch (Exception e) { return 0; }
    }
}
