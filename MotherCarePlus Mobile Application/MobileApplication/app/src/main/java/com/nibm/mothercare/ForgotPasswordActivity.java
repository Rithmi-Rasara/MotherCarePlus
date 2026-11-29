package com.nibm.mothercare;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView txtBackToLogin;
    private TextView txtCodeNotice;

    private TextInputEditText edtResetEmail;
    private TextInputEditText edtResetPhone;
    private MaterialButton btnRequestCode;

    private LinearLayout layoutResetStep2;
    private TextInputEditText edtOtpCode;
    private TextInputEditText edtNewPassword;
    private TextInputEditText edtConfirmPassword;
    private MaterialButton btnResetPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBack = findViewById(R.id.btnBack);
        txtBackToLogin = findViewById(R.id.txtBackToLogin);
        txtCodeNotice = findViewById(R.id.txtCodeNotice);

        edtResetEmail = findViewById(R.id.edtResetEmail);
        edtResetPhone = findViewById(R.id.edtResetPhone);
        btnRequestCode = findViewById(R.id.btnRequestCode);

        layoutResetStep2 = findViewById(R.id.layoutResetStep2);
        edtOtpCode = findViewById(R.id.edtOtpCode);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        String prefillEmail = getIntent().getStringExtra("email");
        if (prefillEmail != null && !prefillEmail.trim().isEmpty()) {
            edtResetEmail.setText(prefillEmail.trim());
        }

        btnBack.setOnClickListener(v -> finish());
        txtBackToLogin.setOnClickListener(v -> finish());
        btnRequestCode.setOnClickListener(v -> requestResetCode());
        btnResetPassword.setOnClickListener(v -> submitPasswordReset());
    }

    private void requestResetCode() {
        String email = getText(edtResetEmail);
        String phone = getText(edtResetPhone);

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtResetEmail.setError("Enter a valid email address");
            edtResetEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            edtResetPhone.setError("Enter your registered phone number");
            edtResetPhone.requestFocus();
            return;
        }

        btnRequestCode.setEnabled(false);
        btnRequestCode.setText("Verifying...");

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("phone", phone);

        RetrofitClient.getApiService()
                .forgotPassword(body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        btnRequestCode.setEnabled(true);
                        btnRequestCode.setText("Resend Verification Code");

                        if (response.isSuccessful() && response.body() != null) {
                            Map<String, Object> res = response.body();
                            Object codeObj = res.get("verificationCode");
                            String code = codeObj != null ? String.valueOf(codeObj).trim() : "";

                            layoutResetStep2.setVisibility(View.VISIBLE);
                            if (!code.isEmpty() && !"null".equalsIgnoreCase(code)) {
                                txtCodeNotice.setText("Verification code generated (expires in 15 min): " + code
                                        + "\nEnter this 6-digit code below and set your new password.");
                                edtOtpCode.setText(code);
                                edtNewPassword.requestFocus();
                            } else {
                                txtCodeNotice.setText("Verification code generated. Enter your 6-digit code below within 15 minutes.");
                                edtOtpCode.requestFocus();
                            }
                            Toast.makeText(ForgotPasswordActivity.this,
                                    "Account verified! Enter your new password.",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(ForgotPasswordActivity.this,
                                    extractErrorMessage(response, "Could not verify account details."),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        btnRequestCode.setEnabled(true);
                        btnRequestCode.setText("Get Verification Code");
                        ConnectionErrorDialog.show(
                                ForgotPasswordActivity.this,
                                t.getMessage(),
                                () -> requestResetCode()
                        );
                    }
                });
    }

    private void submitPasswordReset() {
        String email = getText(edtResetEmail);
        String otp = getText(edtOtpCode);
        String newPassword = edtNewPassword.getText() == null ? "" : edtNewPassword.getText().toString();
        String confirmPassword = edtConfirmPassword.getText() == null ? "" : edtConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtResetEmail.setError("Enter a valid email address");
            edtResetEmail.requestFocus();
            return;
        }
        if (otp.length() != 6) {
            edtOtpCode.setError("Enter the 6-digit verification code");
            edtOtpCode.requestFocus();
            return;
        }
        if (newPassword.length() < 6) {
            edtNewPassword.setError("Password must be at least 6 characters");
            edtNewPassword.requestFocus();
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            edtConfirmPassword.setError("Passwords do not match");
            edtConfirmPassword.requestFocus();
            return;
        }

        btnResetPassword.setEnabled(false);
        btnResetPassword.setText("Updating Password...");

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("otp", otp);
        body.put("newPassword", newPassword);

        RetrofitClient.getApiService()
                .resetPassword(body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        btnResetPassword.setEnabled(true);
                        btnResetPassword.setText("Reset Password");

                        if (response.isSuccessful()) {
                            Toast.makeText(ForgotPasswordActivity.this,
                                    "Password updated! Please sign in with your new password.",
                                    Toast.LENGTH_LONG).show();
                            Intent resultIntent = new Intent();
                            resultIntent.putExtra("reset_email", email);
                            setResult(RESULT_OK, resultIntent);
                            finish();
                        } else {
                            Toast.makeText(ForgotPasswordActivity.this,
                                    extractErrorMessage(response, "Unable to reset password."),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        btnResetPassword.setEnabled(true);
                        btnResetPassword.setText("Reset Password");
                        ConnectionErrorDialog.show(
                                ForgotPasswordActivity.this,
                                t.getMessage(),
                                () -> submitPasswordReset()
                        );
                    }
                });
    }

    private String getText(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private String extractErrorMessage(Response<?> response, String fallback) {
        try {
            if (response.errorBody() != null) {
                JSONObject json = new JSONObject(response.errorBody().string());
                if (json.has("errors") && json.optJSONObject("errors") != null) {
                    JSONObject errs = json.getJSONObject("errors");
                    if (errs.keys().hasNext()) {
                        String key = errs.keys().next();
                        return errs.getString(key);
                    }
                }
                if (json.has("message") && !json.optString("message").isEmpty()) {
                    return json.getString("message");
                }
            }
        } catch (Exception ignored) {}
        return fallback + " (HTTP " + response.code() + ")";
    }
}
