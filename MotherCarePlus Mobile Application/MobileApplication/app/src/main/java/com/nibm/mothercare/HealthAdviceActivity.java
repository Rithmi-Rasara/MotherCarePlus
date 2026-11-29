package com.nibm.mothercare;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthAdviceActivity extends AppCompatActivity {

    private static final String[] CATEGORIES = {
            "Pregnancy Care",
            "Nutrition",
            "Exercise",
            "General Maternal Health"
    };

    private ImageView btnBack;
    private CardView cardCreateAdvice;
    private Spinner spinnerAdviceMother, spinnerAdviceCategory;
    private EditText edtAdviceTitle, edtAdviceDescription;
    private AppCompatButton btnPublishAdvice;
    private RecyclerView rvAdvice;
    private ProgressBar progress;
    private TextView txtAdviceEmpty;
    private HealthAdviceAdapter adapter;

    private final List<Map<String, Object>> motherList = new ArrayList<>();
    private final List<String> motherOptions = new ArrayList<>();
    private boolean isMidwife;
    private int preselectedMotherId = -1;
    private int motherId = -1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_advice);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        btnBack = findViewById(R.id.btnBack);
        cardCreateAdvice = findViewById(R.id.cardCreateAdvice);
        spinnerAdviceMother = findViewById(R.id.spinnerAdviceMother);
        spinnerAdviceCategory = findViewById(R.id.spinnerAdviceCategory);
        edtAdviceTitle = findViewById(R.id.edtAdviceTitle);
        edtAdviceDescription = findViewById(R.id.edtAdviceDescription);
        btnPublishAdvice = findViewById(R.id.btnPublishAdvice);
        rvAdvice = findViewById(R.id.rvHealthAdvice);
        progress = findViewById(R.id.progressHealthAdvice);
        txtAdviceEmpty = findViewById(R.id.txtAdviceEmpty);

        btnBack.setOnClickListener(v -> finish());

        rvAdvice.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HealthAdviceAdapter();
        rvAdvice.setAdapter(adapter);

        String role = getIntent().getStringExtra("role");
        if (role == null || role.isEmpty()) {
            role = SessionManager.getRole();
        }
        isMidwife = "MIDWIFE".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
        preselectedMotherId = getIntent().getIntExtra("mother_id", -1);
        motherId = getIntent().getIntExtra("mother_id", SessionManager.getMotherId());

        if (isMidwife) {
            cardCreateAdvice.setVisibility(View.VISIBLE);
            setupCategorySpinner();
            loadAssignedMothers();
            btnPublishAdvice.setOnClickListener(v -> publishAdvice());
        } else {
            cardCreateAdvice.setVisibility(View.GONE);
        }

        loadAdvice();
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, CATEGORIES);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAdviceCategory.setAdapter(catAdapter);
    }

    private void loadAssignedMothers() {
        motherOptions.clear();
        motherOptions.add("All Assigned Mothers");
        RetrofitClient.getApiService().getAssignedPatients(SessionManager.getUserId())
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        motherList.clear();
                        motherOptions.clear();
                        motherOptions.add("All Assigned Mothers");
                        int selectedIdx = 0;

                        if (response.isSuccessful() && response.body() != null) {
                            motherList.addAll(response.body());
                            for (int i = 0; i < motherList.size(); i++) {
                                Map<String, Object> m = motherList.get(i);
                                int mId = intVal(m.get("mother_id"));
                                String name = m.get("name") != null ? String.valueOf(m.get("name")) : "Mother";
                                motherOptions.add(name);
                                if (preselectedMotherId > 0 && mId == preselectedMotherId) {
                                    selectedIdx = i + 1;
                                }
                            }
                        }

                        ArrayAdapter<String> mAdapter = new ArrayAdapter<>(
                                HealthAdviceActivity.this,
                                android.R.layout.simple_spinner_item,
                                motherOptions);
                        mAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerAdviceMother.setAdapter(mAdapter);
                        spinnerAdviceMother.setSelection(selectedIdx);
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {}
                });
    }

    private void publishAdvice() {
        String title = edtAdviceTitle.getText().toString().trim();
        String desc = edtAdviceDescription.getText().toString().trim();

        if (title.isEmpty()) {
            edtAdviceTitle.setError("Enter advice title");
            edtAdviceTitle.requestFocus();
            return;
        }
        if (desc.isEmpty()) {
            edtAdviceDescription.setError("Enter healthcare advice details");
            edtAdviceDescription.requestFocus();
            return;
        }

        Map<String, Object> body = new HashMap<>();
        int pos = spinnerAdviceMother.getSelectedItemPosition();
        if (pos > 0 && (pos - 1) < motherList.size()) {
            body.put("motherId", intVal(motherList.get(pos - 1).get("mother_id")));
        }
        body.put("category", spinnerAdviceCategory.getSelectedItem() != null
                ? spinnerAdviceCategory.getSelectedItem().toString() : "Pregnancy Care");
        body.put("title", title);
        body.put("description", desc);

        btnPublishAdvice.setEnabled(false);
        btnPublishAdvice.setText("Saving...");

        RetrofitClient.getApiService().createMidwifeHealthAdvice(body)
                .enqueue(new Callback<HealthAdvice>() {
                    @Override
                    public void onResponse(Call<HealthAdvice> call, Response<HealthAdvice> response) {
                        if (isFinishing() || isDestroyed()) return;
                        btnPublishAdvice.setEnabled(true);
                        btnPublishAdvice.setText("Save & Send Advice");

                        if (response.isSuccessful()) {
                            Toast.makeText(HealthAdviceActivity.this,
                                    "Healthcare advice saved and shared with mother!", Toast.LENGTH_LONG).show();
                            edtAdviceTitle.setText("");
                            edtAdviceDescription.setText("");
                            loadAdvice();
                        } else {
                            Toast.makeText(HealthAdviceActivity.this,
                                    "Failed to save advice (HTTP " + response.code() + ")", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<HealthAdvice> call, Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        btnPublishAdvice.setEnabled(true);
                        btnPublishAdvice.setText("Save & Send Advice");
                        ConnectionErrorDialog.show(HealthAdviceActivity.this, t.getMessage(), () -> publishAdvice());
                    }
                });
    }

    private void loadAdvice() {
        progress.setVisibility(View.VISIBLE);
        txtAdviceEmpty.setVisibility(View.GONE);

        Call<List<HealthAdvice>> call;
        if (isMidwife) {
            call = preselectedMotherId > 0
                    ? RetrofitClient.getApiService().getMidwifeHealthAdvice(preselectedMotherId)
                    : RetrofitClient.getApiService().getHealthAdvice();
        } else {
            call = RetrofitClient.getApiService().getMotherHealthAdvice(motherId);
        }

        call.enqueue(new Callback<List<HealthAdvice>>() {
            @Override
            public void onResponse(Call<List<HealthAdvice>> call, Response<List<HealthAdvice>> resp) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);

                if (resp.isSuccessful() && resp.body() != null) {
                    List<HealthAdvice> list = resp.body();
                    adapter.setData(list);
                    txtAdviceEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    txtAdviceEmpty.setVisibility(View.VISIBLE);
                    txtAdviceEmpty.setText("Unable to load advice (HTTP " + resp.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<HealthAdvice>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                txtAdviceEmpty.setVisibility(View.VISIBLE);
                txtAdviceEmpty.setText("Connection error loading advice.");
            }
        });
    }

    private int intVal(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        try { return o != null ? Integer.parseInt(String.valueOf(o)) : -1; } catch (Exception e) { return -1; }
    }
}
