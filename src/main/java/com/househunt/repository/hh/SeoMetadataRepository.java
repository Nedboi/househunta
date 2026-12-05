package com.househunt.repository.hh;

import com.househunt.model.entity.hh.SeoMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SeoMetadataRepository extends JpaRepository<SeoMetadata, Long> {
    Optional<SeoMetadata> findByPropertyId(Long propertyId);
    Optional<SeoMetadata> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
