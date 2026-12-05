package com.househunt.repository;

import com.househunt.model.entity.PropertyLike;
import com.househunt.model.enums.PropertyLikeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyLikeRepository extends JpaRepository<PropertyLike, Long> {

    Optional<PropertyLike> findByPropertyIdAndTenantId(Long propertyId, Long tenantId);

    boolean existsByPropertyIdAndTenantId(Long propertyId, Long tenantId);

    List<PropertyLike> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<PropertyLike> findByPropertyId(Long propertyId);

    List<PropertyLike> findByTenantIdAndStatus(Long tenantId, PropertyLikeStatus status);

    void deleteByPropertyIdAndTenantId(Long propertyId, Long tenantId);
}