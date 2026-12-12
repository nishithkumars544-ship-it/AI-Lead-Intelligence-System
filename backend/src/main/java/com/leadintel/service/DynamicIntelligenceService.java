package com.leadintel.service;

import com.leadintel.dto.ActivityRequestDto;
import com.leadintel.dto.PredictionResultDto;
import com.leadintel.exception.ResourceNotFoundException;
import com.leadintel.ml.WekaModelService;
import com.leadintel.model.*;
import com.leadintel.repository.CustomerLeadRepository;
import com.leadintel.repository.LeadActivityRepository;
import com.leadintel.repository.ReactivationRecommendationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DynamicIntelligenceService {

    private final CustomerLeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final ReactivationRecommendationRepository reactivationRepository;
    private final WekaModelService modelService;
    private final SettingsService settingsService;
    private final ReactivationAiService reactivationAiService;

    public DynamicIntelligenceService(CustomerLeadRepository leadRepository,
                                      LeadActivityRepository activityRepository,
                                      ReactivationRecommendationRepository reactivationRepository,
                                      WekaModelService modelService,
                                      SettingsService settingsService,
                                      ReactivationAiService reactivationAiService) {
        this.leadRepository = leadRepository;
        this.activityRepository = activityRepository;
        this.reactivationRepository = reactivationRepository;
        this.modelService = modelService;
        this.settingsService = settingsService;
        this.reactivationAiService = reactivationAiService;
    }

    @Transactional
    public Map<String, Object> recordActivityAndRescore(Long leadId, ActivityRequestDto req) {
        CustomerLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));

        SystemSettings settings = settingsService.getSettingsEntity();
        Double probBefore = lead.getConversionProbability() != null ? lead.getConversionProbability() : 0.0;
        LeadPriority priorityBefore = lead.getLeadPriority() != null ? lead.getLeadPriority() : LeadPriority.LOW;

        // Track if this lead was previously high probability before the new event
        if (probBefore >= settings.getHighPriorityThreshold() || priorityBefore == LeadPriority.HIGH) {
            lead.setPreviouslyHighProbability(true);
            lead.setPreviousConversionProbability(probBefore);
            lead.setPreviousPriority(priorityBefore);
        }

        String type = req.getActivityType().trim().toUpperCase();
        if ("CALL".equals(type)) {
            lead.setCallCount((lead.getCallCount() != null ? lead.getCallCount() : 0) + 1);
            if (req.getDurationSeconds() != null) {
                lead.setCallDurationSeconds((lead.getCallDurationSeconds() != null ? lead.getCallDurationSeconds() : 0.0)
                        + req.getDurationSeconds());
            }
            lead.setDaysSinceLastActivity(0);
            lead.setLastActivityAt(LocalDateTime.now());
            lead.setUnansweredFollowUps(0);
        } else if ("EMAIL_REPLY".equals(type)) {
            lead.setMessagesSent((lead.getMessagesSent() != null ? lead.getMessagesSent() : 0) + 1);
            lead.setMessagesReplied((lead.getMessagesReplied() != null ? lead.getMessagesReplied() : 0) + 1);
            if (req.getResponseTimeHours() != null) {
                lead.setResponseTimeHours(req.getResponseTimeHours());
            }
            lead.setDaysSinceLastActivity(0);
            lead.setLastActivityAt(LocalDateTime.now());
            lead.setUnansweredFollowUps(0);
        } else if ("DEMO".equals(type)) {
            lead.setDemoAttended(true);
            lead.setDaysSinceLastActivity(0);
            lead.setLastActivityAt(LocalDateTime.now());
            lead.setUnansweredFollowUps(0);
        } else if ("FOLLOW_UP".equals(type)) {
            lead.setFollowUpCount((lead.getFollowUpCount() != null ? lead.getFollowUpCount() : 0) + 1);
            lead.setDaysSinceLastFollowUp(0);
            if (Boolean.FALSE.equals(req.getAnswered())) {
                lead.setUnansweredFollowUps((lead.getUnansweredFollowUps() != null ? lead.getUnansweredFollowUps() : 0) + 1);
            } else {
                lead.setUnansweredFollowUps(0);
                lead.setDaysSinceLastActivity(0);
                lead.setLastActivityAt(LocalDateTime.now());
            }
        } else if ("NO_RESPONSE_ALERT".equals(type) || "INACTIVITY".equals(type)) {
            int days = req.getDaysSinceLastActivity() != null ? req.getDaysSinceLastActivity()
                    : Math.max(settings.getDormantDaysThreshold() + 2,
                    (lead.getDaysSinceLastActivity() != null ? lead.getDaysSinceLastActivity() : 0) + 16);
            lead.setDaysSinceLastActivity(days);
            lead.setUnansweredFollowUps((lead.getUnansweredFollowUps() != null ? lead.getUnansweredFollowUps() : 0) + 2);
            lead.setFollowUpCount((lead.getFollowUpCount() != null ? lead.getFollowUpCount() : 0) + 2);
            lead.setLastActivityAt(LocalDateTime.now().minusDays(days));
        }

        if (Boolean.TRUE.equals(req.getMarkConverted()) || "CONVERTED".equals(type)) {
            lead.setConverted(true);
            lead.setHistoricalRecord(false);
            lead.setEngagementStatus(EngagementStatus.CONVERTED);
            lead.setDormant(false);
        }

        // Recalculate conversion probability & priority dynamically
        PredictionResultDto prediction = modelService.predict(lead, settings.getActiveModel(), settings);
        modelService.applyPredictionToLead(lead, prediction);

        if (Boolean.TRUE.equals(lead.getConverted()) && !Boolean.TRUE.equals(lead.getHistoricalRecord())) {
            lead.setEngagementStatus(EngagementStatus.CONVERTED);
            lead.setDormant(false);
        }

        lead.setPreviousConversionProbability(probBefore);
        lead.setPreviousPriority(priorityBefore);
        CustomerLead savedLead = leadRepository.save(lead);

        LeadActivity activity = new LeadActivity();
        activity.setLead(savedLead);
        activity.setActivityType(type);
        activity.setTitle(req.getTitle());
        activity.setDescription(req.getDescription() != null ? req.getDescription()
                : String.format("Probability updated %.1f%% -> %.1f%% (%s -> %s)",
                probBefore * 100, savedLead.getConversionProbability() * 100,
                priorityBefore, savedLead.getLeadPriority()));
        activity.setDurationSeconds(req.getDurationSeconds());
        activity.setResponseTimeHours(req.getResponseTimeHours());
        activity.setProbabilityBefore(probBefore);
        activity.setProbabilityAfter(savedLead.getConversionProbability());
        activity.setPriorityBefore(priorityBefore);
        activity.setPriorityAfter(savedLead.getLeadPriority());
        activityRepository.save(activity);

        ReactivationRecommendation triggeredCampaign = null;
        if (Boolean.TRUE.equals(savedLead.getDormant())
                || savedLead.getEngagementStatus() == EngagementStatus.DISENGAGED
                || (Boolean.TRUE.equals(savedLead.getPreviouslyHighProbability())
                    && savedLead.getConversionProbability() < probBefore - 0.10)) {
            triggeredCampaign = reactivationAiService.generateAndSave(savedLead);

            LeadActivity alert = new LeadActivity();
            alert.setLead(savedLead);
            alert.setActivityType("REACTIVATION_TRIGGERED");
            alert.setTitle("Dynamic Intelligence: Reactivation Campaign Recommended");
            alert.setDescription(String.format("Lead transitioned to %s (prob %.1f%% -> %.1f%%). Recommended '%s' via %s.",
                    savedLead.getEngagementStatus(), probBefore * 100, savedLead.getConversionProbability() * 100,
                    triggeredCampaign.getCampaignType(), triggeredCampaign.getRecommendedChannel()));
            alert.setProbabilityBefore(probBefore);
            alert.setProbabilityAfter(savedLead.getConversionProbability());
            alert.setPriorityBefore(priorityBefore);
            alert.setPriorityAfter(savedLead.getLeadPriority());
            activityRepository.save(alert);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("leadId", savedLead.getId());
        result.put("probabilityBefore", probBefore);
        result.put("probabilityAfter", savedLead.getConversionProbability());
        result.put("priorityBefore", priorityBefore);
        result.put("priorityAfter", savedLead.getLeadPriority());
        result.put("engagementStatus", savedLead.getEngagementStatus());
        result.put("dormant", savedLead.getDormant());
        result.put("reactivationTriggered", triggeredCampaign != null);
        if (triggeredCampaign != null) {
            result.put("campaignId", triggeredCampaign.getId());
            result.put("campaignType", triggeredCampaign.getCampaignType());
        }
        return result;
    }

    @Transactional
    public Map<String, Object> simulateInactivityDrop(Long leadId, int inactiveDays, int unansweredFollowUps) {
        ActivityRequestDto req = new ActivityRequestDto();
        req.setActivityType("NO_RESPONSE_ALERT");
        req.setTitle("Customer Stopped Responding (" + inactiveDays + " days inactive)");
        req.setDescription("Dynamic intelligence detected consecutive unanswered follow-ups and inactivity gap.");
        req.setDaysSinceLastActivity(inactiveDays);
        CustomerLead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));
        lead.setUnansweredFollowUps(unansweredFollowUps);
        leadRepository.save(lead);
        return recordActivityAndRescore(leadId, req);
    }

    @Transactional
    public Map<String, Object> runDormancyDetectionSweep() {
        SystemSettings settings = settingsService.getSettingsEntity();
        List<CustomerLead> all = leadRepository.findAll();
        int newlyFlaggedDormant = 0;
        int campaignsGenerated = 0;

        for (CustomerLead lead : all) {
            if (Boolean.TRUE.equals(lead.getConverted())) continue;
            int days = lead.getDaysSinceLastActivity() != null ? lead.getDaysSinceLastActivity() : 0;
            int unanswered = lead.getUnansweredFollowUps() != null ? lead.getUnansweredFollowUps() : 0;

            if (days >= settings.getDormantDaysThreshold() || unanswered >= settings.getUnansweredFollowUpsThreshold()) {
                boolean wasDormant = Boolean.TRUE.equals(lead.getDormant());
                PredictionResultDto res = modelService.predict(lead, settings.getActiveModel(), settings);
                modelService.applyPredictionToLead(lead, res);
                if (!wasDormant && Boolean.TRUE.equals(lead.getDormant())) {
                    newlyFlaggedDormant++;
                }
                if (Boolean.TRUE.equals(lead.getPreviouslyHighProbability())
                        && reactivationRepository.findByLeadIdOrderByCreatedAtDesc(lead.getId()).isEmpty()) {
                    reactivationAiService.generateAndSave(lead);
                    campaignsGenerated++;
                }
            }
        }
        leadRepository.saveAll(all);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("scannedLeads", all.size());
        summary.put("newlyFlaggedDormant", newlyFlaggedDormant);
        summary.put("campaignsGenerated", campaignsGenerated);
        summary.put("totalDormantLeads", leadRepository.countByDormantTrue());
        return summary;
    }
}
