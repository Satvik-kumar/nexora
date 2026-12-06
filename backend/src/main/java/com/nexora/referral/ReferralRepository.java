package com.nexora.referral;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ReferralRepository extends JpaRepository<ReferralRequest, UUID> {
    List<ReferralRequest> findByRequesterIdOrReferrerIdOrderByCreatedAtDesc(UUID requesterId, UUID referrerId);
}
