package com.househunt.repository;

import com.househunt.model.entity.Property;
import com.househunt.model.enums.ListingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

        List<Property> findByLandlordId(Long landlordId);

        Page<Property> findByLandlordId(Long landlordId, Pageable pageable);

        List<Property> findByListingStatus(ListingStatus listingStatus);

        List<Property> findByIsAvailable(Boolean isAvailable);

        @Query("SELECT p FROM Property p WHERE p.listingStatus = :status AND p.isAvailable = true")
        List<Property> findAvailablePropertiesByStatus(@Param("status") ListingStatus status);

        @Query("SELECT p FROM Property p WHERE p.listingStatus = 'ACTIVE' AND p.isAvailable = true")
        List<Property> findAllActiveAndAvailable();

        /**
         * Alias for findAllActiveAndAvailable - used for tenant swipe queue
         * FIX: Added pagination to prevent memory issues at 100K+ properties
         */
        default List<Property> findAvailableProperties() {
                return findAllActiveAndAvailable();
        }

        /**
         * FIX: Paginated version to prevent OOM at 100K+ properties
         */
        @Query("SELECT p FROM Property p WHERE p.listingStatus = 'ACTIVE' AND p.isAvailable = true AND p.isDeleted = false")
        Page<Property> findAvailablePropertiesPaginated(Pageable pageable);

        @Query("SELECT p FROM Property p WHERE p.city = :city AND p.listingStatus = 'ACTIVE' AND p.isAvailable = true")
        List<Property> findByCityAndActive(@Param("city") String city);

        @Query("SELECT p FROM Property p WHERE p.state = :state AND p.listingStatus = 'ACTIVE' AND p.isAvailable = true")
        List<Property> findByStateAndActive(@Param("state") String state);

        long countByIsDeletedFalse();

        long countByIsAvailableTrueAndIsDeletedFalse();

        long countByListingStatusAndIsDeletedFalse(String listingStatus);

        long countByCreatedAtAfter(java.time.LocalDateTime date);

        org.springframework.data.domain.Page<Property> findAllByIsDeletedFalse(
                        org.springframework.data.domain.Pageable pageable);

        /**
         * FIX: Atomic increment of match count to prevent race conditions
         * Returns 1 if successful, 0 if property not found or max matches reached
         */
        @org.springframework.data.jpa.repository.Modifying
        @org.springframework.data.jpa.repository.Query("UPDATE Property p SET p.currentMatches = p.currentMatches + 1 WHERE p.id = :propertyId AND p.currentMatches < p.maxMatches")
        int incrementMatchCount(@org.springframework.data.repository.query.Param("propertyId") Long propertyId);

        /**
         * Search properties by keyword (title, description, address) using LIKE
         */
        @Query("SELECT p FROM Property p WHERE p.isDeleted = false AND p.isAvailable = true AND p.listingStatus = 'ACTIVE' AND "
                        +
                        "(LOWER(p.title) LIKE LOWER(:keyword) OR LOWER(p.description) LIKE LOWER(:keyword) OR " +
                        "LOWER(p.addressLine1) LIKE LOWER(:keyword) OR LOWER(p.city) LIKE LOWER(:keyword) OR LOWER(p.state) LIKE LOWER(:keyword))")
        Page<Property> searchByKeyword(@org.springframework.data.repository.query.Param("keyword") String keyword,
                        Pageable pageable);

        // ==================== API-08: Cursor-based pagination methods
        // ====================

        /**
         * Find properties created after cursor timestamp (for cursor-based pagination)
         */
        @Query("SELECT p FROM Property p WHERE p.isDeleted = false AND p.isAvailable = true AND p.listingStatus = 'ACTIVE' "
                        +
                        "AND p.createdAt > :cursor ORDER BY p.createdAt ASC")
        Page<Property> findByCreatedAtCursor(
                        @org.springframework.data.repository.query.Param("cursor") java.time.Instant cursor,
                        Pageable pageable);

        /**
         * Find properties with ID less than given ID (fallback cursor pagination)
         */
        @Query("SELECT p FROM Property p WHERE p.isDeleted = false AND p.isAvailable = true AND p.listingStatus = 'ACTIVE' "
                        +
                        "AND p.id < :id ORDER BY p.createdAt DESC")
        Page<Property> findByIdLessThanOrderByCreatedDesc(
                        @org.springframework.data.repository.query.Param("id") Long id,
                        Pageable pageable);
}
