package com.leadintel.dto;

import com.leadintel.model.CampaignStatus;
import com.leadintel.model.EngagementStatus;
import com.leadintel.model.EnquiryCategory;
import java.time.LocalDateTime;

public class ReactivationResponseDto {
    private Long id;
    private Long leadId;
    private String leadCode;
    private String leadName;
    private String leadEmail;
    private String companyName;
    private EnquiryCategory enquiryCategory;
    private EngagementStatus engagementStatus;
    private Double currentProbability;
    private Double previousProbability;
    private Integer daysSinceLastActivity;
    private String campaignType;
    private String recommendedChannel;
    private String urgencyLevel;
    private String subjectLine;
    private String messageBody;
    private String rationale;
    private Double expectedLiftPct;
    private String generatedBy;
    private CampaignStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLeadId() { return leadId; }
    public void setLeadId(Long leadId) { this.leadId = leadId; }

    public String getLeadCode() { return leadCode; }
    public void setLeadCode(String leadCode) { this.leadCode = leadCode; }

    public String getLeadName() { return leadName; }
    public void setLeadName(String leadName) { this.leadName = leadName; }

    public String getLeadEmail() { return leadEmail; }
    public void setLeadEmail(String leadEmail) { this.leadEmail = leadEmail; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public EnquiryCategory getEnquiryCategory() { return enquiryCategory; }
    public void setEnquiryCategory(EnquiryCategory enquiryCategory) { this.enquiryCategory = enquiryCategory; }

    public EngagementStatus getEngagementStatus() { return engagementStatus; }
    public void setEngagementStatus(EngagementStatus engagementStatus) { this.engagementStatus = engagementStatus; }

    public Double getCurrentProbability() { return currentProbability; }
    public void setCurrentProbability(Double currentProbability) { this.currentProbability = currentProbability; }

    public Double getPreviousProbability() { return previousProbability; }
    public void setPreviousProbability(Double previousProbability) { this.previousProbability = previousProbability; }

    public Integer getDaysSinceLastActivity() { return daysSinceLastActivity; }
    public void setDaysSinceLastActivity(Integer daysSinceLastActivity) { this.daysSinceLastActivity = daysSinceLastActivity; }

    public String getCampaignType() { return campaignType; }
    public void setCampaignType(String campaignType) { this.campaignType = campaignType; }

    public String getRecommendedChannel() { return recommendedChannel; }
    public void setRecommendedChannel(String recommendedChannel) { this.recommendedChannel = recommendedChannel; }

    public String getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(String urgencyLevel) { this.urgencyLevel = urgencyLevel; }

    public String getSubjectLine() { return subjectLine; }
    public void setSubjectLine(String subjectLine) { this.subjectLine = subjectLine; }

    public String getMessageBody() { return messageBody; }
    public void setMessageBody(String messageBody) { this.messageBody = messageBody; }

    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }

    public Double getExpectedLiftPct() { return expectedLiftPct; }
    public void setExpectedLiftPct(Double expectedLiftPct) { this.expectedLiftPct = expectedLiftPct; }

    public String getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(String generatedBy) { this.generatedBy = generatedBy; }

    public CampaignStatus getStatus() { return status; }
    public void setStatus(CampaignStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
