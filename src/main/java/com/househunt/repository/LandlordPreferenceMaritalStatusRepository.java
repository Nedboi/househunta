package com.househunt.repository;

import com.househunt.model.entity.LandlordPreferenceMaritalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LandlordPreferenceMaritalStatusRepository
        extends JpaRepository<LandlordPreferenceMaritalStatus, Long> {

    List<LandlordPreferenceMaritalStatus> findByPreferenceId(Long preferenceId);

    @Query("SELECT lms.status FROM LandlordPreferenceMaritalStatus lms WHERE lms.preference.id = :preferenceId")
    List<String> findStatusesByPreferenceId(@Param("preferenceId") Long preferenceId);

    void deleteByPreferenceId(Long preferenceId);
}