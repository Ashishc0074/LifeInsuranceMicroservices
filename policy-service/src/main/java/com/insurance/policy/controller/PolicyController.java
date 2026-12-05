
package com.insurance.policy.controller;

import java.time.LocalDate;
import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.insurance.policy.dto.PolicyRequest;
import com.insurance.policy.dto.PolicyResponse;
import com.insurance.policy.service.PolicyService;

@RestController
@RequestMapping("/api/policies")
@CrossOrigin(origins = "*")
public class PolicyController {

    @Autowired
    private PolicyService policyService;

    // Create Policy
    @PostMapping
    public ResponseEntity<PolicyResponse> createPolicy(
            @Valid @RequestBody PolicyRequest request) {

        PolicyResponse response = policyService.createPolicy(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get Policy By ID
    @GetMapping("/{policyId}")
    public ResponseEntity<PolicyResponse> getPolicyById(
            @PathVariable Long policyId) {

        return ResponseEntity.ok(
                policyService.getPolicyById(policyId));
    }

    // Get All Policies
    @GetMapping
    public ResponseEntity<List<PolicyResponse>> getAllPolicies() {

        return ResponseEntity.ok(
                policyService.getAllPolicies());
    }

    // Update Policy
    @PutMapping("/{policyId}")
    public ResponseEntity<PolicyResponse> updatePolicy(
            @PathVariable Long policyId,
            @Valid @RequestBody PolicyRequest request) {

        return ResponseEntity.ok(
                policyService.updatePolicy(policyId, request));
    }

    // Delete Policy
    @DeleteMapping("/{policyId}")
    public ResponseEntity<String> deletePolicy(
            @PathVariable Long policyId) {

        policyService.deletePolicy(policyId);

        return ResponseEntity.ok("Policy deleted successfully");
    }

    // Get Policies By Customer ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PolicyResponse>> getPoliciesByCustomerId(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                policyService.getPoliciesByCustomerId(customerId));
    }

    // Search Policies By Type
    @GetMapping("/type/{policyType}")
    public ResponseEntity<List<PolicyResponse>> getPoliciesByType(
            @PathVariable String policyType) {

        return ResponseEntity.ok(
                policyService.getPoliciesByType(policyType));
    }

    // Pagination and Sorting
    @GetMapping("/pagination")
    public ResponseEntity<Page<PolicyResponse>> getPoliciesWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "policyId") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        return ResponseEntity.ok(
                policyService.getPoliciesWithPagination(
                        page, size, sortBy, direction));
    }

    // Renew Policy
    @PatchMapping("/{policyId}/renew")
    public ResponseEntity<PolicyResponse> renewPolicy(
            @PathVariable Long policyId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate newEndDate) {

        return ResponseEntity.ok(
                policyService.renewPolicy(policyId, newEndDate));
    }

    // Cancel Policy
    @PatchMapping("/{policyId}/cancel")
    public ResponseEntity<PolicyResponse> cancelPolicy(
            @PathVariable Long policyId) {

        return ResponseEntity.ok(
                policyService.cancelPolicy(policyId));
    }
}
