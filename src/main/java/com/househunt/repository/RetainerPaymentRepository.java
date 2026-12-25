package com.househunt.repository;

import com.househunt.model.entity.RetainerPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RetainerPaymentRepository extends JpaRepository<RetainerPayment, Long> {

    Optional<RetainerPayment> findByAgentIdAndMonth(Long agentId, String month);

    List<RetainerPayment> findByAgentId(Long agentId);
}
