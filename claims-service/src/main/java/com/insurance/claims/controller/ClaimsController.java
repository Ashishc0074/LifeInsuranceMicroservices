package com.insurance.claims.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import com.insurance.claims.dto.ClaimRequest;
import com.insurance.claims.dto.ClaimResponse;
import com.insurance.claims.dto.ClaimStatusRequest;

import com.insurance.claims.service.ClaimsService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimsController {

    private final ClaimsService claimsService;
    
    // Constructor injection
    public ClaimsController(ClaimsService claimsService) {
        this.claimsService = claimsService;
    }

    // CREATE CLAIM
    @PostMapping
    public ResponseEntity<ClaimResponse> createClaim(
            @Valid @RequestBody ClaimRequest request) {

        ClaimResponse response =
                claimsService.createClaim(request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // GET ALL CLAIMS
    @GetMapping
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {

        return ResponseEntity.ok(
                claimsService.getAllClaims());
    }

    // GET CLAIM BY ID
    @GetMapping("/{claimId}")
    public ResponseEntity<ClaimResponse> getClaimById(
            @PathVariable Long claimId) {

        return ResponseEntity.ok(
                claimsService.getClaimById(claimId));
    }

    // GET CLAIMS BY CUSTOMER ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ClaimResponse>>
            getClaimsByCustomerId(
                    @PathVariable Long customerId) {

        return ResponseEntity.ok(
                claimsService.getClaimsByCustomerId(customerId));
    }

    // GET CLAIMS BY POLICY ID
    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<ClaimResponse>>
            getClaimsByPolicyId(
                    @PathVariable Long policyId) {

        return ResponseEntity.ok(
                claimsService.getClaimsByPolicyId(policyId));
    }

    // GET CLAIMS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ClaimResponse>>
            getClaimsByStatus(
                    @PathVariable String status) {

        return ResponseEntity.ok(
                claimsService.getClaimsByStatus(status));
    }

    // UPDATE CLAIM STATUS
    @PutMapping("/{claimId}/status")
    public ResponseEntity<ClaimResponse> updateClaimStatus(
            @PathVariable Long claimId,
            @Valid @RequestBody ClaimStatusRequest request) {

        return ResponseEntity.ok(
                claimsService.updateClaimStatus(
                        claimId, request));
    }

    // DELETE CLAIM
    @DeleteMapping("/{claimId}")
    public ResponseEntity<String> deleteClaim(
            @PathVariable Long claimId) {

        claimsService.deleteClaim(claimId);

        return ResponseEntity.ok(
                "Claim deleted successfully");
    }
}