package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;
import com.nibm.mothercare.SymptomReport;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportSymptomsActivity extends AppCompatActivity {

    private static final String[] SYMPTOM_OPTIONS = {
            "Nausea / Vomiting",
            "Severe Headache",
            "Blurred Vision / Flashing Lights",
            "Swelling (Face, Hands, or Feet)",
            "Abdominal / Pelvic Pain",
            "Lower Back Pain",
            "Vaginal Bleeding / Fluid Leakage",
            "Reduced Fetal Movement",
            "Dizziness / Fainting",
            "Shortness of Breath",
            "Fever / Chills",
            "Fatigue / Weakness",
            "Other (Specify)"
    };

    private ImageView btnBack;
    private CardView urgentWarningCard;
    private TextView btnCallEmergencyBanner;
    private Spinner spinnerSymptom;
    private EditText edtCustomSymptom;
    private RadioGroup rgSeverity;
    private EditText edtSymptomDate;
    private EditText edtSymptomDescription;
    private ProgressBar progressSubmitSymptom;
    private AppCompatButton btnSubmitSymptom;
    private ProgressBar progressSymptomHistory;
    private LinearLayout symptomsHistoryContainer;

    private int motherId;
    private boolean isSubmitting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_symptoms);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        motherId = getIntent().getIntExtra("mother_id", SessionManager.getMotherId());
        if (motherId <= 0) {
            motherId = SessionManager.getMotherId();
        }

        initializeViews();
        setupSymptomSpinner();
        setupDateDefaultAndPicker();
        setupSeverityListener();

        btnBack.setOnClickListener(v -> finish());
        btnCallEmergencyBanner.setOnClickListener(v -> dialEmergency1990());
        btnSubmitSymptom.setOnClickListener(v -> submitSymptomReport());

        if (motherId <= 0) {
            btnSubmitSymptom.setEnabled(false);
            showHistoryMessage("Mother session not found. Please login again.");
            return;
        }

        loadSymptomHistory();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        urgentWarningCard = findViewById(R.id.urgentWarningCard);
        btnCallEmergencyBanner = findViewById(R.id.btnCallEmergencyBanner);
        spinnerSymptom = findViewById(R.id.spinnerSymptom);
        edtCustomSymptom = findViewById(R.id.edtCustomSymptom);
        rgSeverity = findViewById(R.id.rgSeverity);
        edtSymptomDate = findViewById(R.id.edtSymptomDate);
        edtSymptomDescription = findViewById(R.id.edtSymptomDescription);
        progressSubmitSymptom = findViewById(R.id.progressSubmitSymptom);
        btnSubmitSymptom = findViewById(R.id.btnSubmitSymptom);
        progressSymptomHistory = findViewById(R.id.progressSymptomHistory);
        symptomsHistoryContainer = findViewById(R.id.symptomsHistoryContainer);
    }

    private void setupSymptomSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                SYMPTOM_OPTIONS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSymptom.setAdapter(adapter);

        spinnerSymptom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                boolean isOther = "Other (Specify)".equals(SYMPTOM_OPTIONS[position]);
                edtCustomSymptom.setVisibility(isOther ? View.VISIBLE : View.GONE);
                if (!isOther) {
                    edtCustomSymptom.setError(null);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupDateDefaultAndPicker() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        edtSymptomDate.setText(sdf.format(Calendar.getInstance().getTime()));

        edtSymptomDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    ReportSymptomsActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar chosen = Calendar.getInstance();
                        chosen.set(year, month, dayOfMonth);
                        edtSymptomDate.setText(sdf.format(chosen.getTime()));
                        edtSymptomDate.setError(null);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            );
            dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            dialog.show();
        });
    }

    private void setupSeverityListener() {
        rgSeverity.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbSevere) {
                urgentWarningCard.setVisibility(View.VISIBLE);
            } else {
                urgentWarningCard.setVisibility(View.GONE);
            }
        });
    }

    private String getSelectedSeverity() {
        int id = rgSeverity.getCheckedRadioButtonId();
        if (id == R.id.rbSevere) return "Severe";
        if (id == R.id.rbModerate) return "Moderate";
        return "Mild";
    }

    private void submitSymptomReport() {
        if (isSubmitting) return;

        if (motherId <= 0) {
            Toast.makeText(this, "Mother session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        String selectedSymptom = spinnerSymptom.getSelectedItem() != null
                ? spinnerSymptom.getSelectedItem().toString()
                : "";
        if ("Other (Specify)".equals(selectedSymptom)) {
            String custom = edtCustomSymptom.getText().toString().trim();
            if (custom.isEmpty()) {
                edtCustomSymptom.setError("Please specify the symptom");
                edtCustomSymptom.requestFocus();
                return;
            }
            selectedSymptom = custom;
        }

        String severity = getSelectedSeverity();
        String reportedDate = edtSymptomDate.getText().toString().trim();
        if (reportedDate.isEmpty()) {
            edtSymptomDate.setError("Select date");
            return;
        }

        String description = edtSymptomDescription.getText().toString().trim();
        if (description.isEmpty()) {
            edtSymptomDescription.setError("Please describe your symptom");
            edtSymptomDescription.requestFocus();
            return;
        }

        setSubmitting(true);

        Map<String, Object> body = new HashMap<>();
        body.put("motherId", motherId);
        body.put("symptomName", selectedSymptom);
        body.put("severity", severity);
        body.put("reportedDate", reportedDate);
        body.put("description", description);

        final String finalSeverity = severity;
        RetrofitClient.getApiService()
                .submitSymptom(body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        setSubmitting(false);

                        if (response.isSuccessful() && response.body() != null) {
                            edtSymptomDescription.setText("");
                            edtCustomSymptom.setText("");
                            loadSymptomHistory();

                            if ("Severe".equalsIgnoreCase(finalSeverity)) {
                                showUrgentMedicalDialog(response.body().get("advisoryMessage"));
                            } else {
                                Toast.makeText(ReportSymptomsActivity.this,
                                        "Symptom report saved. Your midwife and doctor can review it.",
                                        Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(ReportSymptomsActivity.this,
                                    extractErrorMessage(response),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        setSubmitting(false);
                        ConnectionErrorDialog.show(
                                ReportSymptomsActivity.this,
                                t.getMessage(),
                                () -> submitSymptomReport()
                        );
                    }
                });
    }

    private void showUrgentMedicalDialog(Object advisoryObj) {
        String msg = advisoryObj != null
                ? String.valueOf(advisoryObj)
                : "You reported a SEVERE symptom. Please seek immediate medical attention at the nearest hospital or call 1990 Suwa Seriya. Do not use this app as a substitute for medical care.";

        MotherCareDialog.showUrgent(
                this,
                "🚨",
                "Seek Immediate Medical Attention",
                "Urgent Symptom Advisory",
                msg,
                "Call 1990 Emergency",
                this::dialEmergency1990,
                "Contact My Midwife",
                () -> {
                    Intent intent = new Intent(ReportSymptomsActivity.this, AssignedMidwifeActivity.class);
                    intent.putExtra("mother_id", motherId);
                    startActivity(intent);
                },
                "Close"
        );
    }

    private void loadSymptomHistory() {
        symptomsHistoryContainer.removeAllViews();
        progressSymptomHistory.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService()
                .getMotherSymptoms(motherId)
                .enqueue(new Callback<List<SymptomReport>>() {
                    @Override
                    public void onResponse(Call<List<SymptomReport>> call, Response<List<SymptomReport>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressSymptomHistory.setVisibility(View.GONE);
                        symptomsHistoryContainer.removeAllViews();

                        if (response.isSuccessful() && response.body() != null) {
                            List<SymptomReport> list = response.body();
                            if (list.isEmpty()) {
                                showHistoryMessage("No symptom reports submitted yet.");
                                return;
                            }
                            for (SymptomReport item : list) {
                                addSymptomCard(item);
                            }
                        } else {
                            showHistoryMessage("Unable to load previous symptoms (HTTP " + response.code() + ").");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<SymptomReport>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressSymptomHistory.setVisibility(View.GONE);
                        showHistoryMessage("Unable to connect to server to load symptom history.");
                    }
                });
    }

    private void showHistoryMessage(String msg) {
        symptomsHistoryContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 36, 24, 36);
        symptomsHistoryContainer.addView(tv);
    }

    private void addSymptomCard(SymptomReport item) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);
        card.setRadius(20);
        card.setCardElevation(3);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 24);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtName = new TextView(this);
        txtName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        txtName.setText(item.getSymptomName() != null ? item.getSymptomName() : "Symptom");
        txtName.setTextColor(0xFF3D3045);
        txtName.setTextSize(15);
        txtName.setTypeface(null, Typeface.BOLD);
        header.addView(txtName);

        TextView txtSeverity = new TextView(this);
        String sev = item.getSeverity() != null ? item.getSeverity() : "Mild";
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

        TextView txtDate = new TextView(this);
        String status = item.getStatus() != null ? item.getStatus() : "Submitted";
        txtDate.setText("Date: " + item.getReportedDate() + " • Status: " + status);
        txtDate.setTextColor(0xFF985AB5);
        txtDate.setTextSize(12);
        txtDate.setTypeface(null, Typeface.BOLD);
        txtDate.setPadding(0, 8, 0, 0);
        layout.addView(txtDate);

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
            txtNotes.setText("Care Team Note: " + item.getMidwifeNotes().trim());
            txtNotes.setTextColor(0xFF27AE60);
            txtNotes.setTextSize(12);
            txtNotes.setTypeface(null, Typeface.BOLD);
            txtNotes.setPadding(0, 8, 0, 0);
            layout.addView(txtNotes);
        }

        card.addView(layout);
        symptomsHistoryContainer.addView(card);
    }

    private void dialEmergency1990() {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:1990")));
        } catch (Exception e) {
            Toast.makeText(this, "Emergency: Dial 1990 Suwa Seriya", Toast.LENGTH_LONG).show();
        }
    }

    private void setSubmitting(boolean submitting) {
        isSubmitting = submitting;
        progressSubmitSymptom.setVisibility(submitting ? View.VISIBLE : View.GONE);
        btnSubmitSymptom.setEnabled(!submitting);
        btnSubmitSymptom.setText(submitting ? "Submitting..." : "Submit Symptom Report");
    }

    private String extractErrorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                JSONObject json = new JSONObject(response.errorBody().string());
                if (json.has("message")) {
                    return json.getString("message");
                }
            }
        } catch (Exception ignored) {}
        return "Failed to submit symptom (HTTP " + response.code() + ")";
    }
}
