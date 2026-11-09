package com.nibm.mothercare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nibm.mothercare.entity.Doctor;
import com.nibm.mothercare.entity.MedicalReport;
import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.entity.MotherAssignment;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.repository.AppointmentRepository;
import com.nibm.mothercare.repository.BabyGrowthRepository;
import com.nibm.mothercare.repository.DoctorRepository;
import com.nibm.mothercare.repository.MedicalReportRepository;
import com.nibm.mothercare.repository.MidwifeRepository;
import com.nibm.mothercare.repository.MotherAssignmentRepository;
import com.nibm.mothercare.repository.NotificationRepository;
import com.nibm.mothercare.repository.PregnancyRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.SymptomReportRepository;
import com.nibm.mothercare.repository.UserRepository;

import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MotherFeaturesIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PregnantMotherRepository motherRepository;
    @Autowired private MidwifeRepository midwifeRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private MotherAssignmentRepository assignmentRepository;
    @Autowired private MedicalReportRepository medicalReportRepository;
    @Autowired private SymptomReportRepository symptomReportRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private BabyGrowthRepository babyGrowthRepository;
    @Autowired private PregnancyRepository pregnancyRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private PregnantMother mother1;
    private PregnantMother mother2;
    private Midwife midwife1;
    private Midwife midwife2;
    private Doctor doctor1;

    @BeforeEach
    void setup() {
        appointmentRepository.deleteAll();
        babyGrowthRepository.deleteAll();
        pregnancyRepository.deleteAll();
        symptomReportRepository.deleteAll();
        medicalReportRepository.deleteAll();
        notificationRepository.deleteAll();
        assignmentRepository.deleteAll();
        doctorRepository.deleteAll();
        midwifeRepository.deleteAll();
        motherRepository.deleteAll();
        userRepository.deleteAll();

        String pass = passwordEncoder.encode("Password123!");

        mother1 = createMother("Mother One", "mother1@test.lk", "0711111111", pass);
        mother2 = createMother("Mother Two", "mother2@test.lk", "0722222222", pass);

        midwife1 = createMidwife("Midwife One", "midwife1@test.lk", "0714567890", "Colombo Ward 4", pass);
        midwife2 = createMidwife("Midwife Two", "midwife2@test.lk", "0715678901", "Kandy Zone B", pass);

        doctor1 = createDoctor("Dr. Tester", "doctor@test.lk", pass);

        // Assign mother1 -> midwife1; leave mother2 unassigned
        MotherAssignment ma = new MotherAssignment();
        ma.setMotherId(mother1.getMotherId());
        ma.setMidwifeId(midwife1.getMidwifeId());
        ma.setAssignedDate("2026-10-01");
        ma.setStatus("Active");
        assignmentRepository.save(ma);
    }

    @AfterEach
    void cleanup() {
        appointmentRepository.deleteAll();
        babyGrowthRepository.deleteAll();
        pregnancyRepository.deleteAll();
        symptomReportRepository.deleteAll();
        medicalReportRepository.deleteAll();
        notificationRepository.deleteAll();
        assignmentRepository.deleteAll();
        doctorRepository.deleteAll();
        midwifeRepository.deleteAll();
        motherRepository.deleteAll();
        userRepository.deleteAll();
    }

    private PregnantMother createMother(String name, String email, String phone, String encodedPass) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setPassword(encodedPass);
        u.setRole("mother");
        u = userRepository.save(u);

        PregnantMother pm = new PregnantMother();
        pm.setName(name);
        pm.setEmail(email);
        pm.setPhone(phone);
        pm.setPassword(encodedPass);
        pm.setUser(u);
        return motherRepository.save(pm);
    }

    private Midwife createMidwife(String name, String email, String phone, String area, String encodedPass) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPhone(phone);
        u.setAddress(area);
        u.setPassword(encodedPass);
        u.setRole("midwife");
        u = userRepository.save(u);

        Midwife m = new Midwife();
        m.setName(name);
        m.setEmail(email);
        m.setPhone(phone);
        m.setArea(area);
        m.setProfileImage("https://example.com/midwife1.jpg");
        m.setPassword(encodedPass);
        m.setUser(u);
        return midwifeRepository.save(m);
    }

    private Doctor createDoctor(String name, String email, String encodedPass) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encodedPass);
        u.setRole("doctor");
        u = userRepository.save(u);

        Doctor d = new Doctor();
        d.setName(name);
        d.setEmail(email);
        d.setSpecialization("Obstetrics");
        d.setPassword(encodedPass);
        d.setUser(u);
        return doctorRepository.save(d);
    }

    private String loginAndGetToken(String email) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"Password123!\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void motherMedicalReportUploadViewDownloadAndAccessControl() throws Exception {
        String mother1Token = loginAndGetToken("mother1@test.lk");
        String mother2Token = loginAndGetToken("mother2@test.lk");

        // Valid PDF upload
        byte[] pdfBytes = "%PDF-1.4\n%TestPDF\n".getBytes();
        MockMultipartFile validPdf = new MockMultipartFile(
                "file", "blood_test.pdf", "application/pdf", pdfBytes);

        MvcResult uploadRes = mockMvc.perform(multipart("/api/medical-reports/upload")
                        .file(validPdf)
                        .param("motherId", String.valueOf(mother1.getMotherId()))
                        .param("reportTitle", "Full Blood Count")
                        .param("description", "Routine second trimester CBC")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportTitle").value("Full Blood Count"))
                .andExpect(jsonPath("$.description").value("Routine second trimester CBC"))
                .andExpect(jsonPath("$.fileType").value("PDF"))
                .andExpect(jsonPath("$.uploadedBy").value("MOTHER"))
                .andReturn();

        JsonNode uploadedJson = objectMapper.readTree(uploadRes.getResponse().getContentAsString());
        int reportId = uploadedJson.get("reportId").asInt();

        // Mother 1 lists and downloads her own report
        mockMvc.perform(get("/api/medical-reports/mother/" + mother1.getMotherId())
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reportTitle").value("Full Blood Count"));

        mockMvc.perform(get("/api/medical-reports/" + reportId + "/file?download=true")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")));

        // Mother 2 cannot access or upload to Mother 1's reports -> 403 Forbidden
        mockMvc.perform(get("/api/medical-reports/mother/" + mother1.getMotherId())
                        .header("Authorization", "Bearer " + mother2Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/medical-reports/" + reportId + "/file")
                        .header("Authorization", "Bearer " + mother2Token))
                .andExpect(status().isForbidden());

        // Invalid extension (.txt) rejected -> 400 Bad Request
        MockMultipartFile txtFile = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "hello".getBytes());
        mockMvc.perform(multipart("/api/medical-reports/upload")
                        .file(txtFile)
                        .param("motherId", String.valueOf(mother1.getMotherId()))
                        .param("reportTitle", "Invalid Txt")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Spoofed .pdf with non-PDF bytes rejected -> 400 Bad Request
        MockMultipartFile fakePdf = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", "not-a-pdf".getBytes());
        mockMvc.perform(multipart("/api/medical-reports/upload")
                        .file(fakePdf)
                        .param("motherId", String.valueOf(mother1.getMotherId()))
                        .param("reportTitle", "Fake PDF")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isBadRequest());

        // Valid PNG image upload works
        byte[] pngBytes = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        MockMultipartFile validPng = new MockMultipartFile(
                "file", "scan.png", "image/png", pngBytes);
        mockMvc.perform(multipart("/api/medical-reports/upload")
                        .file(validPng)
                        .param("motherId", String.valueOf(mother1.getMotherId()))
                        .param("reportTitle", "Ultrasound Image")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileType").value("PNG"));

        // External URL report downloads cleanly via /file?download=true instead of HTTP 400
        byte[] fakeJpg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(
                new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/scan.jpg", exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "image/jpeg");
            exchange.sendResponseHeaders(200, fakeJpg.length);
            exchange.getResponseBody().write(fakeJpg);
            exchange.close();
        });
        server.start();
        try {
            MedicalReport extReport = new MedicalReport();
            extReport.setDoctorId(doctor1.getDoctorId());
            extReport.setMotherId(mother1.getMotherId());
            extReport.setReportTitle("External Ultrasound Scan");
            extReport.setReportFile("http://127.0.0.1:" + server.getAddress().getPort() + "/scan.jpg");
            extReport.setUploadDate("2026-12-01");
            extReport = medicalReportRepository.save(extReport);

            mockMvc.perform(get("/api/medical-reports/" + extReport.getReportId() + "/file?download=true")
                            .header("Authorization", "Bearer " + mother1Token))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Type", org.hamcrest.Matchers.containsString("image/jpeg")))
                    .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void symptomReportingAndAuthorizationAcrossMotherMidwifeDoctor() throws Exception {
        String mother1Token = loginAndGetToken("mother1@test.lk");
        String mother2Token = loginAndGetToken("mother2@test.lk");
        String midwife1Token = loginAndGetToken("midwife1@test.lk");
        String midwife2Token = loginAndGetToken("midwife2@test.lk");
        String doctorToken = loginAndGetToken("doctor@test.lk");

        // Mother 1 submits a Severe symptom
        String severePayload = """
                {
                  "motherId": %d,
                  "symptomName": "Severe Headache",
                  "description": "Persistent throbbing headache with blurred vision since morning",
                  "severity": "Severe",
                  "reportedDate": "2026-12-02"
                }
                """.formatted(mother1.getMotherId());

        MvcResult submitRes = mockMvc.perform(post("/api/symptoms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(severePayload)
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.symptomReport.severity").value("Severe"))
                .andExpect(jsonPath("$.advisoryMessage").value(org.hamcrest.Matchers.containsString("immediate medical attention")))
                .andReturn();

        int symptomId = objectMapper.readTree(submitRes.getResponse().getContentAsString())
                .get("symptomReport").get("symptomId").asInt();

        // Urgent notification was created for Mother 1
        assertThat(notificationRepository.findByMotherIdOrderByCreatedAtDesc(mother1.getMotherId()))
                .anyMatch(n -> "Urgent Alert".equals(n.getType()));

        // Mother 1 sees her own symptom
        mockMvc.perform(get("/api/symptoms/mother/" + mother1.getMotherId())
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symptomName").value("Severe Headache"));

        // Mother 2 cannot see Mother 1's symptoms -> 403 Forbidden
        mockMvc.perform(get("/api/symptoms/mother/" + mother1.getMotherId())
                        .header("Authorization", "Bearer " + mother2Token))
                .andExpect(status().isForbidden());

        // Assigned Midwife 1 can view Mother 1's symptoms and mark as Reviewed
        mockMvc.perform(get("/api/symptoms/midwife/assigned")
                        .header("Authorization", "Bearer " + midwife1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].motherName").value("Mother One"))
                .andExpect(jsonPath("$[0].severity").value("Severe"));

        mockMvc.perform(put("/api/symptoms/" + symptomId + "/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notes\":\"Advised immediate clinic BP check\"}")
                        .header("Authorization", "Bearer " + midwife1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Reviewed"));

        // Unassigned Midwife 2 cannot access Mother 1's symptoms -> 403 Forbidden, and assigned list is empty
        mockMvc.perform(get("/api/symptoms/mother/" + mother1.getMotherId())
                        .header("Authorization", "Bearer " + midwife2Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/symptoms/midwife/assigned")
                        .header("Authorization", "Bearer " + midwife2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        // Doctor can see symptoms in /api/symptoms/doctor and in Patient Dossier
        mockMvc.perform(get("/api/symptoms/doctor?motherId=" + mother1.getMotherId())
                        .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("Reviewed"));

        mockMvc.perform(get("/api/doctor/patients/" + mother1.getMotherId() + "/dossier")
                        .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symptomReports[0].symptomName").value("Severe Headache"));
    }

    @Test
    void assignedMidwifeDetailsAndEmptyState() throws Exception {
        String mother1Token = loginAndGetToken("mother1@test.lk");
        String mother2Token = loginAndGetToken("mother2@test.lk");

        // Mother 1 has assigned midwife1
        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/assigned-midwife")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assigned").value(true))
                .andExpect(jsonPath("$.name").value("Midwife One"))
                .andExpect(jsonPath("$.phone").value("0714567890"))
                .andExpect(jsonPath("$.email").value("midwife1@test.lk"))
                .andExpect(jsonPath("$.area").value("Colombo Ward 4"))
                .andExpect(jsonPath("$.profileImage").value("https://example.com/midwife1.jpg"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // Mother 2 has no assigned midwife -> empty state payload
        mockMvc.perform(get("/api/mothers/" + mother2.getMotherId() + "/assigned-midwife")
                        .header("Authorization", "Bearer " + mother2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assigned").value(false));

        // Mother 2 cannot query Mother 1's assigned midwife -> 403 Forbidden
        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/assigned-midwife")
                        .header("Authorization", "Bearer " + mother2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    void motherDashboardReturnsEarliestUpcomingAppointment() throws Exception {
        String mother1Token = loginAndGetToken("mother1@test.lk");

        // Before booking -> hasNextAppointment is false
        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/dashboard")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasNextAppointment").value(false));

        String laterDate = LocalDate.now().plusDays(10).toString();
        String soonerDate = LocalDate.now().plusDays(3).toString();

        mockMvc.perform(post("/api/mothers/" + mother1.getMotherId() + "/appointments")
                        .header("Authorization", "Bearer " + mother1Token)
                        .param("doctorId", String.valueOf(doctor1.getDoctorId()))
                        .param("appointmentDate", laterDate)
                        .param("appointmentTime", "14:00")
                        .param("reason", "Followup Scan"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/mothers/" + mother1.getMotherId() + "/appointments")
                        .header("Authorization", "Bearer " + mother1Token)
                        .param("doctorId", String.valueOf(doctor1.getDoctorId()))
                        .param("appointmentDate", soonerDate)
                        .param("appointmentTime", "09:30")
                        .param("reason", "Routine Checkup"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/dashboard")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasNextAppointment").value(true))
                .andExpect(jsonPath("$.nextAppointmentType").value("DOCTOR"))
                .andExpect(jsonPath("$.nextAppointmentDoctor").value("Dr. Tester (Obstetrics)"))
                .andExpect(jsonPath("$.nextAppointmentDate").value(soonerDate))
                .andExpect(jsonPath("$.nextAppointmentTime").value("09:30"));
    }

    @Test
    void motherDashboardUpdatesBabyGrowthFromDoctorWebEntry() throws Exception {
        String mother1Token = loginAndGetToken("mother1@test.lk");
        String doctorToken = loginAndGetToken("doctor@test.lk");

        // Initial dashboard call auto-creates default pregnancy at week 12 with no baby growth yet
        MvcResult initialRes = mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/dashboard")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasBabyGrowth").value(false))
                .andExpect(jsonPath("$.currentWeek").value(12))
                .andExpect(jsonPath("$.babySizeFruit").value("Lime"))
                .andReturn();

        int pregnancyId = objectMapper.readTree(initialRes.getResponse().getContentAsString())
                .get("pregnancyId").asInt();

        // Doctor records baby growth from Web (/api/doctor/baby-growth)
        String firstGrowthPayload = """
                {
                  "pregnancyId": %d,
                  "week": 26,
                  "weight": 900.0,
                  "length": 35.6,
                  "notes": "Ultrasound scan normal"
                }
                """.formatted(pregnancyId);

        mockMvc.perform(post("/api/doctor/baby-growth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstGrowthPayload)
                        .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.week").value(26));

        // Mother dashboard immediately reflects the doctor's baby growth and updated week
        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/dashboard")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasBabyGrowth").value(true))
                .andExpect(jsonPath("$.currentWeek").value(26))
                .andExpect(jsonPath("$.babyGrowthWeek").value(26))
                .andExpect(jsonPath("$.babyWeight").value(900.0))
                .andExpect(jsonPath("$.babyLength").value(35.6))
                .andExpect(jsonPath("$.babyGrowthNotes").value("Ultrasound scan normal"))
                .andExpect(jsonPath("$.babySizeFruit").value("Eggplant"));

        // Doctor logs an updated measurement for the same week -> latest entry is returned
        String updatedGrowthPayload = """
                {
                  "pregnancyId": %d,
                  "week": 26,
                  "weight": 950.0,
                  "length": 36.2,
                  "notes": "Updated ultrasound measurement"
                }
                """.formatted(pregnancyId);

        mockMvc.perform(post("/api/doctor/baby-growth")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedGrowthPayload)
                        .header("Authorization", "Bearer " + doctorToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/dashboard")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.babyWeight").value(950.0))
                .andExpect(jsonPath("$.babyLength").value(36.2))
                .andExpect(jsonPath("$.babyGrowthNotes").value("Updated ultrasound measurement"));
    }
}
