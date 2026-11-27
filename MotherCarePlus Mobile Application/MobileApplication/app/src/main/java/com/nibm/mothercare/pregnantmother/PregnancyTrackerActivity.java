package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.SessionManager;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Show current pregnancy week and month
public class PregnancyTrackerActivity extends AppCompatActivity {
    private TextView txtWeekMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pregnancy_tracker);
        txtWeekMonth = findViewById(R.id.txtWeekMonth);
        displayCurrentWeekMonth();
    }

    private void displayCurrentWeekMonth() {
        // Get saved LMP date
        String lmpString = SessionManager.getString("lmp_date", null);
        if (lmpString == null) {
            txtWeekMonth.setText("LMP not set");
            return;
        }
        LocalDate lmp = LocalDate.parse(lmpString);
        long days = ChronoUnit.DAYS.between(lmp, LocalDate.now());
        long week = days / 7 + 1;
        long month = week / 4 + 1;
        txtWeekMonth.setText("Week " + week + ", Month " + month);
    }
}
