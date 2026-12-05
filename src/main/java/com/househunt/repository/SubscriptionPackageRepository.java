package com.househunt.repository;

import com.househunt.model.entity.SubscriptionPackage;
import com.househunt.model.enums.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionPackageRepository extends JpaRepository<SubscriptionPackage, Long> {

    List<SubscriptionPackage> findByIsActiveTrueOrderBySortOrderAsc();

    Optional<SubscriptionPackage> findByPlanTypeAndIsActiveTrue(PlanType planType);

    List<SubscriptionPackage> findByPlanTypeAndIsActiveTrueOrderByPriceAsc(PlanType planType);

    Optional<SubscriptionPackage> findByIsDefaultTrue();

    void deleteByPlanType(PlanType planType);
}
