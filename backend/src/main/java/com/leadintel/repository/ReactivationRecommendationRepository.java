package com.leadintel.repository;

import com.leadintel.model.CampaignStatus;
import com.leadintel.model.ReactivationRecommendation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReactivationRecommendationRepository extends JpaRepository<ReactivationRecommendation, Long> {
    List<ReactivationRecommendation> findByLeadIdOrderByCreatedAtDesc(Long leadId);
    Page<ReactivationRecommendation> findByStatus(CampaignStatus status, Pageable pageable);
    Page<ReactivationRecommendation> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(CampaignStatus status);
    void deleteByLeadId(Long leadId);
}
