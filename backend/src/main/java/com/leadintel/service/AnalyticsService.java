package com.leadintel.service;

import com.leadintel.dto.AnalyticsResponseDto;
import com.leadintel.dto.DashboardSummaryDto;
import com.leadintel.model.*;
import com.leadintel.repository.CustomerLeadRepository;
import com.leadintel.repository.LeadActivityRepository;
import com.leadintel.repository.ReactivationRecommendationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnalyticsService {

    private final CustomerLeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final ReactivationRecommendationRepository reactivationRepository;
    private final ModelManagementService modelManagementService;
    private final SettingsService settingsService;
    private final LeadService leadService;
    private final ReactivationAiService reactivationAiService;

    public AnalyticsService(CustomerLeadRepository leadRepository,
                            LeadActivityRepository activityRepository,
                            ReactivationRecommendationRepository reactivationRepository,
                            ModelManagementService modelManagementService,
                            SettingsService settingsService,
                            LeadService leadService,
                            ReactivationAiService reactivationAiService) {
        this.leadRepository = leadRepository;
        this.activityRepository = activityRepository;
        this.reactivationRepository = reactivationRepository;
        this.modelManagementService = modelManagementService;
        this.settingsService = settingsService;
        this.leadService = leadService;
        this.reactivationAiService = reactivationAiService;
    }

    public DashboardSummaryDto getDashboardSummary() {
        DashboardSummaryDto dto = new DashboardSummaryDto();
        long total = leadRepository.count();
        long converted = leadRepository.countByConvertedTrue();
        double convRate = total > 0 ? Math.round(((double) converted / total) * 1000.0) / 10.0 : 0.0;

        dto.setTotalLeads(total);
        dto.setConvertedLeads(converted);
        dto.setConversionRatePct(convRate);
        dto.setHighPriorityLeads(leadRepository.countByLeadPriority(LeadPriority.HIGH));
        dto.setMediumPriorityLeads(leadRepository.countByLeadPriority(LeadPriority.MEDIUM));
        dto.setLowPriorityLeads(leadRepository.countByLeadPriority(LeadPriority.LOW));
        dto.setDormantCustomers(leadRepository.countByDormantTrue());
        dto.setCoolingHighProbLeads(leadRepository.countByPreviouslyHighProbabilityTrueAndDormantTrue());
        dto.setLowDataWarningLeads(leadRepository.countByConfidenceLevel("LOW_DATA_WARNING"));

        Double avgProb = leadRepository.findAverageConversionProbability();
        Double avgCall = leadRepository.findAverageCallDuration();
        Double avgResp = leadRepository.findAverageResponseTime();
        dto.setAverageConversionProbability(avgProb != null ? Math.round(avgProb * 1000.0) / 10.0 : 0.0);
        dto.setAverageCallDurationSeconds(avgCall != null ? Math.round(avgCall * 10.0) / 10.0 : 0.0);
        dto.setAverageResponseTimeHours(avgResp != null ? Math.round(avgResp * 10.0) / 10.0 : 0.0);
        dto.setPendingCampaigns(reactivationRepository.countByStatus(CampaignStatus.RECOMMENDED));
        dto.setActiveModel(settingsService.getSettingsEntity().getActiveModel());

        // Priority breakdown
        List<Map<String, Object>> prioList = new ArrayList<>();
        for (Object[] row : leadRepository.countGroupedByPriority()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", row[0] != null ? row[0].toString() : "UNKNOWN");
            m.put("value", ((Number) row[1]).longValue());
            prioList.add(m);
        }
        dto.setPriorityDistribution(prioList);

        // Engagement breakdown
        List<Map<String, Object>> engList = new ArrayList<>();
        for (Object[] row : leadRepository.countGroupedByEngagementStatus()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", row[0] != null ? row[0].toString() : "UNKNOWN");
            m.put("value", ((Number) row[1]).longValue());
            engList.add(m);
        }
        dto.setEngagementDistribution(engList);

        // Category performance
        dto.setCategoryPerformance(buildCategoryStats());

        // Probability histogram (5 buckets)
        dto.setProbabilityHistogram(buildProbabilityHistogram());

        // Model comparison
        dto.setModelComparison(modelManagementService.getLatestComparison());

        // Top recommendations
        dto.setTopRecommendations(reactivationRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5))
                .stream().map(reactivationAiService::toDto).toList());

        // Recent timeline events
        dto.setRecentActivities(activityRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 8))
                .stream().map(leadService::toActivityDto).toList());

        return dto;
    }

    public AnalyticsResponseDto getDetailedAnalytics() {
        AnalyticsResponseDto dto = new AnalyticsResponseDto();
        List<CustomerLead> leads = leadRepository.findAll();

        long total = leads.size();
        long contacted = leads.stream().filter(l -> (l.getCallCount() != null && l.getCallCount() > 0)
                || (l.getMessagesSent() != null && l.getMessagesSent() > 0)).count();
        long engaged = leads.stream().filter(l -> l.getMessagesReplied() != null && l.getMessagesReplied() > 0).count();
        long demo = leads.stream().filter(l -> Boolean.TRUE.equals(l.getDemoAttended())).count();
        long highProb = leads.stream().filter(l -> l.getLeadPriority() == LeadPriority.HIGH).count();
        long converted = leads.stream().filter(l -> Boolean.TRUE.equals(l.getConverted())).count();

        dto.setConversionFunnel(List.of(
                funnelStep("Total Leads", total),
                funnelStep("Contacted", contacted),
                funnelStep("Engaged / Replied", engaged),
                funnelStep("Demo Attended", demo),
                funnelStep("High AI Priority", highProb),
                funnelStep("Converted", converted)
        ));

        dto.setCategoryAnalytics(buildCategoryStats());

        // Source analytics
        List<Map<String, Object>> sources = new ArrayList<>();
        for (Object[] row : leadRepository.aggregateByLeadSource()) {
            long count = ((Number) row[1]).longValue();
            long conv = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            double avgP = row[3] != null ? ((Number) row[3]).doubleValue() : 0.0;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("source", row[0] != null ? row[0].toString() : "UNKNOWN");
            m.put("leads", count);
            m.put("converted", conv);
            m.put("conversionRate", count > 0 ? Math.round(((double) conv / count) * 1000.0) / 10.0 : 0.0);
            m.put("avgProbability", Math.round(avgP * 1000.0) / 10.0);
            sources.add(m);
        }
        dto.setSourceAnalytics(sources);

        // Region analytics
        List<Map<String, Object>> regions = new ArrayList<>();
        for (Object[] row : leadRepository.aggregateByRegion()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("region", row[0] != null ? row[0].toString() : "UNKNOWN");
            m.put("leads", ((Number) row[1]).longValue());
            double avgP = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
            m.put("avgProbability", Math.round(avgP * 1000.0) / 10.0);
            regions.add(m);
        }
        dto.setRegionAnalytics(regions);

        dto.setResponseTimeBuckets(buildResponseTimeBuckets(leads));
        dto.setCallDurationBuckets(buildCallDurationBuckets(leads));
        dto.setInactivityRiskBuckets(buildInactivityBuckets(leads));

        return dto;
    }

    private List<Map<String, Object>> buildCategoryStats() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Object[] row : leadRepository.aggregateByEnquiryCategory()) {
            long count = ((Number) row[1]).longValue();
            long conv = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            double avgP = row[3] != null ? ((Number) row[3]).doubleValue() : 0.0;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("category", row[0] != null ? row[0].toString() : "UNKNOWN");
            m.put("leads", count);
            m.put("converted", conv);
            m.put("conversionRate", count > 0 ? Math.round(((double) conv / count) * 1000.0) / 10.0 : 0.0);
            m.put("avgProbability", Math.round(avgP * 1000.0) / 10.0);
            list.add(m);
        }
        return list;
    }

    private List<Map<String, Object>> buildProbabilityHistogram() {
        List<CustomerLead> leads = leadRepository.findAll();
        String[] labels = {"0-20%", "20-40%", "40-60%", "60-80%", "80-100%"};
        long[] counts = new long[5];
        long[] convertedCounts = new long[5];

        for (CustomerLead l : leads) {
            double p = l.getConversionProbability() != null ? l.getConversionProbability() : 0.0;
            int idx = Math.min(4, Math.max(0, (int) (p * 5)));
            counts[idx]++;
            if (Boolean.TRUE.equals(l.getConverted())) convertedCounts[idx]++;
        }

        List<Map<String, Object>> hist = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("range", labels[i]);
            m.put("leads", counts[i]);
            m.put("converted", convertedCounts[i]);
            hist.add(m);
        }
        return hist;
    }

    private List<Map<String, Object>> buildResponseTimeBuckets(List<CustomerLead> leads) {
        String[] labels = {"< 2h", "2-8h", "8-24h", "24-48h", "48h+"};
        long[] totals = new long[5];
        long[] convs = new long[5];
        for (CustomerLead l : leads) {
            if (l.getResponseTimeHours() == null) continue;
            double r = l.getResponseTimeHours();
            int b = r < 2 ? 0 : (r < 8 ? 1 : (r < 24 ? 2 : (r < 48 ? 3 : 4)));
            totals[b]++;
            if (Boolean.TRUE.equals(l.getConverted())) convs[b]++;
        }
        return toBucketList("bucket", labels, totals, convs);
    }

    private List<Map<String, Object>> buildCallDurationBuckets(List<CustomerLead> leads) {
        String[] labels = {"0-2m", "2-5m", "5-10m", "10-15m", "15m+"};
        long[] totals = new long[5];
        long[] convs = new long[5];
        for (CustomerLead l : leads) {
            if (l.getCallDurationSeconds() == null) continue;
            double mins = l.getCallDurationSeconds() / 60.0;
            int b = mins < 2 ? 0 : (mins < 5 ? 1 : (mins < 10 ? 2 : (mins < 15 ? 3 : 4)));
            totals[b]++;
            if (Boolean.TRUE.equals(l.getConverted())) convs[b]++;
        }
        return toBucketList("bucket", labels, totals, convs);
    }

    private List<Map<String, Object>> buildInactivityBuckets(List<CustomerLead> leads) {
        String[] labels = {"0-3d", "4-7d", "8-14d", "15-25d", "25d+"};
        long[] totals = new long[5];
        long[] convs = new long[5];
        for (CustomerLead l : leads) {
            if (l.getDaysSinceLastActivity() == null) continue;
            int d = l.getDaysSinceLastActivity();
            int b = d <= 3 ? 0 : (d <= 7 ? 1 : (d <= 14 ? 2 : (d <= 25 ? 3 : 4)));
            totals[b]++;
            if (Boolean.TRUE.equals(l.getConverted())) convs[b]++;
        }
        return toBucketList("bucket", labels, totals, convs);
    }

    private List<Map<String, Object>> toBucketList(String key, String[] labels, long[] totals, long[] convs) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put(key, labels[i]);
            m.put("leads", totals[i]);
            m.put("conversionRate", totals[i] > 0 ? Math.round(((double) convs[i] / totals[i]) * 1000.0) / 10.0 : 0.0);
            list.add(m);
        }
        return list;
    }

    private Map<String, Object> funnelStep(String stage, long count) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("stage", stage);
        m.put("count", count);
        return m;
    }
}
