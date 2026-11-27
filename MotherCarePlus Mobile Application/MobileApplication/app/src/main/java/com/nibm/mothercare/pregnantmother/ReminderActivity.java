package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReminderActivity extends Activity {

    private TextView txtReminderDate, txtReminderTime;
    private TextView txtReminderEmpty;

    private ImageView btnBack;

    private Spinner spinnerReminderType;

    private Button btnSaveReminder;

    private LinearLayout remindersContainer;

    private int motherId;

    private Calendar selectedDateTime;

    private final String[] reminderTypes = {
            "CHECKUP",
            "VACCINATION",
            "MEDICATION",
            "APPOINTMENT",
            "GENERAL"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder);

        motherId = getIntent().getIntExtra("mother_id", 0);

        initializeViews();
        setupSpinner();
        setupDateAndTime();
        setupListeners();

        if (motherId > 0) {
            loadReminders();
        } else {
            Toast.makeText(
                    this,
                    "Mother ID not found. Please login again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // INITIALIZE VIEWS
    private void initializeViews() {

        btnBack = findViewById(R.id.btnBack);

        txtReminderDate = findViewById(R.id.txtReminderDate);
        txtReminderTime = findViewById(R.id.txtReminderTime);

        txtReminderEmpty = findViewById(R.id.txtReminderEmpty);

        spinnerReminderType = findViewById(
                R.id.spinnerReminderType
        );

        btnSaveReminder = findViewById(
                R.id.btnSaveReminder
        );

        remindersContainer = findViewById(
                R.id.remindersContainer
        );

        btnBack.setOnClickListener(v -> finish());
    }

    // SETUP SPINNER
    private void setupSpinner() {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        reminderTypes
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerReminderType.setAdapter(adapter);
    }

    // DATE AND TIME PICKERS
    private void setupDateAndTime() {

        selectedDateTime = Calendar.getInstance();

        updateDateText();
        updateTimeText();

        // DATE PICKER
        txtReminderDate.setOnClickListener(v -> {

            int year = selectedDateTime.get(Calendar.YEAR);
            int month = selectedDateTime.get(Calendar.MONTH);
            int day = selectedDateTime.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dialog = new DatePickerDialog(
                    ReminderActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {

                        selectedDateTime.set(
                                selectedYear,
                                selectedMonth,
                                selectedDay
                        );

                        updateDateText();
                    },
                    year,
                    month,
                    day
            );

            dialog.getDatePicker().setMinDate(
                    System.currentTimeMillis() - 1000
            );

            dialog.show();
        });

        // TIME PICKER
        txtReminderTime.setOnClickListener(v -> {

            int hour = selectedDateTime.get(
                    Calendar.HOUR_OF_DAY
            );

            int minute = selectedDateTime.get(
                    Calendar.MINUTE
            );

            TimePickerDialog dialog = new TimePickerDialog(
                    ReminderActivity.this,
                    (view, selectedHour, selectedMinute) -> {

                        selectedDateTime.set(
                                Calendar.HOUR_OF_DAY,
                                selectedHour
                        );

                        selectedDateTime.set(
                                Calendar.MINUTE,
                                selectedMinute
                        );

                        updateTimeText();
                    },
                    hour,
                    minute,
                    false
            );

            dialog.show();
        });
    }

    // UPDATE DATE
    private void updateDateText() {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                );

        txtReminderDate.setText(
                format.format(selectedDateTime.getTime())
        );
    }

    // UPDATE TIME
    private void updateTimeText() {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "HH:mm",
                        Locale.US
                );

        txtReminderTime.setText(
                format.format(selectedDateTime.getTime())
        );
    }

    // BUTTON LISTENERS
    private void setupListeners() {

        btnSaveReminder.setOnClickListener(v -> saveReminder());
    }

    // SAVE REMINDER
    private void saveReminder() {

        if (motherId <= 0) {

            Toast.makeText(
                    this,
                    "Invalid mother ID",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (selectedDateTime == null) {
            return;
        }

        Reminder reminder = new Reminder();

        reminder.setMotherId(motherId);

        reminder.setType(
                spinnerReminderType.getSelectedItem().toString()
        );

        reminder.setReminderDate(
                txtReminderDate.getText().toString()
        );

        reminder.setReminderTime(
                txtReminderTime.getText().toString()
        );

        reminder.setStatus("PENDING");

        reminder.setPrescriptionId(null);

        btnSaveReminder.setEnabled(false);

        RetrofitClient.getApiService()
                .saveReminder(reminder)
                .enqueue(new Callback<Reminder>() {

                    @Override
                    public void onResponse(
                            Call<Reminder> call,
                            Response<Reminder> response
                    ) {

                        btnSaveReminder.setEnabled(true);

                        if (response.isSuccessful()
                                && response.body() != null) {

                            ReminderScheduler.scheduleCustomReminder(
                                    ReminderActivity.this,
                                    motherId,
                                    response.body()
                            );

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Reminder saved successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadReminders();

                        } else {

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Failed to save reminder. Code: "
                                            + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Reminder> call,
                            Throwable t
                    ) {

                        btnSaveReminder.setEnabled(true);

                        Toast.makeText(
                                ReminderActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // LOAD REMINDERS
    private void loadReminders() {

        RetrofitClient.getApiService()
                .getMotherReminders(motherId)
                .enqueue(new Callback<List<Reminder>>() {

                    @Override
                    public void onResponse(
                            Call<List<Reminder>> call,
                            Response<List<Reminder>> response
                    ) {

                        if (response.isSuccessful()
                                && response.body() != null) {

                            displayReminders(response.body());

                        } else {

                            txtReminderEmpty.setVisibility(View.VISIBLE);

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Unable to load reminders. Code: "
                                            + response.code(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Reminder>> call,
                            Throwable t
                    ) {

                        txtReminderEmpty.setVisibility(View.VISIBLE);

                        Toast.makeText(
                                ReminderActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // DISPLAY REMINDERS
    private void displayReminders(List<Reminder> reminders) {

        remindersContainer.removeAllViews();

        if (reminders == null || reminders.isEmpty()) {

            txtReminderEmpty.setVisibility(View.VISIBLE);
            return;
        }

        txtReminderEmpty.setVisibility(View.GONE);

        for (Reminder reminder : reminders) {

            // CARD
            LinearLayout card = new LinearLayout(this);

            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(18, 15, 18, 15);

            card.setBackgroundResource(
                    R.drawable.white_card_background
            );

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 15);

            card.setLayoutParams(cardParams);
            card.setElevation(3);

            // TITLE
            TextView title = new TextView(this);

            title.setText(
                    "🔔 " + reminder.getType()
            );

            title.setTextColor(0xFF985AB5);
            title.setTextSize(17);
            title.setTypeface(null, 1);

            card.addView(title);

            // DATE
            TextView date = new TextView(this);

            date.setText(
                    "Date: " + reminder.getReminderDate()
            );

            date.setTextColor(0xFF3D3045);
            date.setTextSize(14);

            LinearLayout.LayoutParams textParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            textParams.topMargin = 10;

            date.setLayoutParams(textParams);

            card.addView(date);

            // TIME
            TextView time = new TextView(this);

            time.setText(
                    "Time: " + reminder.getReminderTime()
            );

            time.setTextColor(0xFF3D3045);
            time.setTextSize(14);

            card.addView(time);

            // STATUS
            TextView status = new TextView(this);

            String currentStatus = reminder.getStatus();

            if (currentStatus == null) {
                currentStatus = "PENDING";
            }

            status.setText(
                    "Status: " + currentStatus
            );

            status.setTextColor(
                    currentStatus.equalsIgnoreCase("COMPLETED")
                            ? 0xFF2E8B57
                            : 0xFFE69536
            );

            status.setTextSize(14);
            status.setTypeface(null, 1);

            LinearLayout.LayoutParams statusParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            statusParams.topMargin = 8;

            status.setLayoutParams(statusParams);

            card.addView(status);

            // BUTTON ROW
            LinearLayout buttonRow = new LinearLayout(this);

            buttonRow.setOrientation(
                    LinearLayout.HORIZONTAL
            );

            buttonRow.setGravity(Gravity.END);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            rowParams.topMargin = 12;

            buttonRow.setLayoutParams(rowParams);

            // COMPLETE BUTTON
            Button completeButton = new Button(this);

            completeButton.setText("Complete");
            completeButton.setAllCaps(false);
            completeButton.setTextSize(12);

            completeButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFF985AB5
                    )
            );

            completeButton.setTextColor(0xFFFFFFFF);

            completeButton.setOnClickListener(v -> {

                updateReminderStatus(
                        reminder.getReminderId(),
                        "COMPLETED"
                );
            });

            // DELETE BUTTON
            Button deleteButton = new Button(this);

            deleteButton.setText("Delete");
            deleteButton.setAllCaps(false);
            deleteButton.setTextSize(12);

            deleteButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                            0xFFE57373
                    )
            );

            deleteButton.setTextColor(0xFFFFFFFF);

            LinearLayout.LayoutParams deleteParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            deleteParams.setMargins(8, 0, 0, 0);

            deleteButton.setLayoutParams(deleteParams);

            deleteButton.setOnClickListener(v -> MotherCareDialog.showConfirm(
                    ReminderActivity.this,
                    "🔔",
                    "Delete Reminder",
                    "My Reminders",
                    "Are you sure you want to delete this reminder?",
                    "Delete",
                    "Cancel",
                    true,
                    () -> deleteReminder(reminder.getReminderId())
            ));

            // COMPLETED STATUS CHECK
            boolean completed =
                    "COMPLETED".equalsIgnoreCase(currentStatus);

            completeButton.setEnabled(!completed);

            if (completed) {
                completeButton.setText("Completed");
            }

            buttonRow.addView(completeButton);
            buttonRow.addView(deleteButton);

            card.addView(buttonRow);

            remindersContainer.addView(card);
        }
    }

    // UPDATE REMINDER STATUS
    private void updateReminderStatus(
            int reminderId,
            String status
    ) {

        RetrofitClient.getApiService()
                .updateReminderStatus(reminderId, status)
                .enqueue(new Callback<Reminder>() {

                    @Override
                    public void onResponse(
                            Call<Reminder> call,
                            Response<Reminder> response
                    ) {

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Reminder completed!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadReminders();

                        } else {

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Failed to update reminder. Code: "
                                            + response.code(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Reminder> call,
                            Throwable t
                    ) {

                        Toast.makeText(
                                ReminderActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // DELETE REMINDER
    private void deleteReminder(int reminderId) {

        RetrofitClient.getApiService()
                .deleteReminder(reminderId)
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response
                    ) {

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Reminder deleted",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadReminders();

                        } else {

                            Toast.makeText(
                                    ReminderActivity.this,
                                    "Failed to delete reminder. Code: "
                                            + response.code(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t
                    ) {

                        Toast.makeText(
                                ReminderActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
}