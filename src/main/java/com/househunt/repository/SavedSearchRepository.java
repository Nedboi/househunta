package com.househunt.repository;

import com.househunt.model.entity.SavedSearch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SavedSearchRepository extends JpaRepository<SavedSearch, Long> {

    List<SavedSearch> findByTenantId(Long tenantId);

    List<SavedSearch> findByTenantIdAndIsActiveTrue(Long tenantId);

    @Query("SELECT ss FROM SavedSearch ss WHERE ss.isActive = true AND ss.notifyNewMatches = true")
    List<SavedSearch> findActiveWithNotifications();

    @Modifying
    @Transactional
    void deleteByTenantId(Long tenantId);
}