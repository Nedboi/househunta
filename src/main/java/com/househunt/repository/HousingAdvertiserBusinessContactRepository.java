package com.househunt.repository;

import com.househunt.model.entity.HousingAdvertiserBusinessContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HousingAdvertiserBusinessContactRepository
        extends JpaRepository<HousingAdvertiserBusinessContact, Long> {

    List<HousingAdvertiserBusinessContact> findByAdvertiserId(Long advertiserId);
}