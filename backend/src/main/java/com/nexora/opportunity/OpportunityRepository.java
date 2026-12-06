package com.nexora.opportunity;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OpportunityRepository extends JpaRepository<Opportunity, UUID> {
    List<Opportunity> findAllByOrderByCreatedAtDesc();
    List<Opportunity> findByOpportunityTypeOrderByCreatedAtDesc(String opportunityType);
}
