
package com.insurance.policy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.policy.entity.Policy;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

	List<Policy> findByCustomerId(Long customerId);

	List<Policy> findByPolicyTypeIgnoreCase(String policyType);

	List<Policy> findByStatus(String status);

	boolean existsByPolicyNumber(String policyNumber);
}
