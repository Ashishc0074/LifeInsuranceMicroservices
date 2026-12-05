package com.insurance.claims.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.insurance.claims.client.CustomerClient;
import com.insurance.claims.client.PolicyClient;

import com.insurance.claims.dto.ClaimRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.ClaimStatusRequest;
import com.insurance.claims.dto.CustomerResponse;
import com.insurance.claims.dto.PolicyResponse;

import com.insurance.claims.entity.Claim;

import com.insurance.claims.exception.ResourceNotFoundException;

import com.insurance.claims.repository.ClaimsRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ClaimsServiceImpl implements ClaimsService {

    private final ClaimsRepository claimsRepository;

    private final CustomerClient customerClient;

    private final PolicyClient policyClient;
    
    

    public ClaimsServiceImpl(
    		ClaimsRepository claimsRepository, 
    		CustomerClient customerClient,
			PolicyClient policyClient) {
		super();
		this.claimsRepository = claimsRepository;
		this.customerClient = customerClient;
		this.policyClient = policyClient;
	}

	// CREATE CLAIM
    @Override
    public ClaimResponse createClaim(ClaimRequest request) {

        // Validate Customer
        CustomerResponse customer =
                customerClient.getCustomerById(
                        request.getCustomerId());

        if (customer == null) {
            throw new ResourceNotFoundException(
                    "Customer not found");
        }

        // Validate Policy
        PolicyResponse policy =
                policyClient.getPolicyById(
                        request.getPolicyId());

        if (policy == null) {
            throw new ResourceNotFoundException(
                    "Policy not found");
        }

        // Verify policy belongs to customer
        if (!request.getCustomerId().equals(
                policy.getCustomerId())) {

            throw new IllegalArgumentException(
                    "Policy does not belong to this customer");
        }

        // Verify policy is active
        if (!"ACTIVE".equalsIgnoreCase(policy.getStatus())) {

            throw new IllegalArgumentException(
                    "Cannot create claim for inactive policy");
        }

        // Validate incident date
        if (request.getIncidentDate().isAfter(
                java.time.LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Incident date cannot be in the future");
        }

        // Validate claim amount
        if (policy.getSumAssured() != null &&
                request.getClaimAmount() > policy.getSumAssured()) {

            throw new IllegalArgumentException(
                    "Claim amount cannot exceed sum assured");
        }

        Claim claim = new Claim();

        claim.setClaimNumber(
                "CLM-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase());

        claim.setCustomerId(request.getCustomerId());

        claim.setPolicyId(request.getPolicyId());

        claim.setClaimType(request.getClaimType());

        claim.setIncidentDate(request.getIncidentDate());

        claim.setClaimAmount(request.getClaimAmount());

        claim.setDescription(request.getDescription());

        claim.setStatus("SUBMITTED");

        claim.setRemarks("Claim submitted successfully");

        Claim savedClaim = claimsRepository.save(claim);

        return convertToResponse(savedClaim);
    }

    // GET CLAIM BY ID
    @Override
    @Transactional(readOnly = true)
    public ClaimResponse getClaimById(Long claimId) {

        Claim claim = claimsRepository.findById(claimId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Claim not found with ID: " + claimId));

        return convertToResponse(claim);
    }

    // GET ALL CLAIMS
    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getAllClaims() {

        return claimsRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET CLAIMS BY CUSTOMER
    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByCustomerId(
            Long customerId) {

        return claimsRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET CLAIMS BY POLICY
    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByPolicyId(
            Long policyId) {

        return claimsRepository.findByPolicyId(policyId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET CLAIMS BY STATUS
    @Override
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaimsByStatus(
            String status) {

        return claimsRepository.findByStatus(status)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // UPDATE CLAIM STATUS
    @Override
    public ClaimResponse updateClaimStatus(
            Long claimId, ClaimStatusRequest request) {

        Claim claim = claimsRepository.findById(claimId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Claim not found with ID: " + claimId));

        String status = request.getStatus().toUpperCase();

        if (!List.of(
                "UNDER_REVIEW",
                "APPROVED",
                "REJECTED",
                "SETTLED"
        ).contains(status)) {

            throw new IllegalArgumentException(
                    "Invalid claim status");
        }

        // Validate status transitions
        if ("SUBMITTED".equals(claim.getStatus())
                && !"UNDER_REVIEW".equals(status)) {

            throw new IllegalArgumentException(
                    "Submitted claims must first move to UNDER_REVIEW");
        }

        if ("UNDER_REVIEW".equals(claim.getStatus())
                && !List.of("APPROVED", "REJECTED").contains(status)) {

            throw new IllegalArgumentException(
                    "Under-review claims can only be APPROVED or REJECTED");
        }

        if ("APPROVED".equals(claim.getStatus())
                && !"SETTLED".equals(status)) {

            throw new IllegalArgumentException(
                    "Approved claims can only move to SETTLED");
        }

        if ("REJECTED".equals(claim.getStatus())
                || "SETTLED".equals(claim.getStatus())) {

            throw new IllegalArgumentException(
                    "Claim is already in a final status");
        }

        claim.setStatus(status);

        claim.setRemarks(request.getRemarks());

        Claim updatedClaim = claimsRepository.save(claim);

        return convertToResponse(updatedClaim);
    }

    // DELETE CLAIM
    @Override
    public void deleteClaim(Long claimId) {

        Claim claim = claimsRepository.findById(claimId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Claim not found with ID: " + claimId));

        if (!"SUBMITTED".equals(claim.getStatus())) {

            throw new IllegalArgumentException(
                    "Only submitted claims can be deleted");
        }

        claimsRepository.delete(claim);
    }

    // ENTITY TO DTO CONVERSION
    private ClaimResponse convertToResponse(Claim claim) {

        ClaimResponse response = new ClaimResponse();

        response.setClaimId(claim.getClaimId());

        response.setClaimNumber(claim.getClaimNumber());

        response.setCustomerId(claim.getCustomerId());

        response.setPolicyId(claim.getPolicyId());

        response.setClaimType(claim.getClaimType());

        response.setIncidentDate(claim.getIncidentDate());

        response.setClaimAmount(claim.getClaimAmount());

        response.setDescription(claim.getDescription());

        response.setStatus(claim.getStatus());

        response.setRemarks(claim.getRemarks());

        response.setCreatedAt(claim.getCreatedAt());

        response.setUpdatedAt(claim.getUpdatedAt());

        return response;
    }
}