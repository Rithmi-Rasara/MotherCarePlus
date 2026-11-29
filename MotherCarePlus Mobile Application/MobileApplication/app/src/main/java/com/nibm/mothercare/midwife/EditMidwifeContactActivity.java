package com.nibm.mothercare.midwife;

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

public class EditMidwifeContactActivity extends AppCompatActivity {

    private EditText editMidwifeName, editMidwifePhone,
            editMidwifeEmail, editMidwifeAddress,
            editMohDivision, editRegistrationNumber;

    private ImageView btnEditContactBack;
    private Button btnSaveMidwifeContact, btnCancelMidwifeContact;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_midwife_contact);

        preferences = getSharedPreferences(
                "midwife_profile", MODE_PRIVATE);

        initializeViews();
        loadProfile();

        btnEditContactBack.setOnClickListener(v -> finish());

        btnCancelMidwifeContact.setOnClickListener(v -> finish());

        btnSaveMidwifeContact.setOnClickListener(v -> saveProfile());
    }

    // Connect XML views
    private void initializeViews() {

        editMidwifeName = findViewById(R.id.editMidwifeName);
        editMidwifePhone = findViewById(R.id.editMidwifePhone);
        editMidwifeEmail = findViewById(R.id.editMidwifeEmail);
        editMidwifeAddress = findViewById(R.id.editMidwifeAddress);

        editMohDivision = findViewById(R.id.editMohDivision);

        editRegistrationNumber =
                findViewById(R.id.editRegistrationNumber);

        btnEditContactBack =
                findViewById(R.id.btnEditContactBack);

        btnSaveMidwifeContact =
                findViewById(R.id.btnSaveMidwifeContact);

        btnCancelMidwifeContact =
                findViewById(R.id.btnCancelMidwifeContact);
    }

    // Load current midwife details
    private void loadProfile() {

        editMidwifeName.setText(
                preferences.getString("name", ""));

        editMidwifePhone.setText(
                preferences.getString("phone", ""));

        editMidwifeEmail.setText(
                preferences.getString("email", ""));

        editMidwifeAddress.setText(
                preferences.getString("address", ""));

        editMohDivision.setText(
                preferences.getString("moh_division", ""));

        editRegistrationNumber.setText(
                preferences.getString("registration_number", ""));
    }

    // Save updated profile to backend
    private void saveProfile() {

        String name = editMidwifeName.getText().toString().trim();
        String phone = editMidwifePhone.getText().toString().trim();
        String email = editMidwifeEmail.getText().toString().trim();
        String address = editMidwifeAddress.getText().toString().trim();
        String division = editMohDivision.getText().toString().trim();

        String registration =
                editRegistrationNumber.getText().toString().trim();

        if (name.isEmpty()) {
            editMidwifeName.setError("Please enter your name");
            editMidwifeName.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            editMidwifePhone.setError("Please enter phone number");
            editMidwifePhone.requestFocus();
            return;
        }

        preferences.edit()
                .putString("name", name)
                .putString("phone", phone)
                .putString("email", email)
                .putString("address", address)
                .putString("moh_division", division)
                .putString("registration_number", registration)
                .apply();

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("phone", phone);
        body.put("area", !division.isEmpty() ? division : address);

        btnSaveMidwifeContact.setEnabled(false);
        RetrofitClient.getApiService().updateMidwifeProfile(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                btnSaveMidwifeContact.setEnabled(true);
                SessionManager.setName(name);
                Toast.makeText(EditMidwifeContactActivity.this,
                        "Contact information updated!", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                btnSaveMidwifeContact.setEnabled(true);
                Toast.makeText(EditMidwifeContactActivity.this,
                        "Saved locally; server sync failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
}