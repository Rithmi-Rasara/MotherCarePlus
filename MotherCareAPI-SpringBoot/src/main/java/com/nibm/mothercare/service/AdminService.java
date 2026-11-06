package com.nibm.mothercare.service;

import com.nibm.mothercare.dto.AdminStatsDto;
import com.nibm.mothercare.dto.AppointmentDto;
import com.nibm.mothercare.dto.MotherDto;
import com.nibm.mothercare.entity.*;
import com.nibm.mothercare.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final PregnantMotherRepository motherRepository;
    private final DoctorRepository doctorRepository;
    private final MidwifeRepository midwifeRepository;
    private final AppointmentRepository appointmentRepository;
    private final PregnancyRepository pregnancyRepository;
    private final MotherAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final MidwifeNotificationService midwifeNotificationService;

    public AdminService(PregnantMotherRepository motherRepository,
                        DoctorRepository doctorRepository,
                        MidwifeRepository midwifeRepository,
                        AppointmentRepository appointmentRepository,
                        PregnancyRepository pregnancyRepository,
                        MotherAssignmentRepository assignmentRepository,
                        UserRepository userRepository,
                        AdminRepository adminRepository,
                        PasswordEncoder passwordEncoder,
                        MidwifeNotificationService midwifeNotificationService) {
        this.motherRepository = motherRepository;
        this.doctorRepository = doctorRepository;
        this.midwifeRepository = midwifeRepository;
        this.appointmentRepository = appointmentRepository;
        this.pregnancyRepository = pregnancyRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.midwifeNotificationService = midwifeNotificationService;
    }

    public AdminStatsDto getStats() {
        AdminStatsDto dto = new AdminStatsDto();
        dto.setTotalMothers(motherRepository.count());
        dto.setTotalDoctors(doctorRepository.count());
        dto.setTotalMidwives(midwifeRepository.count());
        dto.setTotalAppointments(appointmentRepository.count());

        dto.setPendingAppointments(appointmentRepository.countByStatus("Pending"));
        dto.setConfirmedAppointments(appointmentRepository.countByStatus("Confirmed"));
        dto.setCompletedAppointments(appointmentRepository.countByStatus("Completed"));
        dto.setCancelledAppointments(appointmentRepository.countByStatus("Cancelled"));

        dto.setHighRiskPregnancies(pregnancyRepository.countByStatus("High Risk"));
        dto.setActivePregnancies(pregnancyRepository.countByStatus("Active"));

        List<MotherDto> allMothers = getAllMothers();
        dto.setRecentMothers(allMothers.stream().limit(5).collect(Collectors.toList()));

        List<AppointmentDto> allAppointments = getAllAppointments();
        dto.setRecentAppointments(allAppointments.stream().limit(6).collect(Collectors.toList()));

        return dto;
    }

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String TEMP_PASS_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789!@#$";

    private String generateSecureTempPassword() {
        StringBuilder sb = new StringBuilder(14);
        for (int i = 0; i < 14; i++) {
            sb.append(TEMP_PASS_CHARS.charAt(SECURE_RANDOM.nextInt(TEMP_PASS_CHARS.length())));
        }
        return sb.toString();
    }

    // ─── Doctors ──────────────────────────────────────────────────────────

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    @Transactional
    public Doctor createDoctor(Doctor doctor) {
        if (doctor.getEmail() == null || doctor.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor email is required");
        }
        String email = doctor.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent() || doctorRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String plainPassword = (doctor.getPassword() != null && !doctor.getPassword().trim().isEmpty())
                ? doctor.getPassword() : generateSecureTempPassword();
        String encodedPassword = passwordEncoder.encode(plainPassword);

        // Create user entity
        User user = new User();
        user.setName(doctor.getName());
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setPhone(doctor.getPhone());
        user.setRole("doctor");
        user.setCreatedAt(now);
        user = userRepository.save(user);

        doctor.setEmail(email);
        doctor.setUser(user);
        doctor.setPassword(encodedPassword);
        return doctorRepository.save(doctor);
    }

    @Transactional
    public Doctor updateDoctor(Integer id, Doctor update) {
        Doctor existing = doctorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + id));

        existing.setName(update.getName());
        existing.setEmail(update.getEmail());
        existing.setPhone(update.getPhone());
        existing.setSpecialization(update.getSpecialization());
        if (update.getPhotoUrl() != null) {
            existing.setPhotoUrl(update.getPhotoUrl());
        }

        if (update.getPassword() != null && !update.getPassword().trim().isEmpty()) {
            String encoded = passwordEncoder.encode(update.getPassword());
            existing.setPassword(encoded);
            if (existing.getUser() != null) {
                existing.getUser().setPassword(encoded);
            }
        }

        if (existing.getUser() != null) {
            existing.getUser().setName(update.getName());
            existing.getUser().setEmail(update.getEmail());
            existing.getUser().setPhone(update.getPhone());
            userRepository.save(existing.getUser());
        }

        return doctorRepository.save(existing);
    }

    @Transactional
    public void deleteDoctor(Integer id) {
        doctorRepository.findById(id).ifPresent(doc -> {
            User u = doc.getUser();
            doctorRepository.delete(doc);
            if (u != null) {
                userRepository.delete(u);
            }
        });
    }

    // ─── Midwives ─────────────────────────────────────────────────────────

    public List<Midwife> getAllMidwives() {
        return midwifeRepository.findAll();
    }

    @Transactional
    public Midwife createMidwife(Midwife midwife) {
        if (midwife.getEmail() == null || midwife.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Midwife email is required");
        }
        String email = midwife.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent() || midwifeRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String plainPassword = (midwife.getPassword() != null && !midwife.getPassword().trim().isEmpty())
                ? midwife.getPassword() : generateSecureTempPassword();
        String encodedPassword = passwordEncoder.encode(plainPassword);

        User user = new User();
        user.setName(midwife.getName());
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setPhone(midwife.getPhone());
        user.setAddress(midwife.getArea());
        user.setRole("midwife");
        user.setCreatedAt(now);
        user = userRepository.save(user);

        midwife.setEmail(email);
        midwife.setUser(user);
        midwife.setPassword(encodedPassword);
        return midwifeRepository.save(midwife);
    }

    @Transactional
    public Midwife updateMidwife(Integer id, Midwife update) {
        Midwife existing = midwifeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Midwife not found: " + id));

        existing.setName(update.getName());
        existing.setEmail(update.getEmail());
        existing.setPhone(update.getPhone());
        existing.setArea(update.getArea());
        if (update.getProfileImage() != null) {
            existing.setProfileImage(update.getProfileImage());
        }

        if (update.getPassword() != null && !update.getPassword().trim().isEmpty()) {
            String encoded = passwordEncoder.encode(update.getPassword());
            existing.setPassword(encoded);
            if (existing.getUser() != null) {
                existing.getUser().setPassword(encoded);
            }
        }

        if (existing.getUser() != null) {
            existing.getUser().setName(update.getName());
            existing.getUser().setEmail(update.getEmail());
            existing.getUser().setPhone(update.getPhone());
            existing.getUser().setAddress(update.getArea());
            userRepository.save(existing.getUser());
        }

        return midwifeRepository.save(existing);
    }

    @Transactional
    public void deleteMidwife(Integer id) {
        midwifeRepository.findById(id).ifPresent(mid -> {
            User u = mid.getUser();
            midwifeRepository.delete(mid);
            if (u != null) {
                userRepository.delete(u);
            }
        });
    }

    // ─── Mothers ──────────────────────────────────────────────────────────

    public List<MotherDto> getAllMothers() {
        List<PregnantMother> mothers = motherRepository.findAll();
        Map<Integer, Midwife> midwifeMap = midwifeRepository.findAll().stream()
                .collect(Collectors.toMap(Midwife::getMidwifeId, m -> m, (a, b) -> a));

        return mothers.stream().map(m -> {
            MotherDto dto = new MotherDto();
            dto.setMotherId(m.getMotherId());
            dto.setName(m.getName());
            dto.setEmail(m.getEmail());
            dto.setPhone(m.getPhone());
            dto.setAddress(m.getAddress());
            dto.setDateOfBirth(m.getDateOfBirth());
            dto.setNic(m.getNic());
            dto.setBloodGroup(m.getBloodGroup());
            dto.setPhotoUrl(m.getPhotoUrl());
            dto.setRegisteredAt(m.getRegisteredAt());

            // Pregnancy
            pregnancyRepository.findByMotherId(m.getMotherId()).ifPresent(p -> {
                dto.setPregnancyId(p.getPregnancyId());
                dto.setStartDate(p.getStartDate());
                dto.setDueDate(p.getDueDate());
                dto.setCurrentWeek(p.getCurrentWeek());
                dto.setPregnancyStatus(p.getStatus());
            });

            // Midwife assignment
            assignmentRepository.findByMotherId(m.getMotherId()).ifPresent(a -> {
                dto.setMidwifeId(a.getMidwifeId());
                Midwife mw = midwifeMap.get(a.getMidwifeId());
                if (mw != null) {
                    dto.setMidwifeName(mw.getName());
                    dto.setMidwifeArea(mw.getArea());
                }
            });

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public MotherDto createMother(MotherDto req) {
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Mother email is required");
        }
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent() || motherRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String plainPassword = generateSecureTempPassword();
        String encodedPassword = passwordEncoder.encode(plainPassword);

        User user = new User();
        user.setName(req.getName());
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        user.setDateOfBirth(req.getDateOfBirth());
        user.setRole("mother");
        user.setCreatedAt(now);
        user = userRepository.save(user);

        PregnantMother mother = new PregnantMother();
        mother.setName(req.getName());
        mother.setEmail(email);
        mother.setPassword(encodedPassword);
        mother.setPhone(req.getPhone());
        mother.setAddress(req.getAddress());
        mother.setDateOfBirth(req.getDateOfBirth());
        mother.setNic(req.getNic());
        mother.setBloodGroup(req.getBloodGroup());
        mother.setRegisteredAt(now);
        mother.setUser(user);
        mother = motherRepository.save(mother);

        // Pregnancy record
        Pregnancy p = new Pregnancy();
        p.setMotherId(mother.getMotherId());
        p.setStartDate(req.getStartDate() != null && !req.getStartDate().isBlank() ? req.getStartDate() : now.substring(0, 10));
        p.setDueDate(req.getDueDate() != null && !req.getDueDate().isBlank() ? req.getDueDate() : "2026-12-01");
        p.setCurrentWeek(req.getCurrentWeek() != null ? req.getCurrentWeek() : 12);
        p.setStatus(req.getPregnancyStatus() != null && !req.getPregnancyStatus().isBlank() ? req.getPregnancyStatus() : "Active");
        pregnancyRepository.save(p);

        // Assignment if midwife provided
        if (req.getMidwifeId() != null) {
            MotherAssignment ma = new MotherAssignment();
            ma.setMotherId(mother.getMotherId());
            ma.setMidwifeId(req.getMidwifeId());
            ma.setAssignedDate(now.substring(0, 10));
            ma.setStatus("Active");
            assignmentRepository.save(ma);
            midwifeNotificationService.notifyNewAssignment(req.getMidwifeId(), mother.getMotherId(), mother.getName());
        }

        req.setMotherId(mother.getMotherId());
        req.setRegisteredAt(now);
        req.setTempPassword(plainPassword);
        return req;
    }

    @Transactional
    public MotherDto updateMother(Integer id, MotherDto req) {
        PregnantMother existing = motherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mother not found: " + id));

        existing.setName(req.getName());
        existing.setEmail(req.getEmail());
        existing.setPhone(req.getPhone());
        existing.setAddress(req.getAddress());
        existing.setDateOfBirth(req.getDateOfBirth());
        existing.setNic(req.getNic());
        existing.setBloodGroup(req.getBloodGroup());
        if (req.getPhotoUrl() != null) {
            existing.setPhotoUrl(req.getPhotoUrl());
        }
        motherRepository.save(existing);

        if (existing.getUser() != null) {
            existing.getUser().setName(req.getName());
            existing.getUser().setEmail(req.getEmail());
            existing.getUser().setPhone(req.getPhone());
            existing.getUser().setAddress(req.getAddress());
            existing.getUser().setDateOfBirth(req.getDateOfBirth());
            userRepository.save(existing.getUser());
        }

        pregnancyRepository.findByMotherId(id).ifPresent(p -> {
            if (req.getCurrentWeek() != null) p.setCurrentWeek(req.getCurrentWeek());
            if (req.getDueDate() != null) p.setDueDate(req.getDueDate());
            if (req.getPregnancyStatus() != null) p.setStatus(req.getPregnancyStatus());
            pregnancyRepository.save(p);
        });

        if (req.getMidwifeId() != null) {
            assignMidwife(id, req.getMidwifeId());
        }

        return req;
    }

    @Transactional
    public void deleteMother(Integer id) {
        motherRepository.findById(id).ifPresent(m -> {
            User u = m.getUser();
            motherRepository.delete(m);
            if (u != null) {
                userRepository.delete(u);
            }
        });
    }

    @Transactional
    public void assignMidwife(Integer motherId, Integer midwifeId) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Optional<MotherAssignment> opt = assignmentRepository.findByMotherId(motherId);
        MotherAssignment ma = opt.orElseGet(MotherAssignment::new);
        ma.setMotherId(motherId);
        ma.setMidwifeId(midwifeId);
        ma.setAssignedDate(now);
        ma.setStatus("Active");
        assignmentRepository.save(ma);
        String motherName = motherRepository.findById(motherId).map(PregnantMother::getName).orElse("Pregnant Mother");
        midwifeNotificationService.notifyNewAssignment(midwifeId, motherId, motherName);
    }

    public Optional<Admin> getAdminProfile(Integer adminId) {
        return adminRepository.findById(adminId);
    }

    @Transactional
    public Admin updateAdminProfile(Integer adminId, Admin update) {
        Admin existing = adminRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found: " + adminId));

        if (update.getName() != null && !update.getName().trim().isEmpty()) {
            existing.setName(update.getName().trim());
        }
        if (update.getEmail() != null && !update.getEmail().trim().isEmpty()) {
            existing.setEmail(update.getEmail().trim());
        }
        if (update.getPhone() != null) {
            existing.setPhone(update.getPhone());
        }
        if (update.getPhotoUrl() != null) {
            existing.setPhotoUrl(update.getPhotoUrl());
        }
        if (update.getPassword() != null && !update.getPassword().trim().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(update.getPassword()));
        }

        return adminRepository.save(existing);
    }

    // ─── Appointments ─────────────────────────────────────────────────────

    public List<AppointmentDto> getAllAppointments() {
        List<Appointment> list = appointmentRepository.findAllByOrderByAppointmentDateDescAppointmentTimeDesc();
        Map<Integer, PregnantMother> motherMap = motherRepository.findAll().stream()
                .collect(Collectors.toMap(PregnantMother::getMotherId, m -> m, (a, b) -> a));
        Map<Integer, Doctor> doctorMap = doctorRepository.findAll().stream()
                .collect(Collectors.toMap(Doctor::getDoctorId, d -> d, (a, b) -> a));

        return list.stream().map(a -> {
            AppointmentDto dto = new AppointmentDto();
            dto.setAppointmentId(a.getAppointmentId());
            dto.setMotherId(a.getMotherId());
            dto.setDoctorId(a.getDoctorId());
            dto.setAppointmentDate(a.getAppointmentDate());
            dto.setAppointmentTime(a.getAppointmentTime());
            dto.setReason(a.getReason());
            dto.setStatus(a.getStatus());

            PregnantMother m = motherMap.get(a.getMotherId());
            if (m != null) {
                dto.setMotherName(m.getName());
                dto.setMotherPhone(m.getPhone());
            }

            Doctor d = doctorMap.get(a.getDoctorId());
            if (d != null) {
                dto.setDoctorName(d.getName());
                dto.setDoctorSpecialization(d.getSpecialization());
            }

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public Appointment updateAppointmentStatus(Integer appointmentId, String status) {
        Appointment app = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found: " + appointmentId));
        app.setStatus(status);
        return appointmentRepository.save(app);
    }
}
