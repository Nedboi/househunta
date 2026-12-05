package com.househunt.repository;

import com.househunt.model.entity.SwipeAction;
import com.househunt.model.enums.SwipeDirection;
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
public interface SwipeActionRepository extends JpaRepository<SwipeAction, Long> {

        Optional<SwipeAction> findByPropertyIdAndLandlordIdAndTenantIdAndSwipeDirection(
                        Long propertyId, Long landlordId, Long tenantId, SwipeDirection swipeDirection);

        List<SwipeAction> findByLandlordId(Long landlordId);

        List<SwipeAction> findByTenantId(Long tenantId);

        List<SwipeAction> findByPropertyId(Long propertyId);

        @Query("SELECT sa FROM SwipeAction sa WHERE sa.landlord.id = :landlordId AND sa.swipeDirection = :direction")
        List<SwipeAction> findByLandlordIdAndDirection(Long landlordId, SwipeDirection direction);

        @Query("SELECT sa FROM SwipeAction sa WHERE sa.landlord.id = :landlordId AND sa.property.id = :propertyId AND sa.swipeDirection = :direction")
        List<SwipeAction> findByLandlordIdAndPropertyIdAndSwipeDirection(Long landlordId, Long propertyId,
                        SwipeDirection direction);

        @Query("SELECT sa FROM SwipeAction sa WHERE sa.landlord.id = :landlordId AND sa.property.id = :propertyId")
        List<SwipeAction> findByLandlordIdAndPropertyId(Long landlordId, Long propertyId);

        boolean existsByPropertyIdAndLandlordIdAndTenantIdAndSwipeDirection(
                        Long propertyId, Long landlordId, Long tenantId, SwipeDirection direction);

        /**
         * Check if tenant has already swiped on a property (for tenant swipe tracking)
         */
        boolean existsByPropertyIdAndTenantIdAndSwipeDirection(
                        Long propertyId, Long tenantId, SwipeDirection direction);

        /**
         * Find landlord's right swipe on a specific tenant and property (for match
         * detection)
         */
        Optional<SwipeAction> findByPropertyIdAndTenantIdAndSwipeDirection(
                        Long propertyId, Long tenantId, SwipeDirection swipeDirection);

        @Query("SELECT COUNT(sa) FROM SwipeAction sa WHERE sa.createdAt < :cutoffDate")
        long countOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Modifying
        @Transactional
        @Query("UPDATE SwipeAction sa SET sa.isDeleted = true, sa.deletedAt = CURRENT_TIMESTAMP WHERE sa.createdAt < :cutoffDate AND sa.isDeleted = false")
        int archiveOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Modifying
        @Transactional
        @Query("DELETE FROM SwipeAction sa WHERE sa.isDeleted = true AND sa.deletedAt < :cutoffDate")
        int deleteArchivedOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        // GDPR methods
        @Query("SELECT sa FROM SwipeAction sa WHERE sa.landlord.id = :userId OR sa.tenant.id = :userId")
        List<SwipeAction> findByUserId(@Param("userId") Long userId);

        @Modifying
        @Transactional
        void deleteByTenantId(Long tenantId);

        @Modifying
        @Transactional
        void deleteByLandlordId(Long landlordId);

        @Modifying
        @Transactional
        long deleteByCreatedAtBefore(@Param("cutoffDate") LocalDateTime cutoffDate);

        @Modifying
        @Transactional
        long deleteByTenantIdOrLandlordId(@Param("tenantId") Long tenantId, @Param("landlordId") Long landlordId);

        @Modifying
        @Transactional
        void deleteByPropertyIdAndTenantId(Long propertyId, Long tenantId);
}
