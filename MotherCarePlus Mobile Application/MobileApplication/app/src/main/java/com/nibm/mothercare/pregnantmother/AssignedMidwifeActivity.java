package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.HealthAdviceActivity;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AssignedMidwifeActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ProgressBar progressMidwife;
    private LinearLayout layoutMidwifeContent;
    private CardView cardEmptyState;

    private ImageView imgMidwifeProfile;
    private TextView txtMidwifeName;
    private TextView txtMidwifeAreaBadge;
    private TextView txtAssignmentMeta;
    private TextView txtMidwifeArea;
    private TextView txtMidwifePhone;
    private TextView txtMidwifeEmail;
    private AppCompatButton btnCallMidwife;
    private AppCompatButton btnViewMidwifeAdvice;

    private TextView txtEmptyTitle;
    private TextView txtEmptyMessage;
    private AppCompatButton btnRetryMidwife;

    private int motherId;
    private String midwifePhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assigned_midwife);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        motherId = getIntent().getIntExtra("mother_id", -1);
        if (motherId <= 0) {
            motherId = getIntent().getIntExtra("motherId", -1);
        }
        if (motherId <= 0) {
            motherId = SessionManager.getMotherId();
        }

        initializeViews();

        btnBack.setOnClickListener(v -> finish());
        btnCallMidwife.setOnClickListener(v -> dialMidwife());
        btnViewMidwifeAdvice.setOnClickListener(v -> {
            Intent i = new Intent(AssignedMidwifeActivity.this, HealthAdviceActivity.class);
            i.putExtra("role", "MOTHER");
            i.putExtra("mother_id", motherId);
            startActivity(i);
        });
        btnRetryMidwife.setOnClickListener(v -> loadAssignedMidwife());

        if (motherId <= 0) {
            showEmptyState(
                    "Session Not Found",
                    "Mother session not found. Please log in again to view your assigned midwife.",
                    false
            );
            return;
        }

        loadAssignedMidwife();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        progressMidwife = findViewById(R.id.progressMidwife);
        layoutMidwifeContent = findViewById(R.id.layoutMidwifeContent);
        cardEmptyState = findViewById(R.id.cardEmptyState);

        imgMidwifeProfile = findViewById(R.id.imgMidwifeProfile);
        txtMidwifeName = findViewById(R.id.txtMidwifeName);
        txtMidwifeAreaBadge = findViewById(R.id.txtMidwifeAreaBadge);
        txtAssignmentMeta = findViewById(R.id.txtAssignmentMeta);
        txtMidwifeArea = findViewById(R.id.txtMidwifeArea);
        txtMidwifePhone = findViewById(R.id.txtMidwifePhone);
        txtMidwifeEmail = findViewById(R.id.txtMidwifeEmail);
        btnCallMidwife = findViewById(R.id.btnCallMidwife);
        btnViewMidwifeAdvice = findViewById(R.id.btnViewMidwifeAdvice);

        txtEmptyTitle = findViewById(R.id.txtEmptyTitle);
        txtEmptyMessage = findViewById(R.id.txtEmptyMessage);
        btnRetryMidwife = findViewById(R.id.btnRetryMidwife);
    }

    private void loadAssignedMidwife() {
        progressMidwife.setVisibility(View.VISIBLE);
        layoutMidwifeContent.setVisibility(View.GONE);
        cardEmptyState.setVisibility(View.GONE);

        RetrofitClient.getApiService()
                .getAssignedMidwife(motherId)
                .enqueue(new Callback<AssignedMidwifeResponse>() {
                    @Override
                    public void onResponse(Call<AssignedMidwifeResponse> call, Response<AssignedMidwifeResponse> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMidwife.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            AssignedMidwifeResponse data = response.body();
                            if (data.isAssigned()) {
                                bindMidwifeDetails(data);
                            } else {
                                String msg = hasText(data.getMessage())
                                        ? data.getMessage()
                                        : "No midwife is currently assigned to your account. Please contact your MOH clinic for assignment.";
                                showEmptyState("No Midwife Assigned Yet", msg, true);
                            }
                        } else if (response.code() == 403) {
                            showEmptyState(
                                    "Access Denied",
                                    "You are only authorized to view your own assigned midwife details.",
                                    false
                            );
                        } else if (response.code() == 404) {
                            showEmptyState(
                                    "Mother Record Not Found",
                                    "Could not locate your mother profile. Please log in again.",
                                    true
                            );
                        } else {
                            showEmptyState(
                                    "Unable to Load Midwife",
                                    "Server returned an unexpected response (HTTP " + response.code() + ").",
                                    true
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<AssignedMidwifeResponse> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressMidwife.setVisibility(View.GONE);
                        showEmptyState(
                                "Connection Error",
                                "Unable to reach the server. Please check your network connection and try again.",
                                true
                        );
                        ConnectionErrorDialog.show(
                                AssignedMidwifeActivity.this,
                                t.getMessage(),
                                () -> loadAssignedMidwife()
                        );
                    }
                });
    }

    private void bindMidwifeDetails(AssignedMidwifeResponse data) {
        layoutMidwifeContent.setVisibility(View.VISIBLE);
        cardEmptyState.setVisibility(View.GONE);

        String name = hasText(data.getName()) ? data.getName().trim() : "Assigned Midwife";
        String area = hasText(data.getArea()) ? data.getArea().trim() : "Healthcare area not specified";
        String phone = hasText(data.getPhone()) ? data.getPhone().trim() : "";
        String email = hasText(data.getEmail()) ? data.getEmail().trim() : "Not available";

        txtMidwifeName.setText(name);
        txtMidwifeAreaBadge.setText(area);
        txtMidwifeArea.setText(area);
        txtMidwifePhone.setText(hasText(phone) ? phone : "Not available");
        txtMidwifeEmail.setText(email);

        StringBuilder meta = new StringBuilder();
        meta.append("Status: ").append(hasText(data.getStatus()) ? data.getStatus().trim() : "Active");
        if (hasText(data.getAssignedDate())) {
            meta.append(" • Assigned ").append(data.getAssignedDate().trim());
        }
        txtAssignmentMeta.setText(meta.toString());

        midwifePhone = phone;
        btnCallMidwife.setEnabled(hasText(phone));
        btnCallMidwife.setAlpha(hasText(phone) ? 1.0f : 0.5f);
        btnCallMidwife.setText(hasText(phone) ? "Call " + name : "Phone Number Unavailable");

        loadProfileImage(data.getProfileImage());
    }

    private void loadProfileImage(String profileImage) {
        resetDefaultAvatar();
        if (!hasText(profileImage)) {
            return;
        }
        String trimmed = profileImage.trim();

        if (trimmed.startsWith("data:image/")) {
            int commaIdx = trimmed.indexOf(',');
            if (commaIdx > 0 && commaIdx + 1 < trimmed.length()) {
                try {
                    byte[] decoded = Base64.decode(trimmed.substring(commaIdx + 1), Base64.DEFAULT);
                    Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                    if (bmp != null) {
                        applyLoadedAvatar(bmp);
                    }
                } catch (Exception ignored) {
                    resetDefaultAvatar();
                }
            }
            return;
        }

        String imageUrl;
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            imageUrl = trimmed;
        } else {
            String base = RetrofitClient.getBaseUrl();
            String path = trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
            imageUrl = base + path;
        }

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(imageUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                String token = SessionManager.getToken();
                if (hasText(token) && imageUrl.startsWith(RetrofitClient.getBaseUrl())) {
                    conn.setRequestProperty("Authorization", "Bearer " + token);
                }
                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    try (InputStream in = conn.getInputStream()) {
                        Bitmap bmp = BitmapFactory.decodeStream(in);
                        if (bmp != null && !isFinishing() && !isDestroyed()) {
                            runOnUiThread(() -> applyLoadedAvatar(bmp));
                        }
                    }
                }
            } catch (Exception ignored) {
                // Keep default avatar if image cannot be fetched
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }).start();
    }

    private void applyLoadedAvatar(Bitmap bmp) {
        imgMidwifeProfile.setPadding(0, 0, 0, 0);
        imgMidwifeProfile.setImageTintList(null);
        imgMidwifeProfile.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imgMidwifeProfile.setImageBitmap(bmp);
    }

    private void resetDefaultAvatar() {
        int pad = Math.round(22 * getResources().getDisplayMetrics().density);
        imgMidwifeProfile.setPadding(pad, pad, pad, pad);
        imgMidwifeProfile.setImageResource(R.drawable.ic_person);
        imgMidwifeProfile.setColorFilter(0xFF985AB5);
        imgMidwifeProfile.setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    private void showEmptyState(String title, String message, boolean showRetry) {
        layoutMidwifeContent.setVisibility(View.GONE);
        cardEmptyState.setVisibility(View.VISIBLE);
        txtEmptyTitle.setText(title);
        txtEmptyMessage.setText(message);
        btnRetryMidwife.setVisibility(showRetry ? View.VISIBLE : View.GONE);
    }

    private void dialMidwife() {
        if (!hasText(midwifePhone)) {
            Toast.makeText(this, "Midwife phone number is not available.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + midwifePhone.trim()));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open phone dialer: " + midwifePhone, Toast.LENGTH_LONG).show();
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty() && !"null".equalsIgnoreCase(value.trim());
    }
}
