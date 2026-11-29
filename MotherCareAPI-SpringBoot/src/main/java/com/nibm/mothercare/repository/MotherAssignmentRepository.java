package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.MotherAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MotherAssignmentRepository extends JpaRepository<MotherAssignment, Integer> {
    List<MotherAssignment> findByMidwifeId(Integer midwifeId);
    Optional<MotherAssignment> findByMotherId(Integer motherId);
    Optional<MotherAssignment> findByMotherIdAndStatus(Integer motherId, String status);
    Optional<MotherAssignment> findByMotherIdAndMidwifeId(Integer motherId, Integer midwifeId);
}
