package com.househunt.repository;

import com.househunt.model.entity.AcquisitionKeyword;
import com.househunt.model.enums.AcquisitionKeywordCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcquisitionKeywordRepository extends JpaRepository<AcquisitionKeyword, Long> {

    List<AcquisitionKeyword> findByIsActiveTrueOrderByCategoryAscPhraseAsc();

    List<AcquisitionKeyword> findByCategoryAndIsActiveTrueOrderByPhraseAsc(AcquisitionKeywordCategory category);

    boolean existsByPhrase(String phrase);
}