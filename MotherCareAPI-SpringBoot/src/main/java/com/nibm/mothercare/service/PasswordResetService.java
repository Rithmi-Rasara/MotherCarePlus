package com.nibm.mothercare.service;

import com.nibm.mothercare.dto.ForgotPasswordRequest;
import com.nibm.mothercare.dto.ResetPasswordRequest;
import com.nibm.mothercare.entity.Admin;
import com.nibm.mothercare.entity.Doctor;
import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.entity.PasswordResetToken;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.repository.AdminRepository;
import com.nibm.mothercare.repository.DoctorRepository;
import com.nibm.mothercare.repository.MidwifeRepository;
import com.nibm.mothercare.repository.PasswordResetTokenRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int OTP_EXPIRY_MINUTES = 15;
    private static final int MAX_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final PregnantMotherRepository pregnantMotherRepository;
    private final MidwifeRepository midwifeRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean exposeDevOtp;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserRepository userRepository,
            PregnantMotherRepository pregnantMotherRepository,
            MidwifeRepository midwifeRepository,
            DoctorRepository doctorRepository,
            AdminRepository adminRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.reset.expose-dev-otp:true}") boolean exposeDevOtp) {
        this.userRepository = userRepository;
        this.pregnantMotherRepository = pregnantMotherRepository;
        this.midwifeRepository = midwifeRepository;
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.exposeDevOtp = exposeDevOtp;
    }

    @Transactional
    public Map<String, Object> requestPasswordReset(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        String inputPhone = request.getPhone() == null ? "" : request.getPhone().trim();

        if (email.isEmpty() || inputPhone.isEmpty()) {
            throw new IllegalArgumentException("Email and registered phone number are required");
        }

        List<String> registeredPhones = collectRegisteredPhones(email);
        if (registeredPhones.isEmpty()) {
            throw new IllegalArgumentException("No account found with that email address");
        }

        boolean hasAnyPhone = registeredPhones.stream().anyMatch(p -> p != null && !p.trim().isEmpty());
        if (!hasAnyPhone) {
            throw new IllegalArgumentException("No phone number is registered for this account. Please contact your administrator.");
        }

        boolean phoneMatched = registeredPhones.stream().anyMatch(p -> phonesMatch(p, inputPhone));
        if (!phoneMatched) {
            throw new IllegalArgumentException("Registered phone number does not match this account");
        }

        // Invalidate any previously issued unused tokens for this email
        List<PasswordResetToken> previous = tokenRepository.findByEmailAndUsedFalse(email);
        for (PasswordResetToken old : previous) {
            old.setUsed(true);
        }
        if (!previous.isEmpty()) {
            tokenRepository.saveAll(previous);
        }

        String otp = String.format("%06d", 100000 + secureRandom.nextInt(900000));
        LocalDateTime now = LocalDateTime.now();

        PasswordResetToken token = new PasswordResetToken();
        token.setEmail(email);
        token.setOtpHash(passwordEncoder.encode(otp));
        token.setCreatedAt(now);
        token.setExpiresAt(now.plusMinutes(OTP_EXPIRY_MINUTES));
        token.setUsed(false);
        token.setAttempts(0);
        tokenRepository.save(token);

        if (exposeDevOtp) {
            log.info("Password reset verification code issued for {} (expires in {} min): {}", email, OTP_EXPIRY_MINUTES, otp);
        } else {
            log.info("Password reset verification code issued for {} (expires in {} min)", email, OTP_EXPIRY_MINUTES);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Verification code generated. Enter the 6-digit code within " + OTP_EXPIRY_MINUTES + " minutes to reset your password.");
        response.put("expiresInMinutes", OTP_EXPIRY_MINUTES);
        if (exposeDevOtp) {
            response.put("verificationCode", otp);
        }
        return response;
    }

    @Transactional(noRollbackFor = IllegalArgumentException.class)
    public Map<String, Object> resetPassword(ResetPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        String otp = request.getOtp() == null ? "" : request.getOtp().trim();
        String newPassword = request.getNewPassword() == null ? "" : request.getNewPassword();

        if (email.isEmpty() || otp.isEmpty() || newPassword.isEmpty()) {
            throw new IllegalArgumentException("Email, verification code, and new password are required");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }

        PasswordResetToken token = tokenRepository
                .findTopByEmailOrderByCreatedAtDescTokenIdDesc(email)
                .orElseThrow(() -> new IllegalArgumentException("No active password reset request found. Please request a new code."));

        if (token.isUsed()) {
            throw new IllegalArgumentException("This verification code has already been used or invalidated. Please request a new code.");
        }
        if (LocalDateTime.now().isAfter(token.getExpiresAt())) {
            token.setUsed(true);
            tokenRepository.save(token);
            throw new IllegalArgumentException("Verification code has expired. Please request a new code.");
        }
        if (token.getAttempts() >= MAX_ATTEMPTS) {
            token.setUsed(true);
            tokenRepository.save(token);
            throw new IllegalArgumentException("Too many invalid attempts. Please request a new verification code.");
        }

        if (!passwordEncoder.matches(otp, token.getOtpHash())) {
            int attempts = token.getAttempts() + 1;
            token.setAttempts(attempts);
            if (attempts >= MAX_ATTEMPTS) {
                token.setUsed(true);
            }
            tokenRepository.save(token);
            int remaining = Math.max(0, MAX_ATTEMPTS - attempts);
            String msg = remaining > 0
                    ? "Invalid verification code (" + remaining + " attempts remaining)."
                    : "Too many invalid attempts. Please request a new verification code.";
            throw new IllegalArgumentException(msg);
        }

        String encoded = passwordEncoder.encode(newPassword);
        int updatedAccounts = updatePasswordsForEmail(email, encoded);
        if (updatedAccounts == 0) {
            throw new IllegalArgumentException("Account not found for email: " + email);
        }

        token.setUsed(true);
        tokenRepository.save(token);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Password reset successfully. You can now sign in with your new password.");
        return response;
    }

    private List<String> collectRegisteredPhones(String email) {
        List<String> phones = new ArrayList<>();
        Optional<User> userOpt = userRepository.findByEmail(email);
        userOpt.ifPresent(u -> phones.add(u.getPhone()));
        pregnantMotherRepository.findByEmail(email).ifPresent(m -> phones.add(m.getPhone()));
        midwifeRepository.findByEmail(email).ifPresent(m -> phones.add(m.getPhone()));
        doctorRepository.findByEmail(email).ifPresent(d -> phones.add(d.getPhone()));
        adminRepository.findByEmail(email).ifPresent(a -> phones.add(a.getPhone()));

        if (userOpt.isPresent()) {
            Integer userId = userOpt.get().getUserId();
            midwifeRepository.findByUser_UserId(userId).ifPresent(m -> phones.add(m.getPhone()));
            doctorRepository.findByUser_UserId(userId).ifPresent(d -> phones.add(d.getPhone()));
        }
        return phones;
    }

    private int updatePasswordsForEmail(String email, String encodedPassword) {
        int count = 0;

        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(encodedPassword);
            userRepository.save(user);
            count++;

            Integer userId = user.getUserId();
            Optional<Midwife> midByUser = midwifeRepository.findByUser_UserId(userId);
            if (midByUser.isPresent()) {
                Midwife m = midByUser.get();
                m.setPassword(encodedPassword);
                midwifeRepository.save(m);
            }
            Optional<Doctor> docByUser = doctorRepository.findByUser_UserId(userId);
            if (docByUser.isPresent()) {
                Doctor d = docByUser.get();
                d.setPassword(encodedPassword);
                doctorRepository.save(d);
            }
        }

        Optional<PregnantMother> motherOpt = pregnantMotherRepository.findByEmail(email);
        if (motherOpt.isPresent()) {
            PregnantMother mother = motherOpt.get();
            mother.setPassword(encodedPassword);
            pregnantMotherRepository.save(mother);
            count++;
        }

        Optional<Midwife> midwifeOpt = midwifeRepository.findByEmail(email);
        if (midwifeOpt.isPresent()) {
            Midwife midwife = midwifeOpt.get();
            midwife.setPassword(encodedPassword);
            midwifeRepository.save(midwife);
            count++;
        }

        Optional<Doctor> doctorOpt = doctorRepository.findByEmail(email);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            doctor.setPassword(encodedPassword);
            doctorRepository.save(doctor);
            count++;
        }

        Optional<Admin> adminOpt = adminRepository.findByEmail(email);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            admin.setPassword(encodedPassword);
            adminRepository.save(admin);
            count++;
        }

        return count;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private boolean phonesMatch(String stored, String input) {
        if (stored == null || input == null) return false;
        String a = stored.replaceAll("[^0-9]", "");
        String b = input.replaceAll("[^0-9]", "");
        if (a.isEmpty() || b.isEmpty()) return false;
        if (a.equals(b)) return true;
        // Support Sri Lankan +94 / 0 prefix equivalence (e.g. 94712233445 vs 0712233445)
        if (a.length() >= 9 && b.length() >= 9) {
            String tailA = a.substring(a.length() - 9);
            String tailB = b.substring(b.length() - 9);
            return tailA.equals(tailB);
        }
        return false;
    }
}
