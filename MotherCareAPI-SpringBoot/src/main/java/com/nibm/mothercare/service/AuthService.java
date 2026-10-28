package com.nibm.mothercare.service;

import com.nibm.mothercare.dto.LoginRequest;
import com.nibm.mothercare.dto.LoginResponse;
import com.nibm.mothercare.dto.UserDto;
import com.nibm.mothercare.entity.Admin;
import com.nibm.mothercare.entity.Doctor;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.repository.AdminRepository;
import com.nibm.mothercare.repository.DoctorRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.UserRepository;
import com.nibm.mothercare.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service for user authentication.
 * Supports Admin, Doctor, Midwife, and Mother logins using BCrypt-only password verification and JWT tokens.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final PregnantMotherRepository pregnantMotherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       DoctorRepository doctorRepository,
                       AdminRepository adminRepository,
                       PregnantMotherRepository pregnantMotherRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
        this.pregnantMotherRepository = pregnantMotherRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().trim().isEmpty() ||
            request.getPassword() == null || request.getPassword().isEmpty()) {
            return new LoginResponse(false, "Email and password are required");
        }

        String email = request.getEmail().trim();
        Optional<User> optionalUser = userRepository.findByEmail(email);

        // If not found in user table, check admin / doctor tables
        if (optionalUser.isEmpty()) {
            Optional<Admin> optionalAdmin = adminRepository.findByEmail(email);
            if (optionalAdmin.isPresent()) {
                Admin admin = optionalAdmin.get();
                if (verifyPassword(request.getPassword(), admin.getPassword())) {
                    UserDto userDto = new UserDto();
                    userDto.setUser_id(admin.getAdminId());
                    userDto.setAdmin_id(admin.getAdminId());
                    userDto.setName(admin.getName());
                    userDto.setEmail(admin.getEmail());
                    userDto.setPhone(admin.getPhone());
                    userDto.setPhotoUrl(admin.getPhotoUrl());
                    userDto.setRole("admin");
                    userDto.setCreated_at(admin.getCreatedAt());
                    String token = jwtService.generateToken(admin.getEmail(), "ADMIN", admin.getAdminId());
                    return new LoginResponse(true, "Login successful", token, userDto);
                }
            }

            Optional<Doctor> optionalDoc = doctorRepository.findByEmail(email);
            if (optionalDoc.isPresent()) {
                Doctor doc = optionalDoc.get();
                if (verifyPassword(request.getPassword(), doc.getPassword())) {
                    UserDto userDto = new UserDto();
                    userDto.setUser_id(doc.getDoctorId());
                    userDto.setDoctor_id(doc.getDoctorId());
                    userDto.setName(doc.getName());
                    userDto.setEmail(doc.getEmail());
                    userDto.setPhone(doc.getPhone());
                    userDto.setSpecialization(doc.getSpecialization());
                    userDto.setPhotoUrl(doc.getPhotoUrl());
                    userDto.setRole("doctor");
                    String token = jwtService.generateToken(doc.getEmail(), "DOCTOR", doc.getDoctorId());
                    return new LoginResponse(true, "Login successful", token, userDto);
                }
            }

            return new LoginResponse(false, "Invalid email or password");
        }

        User user = optionalUser.get();
        if (!verifyPassword(request.getPassword(), user.getPassword())) {
            return new LoginResponse(false, "Invalid email or password");
        }

        UserDto userDto = new UserDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getAddress(),
                user.getDateOfBirth(),
                user.getRole(),
                user.getCreatedAt()
        );

        if ("doctor".equalsIgnoreCase(user.getRole())) {
            doctorRepository.findByEmail(user.getEmail()).ifPresent(doc -> {
                userDto.setDoctor_id(doc.getDoctorId());
                userDto.setSpecialization(doc.getSpecialization());
                userDto.setPhotoUrl(doc.getPhotoUrl());
            });
            if (userDto.getDoctor_id() == null) {
                doctorRepository.findByUser_UserId(user.getUserId()).ifPresent(doc -> {
                    userDto.setDoctor_id(doc.getDoctorId());
                    userDto.setSpecialization(doc.getSpecialization());
                    userDto.setPhotoUrl(doc.getPhotoUrl());
                });
            }
        } else if ("admin".equalsIgnoreCase(user.getRole())) {
            adminRepository.findByEmail(user.getEmail()).ifPresent(admin -> {
                userDto.setAdmin_id(admin.getAdminId());
                userDto.setPhotoUrl(admin.getPhotoUrl());
            });
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole(), user.getUserId());
        LoginResponse loginResponse = new LoginResponse(true, "Login successful", token, userDto);

        // For MOTHER / PREGNANT_MOTHER roles, include motherId from pregnant_mother table
        String role = user.getRole();
        if (role != null && (role.equalsIgnoreCase("MOTHER") || role.equalsIgnoreCase("PREGNANT_MOTHER"))) {
            pregnantMotherRepository.findByEmail(user.getEmail()).ifPresent(pm ->
                    loginResponse.setMotherId(pm.getMotherId())
            );
        }

        return loginResponse;
    }

    /**
     * BCrypt-only password verification. Plain-text passwords are never accepted.
     */
    private boolean verifyPassword(String rawPassword, String storedPassword) {
        if (storedPassword == null || rawPassword == null) return false;
        if (!storedPassword.startsWith("$2")) return false;
        return passwordEncoder.matches(rawPassword, storedPassword);
    }
}
