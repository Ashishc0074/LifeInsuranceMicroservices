
package com.insurance.premium.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.insurance.premium.dto.PremiumRequest;
import com.insurance.premium.dto.PremiumResponse;
import com.insurance.premium.service.PremiumService;

@RestController
@RequestMapping("/api/premiums")
@CrossOrigin(origins = "*")
public class PremiumController {

    @Autowired
    private PremiumService premiumService;

    // Calculate Premium
    @PostMapping("/calculate")
    public ResponseEntity<PremiumResponse> calculatePremium(
            @Valid @RequestBody PremiumRequest request) {

        PremiumResponse response =
                premiumService.calculatePremium(request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // Get Premium By ID
    @GetMapping("/{premiumId}")
    public ResponseEntity<PremiumResponse> getPremiumById(
            @PathVariable Long premiumId) {

        return ResponseEntity.ok(
                premiumService.getPremiumById(premiumId));
    }

    // Get All Premiums
    @GetMapping
    public ResponseEntity<List<PremiumResponse>> getAllPremiums() {

        return ResponseEntity.ok(
                premiumService.getAllPremiums());
    }

    // Get Premiums By Policy ID
    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<PremiumResponse>> getPremiumsByPolicyId(
            @PathVariable Long policyId) {

        return ResponseEntity.ok(
                premiumService.getPremiumsByPolicyId(policyId));
    }

    // Get Premium History By Customer ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PremiumResponse>> getPremiumsByCustomerId(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                premiumService.getPremiumsByCustomerId(customerId));
    }

    // Get Premium Breakdown
    @GetMapping("/{premiumId}/breakdown")
    public ResponseEntity<PremiumResponse> getPremiumBreakdown(
            @PathVariable Long premiumId) {

        return ResponseEntity.ok(
                premiumService.getPremiumById(premiumId));
    }

    // Update Premium
    @PutMapping("/{premiumId}")
    public ResponseEntity<PremiumResponse> updatePremium(
            @PathVariable Long premiumId,
            @Valid @RequestBody PremiumRequest request) {

        return ResponseEntity.ok(
                premiumService.updatePremium(premiumId, request));
    }

    // Delete Premium
    @DeleteMapping("/{premiumId}")
    public ResponseEntity<String> deletePremium(
            @PathVariable Long premiumId) {

        premiumService.deletePremium(premiumId);

        return ResponseEntity.ok(
                "Premium deleted successfully");
    }

    // Mark Premium As Paid
    @PatchMapping("/{premiumId}/paid")
    public ResponseEntity<PremiumResponse> markPremiumAsPaid(
            @PathVariable Long premiumId) {

        return ResponseEntity.ok(
                premiumService.markPremiumAsPaid(premiumId));
    }
}
