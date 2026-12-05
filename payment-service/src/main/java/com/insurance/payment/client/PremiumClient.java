
package com.insurance.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "premium-service")
public interface PremiumClient {

    @GetMapping("/api/premiums/{premiumId}")
    Map<String, Object> getPremiumById(
            @PathVariable("premiumId") Long premiumId);
}
