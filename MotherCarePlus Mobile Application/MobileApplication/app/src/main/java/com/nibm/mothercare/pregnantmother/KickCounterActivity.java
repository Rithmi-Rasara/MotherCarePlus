package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.SessionManager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Daily kick counter stored in SharedPreferences
public class KickCounterActivity extends AppCompatActivity {
    private int userId;
    private int count;
    private TextView countView, dateView;

    private static String dayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
    private static String countKey(int userId) { return "kick_count_" + userId + "_" + dayKey(); }

    public static int getTodayCount(android.content.Context context, int userId) {
        return context.getSharedPreferences("mothercare_kick_log", MODE_PRIVATE)
                .getInt(countKey(userId), 0);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        setContentView(R.layout.activity_kick_counter);
        userId = getIntent().getIntExtra("user_id", SessionManager.getUserId());
        countView = findViewById(R.id.txtKickCounterCount);
        dateView = findViewById(R.id.txtKickCounterDate);
        Button add = findViewById(R.id.btnAddKick);
        Button undo = findViewById(R.id.btnUndoKick);
        Button reset = findViewById(R.id.btnResetKicks);
        findViewById(R.id.btnKickBack).setOnClickListener(v -> finish());
        count = getTodayCount(this, userId);
        dateView.setText("Today's movement log • " + dayKey());
        refresh();
        add.setOnClickListener(v -> {
            count++;
            save();
            refresh();
            Toast.makeText(this, "Baby movement recorded", Toast.LENGTH_SHORT).show();
        });
        undo.setOnClickListener(v -> {
            if (count > 0) { count--; save(); refresh(); }
        });
        reset.setOnClickListener(v -> MotherCareDialog.showConfirm(
                this,
                "👣",
                "Reset Today's Count?",
                "Baby Kick Counter",
                "This clears only today's locally saved kick count.",
                "Reset",
                "Cancel",
                true,
                () -> { count = 0; save(); refresh(); }
        ));
    }
    private void save() {
        getSharedPreferences("mothercare_kick_log", MODE_PRIVATE).edit()
                .putInt(countKey(userId), count).apply();
    }
    private void refresh() { countView.setText(String.valueOf(count)); }
}
