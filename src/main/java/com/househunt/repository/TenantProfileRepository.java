package com.househunt.repository;

import com.househunt.model.entity.TenantProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantProfileRepository extends JpaRepository<TenantProfile, Long> {

        Optional<TenantProfile> findByUserId(Long userId);

        @Query("SELECT tp FROM TenantProfile tp WHERE tp.user.id = :userId AND tp.user.isActive = true")
        Optional<TenantProfile> findActiveProfileByUserId(@Param("userId") Long userId);

        boolean existsByUserId(Long userId);

        /**
         * Optimized query with JOIN FETCH to avoid N+1 problem
         * Fetches tenant profile with user in single query
         * Social profiles are fetched separately via SocialProfileRepository
         */
        @Query("SELECT DISTINCT tp FROM TenantProfile tp " +
                        "JOIN FETCH tp.user u " +
                        "WHERE tp.id IN :tenantIds AND u.isActive = true " +
                        "AND (tp.isDeleted = false OR tp.isDeleted IS NULL)")
        List<TenantProfile> findByIdsWithUser(@Param("tenantIds") List<Long> tenantIds);

        @Query("SELECT tp FROM TenantProfile tp " +
                        "JOIN FETCH tp.user u " +
                        "WHERE tp.id = :id AND u.isActive = true " +
                        "AND (tp.isDeleted = false OR tp.isDeleted IS NULL)")
        Optional<TenantProfile> findByIdWithUser(@Param("id") Long id);

        /**
         * Find all active tenant profiles with user data
         */
        @Query("SELECT tp FROM TenantProfile tp JOIN tp.user u WHERE u.isActive = true")
        List<TenantProfile> findAllActiveWithUser();

        List<TenantProfile> findByKycStatusAndIsDeletedFalse(
                        com.househunt.model.entity.TenantProfile.KycStatus kycStatus);

        /**
         * Update average response times for all tenants
         * Calculates from tenant_response_times table
         */
        @org.springframework.data.jpa.repository.Modifying
        @org.springframework.data.jpa.repository.Query(value = "UPDATE tenant_profiles tp SET " +
                        "avg_response_time_hours = (SELECT AVG(response_time_hours) FROM tenant_response_times trt WHERE trt.tenant_id = tp.id), "
                        +
                        "total_responses = (SELECT COUNT(*) FROM tenant_response_times trt WHERE trt.tenant_id = tp.id), "
                        +
                        "last_response_at = (SELECT MAX(created_at) FROM tenant_response_times trt WHERE trt.tenant_id = tp.id) "
                        +
                        "WHERE EXISTS (SELECT 1 FROM tenant_response_times trt WHERE trt.tenant_id = tp.id)", nativeQuery = true)
        int updateAverageResponseTimes();

        /**
         * Delete old response time records older than specified date
         */
        @org.springframework.data.jpa.repository.Modifying
        @org.springframework.data.jpa.repository.Query(value = "DELETE FROM tenant_response_times WHERE created_at < :cutoffDate", nativeQuery = true)
        int deleteOldResponseTimes(
                        @org.springframework.data.repository.query.Param("cutoffDate") java.time.LocalDateTime cutoffDate);
}
