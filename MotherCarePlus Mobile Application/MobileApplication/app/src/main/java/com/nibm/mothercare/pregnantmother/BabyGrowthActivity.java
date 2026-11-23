package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BabyGrowthActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ImageView btnAddGrowth;
    private LinearLayout growthContainer;
    private TextView txtHeroWeek;
    private TextView txtHeroNote;
    private TextView txtHeroWeight;
    private TextView txtHeroLength;
    private int pregnancyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_baby_growth);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        pregnancyId = getIntent().getIntExtra("pregnancy_id", -1);
        btnBack = findViewById(R.id.btnBack);
        btnAddGrowth = findViewById(R.id.btnAddGrowth);
        growthContainer = findViewById(R.id.growthContainer);
        txtHeroWeek = findViewById(R.id.txtGrowthHeroWeek);
        txtHeroNote = findViewById(R.id.txtGrowthHeroNote);
        txtHeroWeight = findViewById(R.id.txtGrowthHeroWeight);
        txtHeroLength = findViewById(R.id.txtGrowthHeroLength);

        btnBack.setOnClickListener(v -> finish());
        if (btnAddGrowth != null) {
            btnAddGrowth.setOnClickListener(v -> showAddGrowthDialog());
        }

        if (pregnancyId <= 0) {
            updateHeroSummary(null);
            showStatusMessage("Pregnancy record not found. Unable to load baby growth data.");
            return;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pregnancyId > 0) {
            loadBabyGrowth();
        }
    }

    private void showAddGrowthDialog() {
        if (pregnancyId <= 0) {
            Toast.makeText(this, "Pregnancy record not found.", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        final android.widget.EditText edtWeek = MotherCareDialog.addLabeledInput(
                this, layout, "Gestation Week", "Pregnancy Week (1 - 42)",
                android.text.InputType.TYPE_CLASS_NUMBER, false);

        final android.widget.EditText edtWeight = MotherCareDialog.addLabeledInput(
                this, layout, "Baby Weight (g)", "Baby Weight in g (e.g. 600)",
                android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL, true);

        final android.widget.EditText edtLength = MotherCareDialog.addLabeledInput(
                this, layout, "Baby Length (cm)", "Baby Length in cm (e.g. 30.0)",
                android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL, true);

        final android.widget.EditText edtNotes = MotherCareDialog.addLabeledInput(
                this, layout, "Development Notes", "Optional ultrasound or growth notes",
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, true);

        MotherCareDialog.showForm(
                this,
                "👶",
                "Add Baby Growth Milestone",
                "Log fetal weight and length",
                layout,
                "Save",
                "Cancel",
                dialog -> {
                    String weekStr = edtWeek.getText().toString().trim();
                    String weightStr = edtWeight.getText().toString().trim();
                    String lengthStr = edtLength.getText().toString().trim();
                    String notes = edtNotes.getText().toString().trim();

                    if (weekStr.isEmpty() || weightStr.isEmpty() || lengthStr.isEmpty()) {
                        Toast.makeText(this, "Please enter week, weight, and length.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int week;
                    double weight;
                    double length;
                    try {
                        week = Integer.parseInt(weekStr);
                        weight = Double.parseDouble(weightStr);
                        length = Double.parseDouble(lengthStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Please enter valid numeric values.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (week < 1 || week > 42 || weight <= 0 || length <= 0) {
                        Toast.makeText(this, "Week must be 1-42 and measurements must be positive.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    dialog.dismiss();

                    java.util.Map<String, Object> body = new java.util.HashMap<>();
                    body.put("week", week);
                    body.put("weight", weight);
                    body.put("length", length);
                    body.put("notes", notes);

                    RetrofitClient.getApiService().addBabyGrowth(pregnancyId, body).enqueue(new Callback<okhttp3.ResponseBody>() {
                        @Override
                        public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(BabyGrowthActivity.this, "Milestone saved.", Toast.LENGTH_SHORT).show();
                                loadBabyGrowth();
                            } else {
                                Toast.makeText(BabyGrowthActivity.this, "Unable to save milestone (HTTP " + response.code() + ").", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                            Toast.makeText(BabyGrowthActivity.this, "Connection error: Milestone not saved.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
        );
    }

    private void loadBabyGrowth() {
        growthContainer.removeAllViews();
        showStatusMessage("Loading baby growth records...");
        RetrofitClient.getApiService().getBabyGrowth(pregnancyId).enqueue(new Callback<List<BabyGrowth>>() {
            @Override
            public void onResponse(Call<List<BabyGrowth>> call, Response<List<BabyGrowth>> response) {
                growthContainer.removeAllViews();
                if (response.isSuccessful() && response.body() != null) {
                    List<BabyGrowth> list = response.body();
                    if (list.isEmpty()) {
                        updateHeroSummary(null);
                        showStatusMessage("No baby growth milestones recorded yet.");
                        return;
                    }
                    BabyGrowth latest = list.get(0);
                    for (BabyGrowth item : list) {
                        if (item.getWeek() > latest.getWeek()
                                || (item.getWeek() == latest.getWeek() && item.getGrowthId() > latest.getGrowthId())) {
                            latest = item;
                        }
                    }
                    updateHeroSummary(latest);
                    for (BabyGrowth g : list) {
                        addGrowthCard(g);
                    }
                } else {
                    updateHeroSummary(null);
                    showStatusMessage("Unable to load baby growth milestones.");
                }
            }

            @Override
            public void onFailure(Call<List<BabyGrowth>> call, Throwable t) {
                growthContainer.removeAllViews();
                updateHeroSummary(null);
                showStatusMessage("Connection error. Could not load baby growth milestones.");
            }
        });
    }

    private void updateHeroSummary(BabyGrowth latest) {
        if (latest == null) {
            txtHeroWeek.setText("Baby Growth Summary");
            txtHeroNote.setText("No baby growth milestones recorded yet.");
            txtHeroWeight.setText("-- g");
            txtHeroLength.setText("-- cm");
            return;
        }
        txtHeroWeek.setText("Latest Record: Week " + latest.getWeek());
        String notes = latest.getNotes();
        txtHeroNote.setText(notes != null && !notes.trim().isEmpty()
                ? notes.trim()
                : "Recorded fetal growth milestone");
        txtHeroWeight.setText(latest.getWeight() > 0 ? formatWeightGrams(latest.getWeight()) : "-- g");
        txtHeroLength.setText(latest.getLength() > 0
                ? String.format(Locale.getDefault(), "%.1f cm", latest.getLength())
                : "-- cm");
    }

    private String formatWeightGrams(double grams) {
        if (Math.abs(grams - Math.rint(grams)) < 0.05) {
            return String.format(Locale.getDefault(), "%,.0f g", grams);
        }
        return String.format(Locale.getDefault(), "%,.1f g", grams);
    }

    private void showStatusMessage(String message) {
        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(0xFF756A7D);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 40, 24, 40);
        growthContainer.addView(tv);
    }

    private void addGrowthCard(BabyGrowth g) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);
        card.setCardElevation(4);
        card.setRadius(24);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 28, 32, 28);

        // Header: Week + Stats
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView txtWeek = new TextView(this);
        txtWeek.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        txtWeek.setText("Week " + g.getWeek() + " Milestone");
        txtWeek.setTextColor(0xFF3D3045);
        txtWeek.setTextSize(15);
        txtWeek.setTypeface(null, android.graphics.Typeface.BOLD);
        header.addView(txtWeek);

        TextView txtStats = new TextView(this);
        StringBuilder stats = new StringBuilder(" ");
        if (g.getWeight() > 0) {
            stats.append(formatWeightGrams(g.getWeight()));
        }
        if (g.getLength() > 0) {
            if (stats.length() > 1) stats.append(" • ");
            stats.append(String.format(Locale.getDefault(), "%.1f cm", g.getLength()));
        }
        if (stats.length() == 1) {
            stats.append("Recorded");
        }
        stats.append(" ");
        txtStats.setText(stats.toString());
        txtStats.setTextColor(0xFF985AB5);
        txtStats.setTextSize(11);
        txtStats.setTypeface(null, android.graphics.Typeface.BOLD);
        txtStats.setBackgroundResource(R.drawable.quick_action_background);
        header.addView(txtStats);
        layout.addView(header);

        // Notes
        if (g.getNotes() != null && !g.getNotes().isEmpty()) {
            TextView txtNotes = new TextView(this);
            txtNotes.setText(g.getNotes());
            txtNotes.setTextColor(0xFF756A7D);
            txtNotes.setTextSize(13);
            txtNotes.setPadding(0, 10, 0, 0);
            layout.addView(txtNotes);
        }

        card.addView(layout);
        growthContainer.addView(card);
    }
}
