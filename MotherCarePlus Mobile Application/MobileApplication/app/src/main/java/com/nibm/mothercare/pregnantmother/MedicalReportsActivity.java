package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicalReportsActivity extends AppCompatActivity {

    private static final String TAG = "MEDICAL_REPORTS";

    private ImageView btnBack;
    private AppCompatButton btnUploadReport;
    private ProgressBar progressReports;
    private LinearLayout reportsContainer;

    private int motherId;

    private final ActivityResultLauncher<Intent> uploadLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadReports();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medical_reports);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBack = findViewById(R.id.btnBack);
        btnUploadReport = findViewById(R.id.btnUploadReport);
        progressReports = findViewById(R.id.progressReports);
        reportsContainer = findViewById(R.id.reportsContainer);

        btnBack.setOnClickListener(v -> finish());

        motherId = getIntent().getIntExtra("mother_id", -1);
        if (motherId <= 0) {
            motherId = getIntent().getIntExtra("motherId", -1);
        }
        if (motherId <= 0) {
            motherId = SessionManager.getMotherId();
        }

        if (motherId <= 0) {
            btnUploadReport.setEnabled(false);
            showMessage("Mother session not found. Please login again.");
            Toast.makeText(this, "Invalid Mother ID", Toast.LENGTH_LONG).show();
            return;
        }

        btnUploadReport.setOnClickListener(v -> {
            Intent intent = new Intent(MedicalReportsActivity.this, UploadMedicalReportActivity.class);
            intent.putExtra("mother_id", motherId);
            uploadLauncher.launch(intent);
        });

        loadReports();
    }

    private void loadReports() {
        reportsContainer.removeAllViews();
        progressReports.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService()
                .getMedicalReports(motherId)
                .enqueue(new Callback<List<MedicalReport>>() {
                    @Override
                    public void onResponse(Call<List<MedicalReport>> call, Response<List<MedicalReport>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressReports.setVisibility(View.GONE);
                        reportsContainer.removeAllViews();

                        if (response.isSuccessful() && response.body() != null) {
                            List<MedicalReport> reports = response.body();
                            if (reports.isEmpty()) {
                                showMessage("No medical reports uploaded yet.\nTap \"+ Upload Medical Report\" above to add your scans or lab reports.");
                                return;
                            }
                            for (MedicalReport report : reports) {
                                if (report != null) {
                                    addReportCard(report);
                                }
                            }
                        } else {
                            showMessage("Unable to load medical reports (HTTP " + response.code() + ").");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<MedicalReport>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressReports.setVisibility(View.GONE);
                        reportsContainer.removeAllViews();
                        showMessage("Unable to connect to server. Please check your internet connection.");
                        ConnectionErrorDialog.show(MedicalReportsActivity.this, t.getMessage(), () -> loadReports());
                    }
                });
    }

    private void showMessage(String message) {
        reportsContainer.removeAllViews();
        TextView textView = new TextView(this);
        textView.setText(message);
        textView.setTextSize(14);
        textView.setTextColor(0xFF756A7D);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(32, 48, 32, 48);
        reportsContainer.addView(textView);
    }

    private void addReportCard(MedicalReport report) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, 24);
        card.setLayoutParams(cardParams);
        card.setCardElevation(4);
        card.setRadius(22);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 26, 32, 26);

        // Header: Title + Type Badge
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtTitle = new TextView(this);
        txtTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        String title = (report.getReportTitle() != null && !report.getReportTitle().trim().isEmpty())
                ? report.getReportTitle().trim() : "Medical Report";
        txtTitle.setText(title);
        txtTitle.setTextColor(0xFF3D3045);
        txtTitle.setTextSize(15);
        txtTitle.setTypeface(null, Typeface.BOLD);
        header.addView(txtTitle);

        String typeLabel = resolveFileTypeLabel(report);
        TextView txtTypeBadge = new TextView(this);
        txtTypeBadge.setText(typeLabel);
        txtTypeBadge.setTextColor(0xFF6B2C91);
        txtTypeBadge.setTextSize(11);
        txtTypeBadge.setTypeface(null, Typeface.BOLD);
        txtTypeBadge.setPadding(18, 8, 18, 8);
        txtTypeBadge.setBackgroundResource(R.drawable.quick_action_background);
        header.addView(txtTypeBadge);

        layout.addView(header);

        // Uploader / Date / Size meta
        String uploader = "MOTHER".equalsIgnoreCase(report.getUploadedBy()) ? "Uploaded by You" : "Clinic / Doctor Report";
        String uploadDate = (report.getUploadDate() != null && !report.getUploadDate().trim().isEmpty())
                ? report.getUploadDate() : "Date unavailable";
        String meta = uploader + " • " + uploadDate;
        if (report.getFileSize() != null && report.getFileSize() > 0) {
            meta += " • " + formatSize(report.getFileSize());
        }

        TextView txtMeta = new TextView(this);
        txtMeta.setText(meta);
        txtMeta.setTextColor(0xFF985AB5);
        txtMeta.setTextSize(12);
        txtMeta.setTypeface(null, Typeface.BOLD);
        txtMeta.setPadding(0, 8, 0, 0);
        layout.addView(txtMeta);

        // Description (if provided)
        if (report.getDescription() != null && !report.getDescription().trim().isEmpty()) {
            TextView txtDesc = new TextView(this);
            txtDesc.setText(report.getDescription().trim());
            txtDesc.setTextColor(0xFF5A4E63);
            txtDesc.setTextSize(13);
            txtDesc.setPadding(0, 8, 0, 0);
            layout.addView(txtDesc);
        }

        // File name
        String displayFile = (report.getOriginalFileName() != null && !report.getOriginalFileName().trim().isEmpty())
                ? report.getOriginalFileName()
                : report.getReportFile();
        if (displayFile != null && !displayFile.trim().isEmpty()) {
            TextView txtFile = new TextView(this);
            txtFile.setText("File: " + displayFile);
            txtFile.setTextColor(0xFF756A7D);
            txtFile.setTextSize(11);
            txtFile.setPadding(0, 6, 0, 0);
            layout.addView(txtFile);
        }

        // Action Buttons Row: View | Download | (Delete if mother-uploaded)
        LinearLayout actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setPadding(0, 18, 0, 0);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView btnView = new TextView(this);
        LinearLayout.LayoutParams viewParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        viewParams.setMargins(0, 0, 10, 0);
        btnView.setLayoutParams(viewParams);
        btnView.setText("View");
        btnView.setGravity(Gravity.CENTER);
        btnView.setTextColor(0xFFFFFFFF);
        btnView.setTextSize(13);
        btnView.setTypeface(null, Typeface.BOLD);
        btnView.setPadding(16, 20, 16, 20);
        btnView.setBackgroundResource(R.drawable.btn_primary_purple);
        btnView.setOnClickListener(v -> viewReport(report));
        actionsRow.addView(btnView);

        TextView btnDownload = new TextView(this);
        LinearLayout.LayoutParams dlParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        dlParams.setMargins(0, 0, "MOTHER".equalsIgnoreCase(report.getUploadedBy()) ? 10 : 0, 0);
        btnDownload.setLayoutParams(dlParams);
        btnDownload.setText("Download");
        btnDownload.setGravity(Gravity.CENTER);
        btnDownload.setTextColor(0xFF6B2C91);
        btnDownload.setTextSize(13);
        btnDownload.setTypeface(null, Typeface.BOLD);
        btnDownload.setPadding(16, 20, 16, 20);
        btnDownload.setBackgroundResource(R.drawable.quick_action_background);
        btnDownload.setOnClickListener(v -> downloadReport(report));
        actionsRow.addView(btnDownload);

        if ("MOTHER".equalsIgnoreCase(report.getUploadedBy())) {
            TextView btnDelete = new TextView(this);
            btnDelete.setText("Delete");
            btnDelete.setTextColor(0xFFE74C3C);
            btnDelete.setTextSize(12);
            btnDelete.setTypeface(null, Typeface.BOLD);
            btnDelete.setPadding(18, 20, 12, 20);
            btnDelete.setOnClickListener(v -> confirmDelete(report));
            actionsRow.addView(btnDelete);
        }

        layout.addView(actionsRow);
        card.addView(layout);
        reportsContainer.addView(card);
    }

    private void viewReport(MedicalReport report) {
        String fileRef = report.getReportFile();
        if (fileRef == null || fileRef.trim().isEmpty()) {
            Toast.makeText(this, "Report file is not available.", Toast.LENGTH_SHORT).show();
            return;
        }
        String trimmed = fileRef.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            openExternalUrl(trimmed);
            return;
        }

        progressReports.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService()
                .downloadMedicalReportFile(report.getReportId(), false)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (!response.isSuccessful() || response.body() == null) {
                            progressReports.setVisibility(View.GONE);
                            Toast.makeText(MedicalReportsActivity.this,
                                    "Unable to open report (HTTP " + response.code() + ")",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        ResponseBody body = response.body();
                        new Thread(() -> {
                            try {
                                String ext = resolveExtension(report);
                                File cacheDir = new File(getCacheDir(), "reports");
                                if (!cacheDir.exists()) cacheDir.mkdirs();
                                String safeName = "report_" + report.getReportId() + "." + ext;
                                File cachedFile = new File(cacheDir, safeName);

                                try (InputStream in = body.byteStream();
                                     FileOutputStream out = new FileOutputStream(cachedFile)) {
                                    byte[] buf = new byte[8192];
                                    int n;
                                    while ((n = in.read(buf)) != -1) {
                                        out.write(buf, 0, n);
                                    }
                                }

                                runOnUiThread(() -> {
                                    progressReports.setVisibility(View.GONE);
                                    if ("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext)) {
                                        showImagePreviewDialog(report.getReportTitle(), cachedFile, ext);
                                    } else {
                                        openLocalFileWithChooser(cachedFile, "application/pdf");
                                    }
                                });
                            } catch (Exception e) {
                                runOnUiThread(() -> {
                                    progressReports.setVisibility(View.GONE);
                                    Toast.makeText(MedicalReportsActivity.this,
                                            "Failed to open report: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                            }
                        }).start();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressReports.setVisibility(View.GONE);
                        Toast.makeText(MedicalReportsActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void downloadReport(MedicalReport report) {
        String fileRef = report.getReportFile();
        if (fileRef == null || fileRef.trim().isEmpty()) {
            Toast.makeText(this, "Report file is not available.", Toast.LENGTH_SHORT).show();
            return;
        }
        String trimmed = fileRef.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);

        progressReports.setVisibility(View.VISIBLE);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            new Thread(() -> {
                try {
                    URL url = new URL(trimmed);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);
                    int code = conn.getResponseCode();
                    if (code < 200 || code >= 300) {
                        throw new IllegalStateException("HTTP " + code);
                    }
                    String ext = resolveExtensionFromContentType(conn.getContentType(), report);
                    if (ext.isEmpty()) ext = "jpg";
                    String outName = sanitizeDownloadName(report.getReportTitle(), report.getOriginalFileName(), ext);
                    try (InputStream in = conn.getInputStream()) {
                        saveStreamToDownloads(in, outName, resolveMimeType(ext));
                    }
                    runOnUiThread(() -> {
                        progressReports.setVisibility(View.GONE);
                        Toast.makeText(MedicalReportsActivity.this,
                                "Downloaded to Downloads: " + outName,
                                Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        progressReports.setVisibility(View.GONE);
                        Toast.makeText(MedicalReportsActivity.this,
                                "Download failed: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
            return;
        }

        RetrofitClient.getApiService()
                .downloadMedicalReportFile(report.getReportId(), true)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (!response.isSuccessful() || response.body() == null) {
                            progressReports.setVisibility(View.GONE);
                            Toast.makeText(MedicalReportsActivity.this,
                                    "Download failed (HTTP " + response.code() + ")",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                        ResponseBody body = response.body();
                        new Thread(() -> {
                            try {
                                String ext = resolveExtension(report);
                                String outName = sanitizeDownloadName(report.getReportTitle(), report.getOriginalFileName(), ext);
                                try (InputStream in = body.byteStream()) {
                                    saveStreamToDownloads(in, outName, resolveMimeType(ext));
                                }
                                runOnUiThread(() -> {
                                    progressReports.setVisibility(View.GONE);
                                    Toast.makeText(MedicalReportsActivity.this,
                                            "Saved to Downloads: " + outName,
                                            Toast.LENGTH_LONG).show();
                                });
                            } catch (Exception e) {
                                runOnUiThread(() -> {
                                    progressReports.setVisibility(View.GONE);
                                    Toast.makeText(MedicalReportsActivity.this,
                                            "Could not save file: " + e.getMessage(),
                                            Toast.LENGTH_LONG).show();
                                });
                            }
                        }).start();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressReports.setVisibility(View.GONE);
                        Toast.makeText(MedicalReportsActivity.this,
                                "Download failed: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveStreamToDownloads(InputStream in, String fileName, String mimeType) throws Exception {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MotherCarePlus");
            ContentResolver resolver = getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                throw new IllegalStateException("Failed to create download entry");
            }
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) throw new IllegalStateException("Cannot open download stream");
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
        } else {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) downloadsDir.mkdirs();
            File outFile = new File(downloadsDir, fileName);
            try (OutputStream out = new FileOutputStream(outFile)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
        }
    }

    private void showImagePreviewDialog(String title, File imageFile, String ext) {
        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, MotherCareDialog.dp(this, 300));
        imageView.setLayoutParams(imgParams);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath());
        imageView.setImageBitmap(bitmap);

        String displayTitle = title != null && !title.isEmpty() ? title : "Medical Report Image";
        MotherCareDialog.showCustomView(
                this,
                "📋",
                displayTitle,
                "Medical Report Preview",
                imageView,
                "Open Externally",
                () -> openLocalFileWithChooser(imageFile, resolveMimeType(ext)),
                "Close"
        );
    }

    private void openLocalFileWithChooser(File file, String mimeType) {
        try {
            Uri contentUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    file
            );
            Intent viewIntent = new Intent(Intent.ACTION_VIEW);
            viewIntent.setDataAndType(contentUri, mimeType);
            viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(viewIntent, "Open Medical Report"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No app available to open this file type.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open file: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openExternalUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(Intent.createChooser(intent, "Open Medical Report"));
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open URL: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete(MedicalReport report) {
        MotherCareDialog.showConfirm(
                this,
                "🗑️",
                "Delete Medical Report",
                "Medical Documents",
                "Are you sure you want to delete \"" + report.getReportTitle() + "\"?",
                "Delete",
                "Cancel",
                true,
                () -> {
                    progressReports.setVisibility(View.VISIBLE);
                    RetrofitClient.getApiService().deleteMedicalReport(report.getReportId())
                            .enqueue(new Callback<okhttp3.ResponseBody>() {
                                @Override
                                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                                    progressReports.setVisibility(View.GONE);
                                    if (response.isSuccessful()) {
                                        Toast.makeText(MedicalReportsActivity.this, "Report deleted.", Toast.LENGTH_SHORT).show();
                                        loadReports();
                                    } else {
                                        Toast.makeText(MedicalReportsActivity.this, "Delete failed (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                                    progressReports.setVisibility(View.GONE);
                                    Toast.makeText(MedicalReportsActivity.this, "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
        );
    }

    private String resolveFileTypeLabel(MedicalReport report) {
        if (report.getFileType() != null && !report.getFileType().trim().isEmpty()) {
            return report.getFileType().trim().toUpperCase(Locale.ROOT);
        }
        String ext = resolveExtension(report);
        return ext.isEmpty() ? "FILE" : ext.toUpperCase(Locale.ROOT);
    }

    private String resolveExtensionFromContentType(String contentType, MedicalReport report) {
        if (contentType != null) {
            String ct = contentType.toLowerCase(Locale.ROOT);
            if (ct.contains("image/png")) return "png";
            if (ct.contains("image/jpeg") || ct.contains("image/jpg")) return "jpg";
            if (ct.contains("application/pdf")) return "pdf";
        }
        return resolveExtension(report);
    }

    private String resolveExtension(MedicalReport report) {
        if (report.getFileType() != null && !report.getFileType().trim().isEmpty()) {
            return report.getFileType().trim().toLowerCase(Locale.ROOT);
        }
        String source = report.getOriginalFileName() != null && !report.getOriginalFileName().isEmpty()
                ? report.getOriginalFileName() : report.getReportFile();
        if (source != null) {
            int dot = source.lastIndexOf('.');
            if (dot >= 0 && dot < source.length() - 1) {
                String ext = source.substring(dot + 1).toLowerCase(Locale.ROOT);
                if (ext.contains("?")) ext = ext.substring(0, ext.indexOf('?'));
                if (ext.length() <= 5) return ext;
            }
        }
        return "pdf";
    }

    private String resolveMimeType(String ext) {
        switch (ext.toLowerCase(Locale.ROOT)) {
            case "png":
                return "image/png";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "pdf":
            default:
                return "application/pdf";
        }
    }

    private String sanitizeDownloadName(String title, String originalName, String ext) {
        String base = (originalName != null && !originalName.trim().isEmpty()) ? originalName.trim()
                : (title != null && !title.trim().isEmpty() ? title.trim() : "medical_report");
        base = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (!base.toLowerCase(Locale.ROOT).endsWith("." + ext)) {
            base = base + "." + ext;
        }
        return base;
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB", kb);
        double mb = kb / 1024.0;
        return String.format(Locale.getDefault(), "%.2f MB", mb);
    }
}
