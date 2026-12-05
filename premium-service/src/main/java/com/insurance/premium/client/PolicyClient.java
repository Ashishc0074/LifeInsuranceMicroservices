
package com.insurance.premium.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.insurance.premium.dto.PolicyResponse;

@FeignClient(name = "POLICY-SERVICE")
public interface PolicyClient {

    @GetMapping("/api/policies/{policyId}")
    PolicyResponse getPolicyById(
            @PathVariable("policyId") Long policyId);
}
