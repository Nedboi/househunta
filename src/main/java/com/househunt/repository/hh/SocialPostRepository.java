package com.househunt.repository.hh;

import com.househunt.model.entity.hh.SocialPost;
import com.househunt.model.enums.hh.SocialPostStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocialPostRepository extends JpaRepository<SocialPost, Long> {
    List<SocialPost> findByStatusIn(List<SocialPostStatus> statuses);
    boolean existsByPropertyIdAndPlatformAndStatus(Long propertyId, com.househunt.model.enums.hh.SocialPlatform platform, SocialPostStatus status);
    List<SocialPost> findByPropertyId(Long propertyId);

    @Query("SELECT COUNT(p) FROM SocialPost p WHERE p.status = com.househunt.model.enums.hh.SocialPostStatus.PUBLISHED")
    long countByStatusPublished();
}
