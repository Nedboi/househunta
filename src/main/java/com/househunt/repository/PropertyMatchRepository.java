package com.househunt.repository;

import com.househunt.model.entity.PropertyMatch;
import com.househunt.model.enums.PropertyMatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyMatchRepository extends JpaRepository<PropertyMatch, Long> {

    Optional<PropertyMatch> findByPropertyIdAndTenantId(Long propertyId, Long tenantId);

    boolean existsByPropertyIdAndTenantId(Long propertyId, Long tenantId);

    List<PropertyMatch> findByTenantIdOrderByMatchedAtDesc(Long tenantId);

    List<PropertyMatch> findByLandlordIdOrderByMatchedAtDesc(Long landlordId);

    List<PropertyMatch> findByTenantIdAndStatus(Long tenantId, PropertyMatchStatus status);

    List<PropertyMatch> findByLandlordIdAndStatus(Long landlordId, PropertyMatchStatus status);
}