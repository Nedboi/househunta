package com.househunt.repository;

import com.househunt.model.entity.HousingPropertyLead;
import com.househunt.model.enums.HousingDuplicateStatus;
import com.househunt.model.enums.HousingListingCategory;
import com.househunt.model.enums.HousingVerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HousingPropertyLeadRepository
        extends JpaRepository<HousingPropertyLead, Long>, JpaSpecificationExecutor<HousingPropertyLead> {

    boolean existsByAdvertisementUrl(String advertisementUrl);

    Optional<HousingPropertyLead> findByAdvertisementUrl(String advertisementUrl);

    List<HousingPropertyLead> findTop100ByOrderByCreatedAtDesc();

    long countByDiscoveryDate(LocalDate discoveryDate);

    long countByAiCategory(HousingListingCategory category);

    long countByVerificationStatus(HousingVerificationStatus status);

    long countByDuplicateStatus(HousingDuplicateStatus status);

    long countByNeighbourhood(String neighbourhood);

    long countByLga(String lga);

    java.util.List<HousingPropertyLead> findByNeighbourhoodAndAskingRent(String neighbourhood, java.math.BigDecimal askingRent);
}