package com.nibm.mothercare;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;

public class CropProfilePhotoActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_URI = "image_uri";
    public static final String EXTRA_CROPPED_FILE_PATH = "cropped_file_path";

    private static final int DECODE_MAX_DIMENSION_PX = 1600;

    private ImageView btnCancelCrop;
    private CropImageView cropImageView;
    private ProgressBar progressCropLoading;
    private Button btnRotatePhoto, btnResetCrop, btnConfirmCrop;

    private boolean isSaving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop_profile_photo);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnCancelCrop = findViewById(R.id.btnCancelCrop);
        cropImageView = findViewById(R.id.cropImageView);
        progressCropLoading = findViewById(R.id.progressCropLoading);
        btnRotatePhoto = findViewById(R.id.btnRotatePhoto);
        btnResetCrop = findViewById(R.id.btnResetCrop);
        btnConfirmCrop = findViewById(R.id.btnConfirmCrop);

        btnCancelCrop.setOnClickListener(v -> finish());
        btnRotatePhoto.setOnClickListener(v -> cropImageView.rotate90());
        btnResetCrop.setOnClickListener(v -> cropImageView.resetCrop());
        btnConfirmCrop.setOnClickListener(v -> cropAndFinish());

        String uriStr = getIntent().getStringExtra(EXTRA_IMAGE_URI);
        if (uriStr == null || uriStr.trim().isEmpty()) {
            Toast.makeText(this, "No image selected.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Uri imageUri = Uri.parse(uriStr);
        loadImage(imageUri);
    }

    private void loadImage(Uri imageUri) {
        btnConfirmCrop.setEnabled(false);
        progressCropLoading.setVisibility(View.VISIBLE);

        new Thread(() -> {
            Bitmap bmp = ProfileImageHelper.decodeOrientedBitmap(
                    CropProfilePhotoActivity.this,
                    imageUri,
                    DECODE_MAX_DIMENSION_PX
            );
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressCropLoading.setVisibility(View.GONE);
                if (bmp == null) {
                    Toast.makeText(CropProfilePhotoActivity.this,
                            "Unable to open selected image.", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                cropImageView.setCropBitmap(bmp);
                btnConfirmCrop.setEnabled(true);
            });
        }).start();
    }

    private void cropAndFinish() {
        if (isSaving) return;
        Bitmap cropped = cropImageView.getCroppedBitmap(ProfileImageHelper.AVATAR_OUTPUT_PX);
        if (cropped == null) {
            Toast.makeText(this, "Please wait until image finishes loading.", Toast.LENGTH_SHORT).show();
            return;
        }

        isSaving = true;
        btnConfirmCrop.setEnabled(false);
        progressCropLoading.setVisibility(View.VISIBLE);

        new Thread(() -> {
            File outFile = new File(getCacheDir(), "cropped_avatar_" + System.currentTimeMillis() + ".jpg");
            boolean ok = false;
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                ok = cropped.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            } catch (Exception ignored) {
                ok = false;
            } finally {
                cropped.recycle();
            }

            final boolean success = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                isSaving = false;
                progressCropLoading.setVisibility(View.GONE);
                btnConfirmCrop.setEnabled(true);

                if (!success) {
                    Toast.makeText(CropProfilePhotoActivity.this,
                            "Failed to crop photo.", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent result = new Intent();
                result.putExtra(EXTRA_CROPPED_FILE_PATH, outFile.getAbsolutePath());
                setResult(RESULT_OK, result);
                finish();
            });
        }).start();
    }
}
