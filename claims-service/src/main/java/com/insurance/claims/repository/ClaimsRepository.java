package com.insurance.claims.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.insurance.claims.entity.Claim;

@Repository
public interface ClaimsRepository
        extends JpaRepository<Claim, Long> {

    List<Claim> findByCustomerId(Long customerId);

    List<Claim> findByPolicyId(Long policyId);

    List<Claim> findByStatus(String status);

    Optional<Claim> findByClaimNumber(String claimNumber);

}