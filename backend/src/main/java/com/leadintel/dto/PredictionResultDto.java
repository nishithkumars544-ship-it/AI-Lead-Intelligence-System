package com.leadintel.dto;

import com.leadintel.model.EngagementStatus;
import com.leadintel.model.LeadPriority;
import com.leadintel.model.ModelType;

import java.util.List;

public class PredictionResultDto {
    private ModelType activeModelUsed;
    private double conversionProbability;
    private double rawModelProbability;
    private double logisticProbability;
    private double randomForestProbability;
    private LeadPriority assignedPriority;
    private EngagementStatus engagementStatus;
    private boolean dormantRisk;
    private double dataCompletenessScore;
    private String confidenceLevel;
    private double uncertaintyMargin;
    private List<String> safeguardFlags;
    private String safeguardSummary;
    private List<FactorContributionDto> topFactors;

    public ModelType getActiveModelUsed() { return activeModelUsed; }
    public void setActiveModelUsed(ModelType activeModelUsed) { this.activeModelUsed = activeModelUsed; }

    public double getConversionProbability() { return conversionProbability; }
    public void setConversionProbability(double conversionProbability) { this.conversionProbability = conversionProbability; }

    public double getRawModelProbability() { return rawModelProbability; }
    public void setRawModelProbability(double rawModelProbability) { this.rawModelProbability = rawModelProbability; }

    public double getLogisticProbability() { return logisticProbability; }
    public void setLogisticProbability(double logisticProbability) { this.logisticProbability = logisticProbability; }

    public double getRandomForestProbability() { return randomForestProbability; }
    public void setRandomForestProbability(double randomForestProbability) { this.randomForestProbability = randomForestProbability; }

    public LeadPriority getAssignedPriority() { return assignedPriority; }
    public void setAssignedPriority(LeadPriority assignedPriority) { this.assignedPriority = assignedPriority; }

    public EngagementStatus getEngagementStatus() { return engagementStatus; }
    public void setEngagementStatus(EngagementStatus engagementStatus) { this.engagementStatus = engagementStatus; }

    public boolean isDormantRisk() { return dormantRisk; }
    public void setDormantRisk(boolean dormantRisk) { this.dormantRisk = dormantRisk; }

    public double getDataCompletenessScore() { return dataCompletenessScore; }
    public void setDataCompletenessScore(double dataCompletenessScore) { this.dataCompletenessScore = dataCompletenessScore; }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public double getUncertaintyMargin() { return uncertaintyMargin; }
    public void setUncertaintyMargin(double uncertaintyMargin) { this.uncertaintyMargin = uncertaintyMargin; }

    public List<String> getSafeguardFlags() { return safeguardFlags; }
    public void setSafeguardFlags(List<String> safeguardFlags) { this.safeguardFlags = safeguardFlags; }

    public String getSafeguardSummary() { return safeguardSummary; }
    public void setSafeguardSummary(String safeguardSummary) { this.safeguardSummary = safeguardSummary; }

    public List<FactorContributionDto> getTopFactors() { return topFactors; }
    public void setTopFactors(List<FactorContributionDto> topFactors) { this.topFactors = topFactors; }
}
