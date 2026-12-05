package com.househunt.repository;

import com.househunt.model.entity.PropertyApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyApplicationRepository extends JpaRepository<PropertyApplication, Long> {

        List<PropertyApplication> findByPropertyId(Long propertyId);

        List<PropertyApplication> findByTenantId(Long tenantId);

        Optional<PropertyApplication> findByPropertyIdAndTenantId(Long propertyId, Long tenantId);

        boolean existsByPropertyIdAndTenantId(Long propertyId, Long tenantId);

        @Query("SELECT pa FROM PropertyApplication pa WHERE pa.status = 'REJECTED' AND pa.updatedAt < :cutoffDate")
        List<PropertyApplication> findRejectedOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Query("SELECT COUNT(pa) FROM PropertyApplication pa WHERE pa.status = 'REJECTED' AND pa.updatedAt < :cutoffDate")
        long countRejectedOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Modifying
        @Transactional
        @Query("UPDATE PropertyApplication pa SET pa.isDeleted = true, pa.deletedAt = CURRENT_TIMESTAMP WHERE pa.status IN ('REJECTED', 'WITHDRAWN') AND pa.updatedAt < :cutoffDate AND pa.isDeleted = false")
        int softDeleteRejectedOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Modifying
        @Transactional
        @Query("DELETE FROM PropertyApplication pa WHERE pa.isDeleted = true AND pa.deletedAt < :cutoffDate")
        int hardDeleteOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        long countByPropertyId(Long propertyId);

        long countByTenantId(Long tenantId);

        @Query("SELECT pa FROM PropertyApplication pa WHERE pa.property.id = :propertyId AND pa.status = :status")
        List<PropertyApplication> findByPropertyIdAndStatus(
                        @Param("propertyId") Long propertyId,
                        @Param("status") PropertyApplication.ApplicationStatus status);

        @Query("SELECT pa FROM PropertyApplication pa WHERE pa.tenant.id = :tenantId AND pa.status = :status")
        List<PropertyApplication> findByTenantIdAndStatus(
                        @Param("tenantId") Long tenantId,
                        @Param("status") PropertyApplication.ApplicationStatus status);

        long countByIsDeletedFalse();

        long countByStatusAndIsDeletedFalse(PropertyApplication.ApplicationStatus status);

        long countByAppliedAtAfter(LocalDateTime appliedAt);

        List<PropertyApplication> findAllByIsDeletedFalse(org.springframework.data.domain.Pageable pageable);

        long countByTenantIdAndAppliedAtAfter(Long tenantId, LocalDateTime appliedAt);

        List<PropertyApplication> findByTenantId(Long tenantId, org.springframework.data.domain.Pageable pageable);

        @Query("SELECT pa FROM PropertyApplication pa WHERE pa.property.id = :propertyId AND pa.isDeleted = false AND pa.status = 'APPLIED'")
        List<PropertyApplication> findAppliedApplicationsByPropertyId(@Param("propertyId") Long propertyId);

        // FIX: Paginated version to prevent OOM at 100K+ swipes (Swipe Queue Memory
        // Issue)
        @Query("SELECT pa FROM PropertyApplication pa WHERE pa.property.id = :propertyId AND pa.isDeleted = false AND pa.status = 'APPLIED'")
        org.springframework.data.domain.Page<PropertyApplication> findAppliedApplicationsByPropertyIdPaginated(
                        @Param("propertyId") Long propertyId,
                        org.springframework.data.domain.Pageable pageable);

        // GDPR methods
        @Modifying
        @Transactional
        void deleteByTenantId(Long tenantId);
}
