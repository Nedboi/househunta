package com.househunt.repository;

import com.househunt.model.entity.PropertyMatchNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyMatchNotificationRepository extends JpaRepository<PropertyMatchNotification, Long> {

    List<PropertyMatchNotification> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<PropertyMatchNotification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndIsReadFalse(Long userId);
}