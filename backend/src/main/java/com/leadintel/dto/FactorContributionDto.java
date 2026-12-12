package com.leadintel.dto;

public class FactorContributionDto {
    private String featureName;
    private String displayName;
    private String featureValue;
    private double impact;
    private String direction;
    private String explanation;

    public FactorContributionDto() {}

    public FactorContributionDto(String featureName, String displayName, String featureValue,
                                 double impact, String direction, String explanation) {
        this.featureName = featureName;
        this.displayName = displayName;
        this.featureValue = featureValue;
        this.impact = impact;
        this.direction = direction;
        this.explanation = explanation;
    }

    public String getFeatureName() { return featureName; }
    public void setFeatureName(String featureName) { this.featureName = featureName; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getFeatureValue() { return featureValue; }
    public void setFeatureValue(String featureValue) { this.featureValue = featureValue; }

    public double getImpact() { return impact; }
    public void setImpact(double impact) { this.impact = impact; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
