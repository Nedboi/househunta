package com.househunt.repository;

import com.househunt.model.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    Optional<Location> findByNameAndCityAndState(String name, String city, String state);

    List<Location> findByCity(String city);

    List<Location> findByState(String state);

    List<Location> findByParentIsNull();

    List<Location> findByParentId(Long parentId);

    @Query("SELECT l FROM Location l WHERE l.isActive = true AND " +
            "(LOWER(l.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.city) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.state) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Location> searchLocations(@Param("search") String search);

    @Query("SELECT l FROM Location l WHERE l.isActive = true AND l.parent IS NULL")
    List<Location> findRootLocations();

    boolean existsByNameAndCityAndState(String name, String city, String state);
}