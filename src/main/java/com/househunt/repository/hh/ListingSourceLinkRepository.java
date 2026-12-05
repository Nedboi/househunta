package com.househunt.repository.hh;

import com.househunt.model.entity.hh.ListingSourceLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListingSourceLinkRepository extends JpaRepository<ListingSourceLink, Long> {
    List<ListingSourceLink> findByIncomingMessageId(Long incomingMessageId);
    List<ListingSourceLink> findByPropertyId(Long propertyId);
    boolean existsByIncomingMessageId(Long incomingMessageId);

    @Query("SELECT COUNT(DISTINCT l.propertyId) FROM ListingSourceLink l")
    long countDistinctPropertyIds();
}
