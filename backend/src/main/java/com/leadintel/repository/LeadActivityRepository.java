package com.leadintel.repository;

import com.leadintel.model.LeadActivity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadActivityRepository extends JpaRepository<LeadActivity, Long> {
    List<LeadActivity> findByLeadIdOrderByCreatedAtDesc(Long leadId);
    List<LeadActivity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    void deleteByLeadId(Long leadId);
}
