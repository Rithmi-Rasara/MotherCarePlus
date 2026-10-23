package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.HealthAdvice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthAdviceRepository extends JpaRepository<HealthAdvice, Integer> {
    List<HealthAdvice> findByMidwifeIdOrderByAdviceIdDesc(Integer midwifeId);
    List<HealthAdvice> findByMidwifeIdAndMotherIdOrderByAdviceIdDesc(Integer midwifeId, Integer motherId);
    List<HealthAdvice> findByMotherIdOrMotherIdIsNullOrderByAdviceIdDesc(Integer motherId);
}
