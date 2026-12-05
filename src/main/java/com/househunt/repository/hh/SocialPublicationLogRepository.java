package com.househunt.repository.hh;

import com.househunt.model.entity.hh.SocialPublicationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SocialPublicationLogRepository extends JpaRepository<SocialPublicationLog, Long> {
    List<SocialPublicationLog> findByPostIdOrderByCreatedAtDesc(Long postId);
}
