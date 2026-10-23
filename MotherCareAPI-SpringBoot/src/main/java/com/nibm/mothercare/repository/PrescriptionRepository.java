package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {
    List<Prescription> findByDiagnosisId(Integer diagnosisId);
    void deleteByDiagnosisId(Integer diagnosisId);
}
