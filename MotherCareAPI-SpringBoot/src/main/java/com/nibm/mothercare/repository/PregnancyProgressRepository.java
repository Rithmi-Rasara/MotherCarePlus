package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.PregnancyProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PregnancyProgressRepository extends JpaRepository<PregnancyProgress, Integer> {
    List<PregnancyProgress> findByMotherIdOrderByRecordedDateDescProgressIdDesc(Integer motherId);
    List<PregnancyProgress> findByPregnancyIdOrderByRecordedDateDescProgressIdDesc(Integer pregnancyId);
    List<PregnancyProgress> findByMidwifeIdOrderByCreatedAtDescProgressIdDesc(Integer midwifeId);
}
