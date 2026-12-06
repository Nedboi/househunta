package com.househunt.repository;

import com.househunt.model.entity.PaymentGatewayConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentGatewayConfigRepository extends JpaRepository<PaymentGatewayConfig, Long> {

    PaymentGatewayConfig findByProviderAndIsActiveTrue(String provider);

    PaymentGatewayConfig findFirstByProviderOrderByIdDesc(String provider);

    boolean existsByProviderAndIsActiveTrue(String provider);
}
