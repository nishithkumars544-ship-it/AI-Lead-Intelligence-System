package com.leadintel.dto;

import com.leadintel.model.EnquiryCategory;
import jakarta.validation.constraints.*;

public class LeadRequestDto {

    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 150)
    private String email;

    @Size(max = 40)
    private String phone;

    @NotBlank(message = "Company name is required")
    @Size(max = 140)
    private String companyName;

    private String companySize;
    private String region;
    private String leadSource;

    @NotNull(message = "Enquiry category is required")
    private EnquiryCategory enquiryCategory;

    @Min(0)
    private Integer callCount;

    @DecimalMin("0.0")
    private Double callDurationSeconds;

    @DecimalMin("0.0")
    private Double responseTimeHours;

    @Min(0)
    private Integer messagesSent;

    @Min(0)
    private Integer messagesReplied;

    @Min(0)
    private Integer followUpCount;

    @Min(0)
    private Integer unansweredFollowUps;

    @Min(0)
    private Integer daysSinceLastFollowUp;

    @Min(0)
    private Integer daysSinceLastActivity;

    @Min(0)
    private Integer websiteVisits;

    @Min(0)
    private Integer emailOpens;

    @Min(0)
    private Integer emailClicks;

    private Boolean demoAttended;

    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double budgetFitScore;

    private Boolean converted;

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
}
