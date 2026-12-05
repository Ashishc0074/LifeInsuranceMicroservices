
package com.insurance.premium.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.insurance.premium.client.PolicyClient;
import com.insurance.premium.dto.PolicyResponse;
import com.insurance.premium.dto.PremiumRequest;
import com.insurance.premium.dto.PremiumResponse;
import com.insurance.premium.entity.Premium;
import com.insurance.premium.exception.BusinessValidationException;
import com.insurance.premium.exception.PremiumNotFoundException;
import com.insurance.premium.repository.PremiumRepository;

import feign.FeignException;

@Service
@Transactional
public class PremiumServiceImpl implements PremiumService {

    @Autowired
    private PremiumRepository premiumRepository;

    @Autowired
    private PolicyClient policyClient;

    @Override
    public PremiumResponse calculatePremium(PremiumRequest request) {

        // Get policy details from Policy Service
        PolicyResponse policy = getPolicyFromService(request.getPolicyId());

        if (!"ACTIVE".equalsIgnoreCase(policy.getStatus())) {
            throw new BusinessValidationException(
                    "Premium cannot be calculated for an inactive policy");
        }

        if (policy.getSumAssured() == null
                || policy.getSumAssured().compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessValidationException(
                    "Policy sum assured must be greater than zero");
        }

        String frequency = request.getPaymentFrequency()
                .trim().toUpperCase();

        int installments = getInstallmentsPerYear(frequency);

        // Demonstration rates only; not actuarial insurance rates
        BigDecimal rate = getRateByPolicyType(policy.getPolicyType());

        // Annual premium = Sum assured * rate / 100
        BigDecimal annualPremium = policy.getSumAssured()
                .multiply(rate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        // Installment amount based on payment frequency
        BigDecimal installmentAmount = annualPremium.divide(
                new BigDecimal(installments),
                2,
                RoundingMode.HALF_UP);

        Premium premium = new Premium();

        premium.setPolicyId(policy.getPolicyId());
        premium.setCustomerId(policy.getCustomerId());
        premium.setSumAssured(policy.getSumAssured());
        premium.setRatePercentage(rate);
        premium.setAnnualPremium(annualPremium);
        premium.setInstallmentAmount(installmentAmount);
        premium.setPaymentFrequency(frequency);
        premium.setInstallmentsPerYear(installments);
        premium.setStatus("PENDING");

        Premium savedPremium = premiumRepository.save(premium);

        return convertToResponse(savedPremium);
    }

    @Override
    @Transactional(readOnly = true)
    public PremiumResponse getPremiumById(Long premiumId) {

        Premium premium = findPremium(premiumId);

        return convertToResponse(premium);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PremiumResponse> getAllPremiums() {

        return premiumRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PremiumResponse> getPremiumsByPolicyId(Long policyId) {

        return premiumRepository.findByPolicyId(policyId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PremiumResponse> getPremiumsByCustomerId(Long customerId) {

        return premiumRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PremiumResponse updatePremium(
            Long premiumId, PremiumRequest request) {

        Premium existingPremium = findPremium(premiumId);

        if ("PAID".equalsIgnoreCase(existingPremium.getStatus())) {
            throw new BusinessValidationException(
                    "Paid premium cannot be modified");
        }

        if (!existingPremium.getPolicyId().equals(request.getPolicyId())) {
            throw new BusinessValidationException(
                    "Policy ID cannot be changed for an existing premium");
        }

        PolicyResponse policy = getPolicyFromService(request.getPolicyId());

        if (!"ACTIVE".equalsIgnoreCase(policy.getStatus())) {
            throw new BusinessValidationException(
                    "Premium cannot be updated for an inactive policy");
        }

        if (policy.getSumAssured() == null
                || policy.getSumAssured().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessValidationException(
                    "Policy sum assured must be greater than zero");
        }

        String frequency = request.getPaymentFrequency()
                .trim().toUpperCase();

        int installments = getInstallmentsPerYear(frequency);

        BigDecimal rate = getRateByPolicyType(policy.getPolicyType());

        BigDecimal annualPremium = policy.getSumAssured()
                .multiply(rate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        BigDecimal installmentAmount = annualPremium.divide(
                new BigDecimal(installments),
                2,
                RoundingMode.HALF_UP);

        existingPremium.setSumAssured(policy.getSumAssured());
        existingPremium.setCustomerId(policy.getCustomerId());
        existingPremium.setRatePercentage(rate);
        existingPremium.setAnnualPremium(annualPremium);
        existingPremium.setInstallmentAmount(installmentAmount);
        existingPremium.setPaymentFrequency(frequency);
        existingPremium.setInstallmentsPerYear(installments);

        return convertToResponse(
                premiumRepository.save(existingPremium));
    }

    @Override
    public void deletePremium(Long premiumId) {

        Premium premium = findPremium(premiumId);

        if ("PAID".equalsIgnoreCase(premium.getStatus())) {
            throw new BusinessValidationException(
                    "Paid premium cannot be deleted");
        }

        premiumRepository.delete(premium);
    }

    @Override
    public PremiumResponse markPremiumAsPaid(Long premiumId) {

        Premium premium = findPremium(premiumId);

        if ("PAID".equalsIgnoreCase(premium.getStatus())) {
            throw new BusinessValidationException(
                    "Premium is already marked as paid");
        }

        premium.setStatus("PAID");

        return convertToResponse(
                premiumRepository.save(premium));
    }

    private PolicyResponse getPolicyFromService(Long policyId) {

        try {
            return policyClient.getPolicyById(policyId);

        } catch (FeignException.NotFound ex) {

            throw new BusinessValidationException(
                    "Policy does not exist with ID: " + policyId);

        } catch (FeignException ex) {

            throw new BusinessValidationException(
                    "Unable to communicate with Policy Service. "
                    + "Check whether Policy Service is running.");
        }
    }

    private int getInstallmentsPerYear(String frequency) {

        switch (frequency) {

            case "ANNUAL":
                return 1;

            case "SEMI_ANNUAL":
                return 2;

            case "QUARTERLY":
                return 4;

            case "MONTHLY":
                return 12;

            default:
                throw new BusinessValidationException(
                        "Frequency must be ANNUAL, SEMI_ANNUAL, "
                        + "QUARTERLY or MONTHLY");
        }
    }

    private BigDecimal getRateByPolicyType(String policyType) {

        if (policyType == null) {
            throw new BusinessValidationException(
                    "Policy type is missing");
        }

        switch (policyType.trim().toUpperCase()) {

            case "TERM_LIFE":
                return new BigDecimal("0.30");

            case "WHOLE_LIFE":
                return new BigDecimal("0.45");
                
            case "HEALTH":
                return new BigDecimal("0.60");

            case "ENDOWMENT":
                return new BigDecimal("0.75");
                
            default:
                throw new BusinessValidationException(
                        "Unsupported policy type: " + policyType);
        }
    }

    private Premium findPremium(Long premiumId) {

        return premiumRepository.findById(premiumId)
                .orElseThrow(() -> new PremiumNotFoundException(
                        "Premium not found with ID: " + premiumId));
    }

    private PremiumResponse convertToResponse(Premium premium) {

        PremiumResponse response = new PremiumResponse();

        response.setPremiumId(premium.getPremiumId());
        response.setPolicyId(premium.getPolicyId());
        response.setCustomerId(premium.getCustomerId());
        response.setSumAssured(premium.getSumAssured());
        response.setRatePercentage(premium.getRatePercentage());
        response.setAnnualPremium(premium.getAnnualPremium());
        response.setInstallmentAmount(premium.getInstallmentAmount());
        response.setPaymentFrequency(premium.getPaymentFrequency());
        response.setInstallmentsPerYear(
                premium.getInstallmentsPerYear());
        response.setStatus(premium.getStatus());
        response.setCalculationDate(premium.getCalculationDate());
        response.setCreatedAt(premium.getCreatedAt());
        response.setUpdatedAt(premium.getUpdatedAt());

        return response;
    }
}
