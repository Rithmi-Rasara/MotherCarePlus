package com.nibm.mothercare.pregnantmother;

import com.nibm.mothercare.Doctor;
import com.nibm.mothercare.MotherCareDialog;
import com.nibm.mothercare.R;
import com.nibm.mothercare.RetrofitClient;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

public class AppointmentsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Spinner spinnerDoctors;

    private EditText edtAppointmentDate;
    private EditText edtAppointmentTime;
    private EditText edtReason;

    private MaterialButton btnBookAppointment;
    private LinearLayout appointmentsContainer;

    private int motherId;

    private List<Doctor> doctorList = new ArrayList<>();
    private List<Appointment> appointmentList = new ArrayList<>();

    private boolean doctorsLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Get actual Mother ID
        motherId = getIntent().getIntExtra("mother_id", -1);

        if (motherId <= 0) {
            Toast.makeText(this,
                    "Mother ID not found. Please login again.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initializeViews();
        setupListeners();

        loadDoctors();
        loadAppointmentsFromDatabase();
    }

    private void initializeViews() {

        btnBack = findViewById(R.id.btnBack);
        spinnerDoctors = findViewById(R.id.spinnerDoctors);

        edtAppointmentDate = findViewById(R.id.edtAppointmentDate);
        edtAppointmentTime = findViewById(R.id.edtAppointmentTime);
        edtReason = findViewById(R.id.edtReason);

        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        appointmentsContainer = findViewById(R.id.appointmentsContainer);
    }

    private void setupListeners() {

        btnBack.setOnClickListener(v -> finish());

        edtAppointmentDate.setOnClickListener(
                v -> showDatePicker(edtAppointmentDate)
        );

        edtAppointmentTime.setOnClickListener(
                v -> showTimePicker(edtAppointmentTime)
        );

        btnBookAppointment.setOnClickListener(
                v -> handleBookAppointment()
        );
    }

    //  PICKER

    private void showDatePicker(EditText target) {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    target.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        dialog.show();
    }


    //  TIME PICKER

    private void showTimePicker(EditText target) {

        Calendar calendar = Calendar.getInstance();

        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);

        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(currentHour)
                .setMinute(currentMinute)
                .setTitleText("Select Appointment Time")
                .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK)
                .build();

        picker.addOnPositiveButtonClickListener(v -> {

            int hour = picker.getHour();
            int minute = picker.getMinute();

            // Keep backend time format as HH:mm
            String selectedTime = String.format(
                    Locale.US,
                    "%02d:%02d",
                    hour,
                    minute
            );

            target.setText(selectedTime);
        });

        picker.show(
                getSupportFragmentManager(),
                "APPOINTMENT_TIME_PICKER"
        );
    }

    // LOAD DOCTORS

    private void loadDoctors() {

        spinnerDoctors.setEnabled(false);

        RetrofitClient.getApiService()
                .getDoctors()
                .enqueue(new Callback<List<Doctor>>() {

                    @Override
                    public void onResponse(
                            Call<List<Doctor>> call,
                            Response<List<Doctor>> response) {

                        if (response.isSuccessful()
                                && response.body() != null
                                && !response.body().isEmpty()) {

                            doctorList = response.body();

                            doctorsLoaded = true;

                            bindDoctorSpinner();

                        } else {

                            doctorsLoaded = false;

                            doctorList.clear();

                            bindDoctorSpinner();

                            Toast.makeText(
                                    AppointmentsActivity.this,
                                    "No doctors available.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Doctor>> call,
                            Throwable t) {

                        doctorsLoaded = false;

                        doctorList.clear();

                        bindDoctorSpinner();

                        Toast.makeText(
                                AppointmentsActivity.this,
                                "Failed to load doctors: "
                                        + t.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void bindDoctorSpinner() {

        List<String> doctorNames = new ArrayList<>();

        if (doctorList.isEmpty()) {

            doctorNames.add("No doctors available");

        } else {

            for (Doctor doctor : doctorList) {

                doctorNames.add(
                        doctor.getName()
                                + " ("
                                + doctor.getSpecialization()
                                + ")"
                );
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                doctorNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDoctors.setAdapter(adapter);

        spinnerDoctors.setEnabled(doctorsLoaded);
    }

    //  LOAD APPOINTMENTS

    private void loadAppointmentsFromDatabase() {

        appointmentsContainer.removeAllViews();

        showMessage("Loading appointments...");

        RetrofitClient.getApiService()
                .getAppointments(motherId)
                .enqueue(new Callback<List<Appointment>>() {

                    @Override
                    public void onResponse(
                            Call<List<Appointment>> call,
                            Response<List<Appointment>> response) {

                        appointmentsContainer.removeAllViews();

                        if (response.isSuccessful()
                                && response.body() != null) {

                            appointmentList = response.body();

                            if (appointmentList.isEmpty()) {

                                showMessage("No appointments yet.");

                            } else {

                                for (Appointment appointment
                                        : appointmentList) {

                                    addAppointmentCard(appointment);
                                    ReminderScheduler.scheduleAppointmentReminder(
                                            AppointmentsActivity.this,
                                            motherId,
                                            appointment
                                    );
                                }
                            }

                        } else {

                            showMessage(
                                    "Unable to load appointments. Error: "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Appointment>> call,
                            Throwable t) {

                        appointmentsContainer.removeAllViews();

                        showMessage(
                                "Connection failed. Please try again."
                        );
                    }
                });
    }

    // EMPTY MESSAGE

    private void showMessage(String message) {

        TextView textView = new TextView(this);

        textView.setText(message);
        textView.setTextColor(0xFF756A7D);
        textView.setTextSize(14);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(20, 30, 20, 30);

        appointmentsContainer.addView(textView);
    }

    //  APPOINTMENT CARD

    private void addAppointmentCard(Appointment appointment) {

        CardView card = new CardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 24);

        card.setLayoutParams(cardParams);
        card.setCardElevation(4);
        card.setRadius(24);
        card.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 28, 32, 28);

        // Doctor name

        TextView txtDoctor = new TextView(this);

        txtDoctor.setText(appointment.getDoctorName());
        txtDoctor.setTextColor(0xFF3D3045);
        txtDoctor.setTextSize(16);
        txtDoctor.setTypeface(null, android.graphics.Typeface.BOLD);

        layout.addView(txtDoctor);

        // Status

        TextView txtStatus = new TextView(this);

        txtStatus.setText("Status: " + appointment.getStatus());
        txtStatus.setTextColor(0xFF985AB5);
        txtStatus.setTextSize(12);
        txtStatus.setPadding(0, 8, 0, 0);

        layout.addView(txtStatus);

        // Date and time

        TextView txtDateTime = new TextView(this);

        txtDateTime.setText(
                "Date: " + appointment.getAppointmentDate()
                        + "\nTime: " + appointment.getAppointmentTime()
        );

        txtDateTime.setTextColor(0xFF756A7D);
        txtDateTime.setTextSize(13);
        txtDateTime.setPadding(0, 12, 0, 0);

        layout.addView(txtDateTime);

        // Reason

        TextView txtReason = new TextView(this);

        txtReason.setText(
                "Reason: "
                        + (appointment.getReason() != null
                        ? appointment.getReason()
                        : "Not specified")
        );

        txtReason.setTextColor(0xFF4D394F);
        txtReason.setTextSize(13);
        txtReason.setPadding(0, 8, 0, 0);

        layout.addView(txtReason);

        // Buttons

        LinearLayout buttonRow = new LinearLayout(this);

        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonRow.setPadding(0, 20, 0, 0);

        MaterialButton btnEdit = new MaterialButton(this);

        LinearLayout.LayoutParams editParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        btnEdit.setLayoutParams(editParams);
        btnEdit.setText("Edit / Reschedule");
        btnEdit.setTextSize(11);
        btnEdit.setTextColor(0xFF985AB5);
        btnEdit.setBackgroundColor(0x00000000);

        btnEdit.setOnClickListener(
                v -> showEditAppointmentDialog(
                        appointment,
                        txtDateTime,
                        txtReason,
                        txtStatus,
                        card
                )
        );

        buttonRow.addView(btnEdit);

        MaterialButton btnDelete = new MaterialButton(this);

        LinearLayout.LayoutParams deleteParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        btnDelete.setLayoutParams(deleteParams);
        btnDelete.setText("Cancel Visit");
        btnDelete.setTextSize(11);
        btnDelete.setTextColor(0xFFE74C3C);
        btnDelete.setBackgroundColor(0x00000000);

        btnDelete.setOnClickListener(
                v -> confirmDeleteAppointment(appointment, card)
        );

        buttonRow.addView(btnDelete);

        layout.addView(buttonRow);

        card.addView(layout);

        appointmentsContainer.addView(card);
    }

    // UPDATE APPOINTMENT

    private void showEditAppointmentDialog(
            Appointment appointment,
            TextView txtDateTime,
            TextView txtReason,
            TextView txtStatus,
            CardView card) {

        LinearLayout formLayout = new LinearLayout(this);
        formLayout.setOrientation(LinearLayout.VERTICAL);

        EditText edtDate = MotherCareDialog.addLabeledInput(
                this, formLayout, "Appointment Date", "Select appointment date",
                android.text.InputType.TYPE_NULL, false);
        edtDate.setText(appointment.getAppointmentDate() != null ? appointment.getAppointmentDate() : "");
        edtDate.setFocusable(false);
        edtDate.setClickable(true);
        edtDate.setOnClickListener(v -> showDatePicker(edtDate));

        EditText edtTime = MotherCareDialog.addLabeledInput(
                this, formLayout, "Appointment Time", "Select appointment time",
                android.text.InputType.TYPE_NULL, true);
        edtTime.setText(appointment.getAppointmentTime() != null ? appointment.getAppointmentTime() : "");
        edtTime.setFocusable(false);
        edtTime.setClickable(true);
        edtTime.setOnClickListener(v -> showTimePicker(edtTime));

        EditText edtVisitReason = MotherCareDialog.addLabeledInput(
                this, formLayout, "Reason / Symptoms", "Enter reason for visit",
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                true);
        edtVisitReason.setText(appointment.getReason() != null ? appointment.getReason() : "");
        edtVisitReason.setSingleLine(false);
        edtVisitReason.setMinLines(3);
        edtVisitReason.setMaxLines(4);
        edtVisitReason.setGravity(Gravity.TOP | Gravity.START);
        MotherCareDialog.styleInput(this, edtVisitReason, MotherCareDialog.dp(this, 88));

        MotherCareDialog.showForm(
                this,
                "🩺",
                "Reschedule Appointment",
                "Update your appointment details",
                formLayout,
                "Update",
                "Cancel",
                dialog -> {
                    String date = edtDate.getText().toString().trim();
                    String time = edtTime.getText().toString().trim();
                    String reason = edtVisitReason.getText().toString().trim();

                    if (date.isEmpty()) {
                        edtDate.setError("Please select a date");
                        return;
                    }

                    if (time.isEmpty()) {
                        edtTime.setError("Please select a time");
                        return;
                    }

                    if (reason.isEmpty()) {
                        edtVisitReason.setError("Please enter a reason");
                        return;
                    }

                    dialog.dismiss();

                    updateAppointment(
                            appointment,
                            date,
                            time,
                            reason,
                            txtDateTime,
                            txtReason,
                            txtStatus,
                            card
                    );
                }
        );
    }

    private void updateAppointment(
            Appointment appointment,
            String date,
            String time,
            String reason,
            TextView txtDateTime,
            TextView txtReason,
            TextView txtStatus,
            CardView card) {

        RetrofitClient.getApiService()
                .updateAppointment(
                        motherId,
                        appointment.getAppointmentId(),
                        date,
                        time,
                        reason
                )
                .enqueue(new Callback<Appointment>() {

                    @Override
                    public void onResponse(
                            Call<Appointment> call,
                            Response<Appointment> response) {

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    AppointmentsActivity.this,
                                    "Appointment updated successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            loadAppointmentsFromDatabase();

                        } else {

                            Toast.makeText(
                                    AppointmentsActivity.this,
                                    "Update failed: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<Appointment> call,
                            Throwable t) {

                        Toast.makeText(
                                AppointmentsActivity.this,
                                "Connection failed. Update not confirmed.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // DELETE APPOINTMENT

    private void confirmDeleteAppointment(
            Appointment appointment,
            CardView card) {

        MotherCareDialog.showConfirm(
                this,
                "📅",
                "Cancel Appointment",
                "Clinic Appointments",
                "Are you sure you want to cancel this appointment?",
                "Yes, Cancel",
                "No",
                true,
                () -> RetrofitClient.getApiService()
                        .deleteAppointment(
                                motherId,
                                appointment.getAppointmentId()
                        )
                        .enqueue(new Callback<ResponseBody>() {

                            @Override
                            public void onResponse(
                                    Call<ResponseBody> call,
                                    Response<ResponseBody> response) {

                                if (response.isSuccessful()) {

                                    Toast.makeText(
                                            AppointmentsActivity.this,
                                            "Appointment cancelled.",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    loadAppointmentsFromDatabase();

                                } else {

                                    Toast.makeText(
                                            AppointmentsActivity.this,
                                            "Delete failed: "
                                                    + response.code(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<ResponseBody> call,
                                    Throwable t) {

                                Toast.makeText(
                                        AppointmentsActivity.this,
                                        "Connection failed. Delete not confirmed.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        })
        );
    }

    //  BOOK APPOINTMENT

    private void handleBookAppointment() {

        String date = edtAppointmentDate.getText().toString().trim();

        String time = edtAppointmentTime.getText().toString().trim();

        String reason = edtReason.getText().toString().trim();

        if (!doctorsLoaded || doctorList.isEmpty()) {

            Toast.makeText(this,
                    "No doctors available. Please try again.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (date.isEmpty()) {

            edtAppointmentDate.setError("Please select a date");
            return;
        }

        if (time.isEmpty()) {

            edtAppointmentTime.setError("Please select a time");
            return;
        }

        if (reason.isEmpty()) {

            edtReason.setError("Please enter reason for visit");
            return;
        }

        int selectedPosition = spinnerDoctors.getSelectedItemPosition();

        if (selectedPosition < 0
                || selectedPosition >= doctorList.size()) {

            Toast.makeText(this,
                    "Please select a doctor.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        Doctor selectedDoctor = doctorList.get(selectedPosition);

        int doctorId = selectedDoctor.getDoctorId();

        btnBookAppointment.setEnabled(false);
        btnBookAppointment.setText("Booking...");

        RetrofitClient.getApiService()
                .bookAppointment(
                        motherId,
                        doctorId,
                        date,
                        time,
                        reason
                )
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response) {

                        btnBookAppointment.setEnabled(true);

                        btnBookAppointment.setText(
                                "Confirm Appointment  ✓"
                        );

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    AppointmentsActivity.this,
                                    "Appointment booked successfully!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            edtAppointmentDate.setText("");
                            edtAppointmentTime.setText("");
                            edtReason.setText("");

                            loadAppointmentsFromDatabase();

                        } else {

                            Toast.makeText(
                                    AppointmentsActivity.this,
                                    "Booking failed: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t) {

                        btnBookAppointment.setEnabled(true);

                        btnBookAppointment.setText(
                                "Confirm Appointment  ✓"
                        );

                        Toast.makeText(
                                AppointmentsActivity.this,
                                "Connection failed. Appointment not confirmed.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}
