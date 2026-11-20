package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MidwifeNotificationsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView btnMarkAllRead;
    private ProgressBar progressMidwifeNotifs;
    private LinearLayout midwifeNotifsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_midwife_notifications);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBack = findViewById(R.id.btnBack);
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead);
        progressMidwifeNotifs = findViewById(R.id.progressMidwifeNotifs);
        midwifeNotifsContainer = findViewById(R.id.midwifeNotifsContainer);

        btnBack.setOnClickListener(v -> finish());
        btnMarkAllRead.setOnClickListener(v -> markAllRead());

        loadNotifications();
    }

    // Load midwife notifications
    private void loadNotifications() {
        progressMidwifeNotifs.setVisibility(View.VISIBLE);
        midwifeNotifsContainer.removeAllViews();

        RetrofitClient.getApiService().getMidwifeNotifications()
                .enqueue(new Callback<List<MidwifeNotificationItem>>() {
                    @Override
                    public void onResponse(Call<List<MidwifeNotificationItem>> call, Response<List<MidwifeNotificationItem>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMidwifeNotifs.setVisibility(View.GONE);
                        midwifeNotifsContainer.removeAllViews();

                        if (response.isSuccessful() && response.body() != null) {
                            List<MidwifeNotificationItem> list = response.body();
                            if (list.isEmpty()) {
                                showMessage("No midwife notifications at the moment.");
                                return;
                            }
                            for (MidwifeNotificationItem item : list) {
                                addNotificationCard(item);
                            }
                        } else {
                            showMessage("Unable to load notifications (HTTP " + response.code() + ").");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<MidwifeNotificationItem>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMidwifeNotifs.setVisibility(View.GONE);
                        showMessage("Unable to connect to server.");
                        ConnectionErrorDialog.show(MidwifeNotificationsActivity.this, t.getMessage(), () -> loadNotifications());
                    }
                });
    }

    private void addNotificationCard(MidwifeNotificationItem n) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 18);
        card.setLayoutParams(params);
        card.setRadius(20);
        card.setCardElevation(3);
        card.setCardBackgroundColor(n.isRead() ? 0xFFFFFFFF : 0xFFF5ECFB);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(28, 22, 28, 22);

        TextView badge = new TextView(this);
        String type = n.getType() != null ? n.getType() : "ALERT";
        badge.setText(formatType(type) + (n.isRead() ? "" : "  •  NEW"));
        badge.setTextSize(11);
        badge.setTypeface(null, Typeface.BOLD);
        if ("DELIVERY_DUE".equalsIgnoreCase(type) || "SYMPTOM_ALERT".equalsIgnoreCase(type)) {
            badge.setTextColor(0xFFE74C3C);
        } else if ("HOME_VISIT".equalsIgnoreCase(type)) {
            badge.setTextColor(0xFF2980B9);
        } else {
            badge.setTextColor(0xFF985AB5);
        }
        box.addView(badge);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(n.getTitle() != null ? n.getTitle() : "Notification");
        tvTitle.setTextColor(0xFF3D3045);
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setPadding(0, 6, 0, 0);
        box.addView(tvTitle);

        TextView tvMsg = new TextView(this);
        tvMsg.setText(n.getMessage() != null ? n.getMessage() : "");
        tvMsg.setTextColor(0xFF5A4E63);
        tvMsg.setTextSize(13);
        tvMsg.setPadding(0, 6, 0, 0);
        box.addView(tvMsg);

        if (n.getCreatedAt() != null && !n.getCreatedAt().isEmpty()) {
            TextView tvDate = new TextView(this);
            tvDate.setText(n.getCreatedAt());
            tvDate.setTextColor(0xFF8A7F91);
            tvDate.setTextSize(11);
            tvDate.setPadding(0, 8, 0, 0);
            box.addView(tvDate);
        }

        card.addView(box);
        card.setOnClickListener(v -> handleNotificationClick(n));
        midwifeNotifsContainer.addView(card);
    }

    private void handleNotificationClick(MidwifeNotificationItem n) {
        if (!n.isRead()) {
            RetrofitClient.getApiService().markMidwifeNotificationRead(n.getNotificationId())
                    .enqueue(new Callback<MidwifeNotificationItem>() {
                        @Override
                        public void onResponse(Call<MidwifeNotificationItem> call, Response<MidwifeNotificationItem> response) {
                            if (!isFinishing() && !isDestroyed()) loadNotifications();
                        }

                        @Override
                        public void onFailure(Call<MidwifeNotificationItem> call, Throwable t) {}
                    });
        }

        String type = n.getType() != null ? n.getType() : "";
        if ("DELIVERY_DUE".equalsIgnoreCase(type)) {
            startActivity(new Intent(this, MidwifeDeliveriesActivity.class));
        } else if ("HOME_VISIT".equalsIgnoreCase(type)) {
            startActivity(new Intent(this, ScheduleVisitActivity.class));
        } else if ("SYMPTOM_ALERT".equalsIgnoreCase(type)) {
            Intent i = new Intent(this, MidwifeSymptomsActivity.class);
            if (n.getMotherId() != null && n.getMotherId() > 0) {
                i.putExtra("mother_id", n.getMotherId());
            }
            startActivity(i);
        } else if (n.getMotherId() != null && n.getMotherId() > 0) {
            Intent i = new Intent(this, MotherDetailActivity.class);
            i.putExtra("mother_id", n.getMotherId());
            startActivity(i);
        }
    }

    // Mark all notifications as read
    private void markAllRead() {
        RetrofitClient.getApiService().markAllMidwifeNotificationsRead()
                .enqueue(new Callback<java.util.Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<java.util.Map<String, Object>> call, Response<java.util.Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (response.isSuccessful()) {
                            Toast.makeText(MidwifeNotificationsActivity.this,
                                    "All notifications marked as read.", Toast.LENGTH_SHORT).show();
                            loadNotifications();
                        }
                    }

                    @Override
                    public void onFailure(Call<java.util.Map<String, Object>> call, Throwable t) {}
                });
    }

    private String formatType(String type) {
        if ("ASSIGNMENT".equalsIgnoreCase(type)) return "NEW ASSIGNMENT";
        if ("HOME_VISIT".equalsIgnoreCase(type)) return "UPCOMING HOME VISIT";
        if ("DELIVERY_DUE".equalsIgnoreCase(type)) return "EXPECTED DELIVERY";
        if ("SYMPTOM_ALERT".equalsIgnoreCase(type)) return "MOTHER SYMPTOM ALERT";
        return type;
    }

    private void showMessage(String msg) {
        midwifeNotifsContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 48, 24, 48);
        midwifeNotifsContainer.addView(tv);
    }
}
