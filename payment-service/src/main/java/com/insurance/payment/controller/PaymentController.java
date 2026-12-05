
package com.insurance.payment.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.insurance.payment.dto.PaymentRequest;
import com.insurance.payment.dto.PaymentResponse;
import com.insurance.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Create payment
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                paymentService.createPayment(request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // Get payment by ID
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(paymentId));
    }

    // Get all payments
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments());
    }

    // Get payments by premium ID
    @GetMapping("/premium/{premiumId}")
    public ResponseEntity<List<PaymentResponse>> getByPremiumId(
            @PathVariable Long premiumId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByPremiumId(premiumId));
    }

    // Get payments by policy ID
    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<PaymentResponse>> getByPolicyId(
            @PathVariable Long policyId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByPolicyId(policyId));
    }

    // Get payments by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<PaymentResponse>> getByStatus(
            @PathVariable String status) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByStatus(status));
    }
}
