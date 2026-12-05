package com.househunt.repository;

import com.househunt.model.entity.LandlordPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LandlordPreferenceRepository extends JpaRepository<LandlordPreference, Long> {

    Optional<LandlordPreference> findByLandlordId(Long landlordId);

    Optional<LandlordPreference> findByLandlordIdAndPropertyId(Long landlordId, Long propertyId);

    @Query("SELECT lp FROM LandlordPreference lp WHERE lp.landlord.id = :landlordId ORDER BY lp.createdAt DESC")
    Optional<LandlordPreference> findLatestPreferenceByLandlordId(@Param("landlordId") Long landlordId);
}