package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.LoginActivity;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.content.Intent;
import android.widget.LinearLayout;

public class MotherDashboardActivity extends AppCompatActivity {

    private int userId;
    private int motherId;
    private int pregnancyId = -1;

    // Pregnancy
    private TextView txtMotherName;
    private TextView txtTrimester;
    private TextView txtWeeks;
    private TextView txtBabySize;
    private TextView txtWeekOfTotal;
    private TextView txtDueDate;
    private ProgressBar pregnancyProgress;

    // Water
    private LinearLayout btnWaterIntake;
    private TextView txtWaterIntake;

    private double currentWaterLiters = 0.0;
    private boolean waterUpdating = false;

    // Kick Counter
    private LinearLayout btnKickCounter;
    private TextView txtKickCount;

    // Health
    private LinearLayout bloodPressureCard;
    private TextView txtBloodPressure;

    private LinearLayout weightCard;
    private TextView txtWeight;

    private LinearLayout btnBloodSugar;
    private TextView txtBloodSugar;

    // Appointment
    private LinearLayout appointmentCard;
    private TextView txtDoctorName;
    private TextView txtAppointmentDate;
    private String nextAppointmentType = "";

    // Services
    private LinearLayout btnMedication;
    private LinearLayout btnVaccination;
    private LinearLayout btnReports;
    private LinearLayout btnReportSymptoms;
    private LinearLayout btnAssignedMidwife;
    private LinearLayout btnFeedback;
    private LinearLayout btnDeliveryInfo;
    private LinearLayout btnEmergency;

    // Nutrition and Exercise
    private LinearLayout nutritionGuide;
    private LinearLayout exerciseGuide;

    // Header
    private ImageButton btnNotification;

    // Navigation
    private LinearLayout navHome;
    private LinearLayout navAppointments;
    private LinearLayout navHealth;
    private LinearLayout navProfile;

    private LinearLayout btnNearbyHospitals;

    private LinearLayout btnReminders;

