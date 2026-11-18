package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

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
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MidwifeHealthRecordsActivity extends AppCompatActivity {

    private static class RecordItem {
        String category;
        String date;
        String title;
        String detail;
        Integer reportId;
        String reportFile;
        String originalFileName;
        String fileType;
    }

    private ImageView btnBack;
    private Spinner spinnerRecordsMother;
    private AppCompatButton tabAll, tabIndicators, tabProgress, tabVisits, tabReports;
    private AppCompatButton btnOpenUpdateVitals;
    private ProgressBar progressRecordsSummary;
    private LinearLayout recordsTimelineContainer;

    private final List<Map<String, Object>> motherList = new ArrayList<>();
    private final List<String> motherNames = new ArrayList<>();
    private final List<RecordItem> allItems = new ArrayList<>();

    private int preselectedMotherId = -1;
    private int selectedMotherId = -1;
    private String selectedMotherName = "";
    private String activeTab = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_midwife_health_records);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        preselectedMotherId = getIntent().getIntExtra("mother_id", -1);

        btnBack = findViewById(R.id.btnBack);
        spinnerRecordsMother = findViewById(R.id.spinnerRecordsMother);
        tabAll = findViewById(R.id.tabAll);
        tabIndicators = findViewById(R.id.tabIndicators);
        tabProgress = findViewById(R.id.tabProgress);
        tabVisits = findViewById(R.id.tabVisits);
        tabReports = findViewById(R.id.tabReports);
        btnOpenUpdateVitals = findViewById(R.id.btnOpenUpdateVitals);
        progressRecordsSummary = findViewById(R.id.progressRecordsSummary);
        recordsTimelineContainer = findViewById(R.id.recordsTimelineContainer);

        btnBack.setOnClickListener(v -> finish());

        tabAll.setOnClickListener(v -> switchTab("ALL"));
        tabIndicators.setOnClickListener(v -> switchTab("INDICATORS"));
        tabProgress.setOnClickListener(v -> switchTab("PROGRESS"));
        tabVisits.setOnClickListener(v -> switchTab("VISITS"));
        tabReports.setOnClickListener(v -> switchTab("REPORTS"));

        btnOpenUpdateVitals.setOnClickListener(v -> {
            Intent i = new Intent(this, PregnancyProgressActivity.class);
            if (selectedMotherId > 0) {
                i.putExtra("mother_id", selectedMotherId);
                i.putExtra("mother_name", selectedMotherName);
            }
            startActivity(i);
        });

        loadAssignedMothers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (selectedMotherId > 0) {
            loadRecordsSummary(selectedMotherId);
        }
    }

    private void switchTab(String tab) {
        activeTab = tab;
        styleTab(tabAll, "ALL".equals(tab));
        styleTab(tabIndicators, "INDICATORS".equals(tab));
        styleTab(tabProgress, "PROGRESS".equals(tab));
        styleTab(tabVisits, "VISITS".equals(tab));
        styleTab(tabReports, "REPORTS".equals(tab));
        renderItems();
    }

    private void styleTab(AppCompatButton btn, boolean selected) {
        btn.setBackgroundResource(selected ? R.drawable.btn_primary_purple : R.drawable.quick_action_background);
        btn.setTextColor(selected ? 0xFFFFFFFF : 0xFF3D3045);
    }

    // Load assigned mothers for spinner
    private void loadAssignedMothers() {
        RetrofitClient.getApiService().getAssignedPatients(SessionManager.getUserId())
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            motherList.clear();
                            motherNames.clear();
                            motherList.addAll(response.body());

                            int idx = 0;
                            for (int i = 0; i < motherList.size(); i++) {
                                Map<String, Object> m = motherList.get(i);
                                int mId = intVal(m.get("mother_id"));
                                String name = str(m.get("name"), "Mother");
                                motherNames.add(name);
                                if (preselectedMotherId > 0 && mId == preselectedMotherId) {
                                    idx = i;
                                }
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    MidwifeHealthRecordsActivity.this,
                                    android.R.layout.simple_spinner_item,
                                    motherNames);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            spinnerRecordsMother.setAdapter(adapter);
                            spinnerRecordsMother.setSelection(idx);

                            spinnerRecordsMother.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                                    if (pos >= 0 && pos < motherList.size()) {
                                        selectedMotherId = intVal(motherList.get(pos).get("mother_id"));
                                        selectedMotherName = str(motherList.get(pos).get("name"), "Mother");
                                        loadRecordsSummary(selectedMotherId);
                                    }
                                }

                                @Override public void onNothingSelected(AdapterView<?> parent) {}
                            });
                        } else {
                            showEmpty("No mothers assigned to your account.");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        ConnectionErrorDialog.show(MidwifeHealthRecordsActivity.this, t.getMessage(), () -> loadAssignedMothers());
                    }
                });
    }

    // Load health records for selected mother
    private void loadRecordsSummary(int motherId) {
        progressRecordsSummary.setVisibility(View.VISIBLE);
        recordsTimelineContainer.removeAllViews();

        RetrofitClient.getApiService().getMidwifeHealthRecordsSummary(motherId)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        progressRecordsSummary.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            buildTimeline(response.body());
                            renderItems();
                        } else {
                            showEmpty("Unable to load health records (HTTP " + response.code() + ").");
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressRecordsSummary.setVisibility(View.GONE);
                        showEmpty("Connection error loading health records.");
                    }
                });
    }

    @SuppressWarnings("unchecked")
    private void buildTimeline(Map<String, Object> body) {
        allItems.clear();

        List<Map<String, Object>> indicators = (List<Map<String, Object>>) body.get("healthIndicators");
        if (indicators != null) {
            for (Map<String, Object> r : indicators) {
                RecordItem item = new RecordItem();
                item.category = "INDICATORS";
                item.date = str(r.get("recordDate"), "0000-00-00");
                item.title = "Health Indicators";
                StringBuilder d = new StringBuilder();
                String bp = str(r.get("bloodPressure"), "");
                if (!bp.isEmpty()) d.append("BP: ").append(bp);
                if (r.get("weight") instanceof Number) {
                    if (d.length() > 0) d.append(" • ");
                    d.append(String.format(Locale.US, "Weight: %.1f kg", ((Number) r.get("weight")).doubleValue()));
                }
                if (r.get("bloodSugar") instanceof Number) {
                    if (d.length() > 0) d.append(" • ");
                    d.append(String.format(Locale.US, "Sugar: %.1f mg/dL", ((Number) r.get("bloodSugar")).doubleValue()));
                }
                String notes = str(r.get("notes"), "");
                if (!notes.isEmpty()) {
                    if (d.length() > 0) d.append("\n");
                    d.append(notes);
                }
                item.detail = d.toString();
                allItems.add(item);
            }
        }

        List<Map<String, Object>> progress = (List<Map<String, Object>>) body.get("pregnancyProgress");
        if (progress != null) {
            for (Map<String, Object> p : progress) {
                RecordItem item = new RecordItem();
                item.category = "PROGRESS";
                item.date = str(p.get("recordedDate"), "0000-00-00");
                item.title = "Pregnancy Progress • Week " + intVal(p.get("weekNumber"))
                        + " (" + str(p.get("status"), "Active") + ")";
                StringBuilder d = new StringBuilder();
                String bp = str(p.get("bloodPressure"), "");
                if (!bp.isEmpty()) d.append("BP: ").append(bp);
                if (p.get("weight") instanceof Number) {
                    if (d.length() > 0) d.append(" • ");
                    d.append(String.format(Locale.US, "Weight: %.1f kg", ((Number) p.get("weight")).doubleValue()));
                }
                String obs = str(p.get("observations"), "");
                if (!obs.isEmpty()) {
                    if (d.length() > 0) d.append("\n");
                    d.append(obs);
                }
                item.detail = d.toString();
                allItems.add(item);
            }
        }

        List<Map<String, Object>> visits = (List<Map<String, Object>>) body.get("homeVisits");
        if (visits != null) {
            for (Map<String, Object> v : visits) {
                RecordItem item = new RecordItem();
                item.category = "VISITS";
                item.date = str(v.get("visit_date"), "0000-00-00");
                String time = str(v.get("visit_time"), "");
                item.title = "Home Visit" + (!time.isEmpty() ? " (" + time + ")" : "")
                        + " • " + str(v.get("pregnancy_progress"), "Visit");
                StringBuilder d = new StringBuilder();
                String obs = str(v.get("observations"), "");
                String healthInfo = str(v.get("health_info"), "");
                String advice = str(v.get("advice"), "");
                String followUp = str(v.get("follow_up"), "");
                if (!obs.isEmpty()) d.append("Observations: ").append(obs);
                if (!healthInfo.isEmpty()) d.append(d.length() > 0 ? "\n" : "").append("Health Info: ").append(healthInfo);
                if (!advice.isEmpty()) d.append(d.length() > 0 ? "\n" : "").append("Advice: ").append(advice);
                if (!followUp.isEmpty()) d.append(d.length() > 0 ? "\n" : "").append("Follow-up: ").append(followUp);
                item.detail = d.toString();
                allItems.add(item);
            }
        }

        List<Map<String, Object>> reports = (List<Map<String, Object>>) body.get("medicalReports");
        if (reports != null) {
            for (Map<String, Object> mr : reports) {
                RecordItem item = new RecordItem();
                item.category = "REPORTS";
                item.date = str(mr.get("uploadDate"), "0000-00-00");
                item.title = "Medical Report: " + str(mr.get("reportTitle"), "Document");
                String desc = str(mr.get("description"), "");
                String uploadedBy = str(mr.get("uploadedBy"), "");
                String ft = str(mr.get("fileType"), "");
                StringBuilder d = new StringBuilder();
                if (!ft.isEmpty()) d.append("Format: ").append(ft.toUpperCase(Locale.ROOT));
                if (!uploadedBy.isEmpty()) d.append(d.length() > 0 ? " • " : "").append("Uploaded by: ").append(uploadedBy);
                if (!desc.isEmpty()) d.append(d.length() > 0 ? "\n" : "").append(desc);
                item.detail = d.toString();
                item.reportId = intVal(mr.get("reportId"));
                item.reportFile = str(mr.get("reportFile"), "");
                item.originalFileName = str(mr.get("originalFileName"), "");
                item.fileType = ft;
                allItems.add(item);
            }
        }

        // Sort records newest first
        allItems.sort((a, b) -> b.date.compareTo(a.date));
    }

    private void renderItems() {
        recordsTimelineContainer.removeAllViews();
        List<RecordItem> filtered = new ArrayList<>();
        for (RecordItem item : allItems) {
            if ("ALL".equals(activeTab) || activeTab.equals(item.category)) {
                filtered.add(item);
            }
        }

        if (filtered.isEmpty()) {
            showEmpty("No records available in this category yet.");
            return;
        }

        for (RecordItem item : filtered) {
            addRecordCard(item);
        }
    }

    private void addRecordCard(RecordItem item) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 18);
        card.setLayoutParams(params);
        card.setRadius(18);
        card.setCardElevation(3);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(28, 22, 28, 22);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(item.title);
        tvTitle.setTextColor(0xFF3D3045);
        tvTitle.setTextSize(15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        box.addView(tvTitle);

        TextView tvDate = new TextView(this);
        tvDate.setText("Date: " + item.date);
        tvDate.setTextColor(0xFF985AB5);
        tvDate.setTextSize(12);
        tvDate.setTypeface(null, Typeface.BOLD);
        tvDate.setPadding(0, 4, 0, 0);
        box.addView(tvDate);

        if (!item.detail.isEmpty()) {
            TextView tvDetail = new TextView(this);
            tvDetail.setText(item.detail);
            tvDetail.setTextColor(0xFF5A4E63);
            tvDetail.setTextSize(13);
            tvDetail.setPadding(0, 8, 0, 0);
            box.addView(tvDetail);
        }

        if ("REPORTS".equals(item.category) && item.reportId != null && item.reportId > 0) {
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setPadding(0, 14, 0, 0);

            AppCompatButton btnView = new AppCompatButton(this);
            LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(0, 92, 1f);
            vp.setMargins(0, 0, 8, 0);
            btnView.setLayoutParams(vp);
            btnView.setText("View Report");
            btnView.setAllCaps(false);
            btnView.setTextSize(12);
            btnView.setTextColor(0xFFFFFFFF);
            btnView.setBackgroundResource(R.drawable.btn_primary_purple);
            btnView.setOnClickListener(v -> viewReportFile(item));
            actions.addView(btnView);

            AppCompatButton btnDownload = new AppCompatButton(this);
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(0, 92, 1f);
            dp.setMargins(8, 0, 0, 0);
            btnDownload.setLayoutParams(dp);
            btnDownload.setText("Download");
            btnDownload.setAllCaps(false);
            btnDownload.setTextSize(12);
            btnDownload.setTextColor(0xFF985AB5);
            btnDownload.setBackgroundResource(R.drawable.quick_action_background);
            btnDownload.setOnClickListener(v -> downloadReportFile(item));
            actions.addView(btnDownload);

            box.addView(actions);
        }

        card.addView(box);
        recordsTimelineContainer.addView(card);
    }

    // Open report image or PDF
    private void viewReportFile(RecordItem item) {
        String trimmed = item.reportFile != null ? item.reportFile.trim() : "";
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)));
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open report URL", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        progressRecordsSummary.setVisibility(View.VISIBLE);
        RetrofitClient.getApiService().downloadMedicalReportFile(item.reportId, false)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (!response.isSuccessful() || response.body() == null) {
                            progressRecordsSummary.setVisibility(View.GONE);
                            Toast.makeText(MidwifeHealthRecordsActivity.this,
                                    "Unable to open report (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        ResponseBody body = response.body();
                        new Thread(() -> {
                            try {
                                String ext = resolveExt(item);
                                File cacheDir = new File(getCacheDir(), "reports");
                                if (!cacheDir.exists()) cacheDir.mkdirs();
                                File cachedFile = new File(cacheDir, "mw_report_" + item.reportId + "." + ext);
                                try (InputStream in = body.byteStream();
                                     FileOutputStream out = new FileOutputStream(cachedFile)) {
                                    byte[] buf = new byte[8192];
                                    int n;
                                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                                }
                                runOnUiThread(() -> {
                                    progressRecordsSummary.setVisibility(View.GONE);
                                    if ("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext)) {
                                        showImagePreview(item.title, cachedFile);
                                    } else {
                                        openPdfFile(cachedFile);
                                    }
                                });
                            } catch (Exception e) {
                                runOnUiThread(() -> {
                                    progressRecordsSummary.setVisibility(View.GONE);
                                    Toast.makeText(MidwifeHealthRecordsActivity.this,
                                            "Open failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                            }
                        }).start();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressRecordsSummary.setVisibility(View.GONE);
                        Toast.makeText(MidwifeHealthRecordsActivity.this,
                                "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Download report file
    private void downloadReportFile(RecordItem item) {
        String trimmed = item.reportFile != null ? item.reportFile.trim() : "";
        String lower = trimmed.toLowerCase(Locale.ROOT);
        progressRecordsSummary.setVisibility(View.VISIBLE);

        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            new Thread(() -> {
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(trimmed).openConnection();
                    conn.setInstanceFollowRedirects(true);
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(15000);
                    int code = conn.getResponseCode();
                    if (code < 200 || code >= 300) {
                        throw new IllegalStateException("HTTP " + code);
                    }
                    String ext = resolveExtFromContentType(conn.getContentType(), item);
                    String fileName = "mother_report_" + item.reportId + "." + ext;
                    String mime = "pdf".equals(ext) ? "application/pdf" : "image/" + ("jpg".equals(ext) ? "jpeg" : ext);
                    try (InputStream in = conn.getInputStream()) {
                        saveToDownloads(in, fileName, mime);
                    }
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        progressRecordsSummary.setVisibility(View.GONE);
                        Toast.makeText(MidwifeHealthRecordsActivity.this,
                                "Saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        progressRecordsSummary.setVisibility(View.GONE);
                        Toast.makeText(MidwifeHealthRecordsActivity.this,
                                "Download error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();
            return;
        }

        RetrofitClient.getApiService().downloadMedicalReportFile(item.reportId, true)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (!response.isSuccessful() || response.body() == null) {
                            progressRecordsSummary.setVisibility(View.GONE);
                            Toast.makeText(MidwifeHealthRecordsActivity.this,
                                    "Download failed (HTTP " + response.code() + ")", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        ResponseBody body = response.body();
                        new Thread(() -> {
                            try {
                                String ext = resolveExt(item);
                                String fileName = "mother_report_" + item.reportId + "." + ext;
                                String mime = "pdf".equals(ext) ? "application/pdf" : "image/" + ("jpg".equals(ext) ? "jpeg" : ext);
                                try (InputStream in = body.byteStream()) {
                                    saveToDownloads(in, fileName, mime);
                                }
                                runOnUiThread(() -> {
                                    progressRecordsSummary.setVisibility(View.GONE);
                                    Toast.makeText(MidwifeHealthRecordsActivity.this,
                                            "Saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
                                });
                            } catch (Exception e) {
                                runOnUiThread(() -> {
                                    progressRecordsSummary.setVisibility(View.GONE);
                                    Toast.makeText(MidwifeHealthRecordsActivity.this,
                                            "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                            }
                        }).start();
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        progressRecordsSummary.setVisibility(View.GONE);
                        Toast.makeText(MidwifeHealthRecordsActivity.this,
                                "Download error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private String resolveExtFromContentType(String contentType, RecordItem item) {
        if (contentType != null) {
            String ct = contentType.toLowerCase(Locale.ROOT);
            if (ct.contains("image/png")) return "png";
            if (ct.contains("image/jpeg") || ct.contains("image/jpg")) return "jpg";
            if (ct.contains("application/pdf")) return "pdf";
        }
        return resolveExt(item);
    }

    private void showImagePreview(String title, File file) {
        ImageView img = new ImageView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, MotherCareDialog.dp(this, 300));
        img.setLayoutParams(lp);
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
        img.setImageBitmap(bmp);

        MotherCareDialog.showCustomView(
                this,
                "📋",
                title != null && !title.isEmpty() ? title : "Medical Report Image",
                "Medical Report Preview",
                img,
                null,
                null,
                "Close"
        );
    }

    private void openPdfFile(File file) {
        try {
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open Medical Report"));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No PDF viewer installed", Toast.LENGTH_LONG).show();
        }
    }

    private void saveToDownloads(InputStream in, String fileName, String mime) throws Exception {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, mime);
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MotherCare");
            ContentResolver resolver = getContentResolver();
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) throw new IllegalStateException("Cannot create download entry");
            try (OutputStream out = resolver.openOutputStream(uri)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            }
        } else {
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "MotherCare");
            if (!dir.exists()) dir.mkdirs();
            try (FileOutputStream out = new FileOutputStream(new File(dir, fileName))) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            }
        }
    }

    private String resolveExt(RecordItem item) {
        String ft = item.fileType != null ? item.fileType.toLowerCase(Locale.ROOT) : "";
        if (ft.equals("pdf") || ft.equals("jpg") || ft.equals("jpeg") || ft.equals("png")) return ft;
        String lower = (item.originalFileName + " " + item.reportFile).toLowerCase(Locale.ROOT);
        if (lower.contains(".png")) return "png";
        if (lower.contains(".jpg") || lower.contains(".jpeg")) return "jpg";
        return "pdf";
    }

    private void showEmpty(String msg) {
        recordsTimelineContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 48, 24, 48);
        recordsTimelineContainer.addView(tv);
    }

    private String str(Object o, String def) {
        if (o == null) return def;
        String s = String.valueOf(o).trim();
        return s.isEmpty() || "null".equalsIgnoreCase(s) ? def : s;
    }

    private int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : 0; } catch (Exception e) { return 0; }
    }
}
