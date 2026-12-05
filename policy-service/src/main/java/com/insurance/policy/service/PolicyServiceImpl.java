
package com.insurance.policy.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.insurance.policy.dto.PolicyRequest;
import com.insurance.policy.dto.PolicyResponse;
import com.insurance.policy.entity.Policy;
import com.insurance.policy.exception.BusinessValidationException;
import com.insurance.policy.exception.PolicyNotFoundException;
import com.insurance.policy.repository.PolicyRepository;

@Service
@Transactional
public class PolicyServiceImpl implements PolicyService {

    @Autowired
    private PolicyRepository policyRepository;

    @Override
    public PolicyResponse createPolicy(PolicyRequest request) {

        validateDates(request.getStartDate(), request.getEndDate());

        Policy policy = new Policy();

        policy.setPolicyNumber(generatePolicyNumber());
        policy.setCustomerId(request.getCustomerId());
        policy.setPolicyName(request.getPolicyName());
        policy.setPolicyType(request.getPolicyType());
        policy.setSumAssured(request.getSumAssured());
        policy.setPremiumAmount(request.getPremiumAmount());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        policy.setStatus("ACTIVE");

        Policy savedPolicy = policyRepository.save(policy);

        return convertToResponse(savedPolicy);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyResponse getPolicyById(Long policyId) {

        Policy policy = findPolicy(policyId);

        return convertToResponse(policy);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getAllPolicies() {

        return policyRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PolicyResponse updatePolicy(
            Long policyId, PolicyRequest request) {

        validateDates(request.getStartDate(), request.getEndDate());

        Policy policy = findPolicy(policyId);

        if ("CANCELLED".equals(policy.getStatus())) {
            throw new BusinessValidationException(
                    "Cancelled policy cannot be updated");
        }

        policy.setCustomerId(request.getCustomerId());
        policy.setPolicyName(request.getPolicyName());
        policy.setPolicyType(request.getPolicyType());
        policy.setSumAssured(request.getSumAssured());
        policy.setPremiumAmount(request.getPremiumAmount());
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());

        Policy updatedPolicy = policyRepository.save(policy);

        return convertToResponse(updatedPolicy);
    }

    @Override
    public void deletePolicy(Long policyId) {

        Policy policy = findPolicy(policyId);

        policyRepository.delete(policy);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getPoliciesByCustomerId(Long customerId) {

        return policyRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> getPoliciesByType(String policyType) {

        return policyRepository.findByPolicyTypeIgnoreCase(policyType)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyResponse> getPoliciesWithPagination(
            int page, int size, String sortBy, String direction) {

        if (page < 0 || size <= 0 || size > 100) {
            throw new BusinessValidationException(
                    "Page must be >= 0 and size must be between 1 and 100");
        }

        List<String> allowedFields = List.of(
                "policyId", "policyNumber", "customerId",
                "policyName", "policyType", "sumAssured",
                "premiumAmount", "startDate", "endDate", "status");

        if (!allowedFields.contains(sortBy)) {
            throw new BusinessValidationException(
                    "Invalid sorting field: " + sortBy);
        }

        Sort sort;

        if ("DESC".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).descending();
        } else if ("ASC".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).ascending();
        } else {
            throw new BusinessValidationException(
                    "Direction must be ASC or DESC");
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        return policyRepository.findAll(pageable)
                .map(this::convertToResponse);
    }

    @Override
    public PolicyResponse renewPolicy(
            Long policyId, LocalDate newEndDate) {

        Policy policy = findPolicy(policyId);

        if ("CANCELLED".equals(policy.getStatus())) {
            throw new BusinessValidationException(
                    "Cancelled policy cannot be renewed");
        }

        if (!newEndDate.isAfter(policy.getEndDate())) {
            throw new BusinessValidationException(
                    "New end date must be after the current end date");
        }

        policy.setEndDate(newEndDate);
        policy.setStatus("ACTIVE");

        Policy renewedPolicy = policyRepository.save(policy);

        return convertToResponse(renewedPolicy);
    }

    @Override
    public PolicyResponse cancelPolicy(Long policyId) {

        Policy policy = findPolicy(policyId);

        if ("CANCELLED".equals(policy.getStatus())) {
            throw new BusinessValidationException(
                    "Policy is already cancelled");
        }

        policy.setStatus("CANCELLED");

        Policy cancelledPolicy = policyRepository.save(policy);

        return convertToResponse(cancelledPolicy);
    }

    private Policy findPolicy(Long policyId) {

        return policyRepository.findById(policyId)
                .orElseThrow(() -> new PolicyNotFoundException(
                        "Policy not found with ID: " + policyId));
    }

    private String generatePolicyNumber() {

        return "POL" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {

        if (!endDate.isAfter(startDate)) {
            throw new BusinessValidationException(
                    "End date must be after start date");
        }
    }

    private PolicyResponse convertToResponse(Policy policy) {

        PolicyResponse response = new PolicyResponse();

        response.setPolicyId(policy.getPolicyId());
        response.setPolicyNumber(policy.getPolicyNumber());
        response.setCustomerId(policy.getCustomerId());
        response.setPolicyName(policy.getPolicyName());
        response.setPolicyType(policy.getPolicyType());
        response.setSumAssured(policy.getSumAssured());
        response.setPremiumAmount(policy.getPremiumAmount());
        response.setStartDate(policy.getStartDate());
        response.setEndDate(policy.getEndDate());
        response.setStatus(policy.getStatus());
        response.setCreatedAt(policy.getCreatedAt());
        response.setUpdatedAt(policy.getUpdatedAt());

        return response;
    }
}
