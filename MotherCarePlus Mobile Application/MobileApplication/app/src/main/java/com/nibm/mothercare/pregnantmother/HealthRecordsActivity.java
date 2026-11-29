package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.HealthRecord;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthRecordsActivity extends AppCompatActivity {

    private ImageView btnBack;

    private Spinner spinnerPatientRecord;

    private TextView tvPatientLabel;
    private TextView tvPatientName;

    private EditText edtWeeks;
    private EditText edtBP;
    private EditText edtWeight;
    private EditText edtHB;
    private EditText edtSugar;
    private EditText edtWaterIntake;

    private CheckBox chkTT1;
    private CheckBox chkTT2;
    private CheckBox chkUSScan;

    private Button btnUpdateHealthRecord;

    private final List<Map<String, Object>> motherList =
            new ArrayList<>();

    private final List<String> motherNames =
            new ArrayList<>();

    private int userId = -1;
    private int selectedMotherId = -1;
    private int selectedPregnancyId = -1;

    private String selectedMotherName = "Mother";

    private boolean isMother = false;
    private boolean mothersLoaded = false;
    private boolean isLoadingRecord = false;
    private boolean isSaving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_health_records);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();

        userId = SessionManager.getUserId();

        int passedMotherId =
                getIntent().getIntExtra(
                        "mother_id",
                        SessionManager.getMotherId()
                );

        int passedPregnancyId =
                getIntent().getIntExtra(
                        "pregnancy_id",
                        -1
                );

        String role = getIntent().getStringExtra("role");

        if (role == null) {
            role = "";
        }

        role = role.trim().toUpperCase(Locale.ROOT);

        // Identify Mother or Midwife.
        isMother = role.equals("MOTHER")
                || role.equals("PREGNANT_MOTHER")
                || (passedMotherId > 0
                && passedPregnancyId > 0
                && !role.equals("MIDWIFE"));

        btnBack.setOnClickListener(v -> finish());

        btnUpdateHealthRecord.setEnabled(false);

        btnUpdateHealthRecord.setOnClickListener(
                v -> saveHealthRecordToDatabase()
        );

        if (isMother) {

            // ------------------------------------
            // MOTHER LOGIN
            // ------------------------------------

            selectedMotherId = passedMotherId;
            selectedPregnancyId = passedPregnancyId;

            selectedMotherName =
                    getIntent().getStringExtra("name");

            if (selectedMotherName == null
                    || selectedMotherName.trim().isEmpty()) {

                selectedMotherName = "My Pregnancy Record";
            }

            // Mother cannot select another patient.
            spinnerPatientRecord.setVisibility(View.GONE);

            tvPatientLabel.setText("My Health Record");

            tvPatientName.setVisibility(View.VISIBLE);
            tvPatientName.setText(selectedMotherName);

            if (selectedMotherId <= 0
                    || selectedPregnancyId <= 0) {

                Toast.makeText(
                        this,
                        "Mother or pregnancy information not found. Please login again.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            clearHealthRecordFields();

            loadLatestHealthRecord(selectedPregnancyId);

        } else {

            // ------------------------------------
            // MIDWIFE LOGIN
            // ------------------------------------

            spinnerPatientRecord.setVisibility(View.VISIBLE);

            tvPatientLabel.setText("Select Patient");

            tvPatientName.setVisibility(View.GONE);

            loadAssignedMothers();
        }
    }

    // ------------------------------------------------
    // INITIALIZE VIEWS
    // ------------------------------------------------

    private void initializeViews() {

        btnBack = findViewById(R.id.btnBack);

        spinnerPatientRecord =
                findViewById(R.id.spinnerPatientRecord);

        tvPatientLabel =
                findViewById(R.id.tvPatientLabel);

        tvPatientName =
                findViewById(R.id.tvPatientName);

        edtWeeks = findViewById(R.id.edtWeeks);

        edtBP = findViewById(R.id.edtBP);

        edtWeight = findViewById(R.id.edtWeight);

        edtHB = findViewById(R.id.edtHB);

        edtSugar = findViewById(R.id.edtSugar);

        edtWaterIntake =
                findViewById(R.id.edtWaterIntake);

        chkTT1 = findViewById(R.id.chkTT1);

        chkTT2 = findViewById(R.id.chkTT2);

        chkUSScan = findViewById(R.id.chkUSScan);

        btnUpdateHealthRecord =
                findViewById(R.id.btnUpdateHealthRecord);
    }

    // ------------------------------------------------
    // MIDWIFE: LOAD ASSIGNED MOTHERS
    // ------------------------------------------------

    private void loadAssignedMothers() {

        spinnerPatientRecord.setEnabled(false);

        btnUpdateHealthRecord.setEnabled(false);

        if (userId <= 0) {

            Toast.makeText(
                    this,
                    "Please login again. User ID not found.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        RetrofitClient.getApiService()
                .getAssignedPatients(userId)
                .enqueue(new Callback<List<Map<String, Object>>>() {

                    @Override
                    public void onResponse(
                            Call<List<Map<String, Object>>> call,
                            Response<List<Map<String, Object>>> response) {

                        spinnerPatientRecord.setEnabled(true);

                        if (!response.isSuccessful()
                                || response.body() == null) {

                            mothersLoaded = false;

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "Failed to load mothers. Code: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        motherList.clear();
                        motherNames.clear();

                        motherList.addAll(response.body());

                        for (Map<String, Object> mother : motherList) {

                            String name =
                                    getMapString(mother, "name");

                            int currentWeek =
                                    getMapInt(mother, "current_week");

                            String status =
                                    getMapString(
                                            mother,
                                            "pregnancy_status"
                                    );

                            String displayName =
                                    name.isEmpty()
                                            ? "Unknown Mother"
                                            : name;

                            if (currentWeek > 0) {

                                displayName +=
                                        " (" + currentWeek + " Weeks)";
                            }

                            if (status.toUpperCase(Locale.ROOT)
                                    .contains("HIGH_RISK")
                                    || status.toUpperCase(Locale.ROOT)
                                    .contains("HIGH RISK")) {

                                displayName += " - High Risk";
                            }

                            motherNames.add(displayName);
                        }

                        if (motherList.isEmpty()) {

                            mothersLoaded = false;

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "No mothers assigned to you.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        ArrayAdapter<String> adapter =
                                new ArrayAdapter<>(
                                        HealthRecordsActivity.this,
                                        android.R.layout.simple_spinner_item,
                                        motherNames
                                );

                        adapter.setDropDownViewResource(
                                android.R.layout.simple_spinner_dropdown_item
                        );

                        spinnerPatientRecord.setAdapter(adapter);

                        mothersLoaded = true;

                        spinnerPatientRecord.setOnItemSelectedListener(
                                new AdapterView.OnItemSelectedListener() {

                                    @Override
                                    public void onItemSelected(
                                            AdapterView<?> parent,
                                            View view,
                                            int position,
                                            long id) {

                                        if (position >= 0
                                                && position < motherList.size()) {

                                            loadSelectedMother(position);
                                        }
                                    }

                                    @Override
                                    public void onNothingSelected(
                                            AdapterView<?> parent) {
                                    }
                                }
                        );

                        // Select patient passed from another screen.
                        String passedPatient =
                                getIntent().getStringExtra(
                                        "selected_patient"
                                );

                        if (passedPatient != null
                                && !passedPatient.trim().isEmpty()) {

                            for (int i = 0;
                                 i < motherList.size();
                                 i++) {

                                String name =
                                        getMapString(
                                                motherList.get(i),
                                                "name"
                                        );

                                if (name.equalsIgnoreCase(
                                        passedPatient.trim()
                                )) {

                                    spinnerPatientRecord.setSelection(i);
                                    break;
                                }
                            }
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Map<String, Object>>> call,
                            Throwable t) {

                        spinnerPatientRecord.setEnabled(true);

                        mothersLoaded = false;

                        btnUpdateHealthRecord.setEnabled(false);

                        Toast.makeText(
                                HealthRecordsActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // ------------------------------------------------
    // MIDWIFE: SELECT MOTHER
    // ------------------------------------------------

    private void loadSelectedMother(int position) {

        if (position < 0
                || position >= motherList.size()) {

            return;
        }

        Map<String, Object> mother =
                motherList.get(position);

        selectedMotherId =
                getMapInt(mother, "mother_id");

        selectedPregnancyId =
                getMapInt(mother, "pregnancy_id");

        selectedMotherName =
                getMapString(mother, "name");

        int currentWeek =
                getMapInt(mother, "current_week");

        clearHealthRecordFields();

        if (currentWeek > 0) {

            edtWeeks.setText(
                    String.valueOf(currentWeek)
            );
        }

        if (selectedMotherId <= 0
                || selectedPregnancyId <= 0) {

            btnUpdateHealthRecord.setEnabled(false);

            Toast.makeText(
                    this,
                    "Mother or pregnancy record not found.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        loadLatestHealthRecord(selectedPregnancyId);
    }

    // ------------------------------------------------
    // CLEAR FIELDS
    // ------------------------------------------------

    private void clearHealthRecordFields() {

        edtBP.setText("");

        edtWeight.setText("");

        edtHB.setText("");

        edtSugar.setText("");

        edtWaterIntake.setText("");

        chkTT1.setChecked(false);

        chkTT2.setChecked(false);

        chkUSScan.setChecked(false);

        btnUpdateHealthRecord.setEnabled(false);
    }

    // ------------------------------------------------
    // LOAD LATEST HEALTH RECORD
    // ------------------------------------------------

    private void loadLatestHealthRecord(int pregnancyId) {

        isLoadingRecord = true;

        btnUpdateHealthRecord.setEnabled(false);

        RetrofitClient.getApiService()
                .getHealthRecords(pregnancyId)
                .enqueue(new Callback<List<HealthRecord>>() {

                    @Override
                    public void onResponse(
                            Call<List<HealthRecord>> call,
                            Response<List<HealthRecord>> response) {

                        isLoadingRecord = false;

                        if (response.isSuccessful()
                                && response.body() != null
                                && !response.body().isEmpty()) {

                            List<HealthRecord> records =
                                    response.body();

                            HealthRecord latest =
                                    records.get(records.size() - 1);

                            if (latest.getBloodPressure() != null) {

                                edtBP.setText(
                                        latest.getBloodPressure()
                                );
                            }

                            if (latest.getWeight() != null) {

                                edtWeight.setText(
                                        String.valueOf(
                                                latest.getWeight()
                                        )
                                );
                            }

                            if (latest.getBloodSugar() != null) {

                                edtSugar.setText(
                                        String.valueOf(
                                                latest.getBloodSugar()
                                        )
                                );
                            }

                            if (latest.getWaterIntake() != null) {

                                edtWaterIntake.setText(
                                        String.valueOf(
                                                latest.getWaterIntake()
                                        )
                                );
                            }

                            restoreNotes(latest.getNotes());

                        } else if (!response.isSuccessful()) {

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "Could not load health records. Code: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                        btnUpdateHealthRecord.setEnabled(
                                selectedPregnancyId > 0
                        );
                    }

                    @Override
                    public void onFailure(
                            Call<List<HealthRecord>> call,
                            Throwable t) {

                        isLoadingRecord = false;

                        btnUpdateHealthRecord.setEnabled(
                                selectedPregnancyId > 0
                        );

                        Toast.makeText(
                                HealthRecordsActivity.this,
                                "Failed to load health records: "
                                        + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // ------------------------------------------------
    // RESTORE NOTES
    // ------------------------------------------------

    private void restoreNotes(String notes) {

        if (notes == null || notes.trim().isEmpty()) {
            return;
        }

        String value =
                notes.toLowerCase(Locale.ROOT);

        if (value.contains("tt1 given")) {
            chkTT1.setChecked(true);
        }

        if (value.contains("tt2 given")) {
            chkTT2.setChecked(true);
        }

        if (value.contains("ultrasound scan done")) {
            chkUSScan.setChecked(true);
        }

        try {

            int start = value.indexOf("hb:");

            if (start >= 0) {

                int end = value.indexOf("g/dl", start);

                if (end > start) {

                    String hb =
                            notes.substring(
                                    start + 3,
                                    end
                            ).trim();

                    edtHB.setText(hb);
                }
            }

        } catch (Exception ignored) {
            // Ignore malformed notes.
        }
    }

    // ------------------------------------------------
    // MAP HELPERS
    // ------------------------------------------------

    private String getMapString(
            Map<String, Object> map,
            String key) {

        Object value = map.get(key);

        return value != null
                ? String.valueOf(value)
                : "";
    }

    private int getMapInt(
            Map<String, Object> map,
            String key) {

        Object value = map.get(key);

        if (value instanceof Number) {

            return ((Number) value).intValue();
        }

        if (value != null) {

            try {

                return Integer.parseInt(
                        String.valueOf(value)
                );

            } catch (NumberFormatException e) {

                return -1;
            }
        }

        return -1;
    }

    // ------------------------------------------------
    // SAVE HEALTH RECORD
    // ------------------------------------------------

    private void saveHealthRecordToDatabase() {

        if (isSaving) {
            return;
        }

        if (selectedPregnancyId <= 0
                || selectedMotherId <= 0) {

            Toast.makeText(
                    this,
                    "Please select a valid mother and pregnancy.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (isLoadingRecord) {

            Toast.makeText(
                    this,
                    "Please wait until health records are loaded.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (!isMother && !mothersLoaded) {

            Toast.makeText(
                    this,
                    "Please wait until assigned mothers are loaded.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String weeksStr =
                edtWeeks.getText().toString().trim();

        String bpStr =
                edtBP.getText().toString().trim();

        String weightStr =
                edtWeight.getText().toString().trim();

        String hbStr =
                edtHB.getText().toString().trim();

        String sugarStr =
                edtSugar.getText().toString().trim();

        String waterStr =
                edtWaterIntake.getText().toString().trim();

        // Only Midwife updates pregnancy week.
        int currentWeek = -1;

        if (!isMother) {

            if (weeksStr.isEmpty()) {

                edtWeeks.setError("Enter pregnancy week");

                edtWeeks.requestFocus();

                return;
            }

            try {

                currentWeek =
                        Integer.parseInt(weeksStr);

                if (currentWeek < 1
                        || currentWeek > 45) {

                    edtWeeks.setError(
                            "Enter a valid pregnancy week"
                    );

                    edtWeeks.requestFocus();

                    return;
                }

            } catch (NumberFormatException e) {

                edtWeeks.setError(
                        "Invalid pregnancy week"
                );

                edtWeeks.requestFocus();

                return;
            }
        }

        double weight = 0;
        double sugar = 0;
        double water;

        try {

            if (!weightStr.isEmpty()) {

                weight = Double.parseDouble(weightStr);

                if (weight <= 0 || weight > 300) {

                    edtWeight.setError(
                            "Enter a valid weight"
                    );

                    edtWeight.requestFocus();

                    return;
                }
            }

            if (!sugarStr.isEmpty()) {

                sugar = Double.parseDouble(sugarStr);

                if (sugar <= 0) {

                    edtSugar.setError(
                            "Enter a valid blood sugar value"
                    );

                    edtSugar.requestFocus();

                    return;
                }
            }

            if (waterStr.isEmpty()) {

                edtWaterIntake.setError(
                        "Enter daily water intake in litres"
                );

                edtWaterIntake.requestFocus();

                return;
            }

            water = Double.parseDouble(waterStr);

            if (water <= 0 || water > 10) {

                edtWaterIntake.setError(
                        "Enter a valid amount in litres"
                );

                edtWaterIntake.requestFocus();

                return;
            }

        } catch (NumberFormatException e) {

            Toast.makeText(
                    this,
                    "Please enter valid numeric values.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Determine pregnancy status.
        String status = "Active";

        if (!isMother) {

            int position =
                    spinnerPatientRecord.getSelectedItemPosition();

            if (position >= 0
                    && position < motherList.size()) {

                String pregnancyStatus =
                        getMapString(
                                motherList.get(position),
                                "status"
                        );

                if (pregnancyStatus.toUpperCase(Locale.ROOT)
                        .contains("HIGH")) {

                    status = "High Risk";
                }
            }
        }

        // Build request body.
        Map<String, Object> recordBody =
                new HashMap<>();

        if (!weightStr.isEmpty()) {
            recordBody.put("weight", weight);
        }

        if (!bpStr.isEmpty()) {
            recordBody.put("bloodPressure", bpStr);
        }

        if (!sugarStr.isEmpty()) {
            recordBody.put("bloodSugar", sugar);
        }

        recordBody.put("waterIntake", water);

        // Save Hb and checklist information in notes.
        StringBuilder notes =
                new StringBuilder();

        if (!hbStr.isEmpty()) {

            notes.append("Hb: ")
                    .append(hbStr)
                    .append(" g/dL; ");
        }

        if (chkTT1.isChecked()) {
            notes.append("TT1 Given; ");
        }

        if (chkTT2.isChecked()) {
            notes.append("TT2 Given; ");
        }

        if (chkUSScan.isChecked()) {
            notes.append("Ultrasound Scan Done; ");
        }

        recordBody.put(
                "notes",
                notes.toString().trim()
        );

        final int weekToSave = currentWeek;

        final String statusToSave = status;

        isSaving = true;

        btnUpdateHealthRecord.setEnabled(false);

        RetrofitClient.getApiService()
                .addHealthRecord(
                        selectedPregnancyId,
                        recordBody
                )
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response) {

                        if (!response.isSuccessful()) {

                            isSaving = false;

                            btnUpdateHealthRecord.setEnabled(true);

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "Failed to save health record. Code: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // Mother saves own health record.
                        if (isMother) {

                            isSaving = false;

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "Your health record was saved successfully.",
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {

                            // Midwife updates pregnancy progress.
                            updatePregnancyProgress(
                                    selectedPregnancyId,
                                    weekToSave,
                                    statusToSave,
                                    selectedMotherName
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t) {

                        isSaving = false;

                        btnUpdateHealthRecord.setEnabled(true);

                        ConnectionErrorDialog.show(
                                HealthRecordsActivity.this,
                                t.getMessage(),
                                () -> saveHealthRecordToDatabase()
                        );
                    }
                });
    }

    // ------------------------------------------------
    // MIDWIFE: UPDATE PREGNANCY PROGRESS
    // ------------------------------------------------

    private void updatePregnancyProgress(
            int pregnancyId,
            int currentWeek,
            String status,
            String motherName) {

        RetrofitClient.getApiService()
                .updatePregnancy(
                        pregnancyId,
                        currentWeek,
                        status
                )
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response) {

                        isSaving = false;

                        btnUpdateHealthRecord.setEnabled(true);

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "Health record successfully saved for "
                                            + motherName,
                                    Toast.LENGTH_LONG
                            ).show();

                            finish();

                        } else {

                            Toast.makeText(
                                    HealthRecordsActivity.this,
                                    "Health record saved, but pregnancy update failed. Code: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t) {

                        isSaving = false;

                        btnUpdateHealthRecord.setEnabled(true);

                        Toast.makeText(
                                HealthRecordsActivity.this,
                                "Health record saved, but pregnancy update failed: "
                                        + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}