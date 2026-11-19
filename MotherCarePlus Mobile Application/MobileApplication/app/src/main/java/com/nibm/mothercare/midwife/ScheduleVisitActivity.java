package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScheduleVisitActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Spinner spinnerMother, spinnerStatus;
    private EditText edtVisitDate, edtVisitTime, edtHealthInfo, edtObservations, edtAdvice, edtFollowUp;
    private Button btnSaveVisit;
    private ProgressBar progressVisitHistory;
    private LinearLayout visitHistoryContainer;

    private final List<Map<String, Object>> motherList = new ArrayList<>();
    private final List<String> motherNames = new ArrayList<>();
    private boolean mothersLoaded = false;
    private int preselectedMotherId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule_visit);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        preselectedMotherId = getIntent().getIntExtra("mother_id", -1);

        btnBack = findViewById(R.id.btnBack);
        spinnerMother = findViewById(R.id.spinnerMother);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        edtVisitDate = findViewById(R.id.edtVisitDate);
        edtVisitTime = findViewById(R.id.edtVisitTime);
        edtHealthInfo = findViewById(R.id.edtHealthInfo);
        edtObservations = findViewById(R.id.edtObservations);
        edtAdvice = findViewById(R.id.edtAdvice);
        edtFollowUp = findViewById(R.id.edtFollowUp);
        btnSaveVisit = findViewById(R.id.btnSaveVisit);
        progressVisitHistory = findViewById(R.id.progressVisitHistory);
        visitHistoryContainer = findViewById(R.id.visitHistoryContainer);

        btnBack.setOnClickListener(v -> finish());

        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat tf = new SimpleDateFormat("hh:mm a", Locale.US);
        Calendar now = Calendar.getInstance();
        edtVisitDate.setText(df.format(now.getTime()));
        edtVisitTime.setText(tf.format(now.getTime()));

        setupStatusSpinner();
        edtVisitDate.setOnClickListener(v -> showDatePicker());
        edtVisitTime.setOnClickListener(v -> showTimePicker());
        btnSaveVisit.setOnClickListener(v -> saveVisitToDatabase());

        loadAssignedMothers();
        loadVisitHistory();
    }

    // Pick visit date
    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(y, m, d);
                    edtVisitDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(chosen.getTime()));
                    edtVisitDate.setError(null);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    // Pick visit time
    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, h, m) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(Calendar.HOUR_OF_DAY, h);
                    chosen.set(Calendar.MINUTE, m);
                    edtVisitTime.setText(new SimpleDateFormat("hh:mm a", Locale.US).format(chosen.getTime()));
                    edtVisitTime.setError(null);
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
        );
        dialog.show();
    }

    // Load assigned mothers for spinner
    private void loadAssignedMothers() {
        spinnerMother.setEnabled(false);
        btnSaveVisit.setEnabled(false);

        RetrofitClient.getApiService()
                .getAssignedPatients(SessionManager.getUserId())
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        spinnerMother.setEnabled(true);

                        if (response.isSuccessful() && response.body() != null) {
                            motherList.clear();
                            motherNames.clear();
                            motherList.addAll(response.body());

                            for (Map<String, Object> mother : motherList) {
                                String name = str(mother.get("name"));
                                int week = intVal(mother.get("current_week"));
                                motherNames.add(name + (week > 0 ? " (" + week + " Weeks)" : ""));
                            }

                            if (motherList.isEmpty()) {
                                mothersLoaded = false;
                                btnSaveVisit.setEnabled(false);
                                Toast.makeText(ScheduleVisitActivity.this,
                                        "No mothers assigned to you.", Toast.LENGTH_LONG).show();
                                return;
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    ScheduleVisitActivity.this,
                                    android.R.layout.simple_spinner_item,
                                    motherNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerMother.setAdapter(adapter);
                            mothersLoaded = true;
                            btnSaveVisit.setEnabled(true);

                            String passedPatient = getIntent().getStringExtra("selected_patient");
                            for (int i = 0; i < motherList.size(); i++) {
                                int mId = intVal(motherList.get(i).get("mother_id"));
                                String mName = str(motherList.get(i).get("name"));
                                if ((preselectedMotherId > 0 && mId == preselectedMotherId)
                                        || (passedPatient != null && mName.equalsIgnoreCase(passedPatient))) {
                                    spinnerMother.setSelection(i);
                                    break;
                                }
                            }
                        } else {
                            mothersLoaded = false;
                            btnSaveVisit.setEnabled(false);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        spinnerMother.setEnabled(true);
                        mothersLoaded = false;
                        btnSaveVisit.setEnabled(false);
                        ConnectionErrorDialog.show(ScheduleVisitActivity.this, t.getMessage(), () -> loadAssignedMothers());
                    }
                });
    }

    private void setupStatusSpinner() {
        String[] statuses = {
                "Scheduled Home Visit",
                "Completed - Normal Progress",
                "Completed - High Risk Follow-up Required",
                "Postponed by Mother"
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
    }

    // Save home visit to backend
    private void saveVisitToDatabase() {
        if (!mothersLoaded || motherList.isEmpty()) {
            Toast.makeText(this, "Please wait until assigned mothers load.", Toast.LENGTH_SHORT).show();
            return;
        }
        int pos = spinnerMother.getSelectedItemPosition();
        if (pos < 0 || pos >= motherList.size()) return;

        String visitDate = edtVisitDate.getText().toString().trim();
        String visitTime = edtVisitTime.getText().toString().trim();
        if (visitDate.isEmpty()) {
            edtVisitDate.setError("Select visit date");
            return;
        }
        if (visitTime.isEmpty()) {
            edtVisitTime.setError("Select visit time");
            return;
        }

        Map<String, Object> selectedMother = motherList.get(pos);
        String motherName = str(selectedMother.get("name"));
        int assignmentId = intVal(selectedMother.get("assignment_id"));
        if (assignmentId <= 0) {
            Toast.makeText(this, "Assignment ID not found for selected mother.", Toast.LENGTH_LONG).show();
            return;
        }

        String observations = edtObservations.getText().toString().trim();
        String healthInfo = edtHealthInfo.getText().toString().trim();
        String advice = edtAdvice.getText().toString().trim();
        String followUp = edtFollowUp.getText().toString().trim();
        String status = spinnerStatus.getSelectedItem() != null
                ? spinnerStatus.getSelectedItem().toString()
                : "Scheduled Home Visit";

        if (observations.isEmpty() && !status.startsWith("Scheduled")) {
            edtObservations.setError("Enter clinical observations");
            edtObservations.requestFocus();
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("assignmentId", assignmentId);
        body.put("visitDate", visitDate);
        body.put("visitTime", visitTime);
        body.put("observations", observations.isEmpty() ? "Scheduled Home Visit" : observations);
        body.put("healthInfo", healthInfo);
        body.put("advice", advice);
        body.put("followUp", followUp);
        body.put("pregnancyProgress", status);

        btnSaveVisit.setEnabled(false);
        btnSaveVisit.setText("Saving Visit...");

        RetrofitClient.getApiService().recordVisitJson(body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isFinishing() || isDestroyed()) return;
                btnSaveVisit.setEnabled(true);
                btnSaveVisit.setText("Save Home Visit Record");

                if (response.isSuccessful()) {
                    Toast.makeText(ScheduleVisitActivity.this,
                            "Home visit saved for " + motherName, Toast.LENGTH_LONG).show();
                    edtObservations.setText("");
                    edtHealthInfo.setText("");
                    edtAdvice.setText("");
                    edtFollowUp.setText("");
                    loadVisitHistory();
                } else {
                    Toast.makeText(ScheduleVisitActivity.this,
                            "Failed to save visit (HTTP " + response.code() + ")", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                btnSaveVisit.setEnabled(true);
                btnSaveVisit.setText("Save Home Visit Record");
                ConnectionErrorDialog.show(ScheduleVisitActivity.this, t.getMessage(), () -> saveVisitToDatabase());
            }
        });
    }

    // Load past home visits
    private void loadVisitHistory() {
        progressVisitHistory.setVisibility(View.VISIBLE);
        visitHistoryContainer.removeAllViews();

        Call<List<Map<String, Object>>> call = preselectedMotherId > 0
                ? RetrofitClient.getApiService().getMotherVisits(preselectedMotherId)
                : RetrofitClient.getApiService().getMidwifeVisits();

        call.enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (isFinishing() || isDestroyed()) return;
                progressVisitHistory.setVisibility(View.GONE);
                visitHistoryContainer.removeAllViews();

                if (response.isSuccessful() && response.body() != null) {
                    List<Map<String, Object>> visits = response.body();
                    if (visits.isEmpty()) {
                        showHistoryMessage("No home visits recorded yet.");
                        return;
                    }
                    for (Map<String, Object> v : visits) {
                        addVisitCard(v);
                    }
                } else {
                    showHistoryMessage("Unable to load visit history (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                progressVisitHistory.setVisibility(View.GONE);
                showHistoryMessage("Unable to connect to load visit history.");
            }
        });
    }

    private void addVisitCard(Map<String, Object> v) {
        int visitId = intVal(v.get("visit_id"));
        String motherName = str(v.get("mother_name"));
        String date = str(v.get("visit_date"));
        String time = str(v.get("visit_time"));
        String status = str(v.get("pregnancy_progress"));
        String obs = str(v.get("observations"));
        String healthInfo = str(v.get("health_info"));
        String advice = str(v.get("advice"));
        String followUp = str(v.get("follow_up"));

        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 18);
        card.setLayoutParams(params);
        card.setRadius(18);
        card.setCardElevation(3);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(28, 22, 28, 22);

        TextView tvTitle = new TextView(this);
        tvTitle.setText((motherName.isEmpty() ? "Mother" : motherName) + "  •  " + (status.isEmpty() ? "Visit" : status));
        tvTitle.setTextColor(0xFF3D3045);
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        box.addView(tvTitle);

        TextView tvDate = new TextView(this);
        tvDate.setText("Date: " + date + (!time.isEmpty() ? " at " + time : ""));
        tvDate.setTextColor(0xFF985AB5);
        tvDate.setTextSize(12);
        tvDate.setTypeface(null, Typeface.BOLD);
        tvDate.setPadding(0, 4, 0, 0);
        box.addView(tvDate);

        StringBuilder details = new StringBuilder();
        if (!healthInfo.isEmpty()) details.append("Health Info: ").append(healthInfo);
        if (!obs.isEmpty()) details.append(details.length() > 0 ? "\n" : "").append("Observations: ").append(obs);
        if (!advice.isEmpty()) details.append(details.length() > 0 ? "\n" : "").append("Advice: ").append(advice);
        if (!followUp.isEmpty()) details.append(details.length() > 0 ? "\n" : "").append("Follow-up: ").append(followUp);

        if (details.length() > 0) {
            TextView tvDet = new TextView(this);
            tvDet.setText(details.toString());
            tvDet.setTextColor(0xFF5A4E63);
            tvDet.setTextSize(13);
            tvDet.setPadding(0, 8, 0, 0);
            box.addView(tvDet);
        }

        if (visitId > 0 && !status.toLowerCase(Locale.ROOT).contains("completed")) {
            AppCompatButton btnDone = new AppCompatButton(this);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 88);
            bp.setMargins(0, 12, 0, 0);
            btnDone.setLayoutParams(bp);
            btnDone.setText("Mark Visit Completed");
            btnDone.setAllCaps(false);
            btnDone.setTextColor(0xFF985AB5);
            btnDone.setTextSize(12);
            btnDone.setBackgroundResource(R.drawable.quick_action_background);
            btnDone.setOnClickListener(view -> markVisitCompleted(visitId));
            box.addView(btnDone);
        }

        card.addView(box);
        visitHistoryContainer.addView(card);
    }

    private void markVisitCompleted(int visitId) {
        Map<String, Object> body = new HashMap<>();
        body.put("pregnancyProgress", "Completed - Normal Progress");
        RetrofitClient.getApiService().updateMidwifeVisit(visitId, body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful()) {
                    Toast.makeText(ScheduleVisitActivity.this, "Visit marked as completed.", Toast.LENGTH_SHORT).show();
                    loadVisitHistory();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {}
        });
    }

    private void showHistoryMessage(String msg) {
        visitHistoryContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(13);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 32, 24, 32);
        visitHistoryContainer.addView(tv);
    }

    private String str(Object o) {
        if (o == null) return "";
        String s = String.valueOf(o).trim();
        return "null".equalsIgnoreCase(s) ? "" : s;
    }

    private int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : -1; } catch (Exception e) { return -1; }
    }
}
