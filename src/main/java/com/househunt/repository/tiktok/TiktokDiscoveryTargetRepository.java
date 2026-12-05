package com.househunt.repository.tiktok;

import com.househunt.model.entity.tiktok.TiktokDiscoveryTarget;
import com.househunt.model.enums.tiktok.DiscoveryProvider;
import com.househunt.model.enums.tiktok.DiscoveryStatus;
import com.househunt.model.enums.tiktok.DiscoveryTargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TiktokDiscoveryTargetRepository extends JpaRepository<TiktokDiscoveryTarget, Long> {

    Page<TiktokDiscoveryTarget> findByStatusOrderByCreatedAtAsc(DiscoveryStatus status, Pageable pageable);

    Page<TiktokDiscoveryTarget> findByTargetTypeAndStatus(DiscoveryTargetType targetType, DiscoveryStatus status, Pageable pageable);

    Page<TiktokDiscoveryTarget> findByProviderAndStatus(DiscoveryProvider provider, DiscoveryStatus status, Pageable pageable);

    Optional<TiktokDiscoveryTarget> findByTargetTypeAndTargetValueAndProvider(DiscoveryTargetType targetType,
                                                                                String targetValue,
                                                                                DiscoveryProvider provider);

    List<TiktokDiscoveryTarget> findByHasMoreTrue();
}
