package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.ApiService;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DeliveryInfoActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ProgressBar progressDeliveryInfo;
    private TextView tvDeliveryDate;
    private TextView tvDeliveryStatus;

    private int motherId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_delivery_info);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initializeViews();
        setupListeners();

        // Get mother ID from Dashboard
        motherId = getIntent().getIntExtra("mother_id", -1);

        if (motherId > 0) {
            loadDeliveryInfo();
        } else {
            tvDeliveryDate.setText("Delivery Date: Not available");
            tvDeliveryStatus.setText("Mother information not found");
        }
    }

    private void initializeViews() {

        btnBack = findViewById(R.id.btnBack);
        progressDeliveryInfo = findViewById(R.id.progressDeliveryInfo);
        tvDeliveryDate = findViewById(R.id.tvDeliveryDate);
        tvDeliveryStatus = findViewById(R.id.tvDeliveryStatus);

    }

    private void setupListeners() {

        btnBack.setOnClickListener(v -> finish());

    }

    private void loadDeliveryInfo() {

        progressDeliveryInfo.setVisibility(View.VISIBLE);

        tvDeliveryDate.setText("Loading delivery date...");
        tvDeliveryStatus.setText("Loading status...");

        ApiService apiService =
                RetrofitClient.getApiService();

        apiService.getDeliveryInfo(motherId)
                .enqueue(new Callback<DeliveryInfo>() {

                    @Override
                    public void onResponse(
                            Call<DeliveryInfo> call,
                            Response<DeliveryInfo> response) {

                        progressDeliveryInfo.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {

                            DeliveryInfo deliveryInfo = response.body();

                            String deliveryDate =
                                    deliveryInfo.getExpectedDeliveryDate();

                            String status =
                                    deliveryInfo.getStatus();

                            if (deliveryDate != null &&
                                    !deliveryDate.trim().isEmpty()) {

                                tvDeliveryDate.setText(
                                        "Delivery Date: " + deliveryDate
                                );

                            } else {

                                tvDeliveryDate.setText(
                                        "Delivery Date: Not available"
                                );

                            }

                            if (status != null &&
                                    !status.trim().isEmpty()) {

                                tvDeliveryStatus.setText(
                                        "Status: " + status
                                );

                            } else {

                                tvDeliveryStatus.setText(
                                        "Status: Not available"
                                );

                            }

                        } else {

                            tvDeliveryDate.setText(
                                    "Delivery Date: Not available"
                            );

                            tvDeliveryStatus.setText(
                                    "Unable to load delivery information"
                            );

                            Toast.makeText(
                                    DeliveryInfoActivity.this,
                                    "Failed to load delivery information",
                                    Toast.LENGTH_SHORT
                            ).show();

                        }
                    }

                    @Override
                    public void onFailure(
                            Call<DeliveryInfo> call,
                            Throwable t) {

                        progressDeliveryInfo.setVisibility(View.GONE);

                        tvDeliveryDate.setText(
                                "Delivery Date: Not available"
                        );

                        tvDeliveryStatus.setText(
                                "Connection error"
                        );

                        Toast.makeText(
                                DeliveryInfoActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                    }
                });
    }
}