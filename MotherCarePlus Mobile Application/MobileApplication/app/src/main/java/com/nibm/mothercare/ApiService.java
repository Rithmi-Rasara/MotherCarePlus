package com.nibm.mothercare;

import com.nibm.mothercare.midwife.MidwifeDashboardResponse;
import com.nibm.mothercare.midwife.MidwifeNotificationItem;
import com.nibm.mothercare.midwife.MotherRegistrationRequest;
import com.nibm.mothercare.midwife.Visit;
import com.nibm.mothercare.pregnantmother.Appointment;
import com.nibm.mothercare.pregnantmother.AssignedMidwifeResponse;
import com.nibm.mothercare.pregnantmother.BabyGrowth;
import com.nibm.mothercare.pregnantmother.DeliveryInfo;
import com.nibm.mothercare.pregnantmother.Feedback;
import com.nibm.mothercare.pregnantmother.MedicalReport;
import com.nibm.mothercare.pregnantmother.NotificationItem;
import com.nibm.mothercare.pregnantmother.PregnantMother;
import com.nibm.mothercare.pregnantmother.Reminder;
import com.nibm.mothercare.pregnantmother.Vaccination;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Streaming;
import retrofit2.http.DELETE;

public interface ApiService {

    // Nutrition Guide

    @GET("api/nutrition/guide")
    Call<ResponseBody> getNutritionGuide();


    // Exercise Guide

    @GET("api/exercise/guide")
    Call<ResponseBody> getExerciseGuide();


    // Emergency SOS

    // No server call - handled locally


    // Feedback

    @POST("api/feedback")
    Call<ResponseBody> submitFeedback(@Body Feedback feedback);


    // Health Advice (Midwife & Mother)

    @GET("api/midwife/health-advice")
    Call<List<HealthAdvice>> getHealthAdvice();

    @GET("api/midwife/health-advice")
    Call<List<HealthAdvice>> getMidwifeHealthAdvice(@Query("motherId") Integer motherId);

    @POST("api/midwife/health-advice")
    Call<HealthAdvice> createMidwifeHealthAdvice(@Body Map<String, Object> body);

    @POST("api/midwife/health-advice")
    Call<ResponseBody> postHealthAdvice(@Body HealthAdvice advice);

    @GET("api/mothers/{motherId}/health-advice")
    Call<List<HealthAdvice>> getMotherHealthAdvice(@Path("motherId") int motherId);


    //  Delivery Monitoring

    @GET("api/mothers/{id}/delivery")
    Call<DeliveryInfo> getDeliveryInfo(
            @Path("id") int motherId
    );


    //  Home Visit Management

    @GET("api/midwife/visits/{midwifeId}")
    Call<List<Visit>> getVisits(
            @Path("midwifeId") int midwifeId
    );

    @GET("api/users/pregnant-mothers")
    Call<List<PregnantMother>> getPregnantMothers();

    @POST("api/midwife/visits")
    Call<ResponseBody> addVisit(@Body Visit visit);

    @PUT("api/midwife/visits/{visitId}")
    Call<ResponseBody> updateVisit(
            @Path("visitId") int visitId,
            @Body Visit visit
    );


    //  Health Records Update (Midwife)

    @PUT("api/mothers/{motherId}/health-records/{recordId}")
    Call<ResponseBody> updateHealthRecord(
            @Path("motherId") int motherId,
            @Path("recordId") int recordId,
            @Body HealthRecord record
    );


    // AUTHENTICATION

