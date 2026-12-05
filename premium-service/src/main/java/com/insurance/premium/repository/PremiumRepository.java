
package com.insurance.premium.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.premium.entity.Premium;

@Repository
public interface PremiumRepository extends JpaRepository<Premium, Long> {

    List<Premium> findByPolicyId(Long policyId);

    List<Premium> findByCustomerId(Long customerId);

    List<Premium> findByStatus(String status);
}
