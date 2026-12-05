
package com.insurance.premium.service;

import java.util.List;

import com.insurance.premium.dto.PremiumRequest;
import com.insurance.premium.dto.PremiumResponse;

public interface PremiumService {

    PremiumResponse calculatePremium(PremiumRequest request);

    PremiumResponse getPremiumById(Long premiumId);

    List<PremiumResponse> getAllPremiums();

    List<PremiumResponse> getPremiumsByPolicyId(Long policyId);

    List<PremiumResponse> getPremiumsByCustomerId(Long customerId);

    PremiumResponse updatePremium(Long premiumId, PremiumRequest request);

    void deletePremium(Long premiumId);

    PremiumResponse markPremiumAsPaid(Long premiumId);
}
