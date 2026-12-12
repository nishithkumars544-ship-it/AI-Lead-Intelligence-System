package com.leadintel.dto;

import com.leadintel.model.EngagementStatus;
import com.leadintel.model.EnquiryCategory;
import com.leadintel.model.LeadPriority;

import java.time.LocalDateTime;
import java.util.List;

public class LeadResponseDto {
    private Long id;
    private String leadCode;
    private String fullName;
    private String email;
    private String phone;
    private String companyName;
    private String companySize;
    private String region;
    private String leadSource;
    private EnquiryCategory enquiryCategory;

    private Integer callCount;
    private Double callDurationSeconds;
    private Double responseTimeHours;
    private Integer messagesSent;
    private Integer messagesReplied;
    private Double messageEngagementRate;
    private Integer followUpCount;
    private Integer unansweredFollowUps;
    private Integer daysSinceLastFollowUp;
    private Integer daysSinceLastActivity;
    private Integer websiteVisits;
    private Integer emailOpens;
    private Integer emailClicks;
    private Boolean demoAttended;
    private Double budgetFitScore;

    private Boolean converted;
    private Boolean historicalRecord;

    private Double conversionProbability;
    private Double previousConversionProbability;
    private Double logisticProbability;
    private Double randomForestProbability;
    private LeadPriority leadPriority;
    private LeadPriority previousPriority;
    private EngagementStatus engagementStatus;
    private Boolean dormant;
    private Boolean previouslyHighProbability;

    private Double dataCompletenessScore;
    private String confidenceLevel;
    private List<String> safeguardFlags;
    private List<FactorContributionDto> topFactors;

    private LocalDateTime lastScoredAt;
    private LocalDateTime lastActivityAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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

    public Double getMessageEngagementRate() { return messageEngagementRate; }
    public void setMessageEngagementRate(Double messageEngagementRate) { this.messageEngagementRate = messageEngagementRate; }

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

    public List<String> getSafeguardFlags() { return safeguardFlags; }
    public void setSafeguardFlags(List<String> safeguardFlags) { this.safeguardFlags = safeguardFlags; }

    public List<FactorContributionDto> getTopFactors() { return topFactors; }
    public void setTopFactors(List<FactorContributionDto> topFactors) { this.topFactors = topFactors; }

    public LocalDateTime getLastScoredAt() { return lastScoredAt; }
    public void setLastScoredAt(LocalDateTime lastScoredAt) { this.lastScoredAt = lastScoredAt; }

    public LocalDateTime getLastActivityAt() { return lastActivityAt; }
    public void setLastActivityAt(LocalDateTime lastActivityAt) { this.lastActivityAt = lastActivityAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
