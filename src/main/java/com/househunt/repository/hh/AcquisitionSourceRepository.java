package com.househunt.repository.hh;

import com.househunt.model.entity.hh.AcquisitionSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcquisitionSourceRepository extends JpaRepository<AcquisitionSource, Long> {
    List<AcquisitionSource> findByIsActiveTrue();
    boolean existsByGroupIdentifier(String groupIdentifier);
}
