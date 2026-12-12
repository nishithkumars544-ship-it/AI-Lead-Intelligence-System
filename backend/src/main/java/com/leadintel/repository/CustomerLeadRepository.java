package com.leadintel.repository;

import com.leadintel.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CustomerLeadRepository extends JpaRepository<CustomerLead, Long>, JpaSpecificationExecutor<CustomerLead> {

    Optional<CustomerLead> findByLeadCode(String leadCode);

    long countByConvertedTrue();

    long countByLeadPriority(LeadPriority leadPriority);

    long countByDormantTrue();

    long countByEngagementStatus(EngagementStatus status);

    long countByPreviouslyHighProbabilityTrueAndDormantTrue();

    long countByConfidenceLevel(String confidenceLevel);

    Page<CustomerLead> findByDormantTrueOrEngagementStatusIn(List<EngagementStatus> statuses, Pageable pageable);

    List<CustomerLead> findByHistoricalRecordTrue();

    @Query("SELECT l.leadPriority, COUNT(l) FROM CustomerLead l GROUP BY l.leadPriority")
    List<Object[]> countGroupedByPriority();

    @Query("SELECT l.engagementStatus, COUNT(l) FROM CustomerLead l GROUP BY l.engagementStatus")
    List<Object[]> countGroupedByEngagementStatus();

    @Query("SELECT l.enquiryCategory, COUNT(l), SUM(CASE WHEN l.converted = true THEN 1 ELSE 0 END), AVG(l.conversionProbability) FROM CustomerLead l GROUP BY l.enquiryCategory")
    List<Object[]> aggregateByEnquiryCategory();

    @Query("SELECT l.leadSource, COUNT(l), SUM(CASE WHEN l.converted = true THEN 1 ELSE 0 END), AVG(l.conversionProbability) FROM CustomerLead l GROUP BY l.leadSource")
    List<Object[]> aggregateByLeadSource();

    @Query("SELECT l.region, COUNT(l), AVG(l.conversionProbability) FROM CustomerLead l GROUP BY l.region")
    List<Object[]> aggregateByRegion();

    @Query("SELECT AVG(l.conversionProbability) FROM CustomerLead l")
    Double findAverageConversionProbability();

    @Query("SELECT AVG(l.callDurationSeconds) FROM CustomerLead l WHERE l.callDurationSeconds IS NOT NULL")
    Double findAverageCallDuration();

    @Query("SELECT AVG(l.responseTimeHours) FROM CustomerLead l WHERE l.responseTimeHours IS NOT NULL")
    Double findAverageResponseTime();
}
