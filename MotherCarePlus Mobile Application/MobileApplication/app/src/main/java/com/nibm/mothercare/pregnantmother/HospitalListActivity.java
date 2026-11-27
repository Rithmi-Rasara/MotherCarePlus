package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class HospitalListActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Button btnFindHospitals;
    private Button btnEmergency;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_hospital_list);

        btnBack = findViewById(R.id.btnBack);
        btnFindHospitals = findViewById(R.id.btnFindHospitals);
        btnEmergency = findViewById(R.id.btnEmergency);

        btnBack.setOnClickListener(v -> finish());

        btnFindHospitals.setOnClickListener(v ->
                openGoogleMaps("hospitals near me")
        );

        btnEmergency.setOnClickListener(v ->
                openGoogleMaps("emergency hospitals near me")
        );
    }

    private void openGoogleMaps(String searchQuery) {

        Uri uri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query="
                        + Uri.encode(searchQuery)
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(
                    this,
                    "Unable to open Google Maps",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}