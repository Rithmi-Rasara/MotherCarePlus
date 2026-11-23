package com.nibm.mothercare.midwife;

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
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MidwifeProfileActivity extends AppCompatActivity {

    private static final int AVATAR_DEFAULT_PADDING_DP = 18;

    private ImageView btnBack, imgMidwifeAvatar;
    private View layoutAvatarUpload;
    private ProgressBar progressAvatarUpload;
    private TextView txtMidwifeFullName, txtMohDivision;
    private TextView txtStatPatients, txtStatHighRisk;
    private TextView btnChangePhoto, btnEditProfile, btnSyncData, btnMOHHotline, btnLogout;

    private SharedPreferences preferences;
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
                    Intent cropIntent = new Intent(MidwifeProfileActivity.this, CropProfilePhotoActivity.class);
                    cropIntent.putExtra(CropProfilePhotoActivity.EXTRA_IMAGE_URI, uri.toString());
                    cropPhotoLauncher.launch(cropIntent);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_midwife_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        preferences = getSharedPreferences("midwife_profile", MODE_PRIVATE);
        initializeViews();

        btnBack.setOnClickListener(v -> finish());

        originalName = getIntent().getStringExtra("name");
        if (originalName == null || originalName.trim().isEmpty()) {
            originalName = SessionManager.getName();
        }

        txtStatPatients.setText("--");
        txtStatHighRisk.setText("--");
        loadLocalProfile();

        layoutAvatarUpload.setOnClickListener(v -> openPhotoOptions());
        btnChangePhoto.setOnClickListener(v -> openPhotoOptions());

        btnEditProfile.setOnClickListener(v ->
                startActivity(new Intent(MidwifeProfileActivity.this, EditMidwifeContactActivity.class)));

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
            preferences.edit().clear().commit();
            Intent intent = new Intent(MidwifeProfileActivity.this, GetStartedActivity.class);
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
        btnBack = findViewById(R.id.btnBack);
        layoutAvatarUpload = findViewById(R.id.layoutAvatarUpload);
        imgMidwifeAvatar = findViewById(R.id.imgMidwifeAvatar);
        progressAvatarUpload = findViewById(R.id.progressAvatarUpload);
        txtMidwifeFullName = findViewById(R.id.txtMidwifeFullName);
        txtMohDivision = findViewById(R.id.txtMohDivision);
        txtStatPatients = findViewById(R.id.txtStatPatients);
        txtStatHighRisk = findViewById(R.id.txtStatHighRisk);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnSyncData = findViewById(R.id.btnSyncData);
        btnMOHHotline = findViewById(R.id.btnMOHHotline);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void openPhotoOptions() {
        if (isUploadingPhoto) return;
        String currentPhoto = preferences.getString("profile_image", "");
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
                    Toast.makeText(MidwifeProfileActivity.this,
                            "Unable to read cropped image.", Toast.LENGTH_SHORT).show();
                    return;
                }
                ProfileImageHelper.loadIntoAvatar(imgMidwifeAvatar, AVATAR_DEFAULT_PADDING_DP, dataUrl);
                savePhotoToServer(dataUrl, false);
            });
        }).start();
    }

    private void savePhotoToServer(String profileImage, boolean isRemoval) {
        preferences.edit()
                .putString("profile_image", profileImage)
                .putBoolean("pending_photo_sync", true)
                .apply();

        if (isRemoval) {
            ProfileImageHelper.resetDefaultAvatar(imgMidwifeAvatar, AVATAR_DEFAULT_PADDING_DP);
        }

        isUploadingPhoto = true;
        progressAvatarUpload.setVisibility(View.VISIBLE);

        Map<String, String> body = new HashMap<>();
        body.put("profileImage", profileImage);

        RetrofitClient.getApiService().updateMidwifeProfile(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                isUploadingPhoto = false;
                progressAvatarUpload.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    preferences.edit().putBoolean("pending_photo_sync", false).apply();
                    Toast.makeText(MidwifeProfileActivity.this,
                            isRemoval ? "Profile photo removed." : "Profile photo updated!",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MidwifeProfileActivity.this,
                            "Photo saved locally; server sync failed (HTTP " + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                isUploadingPhoto = false;
                progressAvatarUpload.setVisibility(View.GONE);
                Toast.makeText(MidwifeProfileActivity.this,
                        "Photo saved locally; server sync failed.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Show saved details from session
    private void loadLocalProfile() {
        String name = preferences.getString("name",
                (originalName != null && !originalName.trim().isEmpty()) ? originalName : "Midwife Officer");
        String division = preferences.getString("moh_division", "Public Health Midwife (PHM)");
        txtMidwifeFullName.setText(name);
        txtMohDivision.setText(division);

        ProfileImageHelper.loadIntoAvatar(
                imgMidwifeAvatar,
                AVATAR_DEFAULT_PADDING_DP,
                preferences.getString("profile_image", "")
        );
    }

    // Load latest profile and stats from API
    private void syncProfileAndStats(boolean showToast) {
        if (preferences.getBoolean("pending_photo_sync", false)) {
            Map<String, String> photoBody = new HashMap<>();
            photoBody.put("profileImage", preferences.getString("profile_image", ""));
            RetrofitClient.getApiService().updateMidwifeProfile(photoBody).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                    if (isFinishing() || isDestroyed()) return;
                    if (response.isSuccessful()) {
                        preferences.edit().putBoolean("pending_photo_sync", false).apply();
                    }
                    fetchProfileAndDashboard(showToast);
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    if (isFinishing() || isDestroyed()) return;
                    fetchProfileAndDashboard(showToast);
                }
            });
            return;
        }

        fetchProfileAndDashboard(showToast);
    }

    private void fetchProfileAndDashboard(boolean showToast) {
        RetrofitClient.getApiService().getMidwifeProfile().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> body = response.body();
                    String name = body.get("name") != null ? String.valueOf(body.get("name")) : "";
                    String area = body.get("area") != null ? String.valueOf(body.get("area")) : "";
                    String phone = body.get("phone") != null ? String.valueOf(body.get("phone")) : "";
                    String email = body.get("email") != null ? String.valueOf(body.get("email")) : "";
                    String profileImage = body.get("profileImage") != null ? String.valueOf(body.get("profileImage")) : "";

                    SharedPreferences.Editor ed = preferences.edit();
                    if (!name.isEmpty() && !"null".equals(name)) {
                        ed.putString("name", name);
                        txtMidwifeFullName.setText(name);
                    }
                    if (!area.isEmpty() && !"null".equals(area)) {
                        ed.putString("moh_division", area);
                        txtMohDivision.setText("Public Health Midwife • " + area);
                    }
                    if (!phone.isEmpty() && !"null".equals(phone)) ed.putString("phone", phone);
                    if (!email.isEmpty() && !"null".equals(email)) ed.putString("email", email);
                    if (!preferences.getBoolean("pending_photo_sync", false) && body.containsKey("profileImage")) {
                        String cleanImg = !"null".equals(profileImage) ? profileImage : "";
                        ed.putString("profile_image", cleanImg);
                        ProfileImageHelper.loadIntoAvatar(imgMidwifeAvatar, AVATAR_DEFAULT_PADDING_DP, cleanImg);
                    }
                    ed.apply();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });

        RetrofitClient.getApiService().getMidwifeDashboard(SessionManager.getUserId())
                .enqueue(new Callback<MidwifeDashboardResponse>() {
                    @Override
                    public void onResponse(Call<MidwifeDashboardResponse> call, Response<MidwifeDashboardResponse> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (response.isSuccessful() && response.body() != null) {
                            txtStatPatients.setText(String.valueOf(response.body().getTotalPatients()));
                            txtStatHighRisk.setText(String.valueOf(response.body().getHighRisk()));
                            if (showToast) {
                                Toast.makeText(MidwifeProfileActivity.this,
                                        "Synced with MotherCare+ server.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<MidwifeDashboardResponse> call, Throwable t) {
                        if (showToast && !isFinishing() && !isDestroyed()) {
                            Toast.makeText(MidwifeProfileActivity.this,
                                    "Unable to sync: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}
