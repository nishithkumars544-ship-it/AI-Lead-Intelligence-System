package com.leadintel.dto;

import com.leadintel.model.ModelType;
import java.util.List;
import java.util.Map;

public class DashboardSummaryDto {
    private long totalLeads;
    private long convertedLeads;
    private double conversionRatePct;
    private long highPriorityLeads;
    private long mediumPriorityLeads;
    private long lowPriorityLeads;
    private long dormantCustomers;
    private long coolingHighProbLeads;
    private long lowDataWarningLeads;
    private double averageConversionProbability;
    private double averageCallDurationSeconds;
    private double averageResponseTimeHours;
    private long pendingCampaigns;
    private ModelType activeModel;

    private List<Map<String, Object>> priorityDistribution;
    private List<Map<String, Object>> engagementDistribution;
    private List<Map<String, Object>> probabilityHistogram;
    private List<Map<String, Object>> categoryPerformance;
    private List<ModelEvaluationResponseDto> modelComparison;
    private List<ReactivationResponseDto> topRecommendations;
    private List<ActivityResponseDto> recentActivities;

    public long getTotalLeads() { return totalLeads; }
    public void setTotalLeads(long totalLeads) { this.totalLeads = totalLeads; }

    public long getConvertedLeads() { return convertedLeads; }
    public void setConvertedLeads(long convertedLeads) { this.convertedLeads = convertedLeads; }

    public double getConversionRatePct() { return conversionRatePct; }
    public void setConversionRatePct(double conversionRatePct) { this.conversionRatePct = conversionRatePct; }

    public long getHighPriorityLeads() { return highPriorityLeads; }
    public void setHighPriorityLeads(long highPriorityLeads) { this.highPriorityLeads = highPriorityLeads; }

    public long getMediumPriorityLeads() { return mediumPriorityLeads; }
    public void setMediumPriorityLeads(long mediumPriorityLeads) { this.mediumPriorityLeads = mediumPriorityLeads; }

    public long getLowPriorityLeads() { return lowPriorityLeads; }
    public void setLowPriorityLeads(long lowPriorityLeads) { this.lowPriorityLeads = lowPriorityLeads; }

    public long getDormantCustomers() { return dormantCustomers; }
    public void setDormantCustomers(long dormantCustomers) { this.dormantCustomers = dormantCustomers; }

    public long getCoolingHighProbLeads() { return coolingHighProbLeads; }
    public void setCoolingHighProbLeads(long coolingHighProbLeads) { this.coolingHighProbLeads = coolingHighProbLeads; }

    public long getLowDataWarningLeads() { return lowDataWarningLeads; }
    public void setLowDataWarningLeads(long lowDataWarningLeads) { this.lowDataWarningLeads = lowDataWarningLeads; }

    public double getAverageConversionProbability() { return averageConversionProbability; }
    public void setAverageConversionProbability(double averageConversionProbability) { this.averageConversionProbability = averageConversionProbability; }

    public double getAverageCallDurationSeconds() { return averageCallDurationSeconds; }
    public void setAverageCallDurationSeconds(double averageCallDurationSeconds) { this.averageCallDurationSeconds = averageCallDurationSeconds; }

    public double getAverageResponseTimeHours() { return averageResponseTimeHours; }
    public void setAverageResponseTimeHours(double averageResponseTimeHours) { this.averageResponseTimeHours = averageResponseTimeHours; }

    public long getPendingCampaigns() { return pendingCampaigns; }
    public void setPendingCampaigns(long pendingCampaigns) { this.pendingCampaigns = pendingCampaigns; }

    public ModelType getActiveModel() { return activeModel; }
    public void setActiveModel(ModelType activeModel) { this.activeModel = activeModel; }

    public List<Map<String, Object>> getPriorityDistribution() { return priorityDistribution; }
    public void setPriorityDistribution(List<Map<String, Object>> priorityDistribution) { this.priorityDistribution = priorityDistribution; }

    public List<Map<String, Object>> getEngagementDistribution() { return engagementDistribution; }
    public void setEngagementDistribution(List<Map<String, Object>> engagementDistribution) { this.engagementDistribution = engagementDistribution; }

    public List<Map<String, Object>> getProbabilityHistogram() { return probabilityHistogram; }
    public void setProbabilityHistogram(List<Map<String, Object>> probabilityHistogram) { this.probabilityHistogram = probabilityHistogram; }

    public List<Map<String, Object>> getCategoryPerformance() { return categoryPerformance; }
    public void setCategoryPerformance(List<Map<String, Object>> categoryPerformance) { this.categoryPerformance = categoryPerformance; }

    public List<ModelEvaluationResponseDto> getModelComparison() { return modelComparison; }
    public void setModelComparison(List<ModelEvaluationResponseDto> modelComparison) { this.modelComparison = modelComparison; }

    public List<ReactivationResponseDto> getTopRecommendations() { return topRecommendations; }
    public void setTopRecommendations(List<ReactivationResponseDto> topRecommendations) { this.topRecommendations = topRecommendations; }

    public List<ActivityResponseDto> getRecentActivities() { return recentActivities; }
    public void setRecentActivities(List<ActivityResponseDto> recentActivities) { this.recentActivities = recentActivities; }
}
