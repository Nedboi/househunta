package com.househunt.repository.hh;

import com.househunt.model.entity.hh.LocationContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationContentRepository extends JpaRepository<LocationContent, Long> {
    Optional<LocationContent> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<LocationContent> findByLocationIdAndPropertyTypeAndTransactionType(Long locationId, String propertyType, String transactionType);
    boolean existsByLocationIdAndPropertyTypeAndTransactionType(Long locationId, String propertyType, String transactionType);
}
