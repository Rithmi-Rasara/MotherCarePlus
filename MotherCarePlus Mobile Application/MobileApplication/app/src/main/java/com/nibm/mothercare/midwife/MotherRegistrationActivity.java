package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;
import android.widget.ImageView;

import org.json.JSONObject;
import java.util.Iterator;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MotherRegistrationActivity extends AppCompatActivity {

    private TextInputEditText edtName;
    private TextInputEditText edtEmail;
    private TextInputEditText edtPassword;
    private TextInputEditText edtPhone;
    private TextInputEditText edtAddress;
    private TextInputEditText edtDateOfBirth;

    private TextInputLayout layoutDateOfBirth;
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String role = SessionManager.getRole();
        String token = SessionManager.getToken();
        boolean isAuthorized = token != null && !token.trim().isEmpty()
                && role != null && (role.equalsIgnoreCase("MIDWIFE") || role.equalsIgnoreCase("ADMIN"));
        if (!isAuthorized) {
            Toast.makeText(
                    this,
                    "Self-signup is not allowed. A Midwife or Admin must register a mother account.",
                    Toast.LENGTH_LONG
            ).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_mother_registration);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        edtName = findViewById(R.id.edtMotherName);
        edtEmail = findViewById(R.id.edtMotherEmail);
        edtPassword = findViewById(R.id.edtMotherPassword);
        edtPhone = findViewById(R.id.edtMotherPhone);
        edtAddress = findViewById(R.id.edtMotherAddress);
        edtDateOfBirth = findViewById(R.id.edtMotherDateOfBirth);

        layoutDateOfBirth =
                findViewById(R.id.layoutMotherDateOfBirth);

        btnRegister = findViewById(R.id.btnRegisterMother);

        ImageView btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        edtDateOfBirth.setOnClickListener(
                v -> openDatePicker()
        );

        if (layoutDateOfBirth != null) {
            layoutDateOfBirth.setEndIconOnClickListener(
                    v -> openDatePicker()
            );
        }

        btnRegister.setOnClickListener(
                v -> registerMother()
        );
    }

    // Date picker for mother DOB
    private void openDatePicker() {

        Calendar cal = Calendar.getInstance();

        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        int day = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                R.style.DatePickerTheme,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    String date = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    edtDateOfBirth.setText(date);
                },
                year,
                month,
                day
        );

        // Mother must be at least 15 years old
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, -15);

        dialog.getDatePicker().setMaxDate(
                maxDate.getTimeInMillis()
        );

        dialog.show();
    }

    // Validate inputs and register mother
    private void registerMother() {

        String name = getText(edtName);
        String email = getText(edtEmail);
        String password = getText(edtPassword);
        String phone = getText(edtPhone);
        String address = getText(edtAddress);
        String dateOfBirth = getText(edtDateOfBirth);

        if (TextUtils.isEmpty(name)) {
            edtName.setError("Please enter mother's name");
            edtName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Please enter a valid email address");
            edtEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            edtPassword.setError("Please enter password");
            edtPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            edtPassword.setError(
                    "Password must contain at least 6 characters"
            );
            edtPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.replaceAll("[^0-9]", "").length() < 9) {
            edtPhone.setError("Please enter a valid phone number");
            edtPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(address)) {
            edtAddress.setError("Please enter mother's address");
            edtAddress.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dateOfBirth)) {
            edtDateOfBirth.setError(
                    "Please select date of birth"
            );
            openDatePicker();
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Registering...");

        MotherRegistrationRequest request =
                new MotherRegistrationRequest(
                        name,
                        email,
                        password,
                        phone,
                        address,
                        dateOfBirth
                );

        Call<Map<String, Object>> call =
                RetrofitClient.getApiService()
                        .registerMother(request);

        call.enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(
                    Call<Map<String, Object>> call,
                    Response<Map<String, Object>> response) {

                btnRegister.setEnabled(true);
                btnRegister.setText("Register Mother  →");

                if (response.isSuccessful()
                        && response.body() != null) {

                    Map<String, Object> result = response.body();

                    Object successValue = result.get("success");

                    boolean success = Boolean.TRUE.equals(successValue)
                            || result.get("motherId") != null;

                    String message = result.get("message") != null
                            ? result.get("message").toString()
                            : "Mother registered successfully";

                    if (success) {

                        Toast.makeText(
                                MotherRegistrationActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                MotherRegistrationActivity.this,
                                message,
                                Toast.LENGTH_LONG
                        ).show();
                    }

                } else {

                    String message = parseErrorMessage(response);

                    Toast.makeText(
                            MotherRegistrationActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();
                }
            }

            @Override
            public void onFailure(
                    Call<Map<String, Object>> call,
                    Throwable t) {

                btnRegister.setEnabled(true);
                btnRegister.setText("Register Mother  →");

                ConnectionErrorDialog.show(
                        MotherRegistrationActivity.this,
                        t.getMessage(),
                        () -> registerMother()
                );
            }
        });
    }

    private String parseErrorMessage(Response<?> response) {
        String fallback = "Registration failed. HTTP " + response.code();
        try {
            if (response.errorBody() == null) {
                return fallback;
            }
            String raw = response.errorBody().string();
            if (raw == null || raw.trim().isEmpty()) {
                return fallback;
            }
            String trimmed = raw.trim();
            if (trimmed.startsWith("{")) {
                JSONObject json = new JSONObject(trimmed);
                JSONObject errors = json.optJSONObject("errors");
                if (errors != null) {
                    Iterator<String> keys = errors.keys();
                    if (keys.hasNext()) {
                        return errors.optString(keys.next(), fallback);
                    }
                }
                if (json.has("message") && !json.optString("message").isEmpty()) {
                    return json.optString("message");
                }
            }
            return trimmed;
        } catch (Exception e) {
            return fallback;
        }
    }

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString().trim();
    }
}
