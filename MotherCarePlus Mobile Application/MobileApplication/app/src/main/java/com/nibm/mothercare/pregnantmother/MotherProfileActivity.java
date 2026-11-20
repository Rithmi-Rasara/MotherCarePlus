package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.CropProfilePhotoActivity;
import com.nibm.mothercare.GetStartedActivity;
import com.nibm.mothercare.ProfileImageHelper;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MotherProfileActivity extends AppCompatActivity {

    private static final int AVATAR_DEFAULT_PADDING_DP = 18;

    private ImageView btnMotherProfileBack, imgProfileAvatar;
    private View layoutAvatarUpload;
    private ProgressBar progressAvatarUpload;
    private TextView txtProfileName, txtMotherSubtitle;
    private TextView txtStatWeek, txtStatDueDate;
    private TextView btnChangePhoto, btnEditMotherProfile, btnSyncData, btnMOHHotline, btnLogout;

    private SharedPreferences preferences;
    private String userId;
    private int motherId;
    private String originalName;
    private boolean isUploadingPhoto = false;

    private final ActivityResultLauncher<Intent> cropPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String croppedPath = result.getData().getStringExtra(
                            CropProfilePhotoActivity.EXTRA_CROPPED_FILE_PATH);
                    if (croppedPath != null && !croppedPath.trim().isEmpty()) {
                        uploadCroppedPhoto(croppedPath);
                    }
                }
            });

    private final ActivityResultLauncher<String> photoPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    Intent cropIntent = new Intent(MotherProfileActivity.this, CropProfilePhotoActivity.class);
                    cropIntent.putExtra(CropProfilePhotoActivity.EXTRA_IMAGE_URI, uri.toString());
                    cropPhotoLauncher.launch(cropIntent);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mother_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        preferences = getSharedPreferences("mothercare_mother_profile", MODE_PRIVATE);

        int loggedUserId = SessionManager.getUserId();
        if (loggedUserId <= 0) {
            loggedUserId = getIntent().getIntExtra("user_id", -1);
        }
        if (loggedUserId > 0) {
            userId = String.valueOf(loggedUserId);
        } else {
            userId = preferences.getString("current_user_id", null);
        }

        motherId = getIntent().getIntExtra("mother_id", SessionManager.getMotherId());
        if (motherId <= 0) {
            motherId = preferences.getInt("mother_id", -1);
        }

        originalName = getIntent().getStringExtra("name");
        if (originalName == null || originalName.trim().isEmpty()) {
            originalName = SessionManager.getName();
        }

        initializeViews();

        btnMotherProfileBack.setOnClickListener(v -> finish());

        txtStatWeek.setText("--");
        txtStatDueDate.setText("--");
        loadLocalProfile();

        layoutAvatarUpload.setOnClickListener(v -> openPhotoOptions());
        btnChangePhoto.setOnClickListener(v -> openPhotoOptions());

        btnEditMotherProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MotherProfileActivity.this, EditMotherProfileActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("mother_id", motherId);
            startActivity(intent);
        });

        btnSyncData.setOnClickListener(v -> syncProfileAndStats(true));

        btnMOHHotline.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:1990")));
            } catch (Exception e) {
                Toast.makeText(this, "Emergency Hotline: 1990", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager.clear();
            preferences.edit()
                    .remove("current_user_id")
                    .remove("mother_id")
                    .commit();
            Intent intent = new Intent(MotherProfileActivity.this, GetStartedActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLocalProfile();
        syncProfileAndStats(false);
    }

    // Bind profile views
    private void initializeViews() {
        btnMotherProfileBack = findViewById(R.id.btnMotherProfileBack);
        layoutAvatarUpload = findViewById(R.id.layoutAvatarUpload);
        imgProfileAvatar = findViewById(R.id.imgProfileAvatar);
        progressAvatarUpload = findViewById(R.id.progressAvatarUpload);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtMotherSubtitle = findViewById(R.id.txtMotherSubtitle);
        txtStatWeek = findViewById(R.id.txtStatWeek);
        txtStatDueDate = findViewById(R.id.txtStatDueDate);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        btnEditMotherProfile = findViewById(R.id.btnEditMotherProfile);
        btnSyncData = findViewById(R.id.btnSyncData);
        btnMOHHotline = findViewById(R.id.btnMOHHotline);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void openPhotoOptions() {
        if (isUploadingPhoto) return;
        String currentPhoto = getValue("photo_url", "");
        if (currentPhoto != null && !currentPhoto.trim().isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Profile Photo")
                    .setItems(new String[]{"Choose Photo from Gallery", "Remove Photo"}, (dialog, which) -> {
                        if (which == 0) {
                            photoPickerLauncher.launch("image/*");
                        } else {
                            savePhotoToServer("", true);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            photoPickerLauncher.launch("image/*");
        }
    }

    private void uploadCroppedPhoto(String croppedFilePath) {
        if (isUploadingPhoto) return;
        isUploadingPhoto = true;
        progressAvatarUpload.setVisibility(View.VISIBLE);

        new Thread(() -> {
            String dataUrl = ProfileImageHelper.encodeFileToDataUrl(croppedFilePath);
            // Clean up temporary cache file once encoded
            new File(croppedFilePath).delete();
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (dataUrl == null) {
                    isUploadingPhoto = false;
                    progressAvatarUpload.setVisibility(View.GONE);
                    Toast.makeText(MotherProfileActivity.this,
                            "Unable to read cropped image.", Toast.LENGTH_SHORT).show();
                    return;
                }
                ProfileImageHelper.loadIntoAvatar(imgProfileAvatar, AVATAR_DEFAULT_PADDING_DP, dataUrl);
                savePhotoToServer(dataUrl, false);
            });
        }).start();
    }

    private void savePhotoToServer(String photoUrl, boolean isRemoval) {
        SharedPreferences.Editor ed = preferences.edit();
        putValue(ed, "photo_url", photoUrl);
        setPendingPhotoSync(ed, true);
        ed.apply();

        if (isRemoval) {
            ProfileImageHelper.resetDefaultAvatar(imgProfileAvatar, AVATAR_DEFAULT_PADDING_DP);
        }

        if (motherId <= 0) {
            isUploadingPhoto = false;
            progressAvatarUpload.setVisibility(View.GONE);
            Toast.makeText(this,
                    isRemoval ? "Profile photo removed locally." : "Profile photo saved locally.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        isUploadingPhoto = true;
        progressAvatarUpload.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("photoUrl", photoUrl);

        RetrofitClient.getApiService().updateMotherPhoto(motherId, body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                isUploadingPhoto = false;
                progressAvatarUpload.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    SharedPreferences.Editor doneEd = preferences.edit();
                    setPendingPhotoSync(doneEd, false);
                    doneEd.apply();
                    Toast.makeText(MotherProfileActivity.this,
                            isRemoval ? "Profile photo removed." : "Profile photo updated!",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MotherProfileActivity.this,
                            "Photo saved locally; server sync failed (HTTP " + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                isUploadingPhoto = false;
                progressAvatarUpload.setVisibility(View.GONE);
                Toast.makeText(MotherProfileActivity.this,
                        "Photo saved locally; server sync failed.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Show saved details from session
    private void loadLocalProfile() {
        String fallbackName = (originalName != null && !originalName.trim().isEmpty())
                ? originalName
                : "Mother";
        String name = getValue("name", fallbackName);
        if (name == null || name.trim().isEmpty() || "null".equalsIgnoreCase(name)) {
            name = fallbackName;
        }
        txtProfileName.setText(name);

        String trimester = getValue("trimester", "");
        if (trimester != null && !trimester.trim().isEmpty() && !"null".equalsIgnoreCase(trimester)) {
            txtMotherSubtitle.setText("Pregnant Mother • " + trimester);
        } else {
            txtMotherSubtitle.setText("Pregnant Mother");
        }

        String cachedWeek = getValue("week", "");
        if (cachedWeek != null && !cachedWeek.trim().isEmpty()) {
            txtStatWeek.setText(cachedWeek);
        }

        String cachedDueDate = getValue("due_date", "");
        if (cachedDueDate != null && !cachedDueDate.trim().isEmpty()) {
            txtStatDueDate.setText(cachedDueDate);
        }

        ProfileImageHelper.loadIntoAvatar(imgProfileAvatar, AVATAR_DEFAULT_PADDING_DP, getValue("photo_url", ""));
    }

    // Load latest profile and pregnancy stats from API
    private void syncProfileAndStats(boolean showToast) {
        if (motherId <= 0) {
            if (showToast) {
                Toast.makeText(this, "Unable to sync: Mother ID not found.", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        if (isPendingPhotoSync()) {
            Map<String, String> photoBody = new HashMap<>();
            photoBody.put("photoUrl", getValue("photo_url", ""));
            RetrofitClient.getApiService().updateMotherPhoto(motherId, photoBody)
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                            if (isFinishing() || isDestroyed()) return;
                            if (response.isSuccessful()) {
                                SharedPreferences.Editor ed = preferences.edit();
                                setPendingPhotoSync(ed, false);
                                ed.apply();
                            }
                            syncPendingProfileOrFetch(showToast);
                        }

                        @Override
                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                            if (isFinishing() || isDestroyed()) return;
                            syncPendingProfileOrFetch(showToast);
                        }
                    });
            return;
        }

        syncPendingProfileOrFetch(showToast);
    }

    private void syncPendingProfileOrFetch(boolean showToast) {
        if (isPendingLocalSync()) {
            Map<String, String> body = new HashMap<>();
            body.put("name", getValue("name", ""));
            body.put("phone", getValue("phone", ""));
            body.put("address", getValue("address", ""));
            RetrofitClient.getApiService().updateMotherProfile(motherId, body)
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                            if (isFinishing() || isDestroyed()) return;
                            if (response.isSuccessful() && userId != null && !userId.trim().isEmpty()) {
                                preferences.edit()
                                        .putBoolean("mother_" + userId + "_pending_sync", false)
                                        .apply();
                            }
                            fetchDashboardAndSync(showToast);
                        }

                        @Override
                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                            if (isFinishing() || isDestroyed()) return;
                            fetchDashboardAndSync(showToast);
                        }
                    });
            return;
        }

        fetchDashboardAndSync(showToast);
    }

    private void fetchDashboardAndSync(boolean showToast) {
        RetrofitClient.getApiService().getMotherDashboard(motherId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();
                    String name = getStringValue(body, "name");
                    String email = getStringValue(body, "email");
                    String phone = getStringValue(body, "phone");
                    String address = getStringValue(body, "address");
                    String trimester = getStringValue(body, "trimester");
                    String dueDate = getStringValue(body, "dueDate");

                    boolean hasPendingLocalEdit = isPendingLocalSync();
                    SharedPreferences.Editor ed = preferences.edit();

                    if (!hasPendingLocalEdit) {
                        if (name != null) {
                            putValue(ed, "name", name);
                            txtProfileName.setText(name);
                            SessionManager.setName(name);
                        }
                        if (email != null) putValue(ed, "email", email);
                        if (phone != null) putValue(ed, "phone", phone);
                        if (address != null) putValue(ed, "address", address);
                    }

                    if (!isPendingPhotoSync() && body.containsKey("photoUrl")) {
                        String photoUrl = getStringValue(body, "photoUrl");
                        putValue(ed, "photo_url", photoUrl != null ? photoUrl : "");
                        ProfileImageHelper.loadIntoAvatar(imgProfileAvatar, AVATAR_DEFAULT_PADDING_DP, photoUrl);
                    }

                    if (trimester != null) {
                        putValue(ed, "trimester", trimester);
                        txtMotherSubtitle.setText("Pregnant Mother • " + trimester);
                    }

                    Object weekObj = body.get("currentWeek");
                    if (weekObj instanceof Number) {
                        String weekText = "Week " + ((Number) weekObj).intValue();
                        putValue(ed, "week", weekText);
                        txtStatWeek.setText(weekText);
                    }

                    if (dueDate != null) {
                        String formattedDue = formatDate(dueDate);
                        putValue(ed, "due_date", formattedDue);
                        txtStatDueDate.setText(formattedDue);
                    }

                    ed.apply();

                    if (showToast) {
                        Toast.makeText(MotherProfileActivity.this,
                                "Synced with MotherCare+ server.", Toast.LENGTH_SHORT).show();
                    }
                } else if (showToast) {
                    Toast.makeText(MotherProfileActivity.this,
                            "Unable to sync (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (showToast && !isFinishing() && !isDestroyed()) {
                    Toast.makeText(MotherProfileActivity.this,
                            "Unable to sync: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private String getValue(String field, String defaultValue) {
        if (userId == null || userId.trim().isEmpty()) {
            return defaultValue;
        }
        return preferences.getString("mother_" + userId + "_" + field, defaultValue);
    }

    private void putValue(SharedPreferences.Editor ed, String field, String value) {
        if (userId == null || userId.trim().isEmpty()) {
            return;
        }
        ed.putString("mother_" + userId + "_" + field, value);
    }

    private boolean isPendingLocalSync() {
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }
        return preferences.getBoolean("mother_" + userId + "_pending_sync", false);
    }

    private boolean isPendingPhotoSync() {
        if (userId == null || userId.trim().isEmpty()) {
            return false;
        }
        return preferences.getBoolean("mother_" + userId + "_pending_photo_sync", false);
    }

    private void setPendingPhotoSync(SharedPreferences.Editor ed, boolean pending) {
        if (userId == null || userId.trim().isEmpty()) {
            return;
        }
        ed.putBoolean("mother_" + userId + "_pending_photo_sync", pending);
    }

    private String getStringValue(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value == null) {
            return null;
        }
        String result = String.valueOf(value).trim();
        if (result.isEmpty() || "null".equalsIgnoreCase(result)) {
            return null;
        }
        return result;
    }

    private String formatDate(String date) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            SimpleDateFormat output = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            Date parsed = input.parse(date);
            if (parsed != null) {
                return output.format(parsed);
            }
        } catch (Exception ignored) {
        }
        return date;
    }
}
