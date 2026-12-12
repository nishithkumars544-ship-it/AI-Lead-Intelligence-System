package com.leadintel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "lead_activities", indexes = {
    @Index(name = "idx_activity_lead", columnList = "lead_id"),
    @Index(name = "idx_activity_created", columnList = "createdAt")
})
public class LeadActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "activity_seq")
    @SequenceGenerator(name = "activity_seq", sequenceName = "activity_seq", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lead_id", nullable = false)
    private CustomerLead lead;

    @Column(nullable = false, length = 40)
    private String activityType;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(length = 1000)
    private String description;

    private Double durationSeconds;
    private Double responseTimeHours;
    private Double probabilityBefore;
    private Double probabilityAfter;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LeadPriority priorityBefore;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LeadPriority priorityAfter;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CustomerLead getLead() { return lead; }
    public void setLead(CustomerLead lead) { this.lead = lead; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Double durationSeconds) { this.durationSeconds = durationSeconds; }

    public Double getResponseTimeHours() { return responseTimeHours; }
    public void setResponseTimeHours(Double responseTimeHours) { this.responseTimeHours = responseTimeHours; }

    public Double getProbabilityBefore() { return probabilityBefore; }
    public void setProbabilityBefore(Double probabilityBefore) { this.probabilityBefore = probabilityBefore; }

    public Double getProbabilityAfter() { return probabilityAfter; }
    public void setProbabilityAfter(Double probabilityAfter) { this.probabilityAfter = probabilityAfter; }

    public LeadPriority getPriorityBefore() { return priorityBefore; }
    public void setPriorityBefore(LeadPriority priorityBefore) { this.priorityBefore = priorityBefore; }

    public LeadPriority getPriorityAfter() { return priorityAfter; }
    public void setPriorityAfter(LeadPriority priorityAfter) { this.priorityAfter = priorityAfter; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
