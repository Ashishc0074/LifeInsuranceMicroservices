package com.insurance.claims.service;

import java.util.List;

import com.insurance.claims.dto.ClaimRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.ClaimStatusRequest;

public interface ClaimsService {

    ClaimResponse createClaim(ClaimRequest request);

    ClaimResponse getClaimById(Long claimId);

    List<ClaimResponse> getAllClaims();

    List<ClaimResponse> getClaimsByCustomerId(Long customerId);

    List<ClaimResponse> getClaimsByPolicyId(Long policyId);

    List<ClaimResponse> getClaimsByStatus(String status);

    ClaimResponse updateClaimStatus(
            Long claimId, ClaimStatusRequest request);

    void deleteClaim(Long claimId);

}