    private static final long DASHBOARD_REFRESH_INTERVAL_MS = 15000L;
    private static final long RESUME_REFRESH_MIN_INTERVAL_MS = 5000L;
    private boolean isRedirectingToLogin = false;
    private boolean isDashboardFetching = false;
    private long lastDashboardFetchAtMs = 0L;
    private final Handler dashboardRefreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable dashboardRefreshRunnable = new Runnable() {
        @Override
        public void run() {
            if (motherId > 0) {
                fetchMotherDashboard(motherId, true);
                dashboardRefreshHandler.postDelayed(this, DASHBOARD_REFRESH_INTERVAL_MS);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager.init(this);
        SessionManager.SessionState sessionState = SessionManager.getSessionState();
        if (sessionState != SessionManager.SessionState.VALID_MOTHER) {
            redirectToLogin(sessionState == SessionManager.SessionState.EXPIRED
                    ? "Session expired. Please sign in again."
                    : "Mother authentication required. Please sign in.");
            return;
        }

        setContentView(R.layout.activity_mother_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        LinearLayout btnNearbyHospitals =
                findViewById(R.id.btnNearbyHospitals);

        if (btnNearbyHospitals != null) {

            btnNearbyHospitals.setOnClickListener(v -> {

                Intent intent = new Intent(
                        MotherDashboardActivity.this,
                        HospitalListActivity.class
                );

                intent.putExtra("mother_id", motherId);

                startActivity(intent);
            });
        }

        // Get IDs
        userId = getIntent().getIntExtra(
                "user_id",
                SessionManager.getUserId()
        );

        motherId = getIntent().getIntExtra(
                "mother_id",
                SessionManager.getMotherId()
        );

        initializeViews();

        // Initial placeholders
        txtMotherName.setText("Mother");
        txtTrimester.setText("Pregnancy details unavailable");
        txtWeeks.setText("Week not available");
        txtBabySize.setText("Baby growth: --");
        txtWeekOfTotal.setText("Week -- of 40");
        txtDueDate.setText("Due date: Not available");

        txtWeight.setText("-- kg");
        txtBloodPressure.setText("--");
        txtBloodSugar.setText("-- mg/dL");
        txtDoctorName.setText("Checking appointments...");
        txtAppointmentDate.setText("Tap to view or book an appointment");

        currentWaterLiters = 0.0;
        updateWaterText();

        // Check Mother ID
        if (motherId <= 0) {

            Toast.makeText(
                    this,
                    "Mother ID not found. Please login again.",
                    Toast.LENGTH_LONG
            ).show();
        }

        setupTrackerListeners();
        setupServiceListeners();
        setupNavigationListeners();
        MotherCareDialog.attachDashboardExitHandler(this);

        requestNotificationPermission();
    }

    private void requestNotificationPermission() {
        // 1. POST_NOTIFICATIONS permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }

        // 2. SCHEDULE_EXACT_ALARM permission (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            android.app.AlarmManager alarmManager =
                    (android.app.AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                android.content.Intent exactAlarmIntent = new android.content.Intent(
                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                );
                startActivity(exactAlarmIntent);
            }
        }
    }


    // -----------------------------------------
    // INITIALIZE VIEWS
    // -----------------------------------------

    private void initializeViews() {

        txtMotherName = findViewById(R.id.txtMotherName);
        txtTrimester = findViewById(R.id.txtTrimester);
        txtWeeks = findViewById(R.id.txtWeeks);
        txtBabySize = findViewById(R.id.txtBabySize);
        txtWeekOfTotal = findViewById(R.id.txtWeekOfTotal);
        txtDueDate = findViewById(R.id.txtDueDate);
        pregnancyProgress = findViewById(R.id.pregnancyProgress);

        // Water
        btnWaterIntake = findViewById(R.id.btnWaterIntake);
        txtWaterIntake = findViewById(R.id.txtWaterIntake);

        // Kick Counter
        btnKickCounter = findViewById(R.id.btnKickCounter);
        txtKickCount = findViewById(R.id.txtKickCount);

        // Health
        bloodPressureCard = findViewById(R.id.bloodPressureCard);
        txtBloodPressure = findViewById(R.id.txtBloodPressure);

        weightCard = findViewById(R.id.weightCard);
        txtWeight = findViewById(R.id.txtWeight);

        btnBloodSugar = findViewById(R.id.btnBloodSugar);
        txtBloodSugar = findViewById(R.id.txtBloodSugar);

        // Appointment
        appointmentCard = findViewById(R.id.appointmentCard);
        txtDoctorName = findViewById(R.id.txtDoctorName);
        txtAppointmentDate = findViewById(R.id.txtAppointmentDate);

        // Services
        btnMedication = findViewById(R.id.btnMedication);
        btnVaccination = findViewById(R.id.btnVaccination);
        btnReports = findViewById(R.id.btnReports);
        btnReportSymptoms = findViewById(R.id.btnReportSymptoms);
        btnAssignedMidwife = findViewById(R.id.btnAssignedMidwife);

        btnFeedback = findViewById(R.id.btnFeedback);
        btnDeliveryInfo = findViewById(R.id.btnDeliveryInfo);
        btnEmergency = findViewById(R.id.btnEmergency);

        // Nutrition and Exercise
        nutritionGuide = findViewById(R.id.btnNutritionGuide);
        exerciseGuide = findViewById(R.id.btnExerciseGuide);

        // Header
        btnNotification = findViewById(R.id.btnNotification);

        // Bottom Navigation
        navHome = findViewById(R.id.navHome);
        navAppointments = findViewById(R.id.navAppointments);
        navHealth = findViewById(R.id.navHealth);
        navProfile = findViewById(R.id.navProfile);

        btnNearbyHospitals = findViewById(R.id.btnNearbyHospitals);

        btnReminders = findViewById(R.id.btnReminders);
    }


    // -----------------------------------------
    // DASHBOARD API
    // -----------------------------------------

    private void fetchMotherDashboard(int id) {
        fetchMotherDashboard(id, false);
    }

    private void fetchMotherDashboard(int id, boolean isBackgroundRefresh) {
        if (isDashboardFetching) {
            return;
        }
        isDashboardFetching = true;

        RetrofitClient.getApiService()
                .getMotherDashboard(id)
                .enqueue(new Callback<Map<String, Object>>() {

                    @Override
                    public void onResponse(
                            Call<Map<String, Object>> call,
                            Response<Map<String, Object>> response
                    ) {
                        isDashboardFetching = false;
                        if (isFinishing() || isDestroyed() || isRedirectingToLogin) {
                            return;
                        }

                        if (response.code() == 401 || response.code() == 403) {
                            redirectToLogin("Session expired or unauthorized. Please sign in again.");
                            return;
                        }

                        if (!response.isSuccessful() || response.body() == null) {

                            if (!isBackgroundRefresh) {
                                Toast.makeText(
                                        MotherDashboardActivity.this,
                                        "Unable to load dashboard.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }

                            return;
                        }

                        lastDashboardFetchAtMs = System.currentTimeMillis();

                        Map<String, Object> body = response.body();

                        Object success = body.get("success");

                        if (success instanceof Boolean
                                && !((Boolean) success)) {

                            Toast.makeText(
                                    MotherDashboardActivity.this,
                                    "Mother details not found.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // Mother Name
                        String name = getStringValue(body, "name");

                        if (name != null && !name.trim().isEmpty()) {
                            txtMotherName.setText(name);
                        }

                        // Pregnancy ID
                        Object pregnancyObject = body.get("pregnancyId");

                        if (pregnancyObject instanceof Number) {
                            pregnancyId = ((Number) pregnancyObject).intValue();
                        }

                        // Pregnancy Week
                        Object weekObject = body.get("currentWeek");

                        if (weekObject instanceof Number) {

                            int weeks = ((Number) weekObject).intValue();

                            txtWeeks.setText(weeks + " Weeks");
                            txtWeekOfTotal.setText("Week " + weeks + " of 40");

                            pregnancyProgress.setMax(40);
                            pregnancyProgress.setProgress(
                                    Math.min(Math.max(weeks, 0), 40)
                            );
                        } else {
                            txtWeekOfTotal.setText("Week -- of 40");
                        }

                        // Trimester
                        String trimester = getStringValue(body, "trimester");

                        if (trimester != null) {
                            txtTrimester.setText(trimester);
                        }

                        // Due Date
                        String dueDate = getStringValue(body, "dueDate");

                        if (dueDate != null) {
                            txtDueDate.setText(
                                    "Due: " + formatDate(dueDate)
                            );
                        }

                        // Weight
                        Object weight = body.get("latestWeight");

                        if (weight instanceof Number) {

                            txtWeight.setText(
                                    String.format(
                                            Locale.getDefault(),
                                            "%.1f kg",
                                            ((Number) weight).doubleValue()
                                    )
                            );
                        } else {
                            txtWeight.setText("-- kg");
                        }

                        // Blood Pressure
                        String bloodPressure =
                                getStringValue(body, "latestBloodPressure");

                        txtBloodPressure.setText(bloodPressure != null ? bloodPressure : "--");

                        // Blood Sugar
                        Object bloodSugar = body.get("latestBloodSugar");

                        if (bloodSugar instanceof Number) {

                            txtBloodSugar.setText(
                                    String.format(
                                            Locale.getDefault(),
                                            "%.1f mg/dL",
                                            ((Number) bloodSugar).doubleValue()
                                    )
                            );
                        } else {
                            txtBloodSugar.setText("-- mg/dL");
                        }

                        // Baby Growth (synced from web doctor/admin updates)
                        Object hasGrowthObj = body.get("hasBabyGrowth");
                        boolean hasBabyGrowth = hasGrowthObj instanceof Boolean && (Boolean) hasGrowthObj;
                        Object babyGrowthWeekObj = body.get("babyGrowthWeek");
                        int growthWeek = babyGrowthWeekObj instanceof Number
                                ? ((Number) babyGrowthWeekObj).intValue() : -1;
                        Object babyLengthObj = body.get("babyLength");
                        double babyLength = babyLengthObj instanceof Number
                                ? ((Number) babyLengthObj).doubleValue() : 0.0;
                        Object babyWeightObj = body.get("babyWeight");
                        double babyWeight = babyWeightObj instanceof Number
                                ? ((Number) babyWeightObj).doubleValue() : 0.0;
                        String babySizeFruit = getStringValue(body, "babySizeFruit");
                        String babyExpectedWeight = getStringValue(body, "babyExpectedWeight");
                        String babyExpectedLength = getStringValue(body, "babyExpectedLength");

                        txtBabySize.setText(formatBabyGrowthSummary(
                                hasBabyGrowth,
                                growthWeek,
                                babyLength,
                                babyWeight,
                                babySizeFruit,
                                babyExpectedWeight,
                                babyExpectedLength
                        ));

                        // Water Intake
                        Object water = body.get("latestWaterIntake");

                        if (water instanceof Number) {
                            currentWaterLiters =
                                    ((Number) water).doubleValue();
                        } else {
                            currentWaterLiters = 0.0;
                        }

                        updateWaterText();

                        // Next Appointment
                        bindNextAppointment(id, body);
                    }

                    @Override
                    public void onFailure(
                            Call<Map<String, Object>> call,
                            Throwable t
                    ) {
                        isDashboardFetching = false;

                        if (!isBackgroundRefresh) {
                            Toast.makeText(
                                    MotherDashboardActivity.this,
                                    "Dashboard connection failed: " + t.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
                });
    }

    private String formatBabyGrowthSummary(
            boolean hasBabyGrowth,
            int growthWeek,
            double babyLength,
            double babyWeight,
            String babySizeFruit,
            String babyExpectedWeight,
            String babyExpectedLength
    ) {
        if (hasBabyGrowth || babyLength > 0 || babyWeight > 0) {
            StringBuilder sb = new StringBuilder();
            sb.append(growthWeek > 0 ? "Week " + growthWeek + " Growth: " : "Baby growth: ");
            boolean addedMetric = false;
            if (babyLength > 0) {
                sb.append(String.format(Locale.getDefault(), "%.1f cm", babyLength));
                addedMetric = true;
            }
            if (babyWeight > 0) {
                if (addedMetric) sb.append(" • ");
                sb.append(formatWeightGrams(babyWeight));
                addedMetric = true;
            }
            if (!addedMetric) {
                sb.append("Recorded");
            }
            if (babySizeFruit != null) {
                sb.append(" (").append(babySizeFruit).append(")");
            }
            return sb.toString();
        }
        if (babySizeFruit != null) {
            if (babyExpectedLength != null && babyExpectedWeight != null) {
                return "Size of a " + babySizeFruit + " • Avg " + babyExpectedLength + ", " + babyExpectedWeight;
            }
            return "Size of a " + babySizeFruit;
        }
        return "Tap to view baby growth";
    }

    private String formatWeightGrams(double grams) {
        if (Math.abs(grams - Math.rint(grams)) < 0.05) {
            return String.format(Locale.getDefault(), "%,.0f g", grams);
        }
        return String.format(Locale.getDefault(), "%,.1f g", grams);
    }


    // -----------------------------------------
    // WATER INTAKE
    // -----------------------------------------

    private void updateWaterText() {

        txtWaterIntake.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2fL / 2.5L",
                        currentWaterLiters
                )
        );
    }


    private void addWaterIntake() {

        if (waterUpdating) {
            return;
        }

        if (pregnancyId <= 0) {

            Toast.makeText(
                    this,
                    "Pregnancy record not found.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        double newAmount = currentWaterLiters + 0.25;

        if (newAmount > 3.5) {

            Toast.makeText(
                    this,
                    "Daily water tracker limit reached.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        waterUpdating = true;
        btnWaterIntake.setEnabled(false);

        RetrofitClient.getApiService()
                .updateWaterIntake(pregnancyId, newAmount)
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response
                    ) {

                        waterUpdating = false;
                        btnWaterIntake.setEnabled(true);

                        if (response.isSuccessful()) {

                            currentWaterLiters = newAmount;

                            updateWaterText();

                            Toast.makeText(
                                    MotherDashboardActivity.this,
                                    "250ml water saved successfully.",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    MotherDashboardActivity.this,
                                    "Water intake could not be saved.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t
                    ) {

                        waterUpdating = false;
                        btnWaterIntake.setEnabled(true);

                        Toast.makeText(
                                MotherDashboardActivity.this,
                                "Connection error. Water not saved.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }


    // -----------------------------------------
    // HELPER METHODS
    // -----------------------------------------

    private String getStringValue(
            Map<String, Object> data,
            String key
    ) {

        Object value = data.get(key);

        if (value == null) {
            return null;
        }

        String result = String.valueOf(value);

        if (result.trim().isEmpty()
                || result.equalsIgnoreCase("null")) {
            return null;
        }

        return result;
    }


    private String formatDate(String date) {

        try {

            SimpleDateFormat input =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            SimpleDateFormat output =
                    new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

            Date parsed = input.parse(date);

            if (parsed != null) {
                return output.format(parsed);
            }

        } catch (Exception ignored) {
        }

        return date;
    }

    private String formatTime(String time) {
        if (time == null || time.trim().isEmpty()) {
            return "";
        }
        String trimmed = time.trim();
        try {
            SimpleDateFormat input = new SimpleDateFormat("HH:mm", Locale.US);
            SimpleDateFormat output = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            Date parsed = input.parse(trimmed);
            if (parsed != null) {
                return output.format(parsed);
            }
        } catch (Exception ignored) {
        }
        return trimmed;
    }

    private void bindNextAppointment(int id, Map<String, Object> body) {
        Object hasNextObj = body.get("hasNextAppointment");
        if (hasNextObj instanceof Boolean) {
            if ((Boolean) hasNextObj) {
                String doctor = getStringValue(body, "nextAppointmentDoctor");
                String date = getStringValue(body, "nextAppointmentDate");
                String time = getStringValue(body, "nextAppointmentTime");
                String status = getStringValue(body, "nextAppointmentStatus");
                String type = getStringValue(body, "nextAppointmentType");

                nextAppointmentType = type != null ? type : "DOCTOR";
                txtDoctorName.setText(doctor != null ? doctor : "Upcoming Appointment");

                String formattedDate = date != null ? formatDate(date) : "";
                String formattedTime = time != null ? formatTime(time) : "";
                StringBuilder details = new StringBuilder();
                if (!formattedDate.isEmpty()) {
                    details.append(formattedDate);
                }
                if (!formattedTime.isEmpty()) {
                    if (details.length() > 0) details.append(" • ");
                    details.append(formattedTime);
                }
                if (status != null && !status.isEmpty()) {
                    if (details.length() > 0) details.append(" • ");
                    details.append(status);
                }
                txtAppointmentDate.setText(details.length() > 0
                        ? details.toString()
                        : "Tap to view details");
            } else {
                nextAppointmentType = "";
                txtDoctorName.setText("No upcoming appointments");
                txtAppointmentDate.setText("Tap to schedule a doctor appointment");
            }
            return;
        }
        // Fallback when dashboard response does not include nextAppointment fields
        fetchNextAppointmentFallback(id);
    }

    private void fetchNextAppointmentFallback(int id) {
        RetrofitClient.getApiService().getAppointments(id).enqueue(new Callback<List<Appointment>>() {
            @Override
            public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().isEmpty()) {
                    nextAppointmentType = "";
                    txtDoctorName.setText("No upcoming appointments");
                    txtAppointmentDate.setText("Tap to schedule a doctor appointment");
                    return;
                }
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                Appointment earliest = null;
                for (Appointment a : response.body()) {
                    if (a == null || a.getAppointmentDate() == null) continue;
                    String st = a.getStatus();
                    if ("Cancelled".equalsIgnoreCase(st) || "Completed".equalsIgnoreCase(st)) continue;
                    if (a.getAppointmentDate().compareTo(today) < 0) continue;
                    if (earliest == null || a.getAppointmentDate().compareTo(earliest.getAppointmentDate()) < 0) {
                        earliest = a;
                    }
                }
                if (earliest == null) {
                    nextAppointmentType = "";
                    txtDoctorName.setText("No upcoming appointments");
                    txtAppointmentDate.setText("Tap to schedule a doctor appointment");
                    return;
                }
                nextAppointmentType = "DOCTOR";
                txtDoctorName.setText(earliest.getDoctorName());
                String formattedDate = formatDate(earliest.getAppointmentDate());
                String formattedTime = formatTime(earliest.getAppointmentTime());
                String status = earliest.getStatus();
                txtAppointmentDate.setText(formattedDate
                        + (!formattedTime.isEmpty() ? " • " + formattedTime : "")
                        + (!status.isEmpty() ? " • " + status : ""));
            }

            @Override
            public void onFailure(Call<List<Appointment>> call, Throwable t) {
                nextAppointmentType = "";
                txtDoctorName.setText("No upcoming appointments");
                txtAppointmentDate.setText("Tap to manage appointments");
            }
        });
    }


    // -----------------------------------------
    // TRACKER LISTENERS
    // -----------------------------------------

    private void setupTrackerListeners() {

        // Water
        btnWaterIntake.setOnClickListener(v -> addWaterIntake());

        // Kick Counter
        btnKickCounter.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    KickCounterActivity.class
            );

            intent.putExtra("user_id", userId);

            startActivity(intent);
        });

        // Blood Pressure
        bloodPressureCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    HealthRecordsActivity.class
            );

            intent.putExtra("user_id", userId);
            intent.putExtra("mother_id", motherId);
            intent.putExtra("pregnancy_id", pregnancyId);

            startActivity(intent);
        });

        // Weight
        weightCard.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    HealthRecordsActivity.class
            );

            intent.putExtra("user_id", userId);
            intent.putExtra("mother_id", motherId);
            intent.putExtra("pregnancy_id", pregnancyId);

            startActivity(intent);
        });

        // Blood Sugar
        btnBloodSugar.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    HealthRecordsActivity.class
            );

            intent.putExtra("user_id", userId);
            intent.putExtra("mother_id", motherId);
            intent.putExtra("pregnancy_id", pregnancyId);

            startActivity(intent);
        });

        // Appointment
        appointmentCard.setOnClickListener(v -> {
            Class<?> targetActivity = "HOME_VISIT".equalsIgnoreCase(nextAppointmentType)
                    ? AssignedMidwifeActivity.class
                    : AppointmentsActivity.class;
            Intent intent = new Intent(this, targetActivity);
            intent.putExtra("user_id", userId);
            intent.putExtra("mother_id", motherId);
            startActivity(intent);
        });

        btnReminders.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MotherDashboardActivity.this,
                    ReminderActivity.class
            );

            intent.putExtra("mother_id", motherId);

            startActivity(intent);
        });

        // Baby Growth
        txtWeeks.setOnClickListener(v -> openBabyGrowth());
        txtBabySize.setOnClickListener(v -> openBabyGrowth());
    }


    // -----------------------------------------
    // BABY GROWTH
    // -----------------------------------------

    private void openBabyGrowth() {

        if (pregnancyId <= 0) {

            Toast.makeText(
                    this,
                    "Pregnancy record not found.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(
                this,
                BabyGrowthActivity.class
        );

        intent.putExtra("pregnancy_id", pregnancyId);
        intent.putExtra("user_id", userId);
        intent.putExtra("mother_id", motherId);

        startActivity(intent);
    }


    // -----------------------------------------
    // SERVICE LISTENERS
    // -----------------------------------------

    private void setupServiceListeners() {

        // Medication
        btnMedication.setOnClickListener(v ->
                openActivity(MedicationActivity.class));

        // Vaccination
        btnVaccination.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MotherDashboardActivity.this,
                    VaccinationsActivity.class
            );

            intent.putExtra("mother_id", motherId);

            startActivity(intent);
        });

        //Near by hospitals

        btnNearbyHospitals.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MotherDashboardActivity.this,
                    HospitalListActivity.class
            );
            startActivity(intent);
        });

        // Reports
        btnReports.setOnClickListener(v ->
                openActivity(MedicalReportsActivity.class));

        // Report Symptoms
        if (btnReportSymptoms != null) {
            btnReportSymptoms.setOnClickListener(v ->
                    openActivity(ReportSymptomsActivity.class));
        }

        // Assigned Midwife
        if (btnAssignedMidwife != null) {
            btnAssignedMidwife.setOnClickListener(v ->
                    openActivity(AssignedMidwifeActivity.class));
        }

        // Nutrition Guide
        nutritionGuide.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    PregnancyGuideActivity.class
            );

            intent.putExtra("guide_type", "nutrition");

            startActivity(intent);
        });

        // Exercise Guide
        exerciseGuide.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    PregnancyGuideActivity.class
            );

            intent.putExtra("guide_type", "exercise");

            startActivity(intent);
        });

        // Feedback
        btnFeedback.setOnClickListener(v ->
                openActivity(FeedbackActivity.class));

        // Delivery Info
        btnDeliveryInfo.setOnClickListener(v ->
                openActivity(DeliveryInfoActivity.class));

        // Emergency
        btnEmergency.setOnClickListener(v -> {

            try {

                Intent dialIntent = new Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:1990")
                );

                startActivity(dialIntent);

            } catch (Exception e) {

                Toast.makeText(
                        this,
                        "Emergency: Dial 1990 Suwa Seriya",
                        Toast.LENGTH_LONG
                ).show();
            }
        });

        // Notifications
        btnNotification.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MotherDashboardActivity.this,
                    NotificationsActivity.class
            );

            intent.putExtra("mother_id", motherId);

            startActivity(intent);
        });
    }


    // -----------------------------------------
    // COMMON ACTIVITY OPENER
    // -----------------------------------------

    private void openActivity(Class<?> activityClass) {

        Intent intent = new Intent(this, activityClass);

        intent.putExtra("user_id", userId);
        intent.putExtra("mother_id", motherId);
        intent.putExtra("pregnancy_id", pregnancyId);

        startActivity(intent);
    }


    // -----------------------------------------
    // BOTTOM NAVIGATION
    // -----------------------------------------

    private void setupNavigationListeners() {

        navHome.setOnClickListener(v -> {
            // Already on Home
        });

        navAppointments.setOnClickListener(v ->
                openActivity(AppointmentsActivity.class));

        navHealth.setOnClickListener(v ->
                openActivity(HealthRecordsActivity.class));

        navProfile.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    MotherProfileActivity.class
            );

            intent.putExtra("user_id", userId);
            intent.putExtra("mother_id", motherId);
            intent.putExtra("name", txtMotherName.getText().toString());

            startActivity(intent);
        });
    }


    // -----------------------------------------
    // ON RESUME / ON PAUSE
    // -----------------------------------------

    @Override
    protected void onResume() {

        super.onResume();

        if (isRedirectingToLogin) {
            return;
        }
        SessionManager.SessionState sessionState = SessionManager.getSessionState();
        if (sessionState != SessionManager.SessionState.VALID_MOTHER) {
            redirectToLogin(sessionState == SessionManager.SessionState.EXPIRED
                    ? "Session expired. Please sign in again."
                    : "Mother authentication required. Please sign in.");
            return;
        }

        if (motherId > 0) {
            long now = System.currentTimeMillis();
            if ((now - lastDashboardFetchAtMs) >= RESUME_REFRESH_MIN_INTERVAL_MS) {
                fetchMotherDashboard(motherId, false);
            }
            ReminderScheduler.syncAllRemindersIfNeeded(this, motherId);
            dashboardRefreshHandler.removeCallbacks(dashboardRefreshRunnable);
            dashboardRefreshHandler.postDelayed(dashboardRefreshRunnable, DASHBOARD_REFRESH_INTERVAL_MS);
        }

        if (txtKickCount != null) {

            int activeUserId = userId > 0
                    ? userId
                    : SessionManager.getUserId();

            if (activeUserId > 0) {

                txtKickCount.setText(
                        KickCounterActivity.getTodayCount(
                                this,
                                activeUserId
                        ) + " Kicks"
                );
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        dashboardRefreshHandler.removeCallbacks(dashboardRefreshRunnable);
    }

    private void redirectToLogin(String message) {
        if (isRedirectingToLogin) {
            return;
        }
        isRedirectingToLogin = true;
        dashboardRefreshHandler.removeCallbacks(dashboardRefreshRunnable);
        SessionManager.clear();
        Toast.makeText(
                MotherDashboardActivity.this,
                message,
                Toast.LENGTH_LONG
        ).show();
        Intent login = new Intent(MotherDashboardActivity.this, LoginActivity.class);
        login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(login);
        finish();
    }
}