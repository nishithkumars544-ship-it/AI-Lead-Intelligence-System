package com.leadintel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reactivation_recommendations", indexes = {
    @Index(name = "idx_reactivation_lead", columnList = "lead_id"),
    @Index(name = "idx_reactivation_status", columnList = "status")
})
public class ReactivationRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reactivation_seq")
    @SequenceGenerator(name = "reactivation_seq", sequenceName = "reactivation_seq", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_id", nullable = false)
    private CustomerLead lead;

    @Column(nullable = false, length = 80)
    private String campaignType;

    @Column(nullable = false, length = 40)
    private String recommendedChannel;

    @Column(nullable = false, length = 24)
    private String urgencyLevel;

    @Column(nullable = false, length = 240)
    private String subjectLine;

    @Column(nullable = false, length = 4000)
    private String messageBody;

    @Column(length = 1200)
    private String rationale;

    private Double expectedLiftPct;

    @Column(nullable = false, length = 40)
    private String generatedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private CampaignStatus status = CampaignStatus.RECOMMENDED;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CustomerLead getLead() { return lead; }
    public void setLead(CustomerLead lead) { this.lead = lead; }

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
