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
