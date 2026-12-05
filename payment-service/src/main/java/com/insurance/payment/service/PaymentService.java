
package com.insurance.payment.service;

import java.util.List;

import com.insurance.payment.dto.PaymentRequest;
import com.insurance.payment.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPayment(PaymentRequest request);

    PaymentResponse getPaymentById(Long paymentId);

    List<PaymentResponse> getAllPayments();

    List<PaymentResponse> getPaymentsByPremiumId(Long premiumId);

    List<PaymentResponse> getPaymentsByPolicyId(Long policyId);

    List<PaymentResponse> getPaymentsByStatus(String status);
}
