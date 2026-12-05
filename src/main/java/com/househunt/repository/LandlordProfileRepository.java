package com.househunt.repository;

import com.househunt.model.entity.LandlordProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LandlordProfileRepository extends JpaRepository<LandlordProfile, Long> {

    /**
     * Find landlord profile by user ID
     */
    Optional<LandlordProfile> findByUserId(Long userId);

    /**
     * Check if profile exists for user
     */
    boolean existsByUserId(Long userId);

    /**
     * Find by user ID for authentication context
     */
    @Query("SELECT lp FROM LandlordProfile lp WHERE lp.user.id = :userId")
    Optional<LandlordProfile> findByUserIdWithUser(@Param("userId") Long userId);

    /**
     * Count profiles by KYC status
     */
    long countByKycStatus(LandlordProfile.KycStatus kycStatus);

    /**
     * Find all verified profiles
     */
    @Query("SELECT lp FROM LandlordProfile lp WHERE lp.isVerified = true")
    java.util.List<LandlordProfile> findAllVerified();

    /**
     * Batch lookup of landlord profiles by their user ids (for name resolution).
     */
    java.util.List<LandlordProfile> findByUserIdIn(java.util.Collection<Long> userIds);
}
