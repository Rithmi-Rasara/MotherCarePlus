package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditMotherProfileActivity extends AppCompatActivity {

    private EditText editMotherName, editMotherPhone,
            editMotherEmail, editMotherAddress,
            editEmergencyContactName, editEmergencyContactPhone;

    private Button btnSaveMotherProfile, btnCancelMotherProfile;

    private ImageView btnMotherProfileBack;

    private SharedPreferences preferences;
    private String userId;
    private int motherId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_mother_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        preferences = getSharedPreferences(
                "mothercare_mother_profile", MODE_PRIVATE);

        userId = getIntent().getStringExtra("userId");
        if (userId == null || userId.trim().isEmpty()) {
            int loggedUserId = SessionManager.getUserId();
            userId = loggedUserId > 0
                    ? String.valueOf(loggedUserId)
                    : preferences.getString("current_user_id", "default");
        }

        motherId = getIntent().getIntExtra("mother_id", SessionManager.getMotherId());
        if (motherId <= 0) {
            motherId = preferences.getInt("mother_id", -1);
        }

        initializeViews();
        loadProfile();

        btnMotherProfileBack.setOnClickListener(v -> finish());

        btnCancelMotherProfile.setOnClickListener(v -> finish());

        btnSaveMotherProfile.setOnClickListener(v -> saveProfile());
    }

    private void initializeViews() {

        btnMotherProfileBack =
                findViewById(R.id.btnMotherProfileBack);

        editMotherName = findViewById(R.id.editMotherName);
        editMotherPhone = findViewById(R.id.editMotherPhone);
        editMotherEmail = findViewById(R.id.editMotherEmail);
        editMotherAddress = findViewById(R.id.editMotherAddress);

        editEmergencyContactName =
                findViewById(R.id.editEmergencyContactName);

        editEmergencyContactPhone =
                findViewById(R.id.editEmergencyContactPhone);

        btnSaveMotherProfile =
                findViewById(R.id.btnSaveMotherProfile);

        btnCancelMotherProfile =
                findViewById(R.id.btnCancelMotherProfile);
    }

    private void loadProfile() {

        editMotherName.setText(getValue("name"));
        editMotherPhone.setText(getValue("phone"));
        editMotherEmail.setText(getValue("email"));
        editMotherAddress.setText(getValue("address"));

        editEmergencyContactName.setText(
                getValue("emergency_name"));

        editEmergencyContactPhone.setText(
                getValue("emergency_phone"));
    }

    private String getValue(String field) {

        return preferences.getString(
                "mother_" + userId + "_" + field,
                ""
        );
    }

    private void saveProfile() {

        String name = editMotherName.getText().toString().trim();
        String phone = editMotherPhone.getText().toString().trim();
        String email = editMotherEmail.getText().toString().trim();
        String address = editMotherAddress.getText().toString().trim();

        String emergencyName =
                editEmergencyContactName.getText().toString().trim();

        String emergencyPhone =
                editEmergencyContactPhone.getText().toString().trim();

        if (name.isEmpty()) {
            editMotherName.setError("Please enter your name");
            editMotherName.requestFocus();
            return;
        }

        if (emergencyPhone.isEmpty()) {
            editEmergencyContactPhone.setError(
                    "Please enter emergency contact number");
            editEmergencyContactPhone.requestFocus();
            return;
        }

        preferences.edit()
                .putString("mother_" + userId + "_name", name)
                .putString("mother_" + userId + "_phone", phone)
                .putString("mother_" + userId + "_email", email)
                .putString("mother_" + userId + "_address", address)
                .putString("mother_" + userId + "_emergency_name", emergencyName)
                .putString("mother_" + userId + "_emergency_phone", emergencyPhone)
                .putBoolean("mother_" + userId + "_pending_sync", true)
                .apply();

        SessionManager.setName(name);

        if (motherId <= 0) {
            Toast.makeText(
                    this,
                    "Contact information updated!",
                    Toast.LENGTH_SHORT
            ).show();
            finish();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("phone", phone);
        body.put("address", address);

        btnSaveMotherProfile.setEnabled(false);
        RetrofitClient.getApiService().updateMotherProfile(motherId, body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                btnSaveMotherProfile.setEnabled(true);
                if (response.isSuccessful()) {
                    preferences.edit()
                            .putBoolean("mother_" + userId + "_pending_sync", false)
                            .apply();
                }
                Toast.makeText(EditMotherProfileActivity.this,
                        "Contact information updated!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                btnSaveMotherProfile.setEnabled(true);
                Toast.makeText(EditMotherProfileActivity.this,
                        "Saved locally; server sync failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}
