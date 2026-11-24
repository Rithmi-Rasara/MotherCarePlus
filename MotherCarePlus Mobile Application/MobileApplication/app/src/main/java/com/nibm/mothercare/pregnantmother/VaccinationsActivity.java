package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VaccinationsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private LinearLayout vaccineContainer;

    private int motherId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vaccinations);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Connect XML views
        btnBack = findViewById(R.id.btnBack);
        vaccineContainer = findViewById(R.id.vaccineContainer);

        // Get Mother ID
        motherId = getIntent().getIntExtra("mother_id", 0);

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Check Mother ID
        if (motherId <= 0) {
            showMessage("Mother ID not found. Please login again.");
            return;
        }

        // Load vaccination records
        loadVaccinations();
    }

    // LOAD VACCINATION RECORDS FROM BACKEND
    private void loadVaccinations() {

        vaccineContainer.removeAllViews();

        showMessage("Loading vaccinations...");

        RetrofitClient.getApiService()
                .getVaccinations(motherId)
                .enqueue(new Callback<List<Vaccination>>() {

                    @Override
                    public void onResponse(
                            Call<List<Vaccination>> call,
                            Response<List<Vaccination>> response) {

                        vaccineContainer.removeAllViews();

                        if (response.isSuccessful() && response.body() != null) {

                            List<Vaccination> vaccinations = response.body();

                            if (vaccinations.isEmpty()) {
                                showMessage("No vaccination records available.");
                                return;
                            }

                            for (Vaccination vaccination : vaccinations) {
                                addVaccineCard(vaccination);
                                ReminderScheduler.scheduleVaccinationReminder(
                                        VaccinationsActivity.this,
                                        motherId,
                                        vaccination
                                );
                            }

                        } else {
                            showMessage("Unable to load vaccination records.");
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Vaccination>> call,
                            Throwable t) {

                        vaccineContainer.removeAllViews();

                        showMessage("Connection failed. Please try again.");
                    }
                });
    }

    // SHOW LOADING / EMPTY / ERROR MESSAGE
    private void showMessage(String message) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextSize(14);
        textView.setTextColor(0xFF6E5F73);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(20, 40, 20, 40);

        vaccineContainer.addView(textView);
    }

    // DISPLAY VACCINATION CARD
    private void addVaccineCard(Vaccination v) {

        CardView card = new CardView(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, 24);

        card.setLayoutParams(params);
        card.setCardElevation(4);
        card.setRadius(24);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 28, 32, 28);

        // HEADER
        LinearLayout header = new LinearLayout(this);

        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtName = new TextView(this);

        txtName.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f
                )
        );

        String vaccineName = v.getVaccineName();

        if (vaccineName == null || vaccineName.isEmpty()) {
            vaccineName = "Vaccination";
        }

        txtName.setText(vaccineName);
        txtName.setTextColor(0xFF3D3045);
        txtName.setTextSize(15);
        txtName.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        header.addView(txtName);

        // STATUS
        TextView txtStatus = new TextView(this);

        String status = v.getStatus();

        if (status == null || status.isEmpty()) {
            status = "SCHEDULED";
        }

        txtStatus.setText(" " + status + " ");
        txtStatus.setTextSize(11);
        txtStatus.setTypeface(
                null,
                android.graphics.Typeface.BOLD
        );

        if (status.equalsIgnoreCase("COMPLETED")) {
            txtStatus.setTextColor(0xFF27AE60);
        } else {
            txtStatus.setTextColor(0xFF985AB5);
        }

        txtStatus.setBackgroundResource(
                R.drawable.quick_action_background
        );

        header.addView(txtStatus);

        layout.addView(header);

        // VACCINATION DATE
        TextView txtDate = new TextView(this);

        String vaccinationDate = v.getVaccinationDate();

        if (vaccinationDate == null || vaccinationDate.isEmpty()) {
            vaccinationDate = "Not yet administered";
        }

        txtDate.setText("Vaccination Date: " + vaccinationDate);
        txtDate.setTextColor(0xFF756A7D);
        txtDate.setTextSize(13);
        txtDate.setPadding(0, 12, 0, 0);

        layout.addView(txtDate);

        // NEXT VACCINATION DATE
        String nextDate = v.getNextDate();

        if (nextDate != null && !nextDate.isEmpty()) {

            TextView txtNext = new TextView(this);

            txtNext.setText("Next Vaccination Due: " + nextDate);
            txtNext.setTextColor(0xFF985AB5);
            txtNext.setTextSize(13);
            txtNext.setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
            );

            txtNext.setPadding(0, 8, 0, 0);

            layout.addView(txtNext);
        }

        card.addView(layout);

        vaccineContainer.addView(card);
    }
}