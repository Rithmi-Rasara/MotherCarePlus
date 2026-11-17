package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.HealthAdviceActivity;
import com.nibm.mothercare.LoginActivity;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MidwifeDashboardActivity extends AppCompatActivity {

    private TextView txtMidwifeName;
    private TextView txtClinicAreaHeader;
    private TextView txtClinicArea;
    private TextView txtDateValue;
    private TextView txtTotalPatients;
    private TextView txtTodayVisits;
    private TextView txtVisitsStatLabel;
    private TextView txtHighRisk;
    private TextView txtExpectedDeliveries;
    private TextView txtMidwifeNotifBadge;
    private ImageView btnMidwifeNotification;
    private ProgressBar progressMidwifeDashboard;

    private LinearLayout statTotalPatients;
    private LinearLayout statTodayVisits;
    private LinearLayout statHighRisk;
    private LinearLayout statExpectedDeliveries;

    private LinearLayout btnAssignedMothers;
    private LinearLayout btnScheduleVisit;
    private LinearLayout btnPregnancyProgress;
    private LinearLayout btnExpectedDeliveries;
    private LinearLayout btnHealthAdvice;
    private LinearLayout btnAddPatient;
    private LinearLayout btnHealthRecords;
    private LinearLayout btnPatientSymptoms;
    private TextView txtSeeAll;

    private LinearLayout attentionContainer;
    private LinearLayout upcomingVisitsContainer;
    private LinearLayout recentActivitiesContainer;

    private LinearLayout navHome;
    private LinearLayout navPatients;
    private LinearLayout navVisits;
    private LinearLayout navProfile;

    private static final long RESUME_REFRESH_MIN_INTERVAL_MS = 5000L;
    private int userId;
    private String midwifeName;
    private boolean isRedirectingToLogin = false;
    private boolean isDashboardFetching = false;
    private long lastDashboardFetchAtMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager.init(this);
        SessionManager.SessionState sessionState = SessionManager.getSessionState();
        if (sessionState != SessionManager.SessionState.VALID_MIDWIFE) {
            redirectToLogin(sessionState == SessionManager.SessionState.EXPIRED
                    ? "Session expired. Please sign in again."
                    : "Midwife authentication required. Please sign in.");
            return;
        }

        setContentView(R.layout.activity_midwife_dashboard);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        userId = getIntent().getIntExtra("user_id", SessionManager.getUserId());
        if (userId <= 0) {
            userId = SessionManager.getUserId();
        }

        midwifeName = getIntent().getStringExtra("name");
        if (midwifeName == null || midwifeName.trim().isEmpty()) {
            midwifeName = SessionManager.getName();
        }
        if (midwifeName == null || midwifeName.trim().isEmpty()) {
            midwifeName = "Midwife";
        }

        initializeViews();
        txtMidwifeName.setText(midwifeName);
        txtClinicAreaHeader.setText("MOH Maternity Care Unit");
        txtClinicArea.setText("Syncing assigned MOH division...");

        String today = new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH).format(new Date());
        txtDateValue.setText(today);

        setupListeners();
        MotherCareDialog.attachDashboardExitHandler(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isRedirectingToLogin) {
            return;
        }
        SessionManager.SessionState sessionState = SessionManager.getSessionState();
        if (sessionState != SessionManager.SessionState.VALID_MIDWIFE) {
            redirectToLogin(sessionState == SessionManager.SessionState.EXPIRED
                    ? "Session expired. Please sign in again."
                    : "Midwife authentication required. Please sign in.");
            return;
        }
        if (userId > 0 && (System.currentTimeMillis() - lastDashboardFetchAtMs) >= RESUME_REFRESH_MIN_INTERVAL_MS) {
            fetchDashboardStats(userId);
        }
    }

    private void redirectToLogin(String message) {
        if (isRedirectingToLogin) {
            return;
        }
        isRedirectingToLogin = true;
        SessionManager.clear();
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        Intent login = new Intent(this, LoginActivity.class);
        login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(login);
        finish();
    }

    // Connect XML views
    private void initializeViews() {
        txtMidwifeName = findViewById(R.id.txtMidwifeName);
        txtClinicAreaHeader = findViewById(R.id.txtClinicAreaHeader);
        txtClinicArea = findViewById(R.id.txtClinicArea);
        txtDateValue = findViewById(R.id.txtDateValue);
        txtTotalPatients = findViewById(R.id.txtTotalPatients);
        txtTodayVisits = findViewById(R.id.txtTodayVisits);
        txtVisitsStatLabel = findViewById(R.id.txtVisitsStatLabel);
        txtHighRisk = findViewById(R.id.txtHighRisk);
        txtExpectedDeliveries = findViewById(R.id.txtExpectedDeliveries);
        txtMidwifeNotifBadge = findViewById(R.id.txtMidwifeNotifBadge);
        btnMidwifeNotification = findViewById(R.id.btnMidwifeNotification);
        progressMidwifeDashboard = findViewById(R.id.progressMidwifeDashboard);

        statTotalPatients = findViewById(R.id.statTotalPatients);
        statTodayVisits = findViewById(R.id.statTodayVisits);
        statHighRisk = findViewById(R.id.statHighRisk);
        statExpectedDeliveries = findViewById(R.id.statExpectedDeliveries);

        btnAssignedMothers = findViewById(R.id.btnAssignedMothers);
        btnScheduleVisit = findViewById(R.id.btnScheduleVisit);
        btnPregnancyProgress = findViewById(R.id.btnPregnancyProgress);
        btnExpectedDeliveries = findViewById(R.id.btnExpectedDeliveries);
        btnHealthAdvice = findViewById(R.id.btnHealthAdvice);
        btnAddPatient = findViewById(R.id.btnAddPatient);
        btnHealthRecords = findViewById(R.id.btnHealthRecords);
        btnPatientSymptoms = findViewById(R.id.btnPatientSymptoms);
        txtSeeAll = findViewById(R.id.txtSeeAll);

        attentionContainer = findViewById(R.id.attentionContainer);
        upcomingVisitsContainer = findViewById(R.id.upcomingVisitsContainer);
        recentActivitiesContainer = findViewById(R.id.recentActivitiesContainer);

        navHome = findViewById(R.id.navHome);
        navPatients = findViewById(R.id.navPatients);
        navVisits = findViewById(R.id.navVisits);
        navProfile = findViewById(R.id.navProfile);
    }

    // Setup button clicks
    private void setupListeners() {
        btnMidwifeNotification.setOnClickListener(v ->
                startActivity(new Intent(this, MidwifeNotificationsActivity.class)));

        statTotalPatients.setOnClickListener(v -> openPatientsList(false));
        btnAssignedMothers.setOnClickListener(v -> openPatientsList(false));
        navPatients.setOnClickListener(v -> openPatientsList(false));

        statHighRisk.setOnClickListener(v -> openPatientsList(true));

        statTodayVisits.setOnClickListener(v -> startActivity(new Intent(this, ScheduleVisitActivity.class)));
        btnScheduleVisit.setOnClickListener(v -> startActivity(new Intent(this, ScheduleVisitActivity.class)));
        txtSeeAll.setOnClickListener(v -> startActivity(new Intent(this, ScheduleVisitActivity.class)));
        navVisits.setOnClickListener(v -> startActivity(new Intent(this, ScheduleVisitActivity.class)));

        statExpectedDeliveries.setOnClickListener(v -> startActivity(new Intent(this, MidwifeDeliveriesActivity.class)));
        btnExpectedDeliveries.setOnClickListener(v -> startActivity(new Intent(this, MidwifeDeliveriesActivity.class)));

        btnPregnancyProgress.setOnClickListener(v -> startActivity(new Intent(this, PregnancyProgressActivity.class)));
        btnHealthAdvice.setOnClickListener(v -> {
            Intent i = new Intent(this, HealthAdviceActivity.class);
            i.putExtra("role", "MIDWIFE");
            startActivity(i);
        });

        btnAddPatient.setOnClickListener(v -> {
            Intent i = new Intent(this, MotherRegistrationActivity.class);
            i.putExtra("midwife_user_id", userId);
            startActivity(i);
        });

        btnHealthRecords.setOnClickListener(v -> startActivity(new Intent(this, MidwifeHealthRecordsActivity.class)));
        btnPatientSymptoms.setOnClickListener(v -> startActivity(new Intent(this, MidwifeSymptomsActivity.class)));

        navHome.setOnClickListener(v -> fetchDashboardStats(userId));
        navProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, MidwifeProfileActivity.class);
            i.putExtra("name", txtMidwifeName.getText().toString());
            startActivity(i);
        });
    }

    private void openPatientsList(boolean filterHighRisk) {
        Intent i = new Intent(this, PatientsListActivity.class);
        i.putExtra("user_id", userId);
        i.putExtra("filter_high_risk", filterHighRisk);
        startActivity(i);
    }

    // Load dashboard stats from API
    private void fetchDashboardStats(int uid) {
        if (isDashboardFetching) {
            return;
        }
        isDashboardFetching = true;
        progressMidwifeDashboard.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService()
                .getMidwifeDashboard(uid)
                .enqueue(new Callback<MidwifeDashboardResponse>() {
                    @Override
                    public void onResponse(Call<MidwifeDashboardResponse> call, Response<MidwifeDashboardResponse> response) {
                        isDashboardFetching = false;
                        if (isFinishing() || isDestroyed()) return;
                        progressMidwifeDashboard.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            lastDashboardFetchAtMs = System.currentTimeMillis();
                            bindDashboard(response.body());
                        } else if (response.code() == 401 || response.code() == 403) {
                            redirectToLogin("Session expired or unauthorized. Please sign in again.");
                        } else {
                            Toast.makeText(MidwifeDashboardActivity.this,
                                    "Unable to load dashboard (HTTP " + response.code() + ")",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<MidwifeDashboardResponse> call, Throwable t) {
                        isDashboardFetching = false;
                        if (isFinishing() || isDestroyed()) return;
                        progressMidwifeDashboard.setVisibility(View.GONE);
                        ConnectionErrorDialog.show(
                                MidwifeDashboardActivity.this,
                                t.getMessage(),
                                () -> fetchDashboardStats(uid)
                        );
                    }
                });
    }

    private void bindDashboard(MidwifeDashboardResponse data) {
        if (hasText(data.getMidwifeName())) {
            midwifeName = data.getMidwifeName();
            txtMidwifeName.setText(midwifeName);
            SessionManager.setName(midwifeName);
        }
        String area = hasText(data.getArea()) ? data.getArea() : "MOH Assigned Care Division";
        txtClinicAreaHeader.setText(area);
        txtClinicArea.setText("Assigned Area: " + area);

        txtTotalPatients.setText(String.valueOf(data.getTotalPatients()));
        txtTodayVisits.setText(String.valueOf(data.getUpcomingVisitsCount()));
        txtVisitsStatLabel.setText("Upcoming Visits (" + data.getTodayVisits() + " Today)");
        txtHighRisk.setText(String.valueOf(data.getHighRisk()));
        txtExpectedDeliveries.setText(String.valueOf(data.getExpectedDeliveriesCount()));

        long unread = data.getUnreadNotificationsCount();
        if (unread > 0) {
            txtMidwifeNotifBadge.setVisibility(View.VISIBLE);
            txtMidwifeNotifBadge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        } else {
            txtMidwifeNotifBadge.setVisibility(View.GONE);
        }

        renderAttentionMothers(data.getMothersRequiringAttention());
        renderUpcomingVisits(data.getUpcomingVisits());
        renderRecentActivities(data.getRecentActivities());
    }

    // Show mothers needing attention
    private void renderAttentionMothers(List<Map<String, Object>> list) {
        attentionContainer.removeAllViews();
        if (list == null || list.isEmpty()) {
            addEmptyRow(attentionContainer, "All assigned mothers are currently stable.");
            return;
        }
        for (Map<String, Object> item : list) {
            int motherId = intVal(item.get("mother_id"));
            String name = strVal(item.get("name"), "Mother");
            int week = intVal(item.get("current_week"));
            String reason = strVal(item.get("reason"), "Attention required");

            CardView card = createCard();
            LinearLayout row = createCardRow(card);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(name + (week > 0 ? "  •  Week " + week : ""));
            tvTitle.setTextColor(0xFF3D3045);
            tvTitle.setTextSize(15);
            tvTitle.setTypeface(null, Typeface.BOLD);
            row.addView(tvTitle);

            TextView tvReason = new TextView(this);
            tvReason.setText(reason);
            tvReason.setTextColor(0xFFE91E63);
            tvReason.setTextSize(12);
            tvReason.setTypeface(null, Typeface.BOLD);
            tvReason.setPadding(0, dp(4), 0, 0);
            row.addView(tvReason);

            card.setOnClickListener(v -> {
                if (motherId > 0) {
                    Intent i = new Intent(this, MotherDetailActivity.class);
                    i.putExtra("mother_id", motherId);
                    startActivity(i);
                }
            });
            attentionContainer.addView(card);
        }
    }

    // Show upcoming home visits
    private void renderUpcomingVisits(List<Map<String, Object>> visits) {
        upcomingVisitsContainer.removeAllViews();
        if (visits == null || visits.isEmpty()) {
            addEmptyRow(upcomingVisitsContainer, "No upcoming home visits scheduled.");
            return;
        }
        for (Map<String, Object> v : visits) {
            String name = strVal(v.get("patient_name"), "Mother");
            String date = strVal(v.get("visit_date"), "");
            String time = strVal(v.get("visit_time"), "");
            String status = strVal(v.get("status"), "Scheduled");

            CardView card = createCard();
            LinearLayout row = createCardRow(card);

            TextView tvName = new TextView(this);
            tvName.setText(name);
            tvName.setTextColor(0xFF3D3045);
            tvName.setTextSize(15);
            tvName.setTypeface(null, Typeface.BOLD);
            row.addView(tvName);

            TextView tvWhen = new TextView(this);
            tvWhen.setText("Visit: " + date + (!time.isEmpty() ? " at " + time : "") + "  •  " + status);
            tvWhen.setTextColor(0xFF985AB5);
            tvWhen.setTextSize(12);
            tvWhen.setPadding(0, dp(4), 0, 0);
            row.addView(tvWhen);

            card.setOnClickListener(view -> {
                Intent i = new Intent(this, ScheduleVisitActivity.class);
                i.putExtra("selected_patient", name);
                startActivity(i);
            });
            upcomingVisitsContainer.addView(card);
        }
    }

    // Show recent activity items
    private void renderRecentActivities(List<Map<String, Object>> activities) {
        recentActivitiesContainer.removeAllViews();
        if (activities == null || activities.isEmpty()) {
            addEmptyRow(recentActivitiesContainer, "No recent maternal care activities recorded yet.");
            return;
        }
        for (Map<String, Object> act : activities) {
            int motherId = intVal(act.get("mother_id"));
            String title = strVal(act.get("title"), "Activity");
            String subtitle = strVal(act.get("subtitle"), "");
            String date = strVal(act.get("date"), "");

            CardView card = createCard();
            LinearLayout row = createCardRow(card);

            TextView tvTitle = new TextView(this);
            tvTitle.setText(title);
            tvTitle.setTextColor(0xFF3D3045);
            tvTitle.setTextSize(14);
            tvTitle.setTypeface(null, Typeface.BOLD);
            row.addView(tvTitle);

            String meta = (subtitle.isEmpty() ? "" : subtitle + " • ") + date;
            TextView tvSub = new TextView(this);
            tvSub.setText(meta);
            tvSub.setTextColor(0xFF756A7D);
            tvSub.setTextSize(12);
            tvSub.setPadding(0, dp(4), 0, 0);
            row.addView(tvSub);

            if (motherId > 0) {
                card.setOnClickListener(v -> {
                    Intent i = new Intent(this, MotherDetailActivity.class);
                    i.putExtra("mother_id", motherId);
                    startActivity(i);
                });
            }
            recentActivitiesContainer.addView(card);
        }
    }

    private CardView createCard() {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(params);
        card.setRadius(dp(18));
        card.setCardElevation(dp(3));
        card.setCardBackgroundColor(0xFFFFFFFF);
        return card;
    }

    private LinearLayout createCardRow(CardView card) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackgroundResource(R.drawable.white_card_background);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.addView(row);
        return row;
    }

    private void addEmptyRow(LinearLayout container, String text) {
        LinearLayout box = new LinearLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        box.setLayoutParams(params);
        box.setBackgroundResource(R.drawable.white_card_background);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(13);
        box.addView(tv);
        container.addView(box);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private String strVal(Object o, String def) {
        if (o == null) return def;
        String s = String.valueOf(o).trim();
        return s.isEmpty() || "null".equalsIgnoreCase(s) ? def : s;
    }

    private int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : 0; } catch (Exception e) { return 0; }
    }

    private boolean hasText(String s) {
        return s != null && !s.trim().isEmpty() && !"null".equalsIgnoreCase(s.trim());
    }
}
