package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;
import com.nibm.mothercare.SessionManager;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicationActivity extends AppCompatActivity {

    private ImageView btnBack;
    private ImageView btnAddMedication;
    private LinearLayout medicationContainer;

    private int motherId;

    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    private static final String CHANNEL_ID =
            "mothercare_medicine_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_medication);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get actual Mother ID
        motherId = getIntent().getIntExtra(
                "mother_id",
                SessionManager.getMotherId()
        );

        Toast.makeText(
                this,
                "Mother ID: " + motherId,
                Toast.LENGTH_LONG
        ).show();

        btnBack = findViewById(R.id.btnBack);
        btnAddMedication = findViewById(R.id.btnAddMedication);
        medicationContainer = findViewById(R.id.medicationContainer);

        btnBack.setOnClickListener(v -> finish());

        // Mother cannot create prescriptions
        if (btnAddMedication != null) {
            btnAddMedication.setVisibility(View.GONE);
        }

        if (motherId <= 0) {
            showMessage("Mother profile not found. Please login again.");
            return;
        }

        // Create notification channel
        createNotificationChannel();

        // Request notification permission
        requestNotificationPermission();

        // Load medicines
        loadMedications();
    }


    // =====================================================
    // NOTIFICATION PERMISSION
    // =====================================================

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.POST_NOTIFICATIONS
                        },
                        NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }


    // =====================================================
    // CREATE NOTIFICATION CHANNEL
    // =====================================================

    private void createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Medicine Reminders",
                            NotificationManager.IMPORTANCE_HIGH
                    );

            channel.setDescription(
                    "MotherCare medicine reminder notifications"
            );

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }


    // =====================================================
    // LOAD MEDICATIONS
    // =====================================================

    private void loadMedications() {

        medicationContainer.removeAllViews();

        showMessage("Loading medications...");

        RetrofitClient.getApiService()
                .getMedications(motherId)
                .enqueue(new Callback<List<Map<String, Object>>>() {

                    @Override
                    public void onResponse(
                            Call<List<Map<String, Object>>> call,
                            Response<List<Map<String, Object>>> response) {

                        medicationContainer.removeAllViews();

                        if (response.isSuccessful()
                                && response.body() != null) {

                            List<Map<String, Object>> medications =
                                    response.body();

                            if (medications.isEmpty()) {

                                showMessage(
                                        "No doctor-prescribed medicines available yet."
                                );

                                return;
                            }

                            for (Map<String, Object> medication : medications) {

                                addMedicationCard(medication);
                            }

                        } else {

                            showMessage(
                                    "Unable to load medications. Error: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Map<String, Object>>> call,
                            Throwable t) {

                        medicationContainer.removeAllViews();

                        showMessage(
                                "Connection error: " + t.getMessage()
                        );
                    }
                });
    }


    // =====================================================
    // CREATE MEDICATION CARD
    // =====================================================

    private void addMedicationCard(
            Map<String, Object> medication) {

        View card = LayoutInflater.from(this)
                .inflate(
                        R.layout.item_medication_card,
                        medicationContainer,
                        false
                );

        TextView tvName =
                card.findViewById(R.id.tvMedicineName);

        TextView tvDosage =
                card.findViewById(R.id.tvDosage);

        TextView tvTiming =
                card.findViewById(R.id.tvTiming);

        SwitchCompat switchActive =
                card.findViewById(R.id.switchActive);


        // Read prescription details
        String medicineName =
                getValue(medication, "medicineName");

        String dosage =
                getValue(medication, "dosage");

        String frequency =
                getValue(medication, "frequency");

        String duration =
                getValue(medication, "duration");

        String reminderDate =
                getValue(medication, "reminderDate");

        String reminderTime =
                getValue(medication, "reminderTime");

        String status =
                getValue(medication, "status");

        int reminderId =
                getIntegerValue(medication, "reminderId");


        // Medicine name
        tvName.setText(
                medicineName.isEmpty()
                        ? "Medicine"
                        : medicineName
        );


        // Dosage and frequency
        String dosageText =
                "💊 Dosage: "
                        + (dosage.isEmpty()
                        ? "Not specified"
                        : dosage);

        dosageText += " • Frequency: "
                + (frequency.isEmpty()
                ? "Not specified"
                : frequency);

        tvDosage.setText(dosageText);


        // Reminder information
        String timingText = "⏰ Reminder: ";

        if (!reminderTime.isEmpty()) {

            timingText += formatTime(reminderTime);

        } else {

            timingText += "Not scheduled";
        }

        if (!reminderDate.isEmpty()) {

            timingText += " (" + reminderDate + ")";
        }

        timingText += "\nDuration: "
                + (duration.isEmpty()
                ? "Not specified"
                : duration);

        tvTiming.setText(timingText);


        // Check reminder status
        boolean hasReminder = reminderId > 0;

        boolean isCompleted =
                "COMPLETED".equalsIgnoreCase(status);


        // Schedule or cancel alarm
        if (hasReminder) {

            if (isCompleted) {

                cancelMedicineReminder(reminderId);

            } else if ("PENDING".equalsIgnoreCase(status)) {

                scheduleMedicineReminder(
                        reminderId,
                        medicineName,
                        reminderDate,
                        reminderTime
                );
            }
        }


        // Set switch state
        switchActive.setOnCheckedChangeListener(null);

        switchActive.setChecked(isCompleted);

        if (!hasReminder) {

            switchActive.setEnabled(false);

        } else {

            switchActive.setEnabled(true);

            switchActive.setOnCheckedChangeListener(
                    (buttonView, isChecked) -> {

                        String newStatus =
                                isChecked ? "COMPLETED" : "PENDING";

                        updateReminderStatus(
                                reminderId,
                                newStatus,
                                switchActive,
                                !isChecked,
                                medicineName,
                                reminderDate,
                                reminderTime
                        );
                    }
            );
        }

        medicationContainer.addView(card);
    }


    // =====================================================
    // SCHEDULE MEDICINE REMINDER
    // =====================================================

    private void scheduleMedicineReminder(
            int reminderId,
            String medicineName,
            String reminderDate,
            String reminderTime) {

        if (reminderId <= 0
                || reminderDate == null
                || reminderTime == null
                || reminderDate.isEmpty()
                || reminderTime.isEmpty()) {

            return;
        }

        try {

            String dateTime =
                    reminderDate + " " + reminderTime;

            SimpleDateFormat format =
                    new SimpleDateFormat(
                            "yyyy-MM-dd HH:mm:ss",
                            Locale.getDefault()
                    );

            format.setLenient(false);

            Date date;

            try {

                date = format.parse(dateTime);

            } catch (ParseException firstError) {

                // Support HH:mm format also
                format = new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.getDefault()
                );

                format.setLenient(false);

                date = format.parse(dateTime);
            }

            if (date == null) {
                return;
            }

            long triggerTime = date.getTime();

            // Do not schedule past reminders
            if (triggerTime <= System.currentTimeMillis()) {

                android.util.Log.d(
                        "MedicineReminder",
                        "Reminder time is in the past: " + dateTime
                );

                return;
            }

            AlarmManager alarmManager =
                    (AlarmManager) getSystemService(
                            Context.ALARM_SERVICE
                    );

            if (alarmManager == null) {
                return;
            }

            Intent intent = new Intent(
                    this,
                    MedicineReminderReceiver.class
            );

            intent.putExtra(
                    "reminder_id",
                    reminderId
            );

            intent.putExtra(
                    "mother_id",
                    motherId
            );

            intent.putExtra(
                    "medicine_name",
                    medicineName
            );

            PendingIntent pendingIntent =
                    PendingIntent.getBroadcast(
                            this,
                            reminderId,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT
                                    | PendingIntent.FLAG_IMMUTABLE
                    );

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );
            } else {
                alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );
            }

            android.util.Log.d(
                    "MedicineReminder",
                    "Reminder scheduled: " + dateTime
            );

        } catch (Exception e) {

            android.util.Log.e(
                    "MedicineReminder",
                    "Failed to schedule reminder",
                    e
            );
        }
    }


    // =====================================================
    // CANCEL MEDICINE REMINDER
    // =====================================================

    private void cancelMedicineReminder(int reminderId) {

        if (reminderId <= 0) {
            return;
        }

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(
                        Context.ALARM_SERVICE
                );

        Intent intent = new Intent(
                this,
                MedicineReminderReceiver.class
        );

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        this,
                        reminderId,
                        intent,
                        PendingIntent.FLAG_NO_CREATE
                                | PendingIntent.FLAG_IMMUTABLE
                );

        if (pendingIntent != null) {

            if (alarmManager != null) {

                alarmManager.cancel(pendingIntent);
            }

            pendingIntent.cancel();
        }
    }


    // =====================================================
    // UPDATE REMINDER STATUS
    // =====================================================

    private void updateReminderStatus(
            int reminderId,
            String status,
            SwitchCompat switchActive,
            boolean previousState,
            String medicineName,
            String reminderDate,
            String reminderTime) {

        switchActive.setEnabled(false);

        RetrofitClient.getApiService()
                .updateMedicationReminderStatus(
                        motherId,
                        reminderId,
                        status
                )
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response) {

                        switchActive.setEnabled(true);

                        if (response.isSuccessful()) {

                            if ("COMPLETED".equalsIgnoreCase(status)) {

                                cancelMedicineReminder(reminderId);

                            } else {

                                scheduleMedicineReminder(
                                        reminderId,
                                        medicineName,
                                        reminderDate,
                                        reminderTime
                                );
                            }

                            Toast.makeText(
                                    MedicationActivity.this,
                                    status.equals("COMPLETED")
                                            ? "Medicine reminder completed"
                                            : "Reminder marked as pending",
                                    Toast.LENGTH_SHORT
                            ).show();

                            // Reload updated data
                            loadMedications();

                        } else {

                            switchActive.setOnCheckedChangeListener(null);

                            switchActive.setChecked(previousState);

                            Toast.makeText(
                                    MedicationActivity.this,
                                    "Failed to update reminder. Error: "
                                            + response.code(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t) {

                        switchActive.setEnabled(true);

                        switchActive.setOnCheckedChangeListener(null);

                        switchActive.setChecked(previousState);

                        Toast.makeText(
                                MedicationActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================

    private String getValue(
            Map<String, Object> data,
            String key) {

        Object value = data.get(key);

        return value != null
                ? String.valueOf(value)
                : "";
    }


    private int getIntegerValue(
            Map<String, Object> data,
            String key) {

        Object value = data.get(key);

        if (value instanceof Number) {

            return ((Number) value).intValue();
        }

        if (value != null) {

            try {

                return Integer.parseInt(
                        String.valueOf(value)
                );

            } catch (NumberFormatException e) {

                return 0;
            }
        }

        return 0;
    }


    private String formatTime(String time) {

        if (time == null || time.isEmpty()) {

            return "Not scheduled";
        }

        if (time.length() >= 5) {

            return time.substring(0, 5);
        }

        return time;
    }


    private void showMessage(String message) {

        TextView textView = new TextView(this);

        textView.setText(message);

        textView.setTextSize(15);

        textView.setPadding(20, 30, 20, 30);

        textView.setTextColor(
                android.graphics.Color.parseColor("#756A7D")
        );

        medicationContainer.removeAllViews();

        medicationContainer.addView(textView);
    }
}