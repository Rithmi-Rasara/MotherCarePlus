package com.nibm.mothercare.midwife;

import com.nibm.mothercare.ConnectionErrorDialog;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MidwifeDeliveriesActivity extends AppCompatActivity {

    private ImageView btnBack;
    private AppCompatButton chipDelAll, chipDelApproaching, chipDelHighRisk;
    private ProgressBar progressDeliveries;
    private LinearLayout deliveriesContainer;

    private List<Map<String, Object>> allDeliveries = new ArrayList<>();
    private String activeFilter = "ALL";
    private int focusMotherId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_midwife_deliveries);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        focusMotherId = getIntent().getIntExtra("mother_id", -1);

        btnBack = findViewById(R.id.btnBack);
        chipDelAll = findViewById(R.id.chipDelAll);
        chipDelApproaching = findViewById(R.id.chipDelApproaching);
        chipDelHighRisk = findViewById(R.id.chipDelHighRisk);
        progressDeliveries = findViewById(R.id.progressDeliveries);
        deliveriesContainer = findViewById(R.id.deliveriesContainer);

        btnBack.setOnClickListener(v -> finish());
        chipDelAll.setOnClickListener(v -> setFilter("ALL"));
        chipDelApproaching.setOnClickListener(v -> setFilter("APPROACHING"));
        chipDelHighRisk.setOnClickListener(v -> setFilter("HIGH_RISK"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDeliveries();
    }

    private void setFilter(String filter) {
        activeFilter = filter;
        styleChip(chipDelAll, "ALL".equals(filter));
        styleChip(chipDelApproaching, "APPROACHING".equals(filter));
        styleChip(chipDelHighRisk, "HIGH_RISK".equals(filter));
        renderDeliveries();
    }

    private void styleChip(AppCompatButton btn, boolean selected) {
        btn.setBackgroundResource(selected ? R.drawable.btn_primary_purple : R.drawable.quick_action_background);
        btn.setTextColor(selected ? 0xFFFFFFFF : 0xFF3D3045);
    }

    // Load expected delivery dates from API
    private void loadDeliveries() {
        progressDeliveries.setVisibility(View.VISIBLE);
        deliveriesContainer.removeAllViews();

        RetrofitClient.getApiService().getMidwifeDeliveries().enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (isFinishing() || isDestroyed()) return;
                progressDeliveries.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    allDeliveries = response.body();
                    renderDeliveries();
                } else {
                    showEmpty("Unable to load expected deliveries (HTTP " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                progressDeliveries.setVisibility(View.GONE);
                showEmpty("Connection error.");
                ConnectionErrorDialog.show(MidwifeDeliveriesActivity.this, t.getMessage(), () -> loadDeliveries());
            }
        });
    }

    private void renderDeliveries() {
        deliveriesContainer.removeAllViews();
        List<Map<String, Object>> filtered = new ArrayList<>();

        for (Map<String, Object> d : allDeliveries) {
            int mId = intVal(d.get("mother_id"));
            if (focusMotherId > 0 && mId != focusMotherId && "ALL".equals(activeFilter)) {
                // Keep all deliveries visible
            }
            boolean approaching = Boolean.TRUE.equals(d.get("approaching_delivery"));
            String status = str(d.get("status"), "Active").toUpperCase(Locale.ROOT);

            if ("APPROACHING".equals(activeFilter) && !approaching) continue;
            if ("HIGH_RISK".equals(activeFilter) && !status.contains("HIGH")) continue;
            filtered.add(d);
        }

        if (filtered.isEmpty()) {
            showEmpty("No deliveries match this filter.");
            return;
        }

        for (Map<String, Object> d : filtered) {
            addDeliveryCard(d);
        }
    }

    private void addDeliveryCard(Map<String, Object> d) {
        int motherId = intVal(d.get("mother_id"));
        int pregnancyId = intVal(d.get("pregnancy_id"));
        String name = str(d.get("name"), "Mother");
        String dueDate = str(d.get("due_date"), "TBD");
        int week = intVal(d.get("current_week"));
        String status = str(d.get("status"), "Active");
        boolean approaching = Boolean.TRUE.equals(d.get("approaching_delivery"));
        Object daysObj = d.get("days_remaining");

        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 20);
        card.setLayoutParams(params);
        card.setRadius(20);
        card.setCardElevation(3);
        card.setCardBackgroundColor(approaching ? 0xFFFFF8F2 : 0xFFFFFFFF);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(28, 24, 28, 24);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView tvName = new TextView(this);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvName.setText(name);
        tvName.setTextColor(0xFF3D3045);
        tvName.setTextSize(16);
        tvName.setTypeface(null, Typeface.BOLD);
        top.addView(tvName);

        TextView badge = new TextView(this);
        if (approaching && !"Delivered".equalsIgnoreCase(status)) {
            if (daysObj instanceof Number) {
                long days = ((Number) daysObj).longValue();
                badge.setText(days < 0 ? ("Overdue " + Math.abs(days) + "d") : ("Due in " + days + "d"));
            } else {
                badge.setText("Approaching");
            }
            badge.setTextColor(0xFFFFFFFF);
            badge.setBackgroundResource(R.drawable.emergency_background);
        } else {
            badge.setText(status);
            badge.setTextColor(0xFF27AE60);
            badge.setBackgroundColor(0xFFE9F7EF);
        }
        badge.setTextSize(11);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(18, 6, 18, 6);
        top.addView(badge);
        box.addView(top);

        TextView tvInfo = new TextView(this);
        tvInfo.setText("Expected Delivery Date: " + dueDate + "\nCurrent Week: " + week + "  •  Status: " + status);
        tvInfo.setTextColor(0xFF5A4E63);
        tvInfo.setTextSize(13);
        tvInfo.setPadding(0, 8, 0, 0);
        box.addView(tvInfo);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, 14, 0, 0);

        AppCompatButton btnUpdate = new AppCompatButton(this);
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(0, 92, 1f);
        up.setMargins(0, 0, 8, 0);
        btnUpdate.setLayoutParams(up);
        btnUpdate.setText("Update Delivery");
        btnUpdate.setAllCaps(false);
        btnUpdate.setTextSize(12);
        btnUpdate.setTextColor(0xFFFFFFFF);
        btnUpdate.setBackgroundResource(R.drawable.btn_primary_purple);
        btnUpdate.setOnClickListener(v -> showUpdateDialog(pregnancyId, name, dueDate, status, week));
        actions.addView(btnUpdate);

        AppCompatButton btnInfo = new AppCompatButton(this);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, 92, 1f);
        ip.setMargins(8, 0, 0, 0);
        btnInfo.setLayoutParams(ip);
        btnInfo.setText("Pregnancy Info");
        btnInfo.setAllCaps(false);
        btnInfo.setTextSize(12);
        btnInfo.setTextColor(0xFF985AB5);
        btnInfo.setBackgroundResource(R.drawable.quick_action_background);
        btnInfo.setOnClickListener(v -> {
            Intent i = new Intent(this, MotherDetailActivity.class);
            i.putExtra("mother_id", motherId);
            startActivity(i);
        });
        actions.addView(btnInfo);

        box.addView(actions);
        card.addView(box);
        deliveriesContainer.addView(card);
    }

    // Dialog to update due date or status
    private void showUpdateDialog(int pregnancyId, String motherName, String currentDue, String currentStatus, int currentWeek) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText edtDue = MotherCareDialog.addLabeledInput(
                this, layout, "Expected Delivery Date (yyyy-MM-dd)", "Select due date",
                android.text.InputType.TYPE_NULL, false);
        edtDue.setText(currentDue);
        edtDue.setFocusable(false);
        edtDue.setClickable(true);
        edtDue.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (dp, y, m, d) -> {
                Calendar c = Calendar.getInstance();
                c.set(y, m, d);
                edtDue.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime()));
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        TextView lblStatus = new TextView(this);
        lblStatus.setText("Delivery / Pregnancy Status");
        lblStatus.setTextColor(0xFF756A7D);
        lblStatus.setTextSize(12);
        lblStatus.setTypeface(null, Typeface.BOLD);
        lblStatus.setPadding(0, MotherCareDialog.dp(this, 12), 0, MotherCareDialog.dp(this, 5));
        layout.addView(lblStatus);

        String[] statuses = {"Active", "High Risk", "Approaching Delivery", "Delivered"};
        Spinner spStatus = new Spinner(this);
        MotherCareDialog.styleSpinner(this, spStatus);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(adapter);
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equalsIgnoreCase(currentStatus)) {
                spStatus.setSelection(i);
                break;
            }
        }
        layout.addView(spStatus);

        MotherCareDialog.showForm(
                this,
                "🏥",
                "Update Delivery",
                motherName,
                layout,
                "Save",
                "Cancel",
                dialog -> {
                    dialog.dismiss();
                    Map<String, Object> body = new HashMap<>();
                    body.put("dueDate", edtDue.getText().toString().trim());
                    body.put("status", spStatus.getSelectedItem().toString());
                    if (currentWeek > 0) body.put("currentWeek", currentWeek);

                    RetrofitClient.getApiService().updateMidwifeDelivery(pregnancyId, body)
                            .enqueue(new Callback<Map<String, Object>>() {
                                @Override
                                public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                    if (isFinishing() || isDestroyed()) return;
                                    if (response.isSuccessful()) {
                                        Toast.makeText(MidwifeDeliveriesActivity.this,
                                                "Delivery record updated!", Toast.LENGTH_SHORT).show();
                                        loadDeliveries();
                                    } else {
                                        Toast.makeText(MidwifeDeliveriesActivity.this,
                                                "Update failed (HTTP " + response.code() + ")", Toast.LENGTH_LONG).show();
                                    }
                                }

                                @Override
                                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                    if (isFinishing() || isDestroyed()) return;
                                    Toast.makeText(MidwifeDeliveriesActivity.this,
                                            "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });
                }
        );
    }

    private void showEmpty(String msg) {
        deliveriesContainer.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 48, 24, 48);
        deliveriesContainer.addView(tv);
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
