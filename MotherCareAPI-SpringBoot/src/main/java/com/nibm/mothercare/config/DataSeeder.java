package com.nibm.mothercare.config;

import com.nibm.mothercare.entity.*;
import com.nibm.mothercare.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final MidwifeRepository midwifeRepository;
    private final PregnantMotherRepository motherRepository;
    private final PregnancyRepository pregnancyRepository;
    private final MotherAssignmentRepository assignmentRepository;
    private final AppointmentRepository appointmentRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final HealthRecordRepository healthRecordRepository;
    private final BabyGrowthRepository babyGrowthRepository;
    private final VaccinationRepository vaccinationRepository;
    private final MedicalReportRepository medicalReportRepository;
    private final ArticleRepository articleRepository;
    private final ExercisePlanRepository exercisePlanRepository;
    private final NutritionGuideRepository nutritionGuideRepository;
    private final NotificationRepository notificationRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      AdminRepository adminRepository,
                      DoctorRepository doctorRepository,
                      MidwifeRepository midwifeRepository,
                      PregnantMotherRepository motherRepository,
                      PregnancyRepository pregnancyRepository,
                      MotherAssignmentRepository assignmentRepository,
                      AppointmentRepository appointmentRepository,
                      DiagnosisRepository diagnosisRepository,
                      PrescriptionRepository prescriptionRepository,
                      HealthRecordRepository healthRecordRepository,
                      BabyGrowthRepository babyGrowthRepository,
                      VaccinationRepository vaccinationRepository,
                      MedicalReportRepository medicalReportRepository,
                      ArticleRepository articleRepository,
                      ExercisePlanRepository exercisePlanRepository,
                      NutritionGuideRepository nutritionGuideRepository,
                      NotificationRepository notificationRepository,
                      FeedbackRepository feedbackRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.midwifeRepository = midwifeRepository;
        this.motherRepository = motherRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.assignmentRepository = assignmentRepository;
        this.appointmentRepository = appointmentRepository;
        this.diagnosisRepository = diagnosisRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.healthRecordRepository = healthRecordRepository;
        this.babyGrowthRepository = babyGrowthRepository;
        this.vaccinationRepository = vaccinationRepository;
        this.medicalReportRepository = medicalReportRepository;
        this.articleRepository = articleRepository;
        this.exercisePlanRepository = exercisePlanRepository;
        this.nutritionGuideRepository = nutritionGuideRepository;
        this.notificationRepository = notificationRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Only seed if no admin exists
        if (adminRepository.count() > 0) {
            System.out.println("DataSeeder: Database already seeded. Skipping initial seeding.");
            return;
        }

        System.out.println("DataSeeder: Starting initial database seeding for MotherCarePlus...");

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String today = LocalDate.now().toString();

        // 1. Admin
        String adminPass = passwordEncoder.encode("admin123");
        User adminUser = new User();
        adminUser.setName("Dr. Nimal Wickramasinghe (Admin)");
        adminUser.setEmail("admin@mothercare.lk");
        adminUser.setPassword(adminPass);
        adminUser.setPhone("0771234567");
        adminUser.setRole("admin");
        adminUser.setCreatedAt(now);
        adminUser = userRepository.save(adminUser);

        Admin admin = new Admin();
        admin.setName(adminUser.getName());
        admin.setEmail(adminUser.getEmail());
        admin.setPassword(adminPass);
        admin.setPhone(adminUser.getPhone());
        admin.setCreatedAt(now);
        admin = adminRepository.save(admin);

        // 2. Doctors
        String docPass = passwordEncoder.encode("doctor123");

        User doc1User = new User();
        doc1User.setName("Dr. Anoma Wijesinghe");
        doc1User.setEmail("doctor@mothercare.lk");
        doc1User.setPassword(docPass);
        doc1User.setPhone("0772345678");
        doc1User.setRole("doctor");
        doc1User.setCreatedAt(now);
        doc1User = userRepository.save(doc1User);

        Doctor doc1 = new Doctor();
        doc1.setName("Dr. Anoma Wijesinghe");
        doc1.setEmail("doctor@mothercare.lk");
        doc1.setPassword(docPass);
        doc1.setPhone("0772345678");
        doc1.setSpecialization("Senior Consultant Obstetrician & Gynecologist");
        doc1.setUser(doc1User);
        doc1 = doctorRepository.save(doc1);

        User doc2User = new User();
        doc2User.setName("Dr. Kanishka Jayawardena");
        doc2User.setEmail("doctor2@mothercare.lk");
        doc2User.setPassword(docPass);
        doc2User.setPhone("0773456789");
        doc2User.setRole("doctor");
        doc2User.setCreatedAt(now);
        doc2User = userRepository.save(doc2User);

        Doctor doc2 = new Doctor();
        doc2.setName("Dr. Kanishka Jayawardena");
        doc2.setEmail("doctor2@mothercare.lk");
        doc2.setPassword(docPass);
        doc2.setPhone("0773456789");
        doc2.setSpecialization("Maternal-Fetal Medicine Specialist");
        doc2.setUser(doc2User);
        doc2 = doctorRepository.save(doc2);

        // 3. Midwives
        String midPass = passwordEncoder.encode("midwife123");

        User mid1User = new User();
        mid1User.setName("Nirmala Bandara");
        mid1User.setEmail("midwife@mothercare.lk");
        mid1User.setPassword(midPass);
        mid1User.setPhone("0714567890");
        mid1User.setRole("midwife");
        mid1User.setAddress("Colombo Central - Ward 4");
        mid1User.setCreatedAt(now);
        mid1User = userRepository.save(mid1User);

        Midwife mid1 = new Midwife();
        mid1.setName("Nirmala Bandara");
        mid1.setEmail("midwife@mothercare.lk");
        mid1.setPassword(midPass);
        mid1.setPhone("0714567890");
        mid1.setArea("Colombo Central - Ward 4");
        mid1.setUser(mid1User);
        mid1 = midwifeRepository.save(mid1);

        User mid2User = new User();
        mid2User.setName("Kanthi Samarasinghe");
        mid2User.setEmail("midwife2@mothercare.lk");
        mid2User.setPassword(midPass);
        mid2User.setPhone("0715678901");
        mid2User.setRole("midwife");
        mid2User.setAddress("Kandy Municipal - Zone B");
        mid2User.setCreatedAt(now);
        mid2User = userRepository.save(mid2User);

        Midwife mid2 = new Midwife();
        mid2.setName("Kanthi Samarasinghe");
        mid2.setEmail("midwife2@mothercare.lk");
        mid2.setPassword(midPass);
        mid2.setPhone("0715678901");
        mid2.setArea("Kandy Municipal - Zone B");
        mid2.setUser(mid2User);
        mid2 = midwifeRepository.save(mid2);

        // 4. Mothers & Pregnancies
        String motherPass = passwordEncoder.encode("mother123");

        // Mother 1
        PregnantMother m1 = createMotherWithUser("Dilani Kumari", "dilani@gmail.com", "0712233445",
                "142/A, Galle Road, Colombo 03", "1994-08-14", motherPass, now);
        Pregnancy p1 = createPregnancy(m1.getMotherId(), "2026-04-10", "2026-11-20", 24, "Active");
        assignMidwife(m1.getMotherId(), mid1.getMidwifeId(), "2026-04-15");

        // Mother 2 (High Risk)
        PregnantMother m2 = createMotherWithUser("Sachini Silva", "sachini@gmail.com", "0723344556",
                "58, High Level Road, Nugegoda", "1992-03-22", motherPass, now);
        Pregnancy p2 = createPregnancy(m2.getMotherId(), "2026-02-15", "2026-10-15", 32, "High Risk");
        assignMidwife(m2.getMotherId(), mid1.getMidwifeId(), "2026-02-20");

        // Mother 3
        PregnantMother m3 = createMotherWithUser("Kavindi Perera", "kavindi@gmail.com", "0774455667",
                "22/1, Temple Road, Maharagama", "1996-11-05", motherPass, now);
        Pregnancy p3 = createPregnancy(m3.getMotherId(), "2026-06-01", "2027-01-30", 16, "Active");
        assignMidwife(m3.getMotherId(), mid2.getMidwifeId(), "2026-06-05");

        // Mother 4 (High Risk)
        PregnantMother m4 = createMotherWithUser("Hiruni De Silva", "hiruni@gmail.com", "0785566778",
                "89, Kandy Road, Kiribathgoda", "1993-05-19", motherPass, now);
        Pregnancy p4 = createPregnancy(m4.getMotherId(), "2026-01-18", "2026-10-05", 36, "High Risk");
        assignMidwife(m4.getMotherId(), mid1.getMidwifeId(), "2026-01-25");

        // 5. Appointments
        Appointment a1 = createAppointment(m1.getMotherId(), doc1.getDoctorId(), today, "09:30 AM",
                "Routine 24-week ultrasound & anatomy review", "Confirmed");
        Appointment a2 = createAppointment(m2.getMotherId(), doc1.getDoctorId(), today, "11:00 AM",
                "High BP follow-up & Doppler scan", "Pending");
        Appointment a3 = createAppointment(m3.getMotherId(), doc2.getDoctorId(), LocalDate.now().plusDays(1).toString(), "02:00 PM",
                "First trimester anomaly screening & blood test", "Confirmed");
        Appointment a4 = createAppointment(m4.getMotherId(), doc1.getDoctorId(), LocalDate.now().minusDays(2).toString(), "10:00 AM",
                "36-week pre-delivery consultation & fetal monitoring", "Completed");
        Appointment a5 = createAppointment(m1.getMotherId(), doc2.getDoctorId(), LocalDate.now().plusDays(4).toString(), "04:00 PM",
                "Nutritional & gestational guidance consultation", "Pending");

        // 6. Diagnosis & Prescriptions for Appointment 4
        Diagnosis diag = new Diagnosis();
        diag.setAppointmentId(a4.getAppointmentId());
        diag.setDoctorId(doc1.getDoctorId());
        diag.setDiagnosis("Gestational hypertension with mild ankle edema. Fetal heart rate stable at 144 bpm. Amniotic fluid index normal.");
        diag.setNotes("Patient instructed to maintain daily BP log, reduce sodium intake, and elevate legs when resting. Follow up in 7 days.");
        diag.setDiagnosisDate(a4.getAppointmentDate());
        diag = diagnosisRepository.save(diag);

        createPrescription(diag.getDiagnosisId(), "Labetalol 100mg", "1 tablet", "Twice daily after meals", "14 days");
        createPrescription(diag.getDiagnosisId(), "Pregnancy Multivitamin + Folate", "1 capsule", "Once daily in the morning", "30 days");
        createPrescription(diag.getDiagnosisId(), "Calcium Carbonate 500mg", "1 tablet", "Once daily with food", "30 days");

        // 7. Health Records (Vitals)
        createHealthRecord(p1.getPregnancyId(), LocalDate.now().minusDays(10).toString(), 62.5, "118/78", 88.0, 2.8, "Good maternal vitals. Fetal movements felt regularly.");
        createHealthRecord(p2.getPregnancyId(), LocalDate.now().minusDays(3).toString(), 71.0, "142/92", 105.0, 2.5, "High BP noted. Urine test negative for protein. Advised bed rest.");
        createHealthRecord(p4.getPregnancyId(), LocalDate.now().minusDays(2).toString(), 68.4, "138/88", 94.0, 3.0, "Blood sugar controlled on diet. Recommended light walking.");

        // 8. Baby Growth
        createBabyGrowth(p1.getPregnancyId(), 16, 146.0, 11.6, "Normal growth trajectory.");
        createBabyGrowth(p1.getPregnancyId(), 20, 300.0, 25.6, "Anatomy scan confirmed all organs normal.");
        createBabyGrowth(p1.getPregnancyId(), 24, 600.0, 30.0, "Healthy baby weight and movement.");

        createBabyGrowth(p2.getPregnancyId(), 24, 610.0, 30.2, "Growth steady.");
        createBabyGrowth(p2.getPregnancyId(), 28, 1005.0, 37.6, "Good amniotic volume.");
        createBabyGrowth(p2.getPregnancyId(), 32, 1700.0, 42.4, "Baby head positioned downward (cephalic).");

        // 9. Vaccinations
        createVaccination(m1.getMotherId(), "Tetanus Toxoid 1", "2026-05-10", "2026-06-15", "Completed");
        createVaccination(m1.getMotherId(), "Tetanus Toxoid 2", "2026-06-15", "2026-11-01", "Completed");
        createVaccination(m2.getMotherId(), "Tetanus Toxoid 1", "2026-03-12", "2026-04-18", "Completed");
        createVaccination(m2.getMotherId(), "Influenza (Flu) Vaccine", "2026-04-05", "N/A", "Completed");

        // 10. Medical Reports
        createMedicalReport(doc1.getDoctorId(), m1.getMotherId(), "24-Week Anomaly Ultrasound Scan.pdf", "https://images.unsplash.com/photo-1516549655169-df83a0774514?w=400", "2026-09-20");
        createMedicalReport(doc1.getDoctorId(), m2.getMotherId(), "Fetal Doppler Ultrasound & Placental Flow.pdf", "https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=400", "2026-09-25");
        createMedicalReport(doc1.getDoctorId(), m4.getMotherId(), "Full Blood Count & Oral Glucose Tolerance Test.pdf", "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?w=400", "2026-09-28");

        // 11. Health Articles CMS
        createArticle(admin.getAdminId(), "Essential Nutrition and Hydration During the Second Trimester",
                "The second trimester is often called the golden period of pregnancy. Morning sickness usually diminishes, and your appetite returns. During this stage, your baby's bones, brain, and muscles develop rapidly. Key nutrients needed include Iron (to support the 50% increase in maternal blood volume), Calcium, Vitamin D, and Omega-3 fatty acids. Drink at least 2.5 to 3 liters of water daily to maintain optimal amniotic fluid levels.",
                "https://images.unsplash.com/photo-1498837167922-ddd27525d352?w=500", now);

        createArticle(admin.getAdminId(), "Recognizing the Warning Signs: When to Call Your Doctor Immediately",
                "While many aches and sensations are normal throughout pregnancy, certain symptoms warrant immediate medical evaluation. Contact your healthcare provider right away if you experience: sudden swelling of the face, hands, or feet; severe persistent headaches; vision disturbances such as flashing lights or spots; severe upper abdominal pain; fluid leakage or bleeding; or a noticeable decrease in baby movements after 28 weeks.",
                "https://images.unsplash.com/photo-1505751172876-fa1923c5c528?w=500", now);

        createArticle(admin.getAdminId(), "Safe Exercises and Gentle Pelvic Floor Routines for Expectant Mothers",
                "Staying physically active during pregnancy reduces lower back pain, eases labor, improves mood, and lowers the risk of gestational diabetes and pre-eclampsia. Recommended activities include brisk walking, prenatal swimming, gentle stationary cycling, and tailored prenatal yoga. Always warm up, avoid strenuous abdominal crunches and lying flat on your back after 20 weeks.",
                "https://images.unsplash.com/photo-1518611012118-696072aa579a?w=500", now);

        // 12. Exercise Plans
        createExercisePlan(admin.getAdminId(), "Gentle Pelvic Floor Strengthening (Kegels)",
                "Tighten the muscles you use to stop urination for 5 seconds, relax for 5 seconds. Repeat 10-15 times, 3 sessions daily. Helps prevent incontinence and prepares the birth canal.",
                "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=400", now);

        createExercisePlan(admin.getAdminId(), "Second Trimester Prenatal Yoga & Breathing",
                "Gentle cat-cow stretches, butterfly pose, and deep diaphragmatic breathing. Helps relieve lower back compression and calm the nervous system.",
                "https://images.unsplash.com/photo-1506126613408-eca07ce68773?w=400", now);

        // 13. Nutrition Guides
        createNutritionGuide(admin.getAdminId(), "Iron & Folate Rich Superfoods for Healthy Hemoglobin",
                "Include spinach, lentils, chickpeas, lean poultry, beetroot, and fortified oats in your meals. Pair iron-rich meals with Vitamin C (oranges, bell peppers) to boost absorption.",
                "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=400", now);

        createNutritionGuide(admin.getAdminId(), "Gestational Diabetes Meal Planning: Balancing Carbs & Proteins",
                "Distribute carbohydrates evenly across 3 meals and 2 snacks. Choose low-glycemic carbs like brown basmati, quinoa, and legumes paired with lean protein and fiber to avoid blood sugar spikes.",
                "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400", now);

        // 14. Notifications
        createNotification(m1.getMotherId(), "Clinic Appointment Reminder", "Your routine 24-week scan with Dr. Anoma Wijesinghe is scheduled for today at 09:30 AM.", "Appointment", now);
        createNotification(m2.getMotherId(), "High BP Advisory", "Please remember to record your morning and evening blood pressure and bring your log book to today's appointment.", "Urgent Alert", now);
        createNotification(0, "Maternity Care Workshop", "Join our free interactive prenatal breathing and newborn care workshop this Saturday at 10:00 AM.", "Broadcast", now);

        // 15. Feedbacks
        createFeedback(m1.getMotherId(), 5, "Dr. Anoma and midwife Nirmala have been absolute lifesavers throughout my second trimester! Highly recommend MotherCarePlus.", now);
        createFeedback(m2.getMotherId(), 5, "The instant alerts for my high risk blood pressure monitoring gave me peace of mind. Excellent hospital team.", now);
        createFeedback(m3.getMotherId(), 4, "Very clear consultation notes and easy to track test reports.", now);

        System.out.println("DataSeeder: Initial database seeding completed successfully!");
    }

    private PregnantMother createMotherWithUser(String name, String email, String phone, String address,
                                                String dob, String password, String now) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(password);
        u.setPhone(phone);
        u.setAddress(address);
        u.setDateOfBirth(dob);
        u.setRole("mother");
        u.setCreatedAt(now);
        u = userRepository.save(u);

        PregnantMother m = new PregnantMother();
        m.setName(name);
        m.setEmail(email);
        m.setPassword(password);
        m.setPhone(phone);
        m.setAddress(address);
        m.setDateOfBirth(dob);
        m.setRegisteredAt(now);
        m.setUser(u);
        return motherRepository.save(m);
    }

    private Pregnancy createPregnancy(Integer motherId, String start, String due, Integer week, String status) {
        Pregnancy p = new Pregnancy();
        p.setMotherId(motherId);
        p.setStartDate(start);
        p.setDueDate(due);
        p.setCurrentWeek(week);
        p.setStatus(status);
        return pregnancyRepository.save(p);
    }

    private void assignMidwife(Integer motherId, Integer midwifeId, String date) {
        MotherAssignment ma = new MotherAssignment();
        ma.setMotherId(motherId);
        ma.setMidwifeId(midwifeId);
        ma.setAssignedDate(date);
        ma.setStatus("Active");
        assignmentRepository.save(ma);
    }

    private Appointment createAppointment(Integer motherId, Integer docId, String date, String time, String reason, String status) {
        Appointment a = new Appointment();
        a.setMotherId(motherId);
        a.setDoctorId(docId);
        a.setAppointmentDate(date);
        a.setAppointmentTime(time);
        a.setReason(reason);
        a.setStatus(status);
        return appointmentRepository.save(a);
    }

    private void createPrescription(Integer diagId, String name, String dosage, String freq, String dur) {
        Prescription p = new Prescription();
        p.setDiagnosisId(diagId);
        p.setMedicineName(name);
        p.setDosage(dosage);
        p.setFrequency(freq);
        p.setDuration(dur);
        prescriptionRepository.save(p);
    }

    private void createHealthRecord(Integer pregId, String date, Double weight, String bp, Double sugar, Double water, String notes) {
        HealthRecord hr = new HealthRecord();
        hr.setPregnancyId(pregId);
        hr.setRecordDate(date);
        hr.setWeight(weight);
        hr.setBloodPressure(bp);
        hr.setBloodSugar(sugar);
        hr.setWaterIntake(water);
        hr.setNotes(notes);
        healthRecordRepository.save(hr);
    }

    private void createBabyGrowth(Integer pregId, Integer week, Double weight, Double length, String notes) {
        BabyGrowth bg = new BabyGrowth();
        bg.setPregnancyId(pregId);
        bg.setWeek(week);
        bg.setWeight(weight);
        bg.setLength(length);
        bg.setNotes(notes);
        babyGrowthRepository.save(bg);
    }

    private void createVaccination(Integer motherId, String name, String date, String nextDate, String status) {
        Vaccination v = new Vaccination();
        v.setMotherId(motherId);
        v.setVaccineName(name);
        v.setVaccinationDate(date);
        v.setNextDate(nextDate);
        v.setStatus(status);
        vaccinationRepository.save(v);
    }

    private void createMedicalReport(Integer docId, Integer motherId, String title, String file, String date) {
        MedicalReport r = new MedicalReport();
        r.setDoctorId(docId);
        r.setMotherId(motherId);
        r.setReportTitle(title);
        r.setReportFile(file);
        r.setUploadDate(date);
        medicalReportRepository.save(r);
    }

    private void createArticle(Integer adminId, String title, String content, String img, String now) {
        Article a = new Article();
        a.setAdminId(adminId);
        a.setTitle(title);
        a.setContent(content);
        a.setImageUrl(img);
        a.setCreatedAt(now);
        articleRepository.save(a);
    }

    private void createExercisePlan(Integer adminId, String title, String desc, String img, String now) {
        ExercisePlan ep = new ExercisePlan();
        ep.setAdminId(adminId);
        ep.setTitle(title);
        ep.setDescription(desc);
        ep.setImageUrl(img);
        ep.setCreatedAt(now);
        exercisePlanRepository.save(ep);
    }

    private void createNutritionGuide(Integer adminId, String title, String desc, String img, String now) {
        NutritionGuide ng = new NutritionGuide();
        ng.setAdminId(adminId);
        ng.setTitle(title);
        ng.setDescription(desc);
        ng.setImageUrl(img);
        ng.setCreatedAt(now);
        nutritionGuideRepository.save(ng);
    }

    private void createNotification(Integer motherId, String title, String msg, String type, String now) {
        Notification n = new Notification();
        n.setMotherId(motherId);
        n.setTitle(title);
        n.setMessage(msg);
        n.setType(type);
        n.setCreatedAt(now);
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    private void createFeedback(Integer motherId, Integer rating, String msg, String now) {
        Feedback f = new Feedback();
        f.setMotherId(motherId);
        f.setRating(rating);
        f.setMessage(msg);
        f.setCreatedAt(now);
        feedbackRepository.save(f);
    }
}
