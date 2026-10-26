package com.nibm.mothercare.service;

import com.nibm.mothercare.entity.Midwife;
import com.nibm.mothercare.entity.MotherAssignment;
import com.nibm.mothercare.entity.PregnantMother;
import com.nibm.mothercare.entity.User;
import com.nibm.mothercare.repository.MidwifeProfileRepository;
import com.nibm.mothercare.repository.MidwifeRepository;
import com.nibm.mothercare.repository.MotherAssignmentRepository;
import com.nibm.mothercare.repository.PregnantMotherRepository;
import com.nibm.mothercare.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccessControlService {

    private final PregnantMotherRepository motherRepository;
    private final MidwifeRepository midwifeRepository;
    private final MidwifeProfileRepository midwifeProfileRepository;
    private final UserRepository userRepository;
    private final MotherAssignmentRepository assignmentRepository;

    public AccessControlService(
            PregnantMotherRepository motherRepository,
            MidwifeRepository midwifeRepository,
            MidwifeProfileRepository midwifeProfileRepository,
            UserRepository userRepository,
            MotherAssignmentRepository assignmentRepository) {
        this.motherRepository = motherRepository;
        this.midwifeRepository = midwifeRepository;
        this.midwifeProfileRepository = midwifeProfileRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return auth.getName();
    }

    public boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        String target = "ROLE_" + role.toUpperCase();
        for (GrantedAuthority ga : auth.getAuthorities()) {
            if (target.equalsIgnoreCase(ga.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    public PregnantMother resolveCurrentMother() {
        String email = getCurrentUserEmail();
        return motherRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Mother account not found for authenticated user"));
    }

    public Midwife resolveCurrentMidwife() {
        String email = getCurrentUserEmail();
        Optional<Midwife> byEmail = midwifeRepository.findByEmail(email);
        if (byEmail.isPresent()) {
            return byEmail.get();
        }
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            Integer userId = userOpt.get().getUserId();
            Optional<Midwife> byUser = midwifeRepository.findByUser_UserId(userId);
            if (byUser.isPresent()) {
                return byUser.get();
            }
            Optional<Integer> profileMidwifeId = midwifeProfileRepository.findByUserId(userId)
                    .map(p -> p.getMidwifeId());
            if (profileMidwifeId.isPresent()) {
                Optional<Midwife> byId = midwifeRepository.findById(profileMidwifeId.get());
                if (byId.isPresent()) {
                    return byId.get();
                }
            }
        }
        throw new AccessDeniedException("Midwife account not found for authenticated user");
    }

    public boolean isAssignmentActive(MotherAssignment assignment) {
        if (assignment == null) return false;
        String status = assignment.getStatus();
        return status == null || (!"Inactive".equalsIgnoreCase(status) && !"Removed".equalsIgnoreCase(status));
    }

    /**
     * Verifies whether the currently authenticated user can read a mother's private records.
     * - MOTHER: only their own motherId
     * - MIDWIFE: only mothers actively assigned to them
     * - DOCTOR / ADMIN: allowed
     */
    public void verifyMotherReadAccess(int targetMotherId) {
        if (hasRole("ADMIN") || hasRole("DOCTOR")) {
            return;
        }
        if (hasRole("MOTHER") || hasRole("PREGNANT_MOTHER")) {
            PregnantMother current = resolveCurrentMother();
            if (!current.getMotherId().equals(targetMotherId)) {
                throw new AccessDeniedException("You can only access your own records");
            }
            return;
        }
        if (hasRole("MIDWIFE")) {
            Midwife midwife = resolveCurrentMidwife();
            MotherAssignment assignment = assignmentRepository
                    .findByMotherIdAndMidwifeId(targetMotherId, midwife.getMidwifeId())
                    .orElse(null);
            if (!isAssignmentActive(assignment)) {
                throw new AccessDeniedException("You can only access records of mothers assigned to you");
            }
            return;
        }
        throw new AccessDeniedException("Access denied");
    }

    /**
     * Verifies that the authenticated mother owns targetMotherId (or Admin/Doctor if permitted).
     */
    public void verifyMotherSelfOrClinicalWrite(int targetMotherId, boolean allowClinical) {
        if (allowClinical && (hasRole("ADMIN") || hasRole("DOCTOR"))) {
            return;
        }
        if (hasRole("MOTHER") || hasRole("PREGNANT_MOTHER")) {
            PregnantMother current = resolveCurrentMother();
            if (!current.getMotherId().equals(targetMotherId)) {
                throw new AccessDeniedException("You can only modify your own records");
            }
            return;
        }
        throw new AccessDeniedException("Access denied");
    }
}
