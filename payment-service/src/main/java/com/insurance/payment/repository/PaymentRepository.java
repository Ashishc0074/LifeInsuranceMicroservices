
package com.insurance.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.payment.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByPremiumId(Long premiumId);

    List<Payment> findByPolicyId(Long policyId);

    List<Payment> findByPaymentStatus(String paymentStatus);
}
