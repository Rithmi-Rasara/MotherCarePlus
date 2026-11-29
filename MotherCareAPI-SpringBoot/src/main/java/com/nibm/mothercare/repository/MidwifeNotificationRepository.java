package com.nibm.mothercare.repository;

import com.nibm.mothercare.entity.MidwifeNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MidwifeNotificationRepository extends JpaRepository<MidwifeNotification, Integer> {
    List<MidwifeNotification> findByMidwifeIdOrderByNotificationIdDesc(Integer midwifeId);
    long countByMidwifeIdAndIsReadFalse(Integer midwifeId);
    boolean existsByMidwifeIdAndDedupeKey(Integer midwifeId, String dedupeKey);
}
