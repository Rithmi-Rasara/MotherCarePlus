package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.SymptomReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SymptomReportRepository extends JpaRepository<SymptomReport, Integer> {
    List<SymptomReport> findByMotherIdOrderByReportedDateDescSymptomIdDesc(Integer motherId);
    List<SymptomReport> findByMotherIdInOrderByReportedDateDescSymptomIdDesc(List<Integer> motherIds);
    List<SymptomReport> findAllByOrderByReportedDateDescSymptomIdDesc();
}
