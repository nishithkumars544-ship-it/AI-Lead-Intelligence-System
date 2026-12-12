package com.leadintel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leadintel.dto.ReactivationResponseDto;
import com.leadintel.model.*;
import com.leadintel.repository.ReactivationRecommendationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service
public class ReactivationAiService {

    private static final Logger log = LoggerFactory.getLogger(ReactivationAiService.class);

    private final ReactivationRecommendationRepository repository;
    private final SettingsService settingsService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public ReactivationAiService(ReactivationRecommendationRepository repository,
                                 SettingsService settingsService,
                                 ObjectMapper objectMapper) {
        this.repository = repository;
        this.settingsService = settingsService;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    @Transactional
    public ReactivationRecommendation generateAndSave(CustomerLead lead) {
        SystemSettings settings = settingsService.getSettingsEntity();
        ReactivationRecommendation rec = null;

        if (Boolean.TRUE.equals(settings.getLlmEnabled())
                && settings.getLlmApiKey() != null
                && !settings.getLlmApiKey().isBlank()) {
            rec = tryGenerateViaLlm(lead, settings);
        }

        if (rec == null) {
            rec = buildIntelligentFallback(lead);
        }

        return repository.save(rec);
    }

    private ReactivationRecommendation tryGenerateViaLlm(CustomerLead lead, SystemSettings settings) {
        try {
            String prompt = String.format(
                    """
                    You are a senior B2B revenue operations strategist. Generate a personalized reactivation campaign as strict JSON with keys:
                    campaignType, recommendedChannel, urgencyLevel, subjectLine, messageBody, rationale, expectedLiftPct (number).
                    Lead profile:
                    - Name: %s (%s, %s)
                    - Enquiry Category: %s
                    - Current Conversion Probability: %.1f%% (Previous: %s)
                    - Engagement Status: %s
                    - Days Inactive: %s
                    - Unanswered Follow-ups: %s
                    - Total Call Duration: %s sec, Demo Attended: %s
                    Keep messageBody concise (3-4 sentences), actionable, and human.
                    """,
                    lead.getFullName(), lead.getCompanyName(), lead.getCompanySize(),
                    lead.getEnquiryCategory(),
                    (lead.getConversionProbability() != null ? lead.getConversionProbability() : 0.3) * 100,
                    lead.getPreviousConversionProbability() != null
                            ? String.format("%.1f%%", lead.getPreviousConversionProbability() * 100) : "N/A",
                    lead.getEngagementStatus(),
                    lead.getDaysSinceLastActivity(),
                    lead.getUnansweredFollowUps(),
                    lead.getCallDurationSeconds(),
                    lead.getDemoAttended()
            );

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("model", settings.getLlmModel() != null ? settings.getLlmModel() : "gpt-4o-mini");
            payload.put("temperature", 0.4);
            payload.put("messages", List.of(
                    Map.of("role", "system", "content", "Return only valid JSON without markdown fences."),
                    Map.of("role", "user", "content", prompt)
            ));

            String rawResponse = restClient.post()
                    .uri(settings.getLlmApiUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + settings.getLlmApiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(rawResponse);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            content = content.replace("```json", "").replace("```", "").trim();
            JsonNode parsed = objectMapper.readTree(content);

            ReactivationRecommendation rec = new ReactivationRecommendation();
            rec.setLead(lead);
            rec.setCampaignType(parsed.path("campaignType").asText("AI Executive Re-Engagement"));
            rec.setRecommendedChannel(parsed.path("recommendedChannel").asText("EMAIL"));
            rec.setUrgencyLevel(parsed.path("urgencyLevel").asText("HIGH"));
            rec.setSubjectLine(parsed.path("subjectLine").asText("Quick follow-up on " + lead.getCompanyName()));
            rec.setMessageBody(parsed.path("messageBody").asText());
            rec.setRationale(parsed.path("rationale").asText("Generated by configured LLM API from lead behavioral history."));
            rec.setExpectedLiftPct(parsed.path("expectedLiftPct").asDouble(18.5));
            rec.setGeneratedBy("LLM_API");
            rec.setStatus(CampaignStatus.RECOMMENDED);
            return rec;
        } catch (Exception ex) {
            log.warn("LLM API call failed or returned unparseable output ({}). Falling back to local personalization engine.", ex.getMessage());
            return null;
        }
    }

    public ReactivationRecommendation buildIntelligentFallback(CustomerLead lead) {
        ReactivationRecommendation rec = new ReactivationRecommendation();
        rec.setLead(lead);

        String firstName = lead.getFullName() != null && lead.getFullName().contains(" ")
                ? lead.getFullName().split(" ")[0] : (lead.getFullName() != null ? lead.getFullName() : "there");
        String company = lead.getCompanyName() != null ? lead.getCompanyName() : "your team";
        EnquiryCategory cat = lead.getEnquiryCategory() != null ? lead.getEnquiryCategory() : EnquiryCategory.CONSULTATION;
        int daysInactive = lead.getDaysSinceLastActivity() != null ? lead.getDaysSinceLastActivity() : 14;
        int unanswered = lead.getUnansweredFollowUps() != null ? lead.getUnansweredFollowUps() : 2;
        boolean wasHot = Boolean.TRUE.equals(lead.getPreviouslyHighProbability())
                || (lead.getPreviousConversionProbability() != null && lead.getPreviousConversionProbability() >= 0.65);
        boolean demoDone = Boolean.TRUE.equals(lead.getDemoAttended());
        double callMins = lead.getCallDurationSeconds() != null ? Math.round(lead.getCallDurationSeconds() / 60.0) : 0;

        String urgency = wasHot ? "CRITICAL" : (daysInactive >= 21 ? "HIGH" : "MEDIUM");
        String campaignType;
        String channel;
        String subject;
        String body;
        double lift;

        switch (cat) {
            case ENTERPRISE_LICENSE -> {
                campaignType = wasHot ? "Executive Sponsor Check-In" : "Enterprise ROI & Security Brief";
                channel = demoDone ? "PHONE_AND_EMAIL" : "LINKEDIN_AND_EMAIL";
                subject = String.format("%s — tailored %s deployment benchmark & executive summary", company,
                        demoDone ? "post-demo" : "enterprise");
                body = String.format(
                        "Hi %s,\n\nI noticed it has been %d days since our last touchpoint regarding %s's enterprise licensing goals. " +
                        "Based on our earlier %.0f-minute discovery conversations, I put together a concise ROI & security compliance brief tailored to %s-scale rollouts.\n\n" +
                        "Would a 15-minute alignment call this Thursday help unblock any internal technical or procurement questions?",
                        firstName, daysInactive, company, Math.max(5, callMins),
                        lead.getCompanySize() != null ? lead.getCompanySize().toLowerCase().replace("_", " ") : "mid-market");
                lift = wasHot ? 26.4 : 19.2;
            }
            case DEMO_REQUEST -> {
                campaignType = demoDone ? "Post-Demo Decision Accelerator" : "Interactive Sandbox Fast-Track";
                channel = "EMAIL";
                subject = demoDone
                        ? String.format("Next steps & custom sandbox for %s", company)
                        : String.format("Skip the scheduling — 5-min interactive walkthrough for %s", company);
                body = String.format(
                        "Hi %s,\n\nThank you again for exploring our platform for %s. Since %s, we've enabled a zero-setup interactive sandbox pre-loaded with workflows matching your enquiry.\n\n" +
                        "If timing shifted on your end, no problem at all — reply with 'sandbox' and I'll send direct access so your team can test at your own pace.",
                        firstName, company, demoDone ? "attending the product demo" : "your initial demo request");
                lift = wasHot ? 24.0 : 17.5;
            }
            case SAAS_UPGRADE -> {
                campaignType = "Upgrade Value & Migration Offer";
                channel = "EMAIL";
                subject = String.format("Unlocking advanced automation for %s (migration credit included)", company);
                body = String.format(
                        "Hi %s,\n\nWe haven't connected in %d days regarding %s's SaaS tier upgrade. Teams with similar usage profiles typically recover 12+ hours/week within 30 days of upgrading.\n\n" +
                        "I can reserve a guided onboarding credit for %s this month — would you like me to send a side-by-side plan comparison?",
                        firstName, daysInactive, company, company);
                lift = 21.5;
            }
            case PRICING_INQUIRY -> {
                campaignType = "Flexible Tier & TCO Breakdown";
                channel = "PHONE_AND_EMAIL";
                subject = String.format("Updated flexible pricing options for %s", company);
                body = String.format(
                        "Hi %s,\n\nFollowing up gently after our last exchange %d days ago. Pricing fit is often the biggest blocker, so I structured a phased rollout option for %s that minimizes upfront commitment.\n\n" +
                        "Let me know if you'd like the 1-page TCO breakdown sent over.",
                        firstName, daysInactive, company);
                lift = 18.8;
            }
            case SUPPORT_TO_SALES -> {
                campaignType = "Customer Success Value Bridge";
                channel = "EMAIL";
                subject = String.format("Solving %s's workflow bottleneck permanently", company);
                body = String.format(
                        "Hi %s,\n\nI checked back on the technical questions %s raised %d days ago. Our solutions engineering team mapped out a permanent configuration that eliminates manual workarounds.\n\n" +
                        "Happy to walk through it in a quick 10-minute screen share whenever convenient.",
                        firstName, company, daysInactive);
                lift = 15.6;
            }
            default -> {
                campaignType = "Consultative Discovery Revival";
                channel = "LINKEDIN_AND_EMAIL";
                subject = String.format("Quick resource for %s's Q4 roadmap", company);
                body = String.format(
                        "Hi %s,\n\nIt's been %d days since we last spoke about %s's automation goals. Rather than sending another standard follow-up, I'm sharing a 2-minute case study from a peer in %s.\n\n" +
                        "If priorities have changed, feel free to let me know so I can update your timeline accordingly.",
                        firstName, daysInactive, company,
                        lead.getRegion() != null ? lead.getRegion().replace("_", " ") : "your region");
                lift = 16.4;
            }
        }

        String rationale = String.format(
                "Triggered by %d days of inactivity and %d unanswered follow-ups%s. Tailored to %s enquiry with %s channel.",
                daysInactive, unanswered,
                wasHot ? " (previously high-probability lead showing cooling trajectory)" : "",
                cat.name().toLowerCase().replace("_", " "),
                channel.toLowerCase().replace("_", " "));

        rec.setCampaignType(campaignType);
        rec.setRecommendedChannel(channel);
        rec.setUrgencyLevel(urgency);
        rec.setSubjectLine(subject);
        rec.setMessageBody(body);
        rec.setRationale(rationale);
        rec.setExpectedLiftPct(lift);
        rec.setGeneratedBy("RULE_ENGINE_FALLBACK");
        rec.setStatus(CampaignStatus.RECOMMENDED);
        return rec;
    }

    @Transactional
    public ReactivationResponseDto updateStatus(Long id, CampaignStatus status) {
        ReactivationRecommendation rec = repository.findById(id)
                .orElseThrow(() -> new com.leadintel.exception.ResourceNotFoundException("Campaign recommendation not found: " + id));
        rec.setStatus(status);
        return toDto(repository.save(rec));
    }

    public ReactivationResponseDto toDto(ReactivationRecommendation r) {
        ReactivationResponseDto dto = new ReactivationResponseDto();
        dto.setId(r.getId());
        CustomerLead l = r.getLead();
        dto.setLeadId(l.getId());
        dto.setLeadCode(l.getLeadCode());
        dto.setLeadName(l.getFullName());
        dto.setLeadEmail(l.getEmail());
        dto.setCompanyName(l.getCompanyName());
        dto.setEnquiryCategory(l.getEnquiryCategory());
        dto.setEngagementStatus(l.getEngagementStatus());
        dto.setCurrentProbability(l.getConversionProbability());
        dto.setPreviousProbability(l.getPreviousConversionProbability());
        dto.setDaysSinceLastActivity(l.getDaysSinceLastActivity());
        dto.setCampaignType(r.getCampaignType());
        dto.setRecommendedChannel(r.getRecommendedChannel());
        dto.setUrgencyLevel(r.getUrgencyLevel());
        dto.setSubjectLine(r.getSubjectLine());
        dto.setMessageBody(r.getMessageBody());
        dto.setRationale(r.getRationale());
        dto.setExpectedLiftPct(r.getExpectedLiftPct());
        dto.setGeneratedBy(r.getGeneratedBy());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        return dto;
    }
}
