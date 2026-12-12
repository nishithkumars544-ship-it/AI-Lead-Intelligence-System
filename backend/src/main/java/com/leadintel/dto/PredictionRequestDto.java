package com.leadintel.dto;

import com.leadintel.model.EnquiryCategory;
import com.leadintel.model.ModelType;

public class PredictionRequestDto {
    private EnquiryCategory enquiryCategory = EnquiryCategory.DEMO_REQUEST;
    private String companySize = "MID_MARKET";
    private String leadSource = "ORGANIC_SEARCH";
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
    private ModelType modelType;

    public EnquiryCategory getEnquiryCategory() { return enquiryCategory; }
    public void setEnquiryCategory(EnquiryCategory enquiryCategory) { this.enquiryCategory = enquiryCategory; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getLeadSource() { return leadSource; }
    public void setLeadSource(String leadSource) { this.leadSource = leadSource; }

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

    public ModelType getModelType() { return modelType; }
    public void setModelType(ModelType modelType) { this.modelType = modelType; }
}
