package com.nibm.mothercare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nibm.mothercare.entity.Doctor;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.repository.DoctorRepository;
import com.nibm.mothercare.repository.PasswordResetTokenRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.UserRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAndAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PregnantMotherRepository motherRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setup() {
        passwordResetTokenRepository.deleteAll();
        doctorRepository.deleteAll();
        motherRepository.deleteAll();
        userRepository.deleteAll();

        // Seed Admin with BCrypt
        User admin = new User();
        admin.setName("Admin User");
        admin.setEmail("admin@test.lk");
        admin.setPassword(passwordEncoder.encode("StrongAdminPass1!"));
        admin.setRole("admin");
        userRepository.save(admin);

        // Seed Doctor with BCrypt
        String docPass = passwordEncoder.encode("StrongDocPass1!");
        User docUser = new User();
        docUser.setName("Dr. Test");
        docUser.setEmail("doctor@test.lk");
        docUser.setPassword(docPass);
        docUser.setRole("doctor");
        docUser = userRepository.save(docUser);

        Doctor doc = new Doctor();
        doc.setName("Dr. Test");
        doc.setEmail("doctor@test.lk");
        doc.setSpecialization("Obstetrics");
        doc.setPassword(docPass);
        doc.setUser(docUser);
        doctorRepository.save(doc);

        // Seed Legacy Plain-Text User (must be rejected by BCrypt-only AuthService)
        User legacyUser = new User();
        legacyUser.setName("Legacy Plaintext");
        legacyUser.setEmail("legacy@test.lk");
        legacyUser.setPassword("plaintext123");
        legacyUser.setRole("admin");
        userRepository.save(legacyUser);
    }

    @Test
    void privateEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/api/doctor/stats"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicContentEndpointIsAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk());
    }

    @Test
    void plainTextPasswordIsRejected() throws Exception {
        String body = "{\"email\":\"legacy@test.lk\",\"password\":\"plaintext123\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void jwtLoginAndRoleBasedAuthorizationWork() throws Exception {
        // 1. Login as Doctor -> receive JWT token
        String docLogin = "{\"email\":\"doctor@test.lk\",\"password\":\"StrongDocPass1!\"}";
        MvcResult docRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(docLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String docToken = objectMapper.readTree(docRes.getResponse().getContentAsString()).get("token").asText();

        // Doctor cannot access Admin endpoints -> 403 Forbidden
        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + docToken))
                .andExpect(status().isForbidden());

        // Doctor can access Doctor endpoints -> 200 OK
        mockMvc.perform(get("/api/doctor/stats")
                        .header("Authorization", "Bearer " + docToken))
                .andExpect(status().isOk());

        // 2. Login as Admin -> receive JWT token
        String adminLogin = "{\"email\":\"admin@test.lk\",\"password\":\"StrongAdminPass1!\"}";
        MvcResult adminRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String adminToken = objectMapper.readTree(adminRes.getResponse().getContentAsString()).get("token").asText();

        // Admin can access Admin stats & doctors, and password hash is NEVER leaked
        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        MvcResult doctorsRes = mockMvc.perform(get("/api/admin/doctors")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();

        String doctorsJson = doctorsRes.getResponse().getContentAsString();
        assertThat(doctorsJson).doesNotContain("password");
        assertThat(doctorsJson).doesNotContain("$2a$");
    }

    @Test
    void motherRegistrationValidatesAndEncodesPasswordWithBcrypt() throws Exception {
        // Invalid payload -> 400 Bad Request
        String invalidBody = "{\"name\":\"\",\"email\":\"bad-email\",\"password\":\"123\",\"phone\":\"\"}";
        mockMvc.perform(post("/api/mothers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.email").exists());

        // Valid payload -> 200 OK, BCrypt-encoded in DB, password not in JSON response
        String validBody = "{\"name\":\"Kasuni Perera\",\"email\":\"kasuni@test.lk\",\"password\":\"Secret123!\",\"phone\":\"0771122334\",\"address\":\"Colombo\"}";
        MvcResult regRes = mockMvc.perform(post("/api/mothers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isOk())
                .andReturn();

        String regJson = regRes.getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(regJson);
        assertThat(node.has("password")).isFalse();

        PregnantMother saved = motherRepository.findByEmail("kasuni@test.lk").orElseThrow();
        assertThat(saved.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("Secret123!", saved.getPassword())).isTrue();
    }

    @Test
    void forgotAndResetPasswordFlowWorksEndToEnd() throws Exception {
        // Register a mother
        String regBody = "{\"name\":\"Nethmi Silva\",\"email\":\"nethmi@test.lk\",\"password\":\"OldPass123!\",\"phone\":\"0779988776\",\"address\":\"Galle\"}";
        mockMvc.perform(post("/api/mothers/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(regBody))
                .andExpect(status().isOk());

        // 1. Mismatched phone number must be rejected
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"phone\":\"0710000000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // 2. Valid email + phone (+94 equivalence) issues a 6-digit verification code
        MvcResult forgotRes = mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"phone\":\"+94779988776\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.verificationCode").isNotEmpty())
                .andReturn();

        String otp = objectMapper.readTree(forgotRes.getResponse().getContentAsString())
                .get("verificationCode").asText();
        assertThat(otp).matches("\\d{6}");

        // 3. Wrong OTP fails
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"otp\":\"000000\",\"newPassword\":\"NewPass456!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // 4. Correct OTP resets password in both User and PregnantMother
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"otp\":\"" + otp + "\",\"newPassword\":\"NewPass456!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // 5. Reusing same OTP is rejected
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"otp\":\"" + otp + "\",\"newPassword\":\"Another789!\"}"))
                .andExpect(status().isBadRequest());

        // 6. Old password fails, new password succeeds
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"password\":\"OldPass123!\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nethmi@test.lk\",\"password\":\"NewPass456!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.token").isNotEmpty());

        PregnantMother updatedMother = motherRepository.findByEmail("nethmi@test.lk").orElseThrow();
        assertThat(passwordEncoder.matches("NewPass456!", updatedMother.getPassword())).isTrue();
    }
}
