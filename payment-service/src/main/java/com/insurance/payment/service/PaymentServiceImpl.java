
package com.insurance.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.insurance.payment.client.PremiumClient;
import com.insurance.payment.dto.PaymentRequest;
import com.insurance.payment.dto.PaymentResponse;
import com.insurance.payment.entity.Payment;
import com.insurance.payment.exception.ResourceNotFoundException;
import com.insurance.payment.repository.PaymentRepository;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PremiumClient premiumClient;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            PremiumClient premiumClient) {

        this.paymentRepository = paymentRepository;
        this.premiumClient = premiumClient;
    }

    @Override
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {

        // Get premium details from Premium Service
        Map<String, Object> premium =
                premiumClient.getPremiumById(request.getPremiumId());

        if (premium == null || premium.get("amount") == null) {
            throw new ResourceNotFoundException(
                    "Premium details not found");
        }

        Number premiumAmount = (Number) premium.get("amount");

        // Validate payment amount
        if (Double.compare(
                premiumAmount.doubleValue(),
                request.getAmount()) != 0) {

            throw new IllegalArgumentException(
                    "Payment amount does not match premium amount");
        }

        // Validate policy ID against premium record
        Number premiumPolicyId =
                (Number) premium.get("policyId");

        if (premiumPolicyId == null ||
                premiumPolicyId.longValue() != request.getPolicyId()) {

            throw new IllegalArgumentException(
                    "Policy ID does not match premium record");
        }

        // Create payment
        Payment payment = new Payment();

        payment.setPremiumId(request.getPremiumId());
        payment.setPolicyId(request.getPolicyId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());

        payment.setTransactionId(
                "TXN-" + UUID.randomUUID());

        // Demo payment simulation, not a real gateway transaction
        payment.setPaymentStatus("SUCCESS");

        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment =
                paymentRepository.save(payment);

        return convertToResponse(savedPayment);
    }

    @Override
    public PaymentResponse getPaymentById(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId));

        return convertToResponse(payment);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getPaymentsByPremiumId(
            Long premiumId) {

        return paymentRepository.findByPremiumId(premiumId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getPaymentsByPolicyId(
            Long policyId) {

        return paymentRepository.findByPolicyId(policyId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getPaymentsByStatus(
            String status) {

        return paymentRepository.findByPaymentStatus(
                status.toUpperCase())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Entity to DTO conversion
    private PaymentResponse convertToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getPaymentId());
        response.setPremiumId(payment.getPremiumId());
        response.setPolicyId(payment.getPolicyId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionId(payment.getTransactionId());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }
}
