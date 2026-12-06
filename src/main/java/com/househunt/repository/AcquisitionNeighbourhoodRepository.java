package com.househunt.repository;

import com.househunt.model.entity.AcquisitionNeighbourhood;
import com.househunt.model.enums.AcquisitionCity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcquisitionNeighbourhoodRepository extends JpaRepository<AcquisitionNeighbourhood, Long> {

    List<AcquisitionNeighbourhood> findByIsActiveTrueOrderByCityAscNameAsc();

    List<AcquisitionNeighbourhood> findByCityAndIsActiveTrueOrderByNameAsc(AcquisitionCity city);

    boolean existsByNameAndCity(String name, AcquisitionCity city);
}