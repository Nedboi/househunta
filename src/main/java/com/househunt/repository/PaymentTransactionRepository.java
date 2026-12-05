package com.househunt.repository;

import com.househunt.model.entity.PaymentTransaction;
import com.househunt.model.entity.PaymentTransaction.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    Optional<PaymentTransaction> findByTxRef(String txRef);

    List<PaymentTransaction> findByUserIdAndStatus(Long userId, PaymentStatus status);

    List<PaymentTransaction> findByStatus(PaymentStatus status);

    Optional<PaymentTransaction> findByFlutterwaveRef(String flutterwaveRef);
}
