package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.SessionManager;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

// Calculate due date from LMP
public class DueDateCalculatorActivity extends AppCompatActivity {
    private TextView txtDueDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_due_date_calculator);
        txtDueDate = findViewById(R.id.txtDueDate);
        calculateAndShowDueDate();
    }

    private void calculateAndShowDueDate() {
        String lmpStr = SessionManager.getString("lmp_date", null);
        if (lmpStr == null) {
            txtDueDate.setText("LMP not set");
            return;
        }
        LocalDate lmp = LocalDate.parse(lmpStr, DateTimeFormatter.ISO_DATE);
        LocalDate dueDate = lmp.plusDays(280); // 40 weeks
        txtDueDate.setText("Expected Delivery: " + dueDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
    }
}
