package com.nibm.mothercare.service;

import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class MotherRegistrationService {

    private static final DateTimeFormatter DB_DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UserRepository userRepository;
    private final PregnantMotherRepository pregnantMotherRepository;
    private final PasswordEncoder passwordEncoder;

    public MotherRegistrationService(
            UserRepository userRepository,
            PregnantMotherRepository pregnantMotherRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.pregnantMotherRepository = pregnantMotherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PregnantMother registerMother(
            String name,
            String email,
            String password,
            String phone,
            String address,
            String dateOfBirth) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        String normalizedEmail = email.trim().toLowerCase();
        String cleanName = name.trim();
        String cleanPhone = phone.trim();
        String cleanAddress = trimToNull(address);
        String cleanDob = trimToNull(dateOfBirth);

        if (userRepository.findByEmail(normalizedEmail).isPresent()
                || pregnantMotherRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        String encodedPassword = passwordEncoder.encode(password);
        String now = LocalDateTime.now().format(DB_DATE_TIME_FMT);

        // Save user login record
        User user = new User();
        user.setName(cleanName);
        user.setEmail(normalizedEmail);
        user.setPassword(encodedPassword);
        user.setPhone(cleanPhone);
        user.setAddress(cleanAddress);
        user.setDateOfBirth(cleanDob);
        user.setRole("mother");
        user.setCreatedAt(now);

        User savedUser = userRepository.save(user);

        // Save pregnant_mother record
        PregnantMother mother = new PregnantMother();
        mother.setName(cleanName);
        mother.setEmail(normalizedEmail);
        mother.setPassword(encodedPassword);
        mother.setPhone(cleanPhone);
        mother.setAddress(cleanAddress);
        mother.setDateOfBirth(cleanDob);
        mother.setRegisteredAt(now);
        mother.setUser(savedUser);

        return pregnantMotherRepository.save(mother);
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
