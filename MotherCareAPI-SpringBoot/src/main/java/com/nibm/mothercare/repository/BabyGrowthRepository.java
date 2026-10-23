package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.BabyGrowth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BabyGrowthRepository extends JpaRepository<BabyGrowth, Integer> {
    List<BabyGrowth> findByPregnancyIdOrderByWeekAsc(Integer pregnancyId);
    Optional<BabyGrowth> findTopByPregnancyIdOrderByWeekDescGrowthIdDesc(Integer pregnancyId);
}
