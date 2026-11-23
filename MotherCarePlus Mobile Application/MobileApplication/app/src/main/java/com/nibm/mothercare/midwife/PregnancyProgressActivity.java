package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PregnancyProgressActivity extends AppCompatActivity {

    private static final String[] STATUS_OPTIONS = {
            "Active",
            "Normal Progress",
            "High Risk",
            "Approaching Delivery"
    };

    private ImageView btnBack;
    private Spinner spinnerProgressMother, spinnerProgressStatus;
    private TextView txtProgressSummary;
    private EditText edtProgressWeek, edtProgressBP, edtProgressWeight, edtProgressObs;
    private AppCompatButton btnSaveProgress;
    private ProgressBar progressHistoryLoader;
    private LinearLayout progressHistoryContainer;

    private final List<Map<String, Object>> motherList = new ArrayList<>();
    private final List<String> motherNames = new ArrayList<>();
    private int preselectedMotherId = -1;
    private int selectedMotherId = -1;
    private boolean isSaving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pregnancy_progress);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        preselectedMotherId = getIntent().getIntExtra("mother_id", -1);

        btnBack = findViewById(R.id.btnBack);
        spinnerProgressMother = findViewById(R.id.spinnerProgressMother);
        spinnerProgressStatus = findViewById(R.id.spinnerProgressStatus);
        txtProgressSummary = findViewById(R.id.txtProgressSummary);
        edtProgressWeek = findViewById(R.id.edtProgressWeek);
        edtProgressBP = findViewById(R.id.edtProgressBP);
        edtProgressWeight = findViewById(R.id.edtProgressWeight);
        edtProgressObs = findViewById(R.id.edtProgressObs);
        btnSaveProgress = findViewById(R.id.btnSaveProgress);
        progressHistoryLoader = findViewById(R.id.progressHistoryLoader);
        progressHistoryContainer = findViewById(R.id.progressHistoryContainer);

        btnBack.setOnClickListener(v -> finish());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, STATUS_OPTIONS);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProgressStatus.setAdapter(statusAdapter);

        btnSaveProgress.setOnClickListener(v -> saveProgressUpdate());

        loadAssignedMothers();
    }

    // Load mothers into dropdown
    private void loadAssignedMothers() {
        btnSaveProgress.setEnabled(false);
        RetrofitClient.getApiService().getAssignedPatients(SessionManager.getUserId())
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            motherList.clear();
                            motherNames.clear();
                            motherList.addAll(response.body());

                            int selectIndex = 0;
                            for (int i = 0; i < motherList.size(); i++) {
                                Map<String, Object> m = motherList.get(i);
                                int mId = intVal(m.get("mother_id"));
                                int week = intVal(m.get("current_week"));
                                String name = str(m.get("name"), "Mother");
                                motherNames.add(name + (week > 0 ? " (Week " + week + ")" : ""));
                                if (preselectedMotherId > 0 && mId == preselectedMotherId) {
                                    selectIndex = i;
                                }
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    PregnancyProgressActivity.this,
                                    android.R.layout.simple_spinner_item,
                                    motherNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerProgressMother.setAdapter(adapter);
                            spinnerProgressMother.setSelection(selectIndex);
                            btnSaveProgress.setEnabled(true);

                            spinnerProgressMother.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                                    if (pos >= 0 && pos < motherList.size()) {
                                        selectedMotherId = intVal(motherList.get(pos).get("mother_id"));
                                        loadMotherProgress(selectedMotherId);
                                    }
                                }

                                @Override public void onNothingSelected(AdapterView<?> parent) {}
                            });
                        } else {
                            txtProgressSummary.setText("No mothers are assigned to your account.");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        ConnectionErrorDialog.show(PregnancyProgressActivity.this, t.getMessage(), () -> loadAssignedMothers());
                    }
                });
    }

    // Load pregnancy progress history
    private void loadMotherProgress(int motherId) {
        progressHistoryLoader.setVisibility(View.VISIBLE);
        progressHistoryContainer.removeAllViews();

        RetrofitClient.getApiService().getMotherPregnancyProgress(motherId)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressHistoryLoader.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            bindProgressData(response.body());
                        } else {
                            txtProgressSummary.setText("Unable to load pregnancy progress (HTTP " + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressHistoryLoader.setVisibility(View.GONE);
                        txtProgressSummary.setText("Connection error loading pregnancy progress.");
                    }
                });
    }

    @SuppressWarnings("unchecked")
    private void bindProgressData(Map<String, Object> data) {
        int currentWeek = intVal(data.get("currentWeek"));
        String dueDate = str(data.get("dueDate"), "TBD");
        String status = str(data.get("status"), "Active");
        String trimester = currentWeek <= 12 ? "1st Trimester" : (currentWeek <= 27 ? "2nd Trimester" : "3rd Trimester");

        txtProgressSummary.setText(
                "Current Week: " + currentWeek + " (" + trimester + ")\n"
                        + "Expected Delivery Date: " + dueDate + "\n"
                        + "Pregnancy Status: " + status
        );

        if (currentWeek > 0) {
            edtProgressWeek.setText(String.valueOf(currentWeek));
        }
        for (int i = 0; i < STATUS_OPTIONS.length; i++) {
            if (STATUS_OPTIONS[i].equalsIgnoreCase(status)) {
                spinnerProgressStatus.setSelection(i);
                break;
            }
        }

        progressHistoryContainer.removeAllViews();
        List<Map<String, Object>> history = (List<Map<String, Object>>) data.get("progressHistory");
        List<Map<String, Object>> records = (List<Map<String, Object>>) data.get("healthRecords");

        boolean hasAny = false;
        if (history != null && !history.isEmpty()) {
            hasAny = true;
            for (Map<String, Object> h : history) {
                addHistoryCard(
                        "Week " + intVal(h.get("weekNumber")) + " • " + str(h.get("status"), "Active"),
                        str(h.get("recordedDate"), ""),
                        formatVitals(h.get("bloodPressure"), h.get("weight"), h.get("bloodSugar")),
                        str(h.get("observations"), "")
                );
            }
        }

        if (records != null && !records.isEmpty()) {
            hasAny = true;
            for (Map<String, Object> r : records) {
                addHistoryCard(
                        "Health Indicator Check",
                        str(r.get("recordDate"), ""),
                        formatVitals(r.get("bloodPressure"), r.get("weight"), r.get("bloodSugar")),
                        str(r.get("notes"), "")
                );
            }
        }

        if (!hasAny) {
            TextView tv = new TextView(this);
            tv.setText("No pregnancy progress history recorded yet.");
            tv.setTextColor(0xFF756A7D);
            tv.setTextSize(13);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(16, 28, 16, 28);
            progressHistoryContainer.addView(tv);
        }
    }

    private String formatVitals(Object bp, Object wt, Object sugar) {
        StringBuilder sb = new StringBuilder();
        String bpStr = str(bp, "");
        if (!bpStr.isEmpty()) sb.append("BP: ").append(bpStr);
        if (wt instanceof Number) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(String.format(Locale.US, "Weight: %.1f kg", ((Number) wt).doubleValue()));
        }
        if (sugar instanceof Number) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(String.format(Locale.US, "Sugar: %.1f mg/dL", ((Number) sugar).doubleValue()));
        }
        return sb.toString();
    }

    private void addHistoryCard(String title, String date, String vitals, String notes) {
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
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFF3D3045);
        tvTitle.setTextSize(14);
        tvTitle.setTypeface(null, Typeface.BOLD);
        box.addView(tvTitle);

        if (!date.isEmpty()) {
            TextView tvDate = new TextView(this);
            tvDate.setText("Date: " + date);
            tvDate.setTextColor(0xFF985AB5);
            tvDate.setTextSize(12);
            tvDate.setTypeface(null, Typeface.BOLD);
            tvDate.setPadding(0, 4, 0, 0);
            box.addView(tvDate);
        }

        if (!vitals.isEmpty()) {
            TextView tvVitals = new TextView(this);
            tvVitals.setText(vitals);
            tvVitals.setTextColor(0xFF4D394F);
            tvVitals.setTextSize(13);
            tvVitals.setPadding(0, 6, 0, 0);
            box.addView(tvVitals);
        }

        if (!notes.isEmpty()) {
            TextView tvNotes = new TextView(this);
            tvNotes.setText(notes);
            tvNotes.setTextColor(0xFF756A7D);
            tvNotes.setTextSize(12);
            tvNotes.setPadding(0, 6, 0, 0);
            box.addView(tvNotes);
        }

        card.addView(box);
        progressHistoryContainer.addView(card);
    }

    // Save new progress update to backend
    private void saveProgressUpdate() {
        if (isSaving || selectedMotherId <= 0) return;

        String weekStr = edtProgressWeek.getText().toString().trim();
        if (weekStr.isEmpty()) {
            edtProgressWeek.setError("Enter pregnancy week");
            edtProgressWeek.requestFocus();
            return;
        }

        int week;
        try {
            week = Integer.parseInt(weekStr);
            if (week < 1 || week > 45) {
                edtProgressWeek.setError("Enter week between 1 and 45");
                edtProgressWeek.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            edtProgressWeek.setError("Invalid week number");
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("weekNumber", week);
        body.put("status", spinnerProgressStatus.getSelectedItem() != null
                ? spinnerProgressStatus.getSelectedItem().toString() : "Active");

        String bp = edtProgressBP.getText().toString().trim();
        if (!bp.isEmpty()) body.put("bloodPressure", bp);

        String wtStr = edtProgressWeight.getText().toString().trim();
        if (!wtStr.isEmpty()) {
            try {
                body.put("weight", Double.parseDouble(wtStr));
            } catch (NumberFormatException e) {
                edtProgressWeight.setError("Enter valid weight");
                return;
            }
        }

        String obs = edtProgressObs.getText().toString().trim();
        if (!obs.isEmpty()) body.put("observations", obs);

        isSaving = true;
        btnSaveProgress.setEnabled(false);
        btnSaveProgress.setText("Saving...");

        RetrofitClient.getApiService().addMotherPregnancyProgress(selectedMotherId, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        isSaving = false;
                        btnSaveProgress.setEnabled(true);
                        btnSaveProgress.setText("Save Progress Update");

                        if (response.isSuccessful()) {
                            Toast.makeText(PregnancyProgressActivity.this,
                                    "Pregnancy progress saved!", Toast.LENGTH_SHORT).show();
                            edtProgressObs.setText("");
                            loadMotherProgress(selectedMotherId);
                        } else {
                            Toast.makeText(PregnancyProgressActivity.this,
                                    "Save failed (HTTP " + response.code() + ")", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        isSaving = false;
                        btnSaveProgress.setEnabled(true);
                        btnSaveProgress.setText("Save Progress Update");
                        ConnectionErrorDialog.show(PregnancyProgressActivity.this, t.getMessage(), () -> saveProgressUpdate());
                    }
                });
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
