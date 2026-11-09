package com.nibm.mothercare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nibm.mothercare.entity.*;
import com.nibm.mothercare.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MidwifeFeaturesIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PregnantMotherRepository motherRepository;
    @Autowired private MidwifeRepository midwifeRepository;
    @Autowired private PregnancyRepository pregnancyRepository;
    @Autowired private MotherAssignmentRepository assignmentRepository;
    @Autowired private HomeVisitRepository homeVisitRepository;
    @Autowired private HealthRecordRepository healthRecordRepository;
    @Autowired private PregnancyProgressRepository progressRepository;
    @Autowired private HealthAdviceRepository healthAdviceRepository;
    @Autowired private MidwifeNotificationRepository midwifeNotificationRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private PregnantMother mother1;
    private PregnantMother mother2;
    private Midwife midwife1;
    private Midwife midwife2;
    private MotherAssignment assignment1;
    private Pregnancy pregnancy1;

    @BeforeEach
    void setup() {
        cleanup();
        String pass = passwordEncoder.encode("Password123!");

        mother1 = createMother("Assigned Mother", "m1@test.lk", "0711111111", pass);
        mother2 = createMother("Other Mother", "m2@test.lk", "0722222222", pass);

        midwife1 = createMidwife("Midwife Alpha", "mw1@test.lk", "0714444444", "Colombo Ward 4", pass);
        midwife2 = createMidwife("Midwife Beta", "mw2@test.lk", "0715555555", "Kandy Zone B", pass);

        pregnancy1 = new Pregnancy();
        pregnancy1.setMotherId(mother1.getMotherId());
        pregnancy1.setStartDate(LocalDate.now().minusMonths(6).toString());
        pregnancy1.setDueDate(LocalDate.now().plusDays(10).toString());
        pregnancy1.setCurrentWeek(37);
        pregnancy1.setStatus("High Risk");
        pregnancy1 = pregnancyRepository.save(pregnancy1);

        Pregnancy pregnancy2 = new Pregnancy();
        pregnancy2.setMotherId(mother2.getMotherId());
        pregnancy2.setStartDate(LocalDate.now().minusMonths(4).toString());
        pregnancy2.setDueDate(LocalDate.now().plusMonths(4).toString());
        pregnancy2.setCurrentWeek(20);
        pregnancy2.setStatus("Active");
        pregnancyRepository.save(pregnancy2);

        assignment1 = new MotherAssignment();
        assignment1.setMotherId(mother1.getMotherId());
        assignment1.setMidwifeId(midwife1.getMidwifeId());
        assignment1.setAssignedDate(LocalDate.now().toString());
        assignment1.setStatus("Active");
        assignment1 = assignmentRepository.save(assignment1);

        MotherAssignment assignment2 = new MotherAssignment();
        assignment2.setMotherId(mother2.getMotherId());
        assignment2.setMidwifeId(midwife2.getMidwifeId());
        assignment2.setAssignedDate(LocalDate.now().toString());
        assignment2.setStatus("Active");
        assignmentRepository.save(assignment2);
    }

    @AfterEach
    void cleanup() {
        midwifeNotificationRepository.deleteAll();
        notificationRepository.deleteAll();
        healthAdviceRepository.deleteAll();
        progressRepository.deleteAll();
        homeVisitRepository.deleteAll();
        healthRecordRepository.deleteAll();
        pregnancyRepository.deleteAll();
        assignmentRepository.deleteAll();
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
        m.setPassword(encodedPass);
        m.setUser(u);
        return midwifeRepository.save(m);
    }

    private String loginToken(String email) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Password123!\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void midwifeDashboardPatientsProgressVisitsDeliveriesAdviceAndNotificationsWork() throws Exception {
        String mw1Token = loginToken("mw1@test.lk");
        String mw2Token = loginToken("mw2@test.lk");
        String mother1Token = loginToken("m1@test.lk");

        // 1. Dashboard shows real stats + midwife identity
        mockMvc.perform(get("/api/midwife/dashboard")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.midwife_name").value("Midwife Alpha"))
                .andExpect(jsonPath("$.total_patients").value(1))
                .andExpect(jsonPath("$.high_risk").value(1))
                .andExpect(jsonPath("$.expected_deliveries_count").value(1));

        // 2. Assigned mothers list returns only mother1 for midwife1
        mockMvc.perform(get("/api/midwife/patients")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Assigned Mother"));

        // 3. Cross-midwife access to mother2 is blocked (403)
        mockMvc.perform(get("/api/midwife/patients/" + mother2.getMotherId())
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isForbidden());

        // 4. Update pregnancy progress -> persists PregnancyProgress + HealthRecord + Pregnancy + Mother Notification
        mockMvc.perform(post("/api/midwife/patients/" + mother1.getMotherId() + "/pregnancy-progress")
                        .header("Authorization", "Bearer " + mw1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"weekNumber\":38,\"bloodPressure\":\"125/82\",\"weight\":68.5,\"observations\":\"Fetal movements strong\",\"status\":\"High Risk\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.progress.weekNumber").value(38));

        mockMvc.perform(get("/api/midwife/patients/" + mother1.getMotherId() + "/pregnancy-progress")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentWeek").value(38))
                .andExpect(jsonPath("$.progressHistory.length()").value(1));

        // 5. Record Home Visit with date, time, healthInfo, observations, advice, followUp
        String visitPayload = "{\"assignmentId\":" + assignment1.getAssignmentId()
                + ",\"visitDate\":\"" + LocalDate.now() + "\",\"visitTime\":\"10:30 AM\","
                + "\"observations\":\"BP checked at home\",\"healthInfo\":\"BP 125/82, Weight 68.5kg\","
                + "\"advice\":\"Rest and monitor movements\",\"followUp\":\"Revisit in 3 days\","
                + "\"pregnancyProgress\":\"Scheduled Home Visit\"}";

        mockMvc.perform(post("/api/midwife/visits")
                        .header("Authorization", "Bearer " + mw1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visitPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Midwife2 cannot record visit for Midwife1's assignment
        mockMvc.perform(post("/api/midwife/visits")
                        .header("Authorization", "Bearer " + mw2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(visitPayload))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/midwife/visits")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].follow_up").value("Revisit in 3 days"));

        // 6. Monitor & update Expected Delivery Date
        mockMvc.perform(get("/api/midwife/deliveries")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].approaching_delivery").value(true));

        String newDue = LocalDate.now().plusDays(5).toString();
        mockMvc.perform(put("/api/midwife/deliveries/" + pregnancy1.getPregnancyId())
                        .header("Authorization", "Bearer " + mw1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dueDate\":\"" + newDue + "\",\"status\":\"Approaching Delivery\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueDate").value(newDue));

        // 7. Provide Healthcare Advice -> saved & readable by assigned mother
        mockMvc.perform(post("/api/midwife/health-advice")
                        .header("Authorization", "Bearer " + mw1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motherId\":" + mother1.getMotherId()
                                + ",\"category\":\"Nutrition\",\"title\":\"Iron-Rich Diet\",\"description\":\"Include leafy greens and lentils daily.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Nutrition"));

        mockMvc.perform(get("/api/mothers/" + mother1.getMotherId() + "/health-advice")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Iron-Rich Diet"));

        // 8. Unified Health Records summary
        mockMvc.perform(get("/api/midwife/patients/" + mother1.getMotherId() + "/health-records-summary")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pregnancyProgress.length()").value(1))
                .andExpect(jsonPath("$.healthIndicators.length()").value(1))
                .andExpect(jsonPath("$.homeVisits.length()").value(1));

        // 9. Midwife Notifications include assignment, upcoming visit & approaching delivery
        MvcResult notifRes = mockMvc.perform(get("/api/midwife/notifications")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode notifArray = objectMapper.readTree(notifRes.getResponse().getContentAsString());
        assertThat(notifArray.size()).isGreaterThanOrEqualTo(2);

        int firstNotifId = notifArray.get(0).get("notificationId").asInt();
        mockMvc.perform(put("/api/midwife/notifications/" + firstNotifId + "/read")
                        .header("Authorization", "Bearer " + mw1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        // Mother role cannot access /api/midwife/patients
        mockMvc.perform(get("/api/midwife/patients")
                        .header("Authorization", "Bearer " + mother1Token))
                .andExpect(status().isForbidden());
    }
}
