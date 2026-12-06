package com.househunt.repository;

import com.househunt.model.entity.HousingAdvertiser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HousingAdvertiserRepository extends JpaRepository<HousingAdvertiser, Long> {

    Optional<HousingAdvertiser> findByPublicUsername(String publicUsername);

    List<HousingAdvertiser> findTop100ByOrderByCreatedAtDesc();
}