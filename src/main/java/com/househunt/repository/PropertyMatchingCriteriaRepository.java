package com.househunt.repository;

import com.househunt.model.entity.PropertyMatchingCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PropertyMatchingCriteriaRepository extends JpaRepository<PropertyMatchingCriteria, Long> {

    Optional<PropertyMatchingCriteria> findByPropertyId(Long propertyId);

    boolean existsByPropertyId(Long propertyId);
}