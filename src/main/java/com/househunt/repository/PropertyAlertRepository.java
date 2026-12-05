package com.househunt.repository;

import com.househunt.model.entity.PropertyAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PropertyAlertRepository extends JpaRepository<PropertyAlert, Long> {

    List<PropertyAlert> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    @Query("SELECT pa FROM PropertyAlert pa WHERE pa.tenantId = :tenantId AND pa.isRead = false ORDER BY pa.createdAt DESC")
    List<PropertyAlert> findUnreadByTenantId(@Param("tenantId") Long tenantId);

    @Query("SELECT COUNT(pa) FROM PropertyAlert pa WHERE pa.tenantId = :tenantId AND pa.isRead = false")
    long countUnreadByTenantId(@Param("tenantId") Long tenantId);

    List<PropertyAlert> findByPropertyId(Long propertyId);

    boolean existsByTenantIdAndPropertyId(Long tenantId, Long propertyId);

    @Query("SELECT pa FROM PropertyAlert pa WHERE pa.isSent = false ORDER BY pa.createdAt ASC")
    List<PropertyAlert> findUnsentAlerts();

    @Modifying
    @Transactional
    @Query("UPDATE PropertyAlert pa SET pa.isRead = true, pa.readAt = :now WHERE pa.tenantId = :tenantId AND pa.isRead = false")
    int markAllAsReadByTenantId(@Param("tenantId") Long tenantId, @Param("now") LocalDateTime now);

    @Modifying
    @Transactional
    void deleteByTenantId(Long tenantId);
}