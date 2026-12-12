package com.leadintel.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leadintel.dto.*;
import com.leadintel.exception.ResourceNotFoundException;
import com.leadintel.ml.WekaModelService;
import com.leadintel.model.*;
import com.leadintel.repository.CustomerLeadRepository;
import com.leadintel.repository.LeadActivityRepository;
import com.leadintel.repository.ReactivationRecommendationRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class LeadService {

    private final CustomerLeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final ReactivationRecommendationRepository reactivationRepository;
    private final WekaModelService modelService;
    private final SettingsService settingsService;
    private final ObjectMapper objectMapper;

    public LeadService(CustomerLeadRepository leadRepository,
                       LeadActivityRepository activityRepository,
                       ReactivationRecommendationRepository reactivationRepository,
                       WekaModelService modelService,
                       SettingsService settingsService,
                       ObjectMapper objectMapper) {
        this.leadRepository = leadRepository;
        this.activityRepository = activityRepository;
        this.reactivationRepository = reactivationRepository;
        this.modelService = modelService;
        this.settingsService = settingsService;
        this.objectMapper = objectMapper;
    }

    public Page<LeadResponseDto> searchLeads(String search,
                                             LeadPriority priority,
                                             EngagementStatus engagementStatus,
                                             EnquiryCategory enquiryCategory,
                                             Boolean dormant,
                                             String confidenceLevel,
                                             int page,
                                             int size,
                                             String sortBy,
                                             String sortDir) {
        Sort.Direction dir = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSort = Set.of("id", "fullName", "companyName", "conversionProbability",
                "daysSinceLastActivity", "callDurationSeconds", "createdAt", "leadPriority")
                .contains(sortBy) ? sortBy : "conversionProbability";

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(dir, safeSort));

        Specification<CustomerLead> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(cb.lower(root.get("companyName")), pattern),
                        cb.like(cb.lower(root.get("leadCode")), pattern)
                ));
            }
            if (priority != null) {
                predicates.add(cb.equal(root.get("leadPriority"), priority));
            }
            if (engagementStatus != null) {
                predicates.add(cb.equal(root.get("engagementStatus"), engagementStatus));
            }
            if (enquiryCategory != null) {
                predicates.add(cb.equal(root.get("enquiryCategory"), enquiryCategory));
            }
            if (dormant != null) {
                predicates.add(cb.equal(root.get("dormant"), dormant));
            }
            if (confidenceLevel != null && !confidenceLevel.isBlank()) {
                predicates.add(cb.equal(root.get("confidenceLevel"), confidenceLevel.trim().toUpperCase()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return leadRepository.findAll(spec, pageable).map(this::toDto);
    }

    public Page<LeadResponseDto> getDormantLeads(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)),
                Sort.by(Sort.Direction.DESC, "previouslyHighProbability")
                        .and(Sort.by(Sort.Direction.DESC, "daysSinceLastActivity")));
        return leadRepository.findByDormantTrueOrEngagementStatusIn(
                List.of(EngagementStatus.DORMANT, EngagementStatus.DISENGAGED, EngagementStatus.COOLING),
                pageable).map(this::toDto);
    }

    public LeadResponseDto getLeadById(Long id) {
        CustomerLead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
        return toDto(lead);
    }

    @Transactional
    public LeadResponseDto createLead(LeadRequestDto req) {
        CustomerLead lead = new CustomerLead();
        long seq = leadRepository.count() + 10001;
        String code = "LD-" + String.format("%05d", seq);
        while (leadRepository.findByLeadCode(code).isPresent()) {
            seq++;
            code = "LD-" + String.format("%05d", seq);
        }
        lead.setLeadCode(code);
        applyRequest(lead, req);
        lead.setHistoricalRecord(false);
        lead.setConverted(Boolean.TRUE.equals(req.getConverted()));

        SystemSettings settings = settingsService.getSettingsEntity();
        if (modelService.isTrained()) {
            PredictionResultDto prediction = modelService.predict(lead, settings.getActiveModel(), settings);
            modelService.applyPredictionToLead(lead, prediction);
            if (prediction.getConversionProbability() >= settings.getHighPriorityThreshold()) {
                lead.setPreviouslyHighProbability(true);
            }
        }
        CustomerLead saved = leadRepository.save(lead);

        LeadActivity createdEvent = new LeadActivity();
        createdEvent.setLead(saved);
        createdEvent.setActivityType("SCORE_RECALCULATED");
        createdEvent.setTitle("Lead Created & Scored by AI Engine");
        createdEvent.setDescription(String.format("Initial conversion probability %.1f%% (%s priority, %s confidence).",
                (saved.getConversionProbability() != null ? saved.getConversionProbability() : 0.0) * 100,
                saved.getLeadPriority(), saved.getConfidenceLevel()));
        createdEvent.setProbabilityBefore(0.0);
        createdEvent.setProbabilityAfter(saved.getConversionProbability());
        createdEvent.setPriorityAfter(saved.getLeadPriority());
        activityRepository.save(createdEvent);

        return toDto(saved);
    }

    @Transactional
    public LeadResponseDto updateLead(Long id, LeadRequestDto req) {
        CustomerLead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
        Double probBefore = lead.getConversionProbability();
        LeadPriority prioBefore = lead.getLeadPriority();

        applyRequest(lead, req);
        if (req.getConverted() != null) {
            lead.setConverted(req.getConverted());
        }

        SystemSettings settings = settingsService.getSettingsEntity();
        if (modelService.isTrained()) {
            PredictionResultDto prediction = modelService.predict(lead, settings.getActiveModel(), settings);
            modelService.applyPredictionToLead(lead, prediction);
        }
        lead.setPreviousConversionProbability(probBefore);
        lead.setPreviousPriority(prioBefore);

        return toDto(leadRepository.save(lead));
    }

    @Transactional
    public void deleteLead(Long id) {
        CustomerLead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
        activityRepository.deleteByLeadId(id);
        reactivationRepository.deleteByLeadId(id);
        leadRepository.delete(lead);
    }

    @Transactional
    public LeadResponseDto scoreLead(Long id, ModelType modelOverride) {
        CustomerLead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + id));
        SystemSettings settings = settingsService.getSettingsEntity();
        Double probBefore = lead.getConversionProbability();
        LeadPriority prioBefore = lead.getLeadPriority();

        PredictionResultDto prediction = modelService.predict(lead,
                modelOverride != null ? modelOverride : settings.getActiveModel(), settings);
        modelService.applyPredictionToLead(lead, prediction);
        lead.setPreviousConversionProbability(probBefore);
        lead.setPreviousPriority(prioBefore);
        return toDto(leadRepository.save(lead));
    }

    @Transactional
    public int scoreAllLeads() {
        SystemSettings settings = settingsService.getSettingsEntity();
        List<CustomerLead> all = leadRepository.findAll();
        for (CustomerLead lead : all) {
            PredictionResultDto prediction = modelService.predict(lead, settings.getActiveModel(), settings);
            modelService.applyPredictionToLead(lead, prediction);
        }
        // Save in batches of 250
        for (int i = 0; i < all.size(); i += 250) {
            int end = Math.min(all.size(), i + 250);
            leadRepository.saveAll(all.subList(i, end));
        }
        return all.size();
    }

    public List<ActivityResponseDto> getLeadActivities(Long leadId) {
        if (!leadRepository.existsById(leadId)) {
            throw new ResourceNotFoundException("Lead not found: " + leadId);
        }
        return activityRepository.findByLeadIdOrderByCreatedAtDesc(leadId)
                .stream().map(this::toActivityDto).toList();
    }

    private void applyRequest(CustomerLead lead, LeadRequestDto req) {
        lead.setFullName(req.getFullName().trim());
        lead.setEmail(req.getEmail().trim());
        lead.setPhone(req.getPhone());
        lead.setCompanyName(req.getCompanyName().trim());
        lead.setCompanySize(req.getCompanySize() != null ? req.getCompanySize() : "MID_MARKET");
        lead.setRegion(req.getRegion() != null ? req.getRegion() : "NORTH_AMERICA");
        lead.setLeadSource(req.getLeadSource() != null ? req.getLeadSource() : "ORGANIC_SEARCH");
        lead.setEnquiryCategory(req.getEnquiryCategory());
        lead.setCallCount(req.getCallCount());
        lead.setCallDurationSeconds(req.getCallDurationSeconds());
        lead.setResponseTimeHours(req.getResponseTimeHours());
        lead.setMessagesSent(req.getMessagesSent());
        lead.setMessagesReplied(req.getMessagesReplied());
        lead.setFollowUpCount(req.getFollowUpCount());
        lead.setUnansweredFollowUps(req.getUnansweredFollowUps());
        lead.setDaysSinceLastFollowUp(req.getDaysSinceLastFollowUp());
        lead.setDaysSinceLastActivity(req.getDaysSinceLastActivity());
        lead.setWebsiteVisits(req.getWebsiteVisits());
        lead.setEmailOpens(req.getEmailOpens());
        lead.setEmailClicks(req.getEmailClicks());
        lead.setDemoAttended(req.getDemoAttended());
        lead.setBudgetFitScore(req.getBudgetFitScore());
        if (req.getDaysSinceLastActivity() != null) {
            lead.setLastActivityAt(LocalDateTime.now().minusDays(Math.max(0, req.getDaysSinceLastActivity())));
        }
    }

    public LeadResponseDto toDto(CustomerLead l) {
        LeadResponseDto dto = new LeadResponseDto();
        dto.setId(l.getId());
        dto.setLeadCode(l.getLeadCode());
        dto.setFullName(l.getFullName());
        dto.setEmail(l.getEmail());
        dto.setPhone(l.getPhone());
        dto.setCompanyName(l.getCompanyName());
        dto.setCompanySize(l.getCompanySize());
        dto.setRegion(l.getRegion());
        dto.setLeadSource(l.getLeadSource());
        dto.setEnquiryCategory(l.getEnquiryCategory());
        dto.setCallCount(l.getCallCount());
        dto.setCallDurationSeconds(l.getCallDurationSeconds());
        dto.setResponseTimeHours(l.getResponseTimeHours());
        dto.setMessagesSent(l.getMessagesSent());
        dto.setMessagesReplied(l.getMessagesReplied());
        if (l.getMessagesSent() != null && l.getMessagesSent() > 0 && l.getMessagesReplied() != null) {
            dto.setMessageEngagementRate(Math.round(((double) l.getMessagesReplied() / l.getMessagesSent()) * 1000.0) / 10.0);
        } else {
            dto.setMessageEngagementRate(0.0);
        }
        dto.setFollowUpCount(l.getFollowUpCount());
        dto.setUnansweredFollowUps(l.getUnansweredFollowUps());
        dto.setDaysSinceLastFollowUp(l.getDaysSinceLastFollowUp());
        dto.setDaysSinceLastActivity(l.getDaysSinceLastActivity());
        dto.setWebsiteVisits(l.getWebsiteVisits());
        dto.setEmailOpens(l.getEmailOpens());
        dto.setEmailClicks(l.getEmailClicks());
        dto.setDemoAttended(l.getDemoAttended());
        dto.setBudgetFitScore(l.getBudgetFitScore());
        dto.setConverted(l.getConverted());
        dto.setHistoricalRecord(l.getHistoricalRecord());
        dto.setConversionProbability(l.getConversionProbability());
        dto.setPreviousConversionProbability(l.getPreviousConversionProbability());
        dto.setLogisticProbability(l.getLogisticProbability());
        dto.setRandomForestProbability(l.getRandomForestProbability());
        dto.setLeadPriority(l.getLeadPriority());
        dto.setPreviousPriority(l.getPreviousPriority());
        dto.setEngagementStatus(l.getEngagementStatus());
        dto.setDormant(l.getDormant());
        dto.setPreviouslyHighProbability(l.getPreviouslyHighProbability());
        dto.setDataCompletenessScore(l.getDataCompletenessScore());
        dto.setConfidenceLevel(l.getConfidenceLevel());
        if (l.getSafeguardFlags() != null && !l.getSafeguardFlags().isBlank()) {
            dto.setSafeguardFlags(Arrays.stream(l.getSafeguardFlags().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).toList());
        } else {
            dto.setSafeguardFlags(List.of());
        }
        dto.setTopFactors(parseFactors(l.getTopFactorsJson()));
        dto.setLastScoredAt(l.getLastScoredAt());
        dto.setLastActivityAt(l.getLastActivityAt());
        dto.setCreatedAt(l.getCreatedAt());
        dto.setUpdatedAt(l.getUpdatedAt());
        return dto;
    }

    public ActivityResponseDto toActivityDto(LeadActivity a) {
        ActivityResponseDto dto = new ActivityResponseDto();
        dto.setId(a.getId());
        dto.setLeadId(a.getLead().getId());
        dto.setLeadCode(a.getLead().getLeadCode());
        dto.setLeadName(a.getLead().getFullName());
        dto.setCompanyName(a.getLead().getCompanyName());
        dto.setActivityType(a.getActivityType());
        dto.setTitle(a.getTitle());
        dto.setDescription(a.getDescription());
        dto.setDurationSeconds(a.getDurationSeconds());
        dto.setResponseTimeHours(a.getResponseTimeHours());
        dto.setProbabilityBefore(a.getProbabilityBefore());
        dto.setProbabilityAfter(a.getProbabilityAfter());
        dto.setPriorityBefore(a.getPriorityBefore());
        dto.setPriorityAfter(a.getPriorityAfter());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }

    private List<FactorContributionDto> parseFactors(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }
}
