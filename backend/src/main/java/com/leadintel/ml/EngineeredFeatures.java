package com.leadintel.ml;

public class EngineeredFeatures {
    private String enquiryCategory;
    private String companySize;
    private String leadSource;

    private double callCount;
    private double avgCallDurationSeconds;
    private double callDurationSeconds;
    private double responseSpeedScore;
    private double responseTimeHours;
    private double messageEngagementRate;
    private double followUpCount;
    private double unansweredFollowUpRatio;
    private double daysSinceLastActivity;
    private double digitalTouchScore;
    private double demoAttended;
    private double budgetFitScore;
    private double engagementMomentum;

    private double dataCompletenessScore;
    private boolean zeroDirectInteraction;
    private Boolean converted;

    public String getEnquiryCategory() { return enquiryCategory; }
    public void setEnquiryCategory(String enquiryCategory) { this.enquiryCategory = enquiryCategory; }

    public String getCompanySize() { return companySize; }
    public void setCompanySize(String companySize) { this.companySize = companySize; }

    public String getLeadSource() { return leadSource; }
    public void setLeadSource(String leadSource) { this.leadSource = leadSource; }

    public double getCallCount() { return callCount; }
    public void setCallCount(double callCount) { this.callCount = callCount; }

    public double getAvgCallDurationSeconds() { return avgCallDurationSeconds; }
    public void setAvgCallDurationSeconds(double avgCallDurationSeconds) { this.avgCallDurationSeconds = avgCallDurationSeconds; }

    public double getCallDurationSeconds() { return callDurationSeconds; }
    public void setCallDurationSeconds(double callDurationSeconds) { this.callDurationSeconds = callDurationSeconds; }

    public double getResponseSpeedScore() { return responseSpeedScore; }
    public void setResponseSpeedScore(double responseSpeedScore) { this.responseSpeedScore = responseSpeedScore; }

    public double getResponseTimeHours() { return responseTimeHours; }
    public void setResponseTimeHours(double responseTimeHours) { this.responseTimeHours = responseTimeHours; }

    public double getMessageEngagementRate() { return messageEngagementRate; }
    public void setMessageEngagementRate(double messageEngagementRate) { this.messageEngagementRate = messageEngagementRate; }

    public double getFollowUpCount() { return followUpCount; }
    public void setFollowUpCount(double followUpCount) { this.followUpCount = followUpCount; }

    public double getUnansweredFollowUpRatio() { return unansweredFollowUpRatio; }
    public void setUnansweredFollowUpRatio(double unansweredFollowUpRatio) { this.unansweredFollowUpRatio = unansweredFollowUpRatio; }

    public double getDaysSinceLastActivity() { return daysSinceLastActivity; }
    public void setDaysSinceLastActivity(double daysSinceLastActivity) { this.daysSinceLastActivity = daysSinceLastActivity; }

    public double getDigitalTouchScore() { return digitalTouchScore; }
    public void setDigitalTouchScore(double digitalTouchScore) { this.digitalTouchScore = digitalTouchScore; }

    public double getDemoAttended() { return demoAttended; }
    public void setDemoAttended(double demoAttended) { this.demoAttended = demoAttended; }

    public double getBudgetFitScore() { return budgetFitScore; }
    public void setBudgetFitScore(double budgetFitScore) { this.budgetFitScore = budgetFitScore; }

    public double getEngagementMomentum() { return engagementMomentum; }
    public void setEngagementMomentum(double engagementMomentum) { this.engagementMomentum = engagementMomentum; }

    public double getDataCompletenessScore() { return dataCompletenessScore; }
    public void setDataCompletenessScore(double dataCompletenessScore) { this.dataCompletenessScore = dataCompletenessScore; }

    public boolean isZeroDirectInteraction() { return zeroDirectInteraction; }
    public void setZeroDirectInteraction(boolean zeroDirectInteraction) { this.zeroDirectInteraction = zeroDirectInteraction; }

    public Boolean getConverted() { return converted; }
    public void setConverted(Boolean converted) { this.converted = converted; }
}
