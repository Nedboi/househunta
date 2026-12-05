package com.househunt.repository;

import com.househunt.model.entity.SwipeMatch;
import com.househunt.model.enums.MatchStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SwipeMatchRepository extends JpaRepository<SwipeMatch, Long> {

    @Query("SELECT sm FROM SwipeMatch sm WHERE sm.landlord.id = :landlordId OR sm.tenant.id = :userId")
    List<SwipeMatch> findByLandlordIdOrTenantId(Long landlordId, Long userId);

    Optional<SwipeMatch> findByPropertyIdAndLandlordIdAndTenantId(Long propertyId, Long landlordId, Long tenantId);

    /**
     * Find match with pessimistic lock to prevent race conditions
     * Use this when creating matches to avoid duplicate entries under concurrent
     * load
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT sm FROM SwipeMatch sm WHERE sm.property.id = :propertyId AND sm.landlord.id = :landlordId AND sm.tenant.id = :tenantId")
    Optional<SwipeMatch> findByPropertyIdAndLandlordIdAndTenantIdWithLock(Long propertyId, Long landlordId,
            Long tenantId);

    List<SwipeMatch> findByMatchStatus(MatchStatus matchStatus);

    List<SwipeMatch> findByTenantId(Long tenantId);

    List<SwipeMatch> findByLandlordId(Long landlordId);

    /**
     * Find IDs of expired active matches
     */
    @Query("SELECT sm.id FROM SwipeMatch sm WHERE sm.matchStatus = 'ACTIVE' AND sm.expiresAt <= :now")
    List<Long> findExpiredMatchIds(java.time.LocalDateTime now);

    // GDPR methods
    @Query("SELECT sm FROM SwipeMatch sm WHERE sm.landlord.id = :userId OR sm.tenant.id = :userId")
    List<SwipeMatch> findByUserId(@org.springframework.data.repository.query.Param("userId") Long userId);
}
