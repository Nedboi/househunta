package com.househunt.repository;

import com.househunt.model.entity.TenantPreferredLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TenantPreferredLocationRepository extends JpaRepository<TenantPreferredLocation, Long> {

    List<TenantPreferredLocation> findByTenantId(Long tenantId);

    List<TenantPreferredLocation> findByLocationId(Long locationId);

    @Query("SELECT tpl.location.id FROM TenantPreferredLocation tpl WHERE tpl.tenant.id = :tenantId")
    List<Long> findLocationIdsByTenantId(@Param("tenantId") Long tenantId);

    /**
     * Batch fetch location IDs for multiple tenants
     * Fixes N+1 query problem in tenant filtering
     */
    @Query("SELECT tpl.tenant.id, tpl.location.id FROM TenantPreferredLocation tpl WHERE tpl.tenant.id IN :tenantIds")
    List<Object[]> findLocationIdsByTenantIds(@Param("tenantIds") List<Long> tenantIds);

    @Modifying
    @Query("DELETE FROM TenantPreferredLocation tpl WHERE tpl.tenant.id = :tenantId")
    void deleteByTenantId(@Param("tenantId") Long tenantId);

    boolean existsByTenantIdAndLocationId(Long tenantId, Long locationId);
}