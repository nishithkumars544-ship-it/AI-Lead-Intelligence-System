package com.leadintel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_leads", indexes = {
    @Index(name = "idx_lead_priority", columnList = "leadPriority"),
    @Index(name = "idx_engagement_status", columnList = "engagementStatus"),
    @Index(name = "idx_dormant", columnList = "dormant"),
    @Index(name = "idx_enquiry_category", columnList = "enquiryCategory"),
    @Index(name = "idx_converted", columnList = "converted"),
    @Index(name = "idx_prob", columnList = "conversionProbability")
})
public class CustomerLead {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "lead_seq")
    @SequenceGenerator(name = "lead_seq", sequenceName = "lead_seq", allocationSize = 100)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String leadCode;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 40)
    private String phone;

    @Column(nullable = false, length = 140)
    private String companyName;

    @Column(length = 40)
    private String companySize;

    @Column(length = 40)
    private String region;

    @Column(length = 40)
    private String leadSource;

    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private EnquiryCategory enquiryCategory;

    // Raw behavioral / interaction attributes (nullable to represent realistic incomplete records)
    private Integer callCount;
    private Double callDurationSeconds;
    private Double responseTimeHours;
    private Integer messagesSent;
    private Integer messagesReplied;
    private Integer followUpCount;
    private Integer unansweredFollowUps;
    private Integer daysSinceLastFollowUp;
    private Integer daysSinceLastActivity;
    private Integer websiteVisits;
    private Integer emailOpens;
    private Integer emailClicks;
    private Boolean demoAttended;
    private Double budgetFitScore;

    // Ground truth for historical training/evaluation; false for unlabelled live leads
    private Boolean converted = false;
    private Boolean historicalRecord = false;

    // ML Scoring & Dynamic Intelligence State
    private Double conversionProbability = 0.0;
    private Double previousConversionProbability;
    private Double logisticProbability = 0.0;
    private Double randomForestProbability = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LeadPriority leadPriority = LeadPriority.LOW;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LeadPriority previousPriority;

    @Enumerated(EnumType.STRING)
    @Column(length = 24)
    private EngagementStatus engagementStatus = EngagementStatus.ACTIVE;

    private Boolean dormant = false;
    private Boolean previouslyHighProbability = false;

    // Fairness & Incomplete-Data Safeguard Metadata
    private Double dataCompletenessScore = 1.0;

    @Column(length = 32)
    private String confidenceLevel = "HIGH";

    @Column(length = 500)
    private String safeguardFlags;

    @Column(length = 4000)
    private String topFactorsJson;

    private LocalDateTime lastScoredAt;
    private LocalDateTime lastActivityAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (lastActivityAt == null && daysSinceLastActivity != null) {
            lastActivityAt = now.minusDays(Math.max(0, daysSinceLastActivity));
        } else if (lastActivityAt == null) {
            lastActivityAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLeadCode() { return leadCode; }
    public void setLeadCode(String leadCode) { this.leadCode = leadCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getLeadSource() { return leadSource; }
    public void setLeadSource(String leadSource) { this.leadSource = leadSource; }

    public EnquiryCategory getEnquiryCategory() { return enquiryCategory; }
    public void setEnquiryCategory(EnquiryCategory enquiryCategory) { this.enquiryCategory = enquiryCategory; }

    public Integer getCallCount() { return callCount; }
    public void setCallCount(Integer callCount) { this.callCount = callCount; }

    public Double getCallDurationSeconds() { return callDurationSeconds; }
    public void setCallDurationSeconds(Double callDurationSeconds) { this.callDurationSeconds = callDurationSeconds; }

    public Double getResponseTimeHours() { return responseTimeHours; }
    public void setResponseTimeHours(Double responseTimeHours) { this.responseTimeHours = responseTimeHours; }

    public Integer getMessagesSent() { return messagesSent; }
    public void setMessagesSent(Integer messagesSent) { this.messagesSent = messagesSent; }

    public Integer getMessagesReplied() { return messagesReplied; }
    public void setMessagesReplied(Integer messagesReplied) { this.messagesReplied = messagesReplied; }

    public Integer getFollowUpCount() { return followUpCount; }
    public void setFollowUpCount(Integer followUpCount) { this.followUpCount = followUpCount; }

    public Integer getUnansweredFollowUps() { return unansweredFollowUps; }
    public void setUnansweredFollowUps(Integer unansweredFollowUps) { this.unansweredFollowUps = unansweredFollowUps; }

    public Integer getDaysSinceLastFollowUp() { return daysSinceLastFollowUp; }
    public void setDaysSinceLastFollowUp(Integer daysSinceLastFollowUp) { this.daysSinceLastFollowUp = daysSinceLastFollowUp; }

    public Integer getDaysSinceLastActivity() { return daysSinceLastActivity; }
    public void setDaysSinceLastActivity(Integer daysSinceLastActivity) { this.daysSinceLastActivity = daysSinceLastActivity; }

    public Integer getWebsiteVisits() { return websiteVisits; }
    public void setWebsiteVisits(Integer websiteVisits) { this.websiteVisits = websiteVisits; }

    public Integer getEmailOpens() { return emailOpens; }
    public void setEmailOpens(Integer emailOpens) { this.emailOpens = emailOpens; }

    public Integer getEmailClicks() { return emailClicks; }
    public void setEmailClicks(Integer emailClicks) { this.emailClicks = emailClicks; }

    public Boolean getDemoAttended() { return demoAttended; }
    public void setDemoAttended(Boolean demoAttended) { this.demoAttended = demoAttended; }

    public Double getBudgetFitScore() { return budgetFitScore; }
    public void setBudgetFitScore(Double budgetFitScore) { this.budgetFitScore = budgetFitScore; }

    public Boolean getConverted() { return converted; }
    public void setConverted(Boolean converted) { this.converted = converted; }

    public Boolean getHistoricalRecord() { return historicalRecord; }
    public void setHistoricalRecord(Boolean historicalRecord) { this.historicalRecord = historicalRecord; }

    public Double getConversionProbability() { return conversionProbability; }
    public void setConversionProbability(Double conversionProbability) { this.conversionProbability = conversionProbability; }

    public Double getPreviousConversionProbability() { return previousConversionProbability; }
    public void setPreviousConversionProbability(Double previousConversionProbability) { this.previousConversionProbability = previousConversionProbability; }

    public Double getLogisticProbability() { return logisticProbability; }
    public void setLogisticProbability(Double logisticProbability) { this.logisticProbability = logisticProbability; }

    public Double getRandomForestProbability() { return randomForestProbability; }
    public void setRandomForestProbability(Double randomForestProbability) { this.randomForestProbability = randomForestProbability; }

    public LeadPriority getLeadPriority() { return leadPriority; }
    public void setLeadPriority(LeadPriority leadPriority) { this.leadPriority = leadPriority; }

    public LeadPriority getPreviousPriority() { return previousPriority; }
    public void setPreviousPriority(LeadPriority previousPriority) { this.previousPriority = previousPriority; }

    public EngagementStatus getEngagementStatus() { return engagementStatus; }
    public void setEngagementStatus(EngagementStatus engagementStatus) { this.engagementStatus = engagementStatus; }

    public Boolean getDormant() { return dormant; }
    public void setDormant(Boolean dormant) { this.dormant = dormant; }

    public Boolean getPreviouslyHighProbability() { return previouslyHighProbability; }
    public void setPreviouslyHighProbability(Boolean previouslyHighProbability) { this.previouslyHighProbability = previouslyHighProbability; }

    public Double getDataCompletenessScore() { return dataCompletenessScore; }
    public void setDataCompletenessScore(Double dataCompletenessScore) { this.dataCompletenessScore = dataCompletenessScore; }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public String getSafeguardFlags() { return safeguardFlags; }
    public void setSafeguardFlags(String safeguardFlags) { this.safeguardFlags = safeguardFlags; }

    public String getTopFactorsJson() { return topFactorsJson; }
    public void setTopFactorsJson(String topFactorsJson) { this.topFactorsJson = topFactorsJson; }

    public LocalDateTime getLastScoredAt() { return lastScoredAt; }
    public void setLastScoredAt(LocalDateTime lastScoredAt) { this.lastScoredAt = lastScoredAt; }

    public LocalDateTime getLastActivityAt() { return lastActivityAt; }
    public void setLastActivityAt(LocalDateTime lastActivityAt) { this.lastActivityAt = lastActivityAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
