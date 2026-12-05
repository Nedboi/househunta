package com.househunt.repository.hh;

import com.househunt.model.entity.hh.SeoArticle;
import com.househunt.model.enums.hh.SeoArticleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeoArticleRepository extends JpaRepository<SeoArticle, Long> {
    Optional<SeoArticle> findBySlug(String slug);
    boolean existsBySlug(String slug);
    Optional<SeoArticle> findByPropertyId(Long propertyId);
    long countByStatus(SeoArticleStatus status);
    List<SeoArticle> findByStatus(SeoArticleStatus status);
}
