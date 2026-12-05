
package com.insurance.policy.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;

import com.insurance.policy.dto.PolicyRequest;
import com.insurance.policy.dto.PolicyResponse;

public interface PolicyService {

    PolicyResponse createPolicy(PolicyRequest request);

    PolicyResponse getPolicyById(Long policyId);

    List<PolicyResponse> getAllPolicies();

    PolicyResponse updatePolicy(Long policyId, PolicyRequest request);

    void deletePolicy(Long policyId);

    List<PolicyResponse> getPoliciesByCustomerId(Long customerId);

    List<PolicyResponse> getPoliciesByType(String policyType);

    Page<PolicyResponse> getPoliciesWithPagination(
            int page, int size, String sortBy, String direction);

    PolicyResponse renewPolicy(Long policyId, LocalDate newEndDate);

    PolicyResponse cancelPolicy(Long policyId);
}
