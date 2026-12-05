package com.househunt.repository;

import com.househunt.model.entity.SocialProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SocialProfileRepository extends JpaRepository<SocialProfile, Long> {

    List<SocialProfile> findByUserId(Long userId);

    @Query("SELECT CASE WHEN COUNT(sp) > 0 THEN true ELSE false END FROM SocialProfile sp WHERE sp.user.id = :userId")
    boolean existsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(sp) FROM SocialProfile sp WHERE sp.user.id = :userId")
    int countByUserId(@Param("userId") Long userId);

    /**
     * Batch fetch social profiles for multiple users
     * Fixes N+1 query problem in swipe queue
     */
    @Query("SELECT sp FROM SocialProfile sp WHERE sp.user.id IN :userIds")
    List<SocialProfile> findByUserIds(@Param("userIds") List<Long> userIds);

    /**
     * Batch count social profiles for multiple users
     * Fixes N+1 query problem in tenant filtering
     */
    @Query("SELECT sp.user.id, COUNT(sp) FROM SocialProfile sp WHERE sp.user.id IN :userIds GROUP BY sp.user.id")
    List<Object[]> countByUserIdsGrouped(@Param("userIds") List<Long> userIds);

    // GDPR methods
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
