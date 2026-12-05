package com.househunt.repository;

import com.househunt.model.entity.PropertyLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyLocationRepository extends JpaRepository<PropertyLocation, Long> {

    List<PropertyLocation> findByPropertyId(Long propertyId);

    List<PropertyLocation> findByLocationId(Long locationId);

    @Query("SELECT pl.location.id FROM PropertyLocation pl WHERE pl.property.id = :propertyId")
    List<Long> findLocationIdsByPropertyId(@Param("propertyId") Long propertyId);

    @Modifying
    @Query("DELETE FROM PropertyLocation pl WHERE pl.property.id = :propertyId")
    void deleteByPropertyId(@Param("propertyId") Long propertyId);

    boolean existsByPropertyIdAndLocationId(Long propertyId, Long locationId);
}