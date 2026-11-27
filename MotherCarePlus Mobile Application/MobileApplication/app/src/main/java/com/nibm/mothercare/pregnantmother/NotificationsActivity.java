package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationsActivity extends AppCompatActivity {

    private static final String TAG = "NotificationsActivity";

    private ImageView btnBack;
    private LinearLayout notificationsContainer;

    private int motherId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBack = findViewById(R.id.btnBack);
        notificationsContainer = findViewById(R.id.notificationsContainer);

        btnBack.setOnClickListener(v -> finish());

        // Get Mother ID
        motherId = getIntent().getIntExtra("mother_id", 0);

        Log.d(TAG, "Mother ID received: " + motherId);

        if (motherId <= 0) {
            addEmptyMessage("Mother ID not found. Please login again.");
            return;
        }

        loadNotifications();
    }

    // ==========================================
    // LOAD NOTIFICATIONS
    // ==========================================

    private void loadNotifications() {

        notificationsContainer.removeAllViews();

        addEmptyMessage("Loading notifications...");

        Log.d(TAG, "Loading notifications for Mother ID: " + motherId);

        RetrofitClient.getApiService()
                .getNotifications(motherId)
                .enqueue(new Callback<List<NotificationItem>>() {

                    @Override
                    public void onResponse(
                            Call<List<NotificationItem>> call,
                            Response<List<NotificationItem>> response) {

                        notificationsContainer.removeAllViews();

                        Log.d(TAG, "API Response Code: " + response.code());

                        if (response.isSuccessful() && response.body() != null) {

                            List<NotificationItem> notifications = response.body();

                            Log.d(TAG, "Notifications received: " + notifications.size());

                            if (notifications.isEmpty()) {

                                addEmptyMessage("No notifications yet.");

                            } else {

                                for (NotificationItem notification : notifications) {
                                    addNotificationCard(notification);
                                }
                            }

                        } else {

                            Log.e(TAG, "API Error: " + response.code());

                            addEmptyMessage("Unable to load notifications.");
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<NotificationItem>> call,
                            Throwable t) {

                        notificationsContainer.removeAllViews();

                        Log.e(TAG, "Connection failed: " + t.getMessage(), t);

                        addEmptyMessage(
                                "Connection failed. Please try again."
                        );
                    }
                });
    }

    // ==========================================
    // EMPTY MESSAGE
    // ==========================================

    private void addEmptyMessage(String message) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextSize(15);
        textView.setTextColor(0xFF6E5F73);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(20, 50, 20, 50);

        notificationsContainer.addView(textView);
    }

    // ==========================================
    // NOTIFICATION CARD
    // ==========================================

    private void addNotificationCard(NotificationItem n) {

        CardView card = new CardView(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 24);

        card.setLayoutParams(params);
        card.setCardElevation(4);
        card.setRadius(24);

        boolean isRead = n.isRead();

        // Unread and read card appearance
        if (isRead) {
            card.setCardBackgroundColor(0xFFFFFFFF);
        } else {
            card.setCardBackgroundColor(0xFFF7EEFC);
        }

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 28, 32, 28);

        // --------------------------------------
        // HEADER
        // --------------------------------------

        LinearLayout header = new LinearLayout(this);

        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        // TITLE
        TextView txtTitle = new TextView(this);

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f
                );

        txtTitle.setLayoutParams(titleParams);

        txtTitle.setText(
                n.getTitle() != null ? n.getTitle() : "Notification"
        );

        txtTitle.setTextColor(0xFF3D3045);
        txtTitle.setTextSize(15);
        txtTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        header.addView(txtTitle);

        // TYPE
        TextView txtType = new TextView(this);

        String type = n.getType() != null
                ? n.getType()
                : "GENERAL";

        txtType.setText(" " + type + " ");
        txtType.setTextColor(0xFF985AB5);
        txtType.setTextSize(11);
        txtType.setTypeface(null, android.graphics.Typeface.BOLD);
        txtType.setBackgroundResource(
                R.drawable.quick_action_background
        );

        header.addView(txtType);

        layout.addView(header);

        // --------------------------------------
        // UNREAD BADGE
        // --------------------------------------

        TextView txtUnread = new TextView(this);

        txtUnread.setText("NEW");
        txtUnread.setTextColor(0xFFFFFFFF);
        txtUnread.setTextSize(10);
        txtUnread.setTypeface(null, android.graphics.Typeface.BOLD);
        txtUnread.setBackgroundColor(0xFF985AB5);
        txtUnread.setPadding(14, 6, 14, 6);

        LinearLayout.LayoutParams badgeParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        badgeParams.setMargins(0, 12, 0, 0);

        txtUnread.setLayoutParams(badgeParams);

        if (isRead) {
            txtUnread.setVisibility(View.GONE);
        }

        layout.addView(txtUnread);

        // --------------------------------------
        // MESSAGE
        // --------------------------------------

        TextView txtMsg = new TextView(this);

        txtMsg.setText(
                n.getMessage() != null ? n.getMessage() : ""
        );

        txtMsg.setTextColor(0xFF6E5F73);
        txtMsg.setTextSize(13);
        txtMsg.setLineSpacing(3, 1.0f);
        txtMsg.setPadding(0, 10, 0, 0);

        layout.addView(txtMsg);

        // --------------------------------------
        // DATE
        // --------------------------------------

        if (n.getCreatedAt() != null &&
                !n.getCreatedAt().isEmpty()) {

            TextView txtDate = new TextView(this);

            txtDate.setText("Received: " + n.getCreatedAt());
            txtDate.setTextColor(0xFFA193A7);
            txtDate.setTextSize(11);
            txtDate.setPadding(0, 8, 0, 0);

            layout.addView(txtDate);
        }

        card.addView(layout);

        notificationsContainer.addView(card);

        // --------------------------------------
        // CLICK TO MARK AS READ
        // --------------------------------------

        if (!isRead) {

            card.setClickable(true);

            card.setOnClickListener(v -> {

                // Prevent multiple requests while updating
                if (Boolean.TRUE.equals(card.getTag())) {
                    return;
                }

                markNotificationAsRead(
                        n.getNotificationId(),
                        card,
                        txtUnread
                );
            });
        }
    }

    // ==========================================
    // MARK NOTIFICATION AS READ
    // ==========================================

    private void markNotificationAsRead(
            int notificationId,
            CardView card,
            TextView unreadBadge) {

        if (notificationId <= 0) {
            Toast.makeText(
                    this,
                    "Invalid notification ID.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Request in progress
        card.setTag(Boolean.TRUE);

        Log.d(TAG, "Marking notification as read: " + notificationId);

        RetrofitClient.getApiService()
                .markNotificationAsRead(notificationId)
                .enqueue(new Callback<NotificationItem>() {

                    @Override
                    public void onResponse(
                            Call<NotificationItem> call,
                            Response<NotificationItem> response) {

                        if (response.isSuccessful()) {

                            // Change UI after successful database update
                            unreadBadge.setVisibility(View.GONE);

                            card.setCardBackgroundColor(0xFFFFFFFF);

                            card.setClickable(false);

                            card.setTag(Boolean.FALSE);

                            Toast.makeText(
                                    NotificationsActivity.this,
                                    "Notification marked as read.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Log.d(TAG, "Notification marked as read successfully.");

                        } else {

                            card.setTag(Boolean.FALSE);

                            Log.e(
                                    TAG,
                                    "Mark as read failed: " + response.code()
                            );

                            Toast.makeText(
                                    NotificationsActivity.this,
                                    "Unable to update notification.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<NotificationItem> call,
                            Throwable t) {

                        card.setTag(Boolean.FALSE);

                        Log.e(
                                TAG,
                                "Mark as read connection failed: " + t.getMessage(),
                                t
                        );

                        Toast.makeText(
                                NotificationsActivity.this,
                                "Connection failed. Please try again.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}