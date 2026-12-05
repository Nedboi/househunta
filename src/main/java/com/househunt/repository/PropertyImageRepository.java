package com.househunt.repository;

import com.househunt.model.entity.PropertyImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {

    List<PropertyImage> findByPropertyIdAndIsDeletedFalseOrderByDisplayOrderAsc(Long propertyId);

    List<PropertyImage> findByPropertyIdAndIsDeletedFalseAndIsPrimaryTrue(Long propertyId);

    @Query("SELECT pi FROM PropertyImage pi WHERE pi.property.id = :propertyId AND pi.isDeleted = false ORDER BY pi.displayOrder DESC")
    List<PropertyImage> findLatestByPropertyId(Long propertyId);

    void deleteByPropertyIdAndId(Long propertyId, Long imageId);
}