    @POST("api/auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("api/auth/forgot-password")
    Call<Map<String, Object>> forgotPassword(@Body Map<String, String> body);

    @POST("api/auth/reset-password")
    Call<Map<String, Object>> resetPassword(@Body Map<String, String> body);

    @POST("api/mothers/register")
    Call<Map<String, Object>> registerMother(
            @Body MotherRegistrationRequest request
    );


    // MIDWIFE

    @GET("api/midwife/dashboard")
    Call<MidwifeDashboardResponse> getMidwifeDashboard(
            @Query("user_id") int userId
    );

    @GET("api/midwife/profile")
    Call<Map<String, Object>> getMidwifeProfile();

    @PUT("api/midwife/profile")
    Call<Map<String, Object>> updateMidwifeProfile(@Body Map<String, String> body);

    @GET("api/midwife/patients")
    Call<List<Map<String, Object>>> getAssignedPatients(
            @Query("user_id") int userId
    );

    @GET("api/midwife/patients/{motherId}")
    Call<Map<String, Object>> getMidwifePatientDetail(
            @Path("motherId") int motherId
    );

    @DELETE("api/midwife/patients/{motherId}")
    Call<Map<String, Object>> unassignMidwifePatient(
            @Path("motherId") int motherId
    );

    @GET("api/midwife/patients/{motherId}/pregnancy-progress")
    Call<Map<String, Object>> getMotherPregnancyProgress(
            @Path("motherId") int motherId
    );

    @POST("api/midwife/patients/{motherId}/pregnancy-progress")
    Call<Map<String, Object>> addMotherPregnancyProgress(
            @Path("motherId") int motherId,
            @Body Map<String, Object> body
    );

    @GET("api/midwife/patients/{motherId}/health-records-summary")
    Call<Map<String, Object>> getMidwifeHealthRecordsSummary(
            @Path("motherId") int motherId
    );

    @GET("api/midwife/patients/{motherId}/visits")
    Call<List<Map<String, Object>>> getMotherVisits(
            @Path("motherId") int motherId
    );

    @GET("api/midwife/visits")
    Call<List<Map<String, Object>>> getMidwifeVisits();

    @POST("api/midwife/visits")
    Call<ResponseBody> recordVisitJson(@Body Map<String, Object> body);

    @POST("api/midwife/visits")
    Call<ResponseBody> recordVisit(
            @Query("assignmentId") int assignmentId,
            @Query("visitDate") String visitDate,
            @Query("observations") String observations,
            @Query("advice") String advice,
            @Query("pregnancyProgress") String pregnancyProgress
    );

    @PUT("api/midwife/visits/{visitId}")
    Call<ResponseBody> updateMidwifeVisit(
            @Path("visitId") int visitId,
            @Body Map<String, Object> body
    );

    @PUT("api/midwife/pregnancy/{pregnancyId}")
    Call<ResponseBody> updatePregnancy(
            @Path("pregnancyId") int pregnancyId,
            @Query("currentWeek") Integer currentWeek,
            @Query("status") String status
    );

    @GET("api/midwife/deliveries")
    Call<List<Map<String, Object>>> getMidwifeDeliveries();

    @PUT("api/midwife/deliveries/{pregnancyId}")
    Call<Map<String, Object>> updateMidwifeDelivery(
            @Path("pregnancyId") int pregnancyId,
            @Body Map<String, Object> body
    );

    @GET("api/midwife/notifications")
    Call<List<MidwifeNotificationItem>> getMidwifeNotifications();

    @PUT("api/midwife/notifications/{notificationId}/read")
    Call<MidwifeNotificationItem> markMidwifeNotificationRead(
            @Path("notificationId") int notificationId
    );

    @PUT("api/midwife/notifications/read-all")
    Call<Map<String, Object>> markAllMidwifeNotificationsRead();


    //  MOTHER DASHBOARD

    @GET("api/mothers/{id}/dashboard")
    Call<Map<String, Object>> getMotherDashboard(
            @Path("id") int motherId
    );

    @PUT("api/mothers/{id}/profile")
    Call<Map<String, Object>> updateMotherProfile(
            @Path("id") int motherId,
            @Body Map<String, String> body
    );

    @PUT("api/mothers/{id}/photo")
    Call<Map<String, Object>> updateMotherPhoto(
            @Path("id") int motherId,
            @Body Map<String, String> body
    );

    // UPDATE WATER INTAKE
    @PUT("api/mothers/{pregnancyId}/water-intake")
    Call<ResponseBody> updateWaterIntake(
            @Path("pregnancyId") int pregnancyId,
            @Query("amount") double amount
    );


    // APPOINTMENTS

    @GET("api/mothers/{id}/appointments")
    Call<List<Appointment>> getAppointments(
            @Path("id") int motherId
    );

    @POST("api/mothers/{id}/appointments")
    Call<ResponseBody> bookAppointment(
            @Path("id") int motherId,
            @Query("doctorId") int doctorId,
            @Query("appointmentDate") String appointmentDate,
            @Query("appointmentTime") String appointmentTime,
            @Query("reason") String reason
    );

    @PUT("api/mothers/{id}/appointments/{apptId}")
    Call<Appointment> updateAppointment(
            @Path("id") int motherId,
            @Path("apptId") int apptId,
            @Query("appointmentDate") String appointmentDate,
            @Query("appointmentTime") String appointmentTime,
            @Query("reason") String reason
    );

    @DELETE("api/mothers/{id}/appointments/{apptId}")
    Call<ResponseBody> deleteAppointment(
            @Path("id") int motherId,
            @Path("apptId") int apptId
    );

    @GET("api/mothers/doctors")
    Call<List<Doctor>> getDoctors();


    //  HEALTH RECORDS

    @GET("api/mothers/{pregnancyId}/health-records")
    Call<List<HealthRecord>> getHealthRecords(
            @Path("pregnancyId") int pregnancyId
    );

    @POST("api/mothers/{pregnancyId}/health-records")
    Call<ResponseBody> addHealthRecord(
            @Path("pregnancyId") int pregnancyId,
            @Body Map<String, Object> body
    );


    // VACCINATIONS

    @GET("api/mothers/{id}/vaccinations")
    Call<List<Vaccination>> getVaccinations(@Path("id") int motherId);

    @POST("api/mothers/{id}/vaccinations")
    Call<ResponseBody> addVaccination(
            @Path("id") int motherId,
            @Body Map<String, Object> body
    );


    // BABY GROWTH

    @GET("api/mothers/{pregnancyId}/baby-growth")
    Call<List<BabyGrowth>> getBabyGrowth(
            @Path("pregnancyId") int pregnancyId
    );

    @POST("api/mothers/{pregnancyId}/baby-growth")
    Call<ResponseBody> addBabyGrowth(
            @Path("pregnancyId") int pregnancyId,
            @Body Map<String, Object> body
    );


    //  REMINDERS

    // Get all reminders for a mother
    @GET("api/reminders/mother/{motherId}")
    Call<List<Reminder>> getMotherReminders(
            @Path("motherId") int motherId
    );

    // Save a new reminder
    @POST("api/reminders/save")
    Call<Reminder> saveReminder(
            @Body Reminder reminder
    );

    // Get reminders by type
    @GET("api/reminders/mother/{motherId}/type/{type}")
    Call<List<Reminder>> getRemindersByType(
            @Path("motherId") int motherId,
            @Path("type") String type
    );

    // Update reminder status
    @PUT("api/reminders/status/{reminderId}")
    Call<Reminder> updateReminderStatus(
            @Path("reminderId") int reminderId,
            @Query("status") String status
    );

    // Delete reminder
    @DELETE("api/reminders/delete/{reminderId}")
    Call<ResponseBody> deleteReminder(
            @Path("reminderId") int reminderId
    );



    //  MEDICATIONS

    // Get doctor-prescribed medicines and their reminders
    @GET("api/mothers/{motherId}/medications")
    Call<List<Map<String, Object>>> getMedications(
            @Path("motherId") int motherId
    );

    // Update medication reminder status
    @PUT("api/mothers/{motherId}/medications/reminders/{reminderId}/status")
    Call<ResponseBody> updateMedicationReminderStatus(
            @Path("motherId") int motherId,
            @Path("reminderId") int reminderId,
            @Query("status") String status
    );


    // MEDICAL REPORTS

    @GET("api/medical-reports/mother/{motherId}")
    Call<List<MedicalReport>> getMedicalReports(
            @Path("motherId") int motherId
    );

    @Multipart
    @POST("api/medical-reports/upload")
    Call<MedicalReport> uploadMedicalReport(
            @Part("motherId") RequestBody motherId,
            @Part("reportTitle") RequestBody reportTitle,
            @Part("description") RequestBody description,
            @Part MultipartBody.Part file
    );

    @Streaming
    @GET("api/medical-reports/{reportId}/file")
    Call<ResponseBody> downloadMedicalReportFile(
            @Path("reportId") int reportId,
            @Query("download") boolean download
    );

    @DELETE("api/medical-reports/{reportId}")
    Call<ResponseBody> deleteMedicalReport(
            @Path("reportId") int reportId
    );


    //  PREGNANCY SYMPTOMS

    @POST("api/symptoms")
    Call<Map<String, Object>> submitSymptom(
            @Body Map<String, Object> body
    );

    @GET("api/symptoms/mother/{motherId}")
    Call<List<SymptomReport>> getMotherSymptoms(
            @Path("motherId") int motherId
    );

    @GET("api/symptoms/midwife/assigned")
    Call<List<SymptomReport>> getMidwifeAssignedSymptoms();

    @PUT("api/symptoms/{symptomId}/review")
    Call<SymptomReport> reviewSymptom(
            @Path("symptomId") int symptomId,
            @Body Map<String, String> body
    );


    // ASSIGNED MIDWIFE

    @GET("api/mothers/{id}/assigned-midwife")
    Call<AssignedMidwifeResponse> getAssignedMidwife(
            @Path("id") int motherId
    );


    //  NOTIFICATIONS

    // Get notifications for a mother
    @GET("api/notifications/{motherId}")
    Call<List<NotificationItem>> getNotifications(
            @Path("motherId") int motherId
    );

    // Save notification
    @POST("api/notifications/save")
    Call<NotificationItem> saveNotification(
            @Query("motherId") int motherId,
            @Query("title") String title,
            @Query("message") String message,
            @Query("type") String type
    );

    // Mark notification as read
    @PUT("api/notifications/read/{notificationId}")
    Call<NotificationItem> markNotificationAsRead(
            @Path("notificationId") int notificationId
    );
}