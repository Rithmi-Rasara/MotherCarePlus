package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadMedicalReportActivity extends AppCompatActivity {

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024L * 1024L; // 10 MB
    private static final Set<String> ALLOWED_EXTENSIONS =
            new HashSet<>(Arrays.asList("pdf", "jpg", "jpeg", "png"));
    private static final Set<String> ALLOWED_MIME_TYPES =
            new HashSet<>(Arrays.asList("application/pdf", "image/jpeg", "image/jpg", "image/png"));

    private ImageView btnBack;
    private EditText edtReportTitle;
    private EditText edtReportDescription;
    private LinearLayout btnSelectFile;
    private TextView txtChooseFilePrompt;
    private LinearLayout selectedFileCard;
    private ImageView imgSelectedPreview;
    private TextView txtSelectedFileName;
    private TextView txtSelectedFileMeta;
    private TextView btnRemoveSelectedFile;
    private ProgressBar progressUpload;
    private AppCompatButton btnUploadSubmit;

    private int motherId;
    private Uri selectedUri;
    private String selectedFileName;
    private String selectedMimeType;
    private long selectedFileSize = -1;
    private boolean isUploading = false;

    private final ActivityResultLauncher<String[]> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    handleSelectedFile(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_medical_report);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        motherId = getIntent().getIntExtra("mother_id", SessionManager.getMotherId());
        if (motherId <= 0) {
            motherId = SessionManager.getMotherId();
        }

        initializeViews();

        btnBack.setOnClickListener(v -> finish());
        btnSelectFile.setOnClickListener(v -> openFilePicker());
        btnRemoveSelectedFile.setOnClickListener(v -> clearSelectedFile());
        btnUploadSubmit.setOnClickListener(v -> validateAndUpload());
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        edtReportTitle = findViewById(R.id.edtReportTitle);
        edtReportDescription = findViewById(R.id.edtReportDescription);
        btnSelectFile = findViewById(R.id.btnSelectFile);
        txtChooseFilePrompt = findViewById(R.id.txtChooseFilePrompt);
        selectedFileCard = findViewById(R.id.selectedFileCard);
        imgSelectedPreview = findViewById(R.id.imgSelectedPreview);
        txtSelectedFileName = findViewById(R.id.txtSelectedFileName);
        txtSelectedFileMeta = findViewById(R.id.txtSelectedFileMeta);
        btnRemoveSelectedFile = findViewById(R.id.btnRemoveSelectedFile);
        progressUpload = findViewById(R.id.progressUpload);
        btnUploadSubmit = findViewById(R.id.btnUploadSubmit);
    }

    private void openFilePicker() {
        if (isUploading) return;
        filePickerLauncher.launch(new String[]{
                "application/pdf",
                "image/jpeg",
                "image/png"
        });
    }

    private void handleSelectedFile(Uri uri) {
        String fileName = queryFileName(uri);
        String mimeType = getContentResolver().getType(uri);
        long fileSize = queryFileSize(uri);

        String extension = extractExtension(fileName);
        if (extension.isEmpty() && mimeType != null) {
            if ("application/pdf".equalsIgnoreCase(mimeType)) extension = "pdf";
            else if ("image/png".equalsIgnoreCase(mimeType)) extension = "png";
            else if ("image/jpeg".equalsIgnoreCase(mimeType) || "image/jpg".equalsIgnoreCase(mimeType)) extension = "jpg";
            if (!extension.isEmpty() && !fileName.contains(".")) {
                fileName = fileName + "." + extension;
            }
        }

        boolean validExt = ALLOWED_EXTENSIONS.contains(extension);
        boolean validMime = mimeType == null || ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase(Locale.ROOT));
        if (!validExt && !validMime) {
            Toast.makeText(this, "Unsupported file format. Please choose PDF, JPG, JPEG, or PNG.", Toast.LENGTH_LONG).show();
            clearSelectedFile();
            return;
        }
        if (!validExt) {
            Toast.makeText(this, "Invalid file extension. Allowed: PDF, JPG, JPEG, PNG.", Toast.LENGTH_LONG).show();
            clearSelectedFile();
            return;
        }

        if (fileSize <= 0) {
            fileSize = measureStreamSize(uri);
        }

        if (fileSize <= 0) {
            Toast.makeText(this, "Selected file is empty or unreadable.", Toast.LENGTH_LONG).show();
            clearSelectedFile();
            return;
        }

        if (fileSize > MAX_FILE_SIZE_BYTES) {
            Toast.makeText(this, "File is too large (" + formatSize(fileSize) + "). Maximum allowed size is 10 MB.", Toast.LENGTH_LONG).show();
            clearSelectedFile();
            return;
        }

        selectedUri = uri;
        selectedFileName = fileName;
        selectedFileSize = fileSize;
        selectedMimeType = (mimeType != null && !mimeType.isEmpty())
                ? mimeType
                : ("pdf".equals(extension) ? "application/pdf" : ("png".equals(extension) ? "image/png" : "image/jpeg"));

        selectedFileCard.setVisibility(View.VISIBLE);
        txtChooseFilePrompt.setText("Change Selected File");
        txtSelectedFileName.setText(selectedFileName);
        txtSelectedFileMeta.setText(extension.toUpperCase(Locale.ROOT) + " • " + formatSize(selectedFileSize));

        if ("pdf".equals(extension)) {
            imgSelectedPreview.setImageResource(R.drawable.ic_report);
            imgSelectedPreview.setPadding(24, 24, 24, 24);
        } else {
            imgSelectedPreview.setPadding(0, 0, 0, 0);
            imgSelectedPreview.setImageURI(uri);
        }
    }

    private void clearSelectedFile() {
        selectedUri = null;
        selectedFileName = null;
        selectedMimeType = null;
        selectedFileSize = -1;
        selectedFileCard.setVisibility(View.GONE);
        txtChooseFilePrompt.setText("Tap to Choose PDF or Image");
    }

    private void validateAndUpload() {
        if (isUploading) return;

        if (motherId <= 0) {
            Toast.makeText(this, "Mother session not found. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }

        String title = edtReportTitle.getText().toString().trim();
        String description = edtReportDescription.getText().toString().trim();

        if (title.isEmpty()) {
            edtReportTitle.setError("Please enter a report title");
            edtReportTitle.requestFocus();
            return;
        }

        if (selectedUri == null || selectedFileName == null) {
            Toast.makeText(this, "Please select a PDF or image file to upload.", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        new Thread(() -> {
            File tempFile = null;
            try {
                File cacheDir = new File(getCacheDir(), "upload_tmp");
                if (!cacheDir.exists()) {
                    cacheDir.mkdirs();
                }
                tempFile = new File(cacheDir, System.currentTimeMillis() + "_" + selectedFileName.replaceAll("[^a-zA-Z0-9._-]", "_"));

                long copiedBytes = 0;
                try (InputStream in = getContentResolver().openInputStream(selectedUri);
                     FileOutputStream out = new FileOutputStream(tempFile)) {
                    if (in == null) {
                        throw new IllegalStateException("Cannot open selected file");
                    }
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        copiedBytes += read;
                        if (copiedBytes > MAX_FILE_SIZE_BYTES) {
                            throw new IllegalArgumentException("File exceeds maximum allowed size of 10 MB");
                        }
                        out.write(buffer, 0, read);
                    }
                }

                if (copiedBytes <= 0) {
                    throw new IllegalArgumentException("Selected file is empty");
                }

                final File uploadFile = tempFile;
                MediaType textPlain = MediaType.parse("text/plain");
                RequestBody motherIdPart = RequestBody.create(textPlain, String.valueOf(motherId));
                RequestBody titlePart = RequestBody.create(textPlain, title);
                RequestBody descPart = RequestBody.create(textPlain, description);
                MediaType fileMediaType = MediaType.parse(selectedMimeType != null ? selectedMimeType : "application/octet-stream");
                RequestBody filePartBody = RequestBody.create(fileMediaType, uploadFile);
                MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", selectedFileName, filePartBody);

                runOnUiThread(() -> executeUpload(motherIdPart, titlePart, descPart, filePart, uploadFile));
            } catch (Exception e) {
                if (tempFile != null && tempFile.exists()) {
                    tempFile.delete();
                }
                runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(UploadMedicalReportActivity.this,
                            "Unable to prepare file: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void executeUpload(
            RequestBody motherIdPart,
            RequestBody titlePart,
            RequestBody descPart,
            MultipartBody.Part filePart,
            File tempFile) {

        RetrofitClient.getApiService()
                .uploadMedicalReport(motherIdPart, titlePart, descPart, filePart)
                .enqueue(new Callback<MedicalReport>() {
                    @Override
                    public void onResponse(Call<MedicalReport> call, Response<MedicalReport> response) {
                        if (tempFile != null && tempFile.exists()) {
                            tempFile.delete();
                        }
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(UploadMedicalReportActivity.this,
                                    "Medical report uploaded successfully!",
                                    Toast.LENGTH_LONG).show();
                            setResult(RESULT_OK);
                            finish();
                        } else {
                            String errMsg = extractErrorMessage(response);
                            Toast.makeText(UploadMedicalReportActivity.this,
                                    errMsg,
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<MedicalReport> call, Throwable t) {
                        if (tempFile != null && tempFile.exists()) {
                            tempFile.delete();
                        }
                        setLoading(false);
                        ConnectionErrorDialog.show(
                                UploadMedicalReportActivity.this,
                                t.getMessage(),
                                () -> validateAndUpload()
                        );
                    }
                });
    }

    private void setLoading(boolean loading) {
        isUploading = loading;
        progressUpload.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnUploadSubmit.setEnabled(!loading);
        btnUploadSubmit.setText(loading ? "Uploading..." : "Upload Medical Report");
        btnSelectFile.setEnabled(!loading);
    }

    private String queryFileName(Uri uri) {
        String name = "medical_report";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String val = cursor.getString(idx);
                    if (val != null && !val.trim().isEmpty()) {
                        name = val.trim();
                    }
                }
            }
        } catch (Exception ignored) {}
        return name;
    }

    private long queryFileSize(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (idx >= 0 && !cursor.isNull(idx)) {
                    return cursor.getLong(idx);
                }
            }
        } catch (Exception ignored) {}
        return -1;
    }

    private long measureStreamSize(Uri uri) {
        long total = 0;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return -1;
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > MAX_FILE_SIZE_BYTES + 1024) {
                    return total;
                }
            }
        } catch (Exception e) {
            return -1;
        }
        return total;
    }

    private String extractExtension(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) return "";
        return fileName.substring(dot + 1).toLowerCase(Locale.ROOT).trim();
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB", kb);
        double mb = kb / 1024.0;
        return String.format(Locale.getDefault(), "%.2f MB", mb);
    }

    private String extractErrorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String raw = response.errorBody().string();
                JSONObject json = new JSONObject(raw);
                if (json.has("message")) {
                    return json.getString("message");
                }
            }
        } catch (Exception ignored) {}
        return "Upload failed (HTTP " + response.code() + ")";
    }
}
