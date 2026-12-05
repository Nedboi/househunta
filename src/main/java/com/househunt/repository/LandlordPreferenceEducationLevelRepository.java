package com.househunt.repository;

import com.househunt.model.entity.LandlordPreferenceEducationLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LandlordPreferenceEducationLevelRepository
        extends JpaRepository<LandlordPreferenceEducationLevel, Long> {

    List<LandlordPreferenceEducationLevel> findByPreferenceId(Long preferenceId);

    @Query("SELECT lpel.educationLevel FROM LandlordPreferenceEducationLevel lpel WHERE lpel.preference.id = :preferenceId")
    List<String> findEducationLevelsByPreferenceId(@Param("preferenceId") Long preferenceId);

    void deleteByPreferenceId(Long preferenceId);
}