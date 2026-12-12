package com.leadintel.dto;

import java.util.List;
import java.util.Map;

public class AnalyticsResponseDto {
    private List<Map<String, Object>> conversionFunnel;
    private List<Map<String, Object>> categoryAnalytics;
    private List<Map<String, Object>> sourceAnalytics;
    private List<Map<String, Object>> regionAnalytics;
    private List<Map<String, Object>> responseTimeBuckets;
    private List<Map<String, Object>> callDurationBuckets;
    private List<Map<String, Object>> inactivityRiskBuckets;

    public List<Map<String, Object>> getConversionFunnel() { return conversionFunnel; }
    public void setConversionFunnel(List<Map<String, Object>> conversionFunnel) { this.conversionFunnel = conversionFunnel; }

    public List<Map<String, Object>> getCategoryAnalytics() { return categoryAnalytics; }
    public void setCategoryAnalytics(List<Map<String, Object>> categoryAnalytics) { this.categoryAnalytics = categoryAnalytics; }

    public List<Map<String, Object>> getSourceAnalytics() { return sourceAnalytics; }
    public void setSourceAnalytics(List<Map<String, Object>> sourceAnalytics) { this.sourceAnalytics = sourceAnalytics; }

    public List<Map<String, Object>> getRegionAnalytics() { return regionAnalytics; }
    public void setRegionAnalytics(List<Map<String, Object>> regionAnalytics) { this.regionAnalytics = regionAnalytics; }

    public List<Map<String, Object>> getResponseTimeBuckets() { return responseTimeBuckets; }
    public void setResponseTimeBuckets(List<Map<String, Object>> responseTimeBuckets) { this.responseTimeBuckets = responseTimeBuckets; }

    public List<Map<String, Object>> getCallDurationBuckets() { return callDurationBuckets; }
    public void setCallDurationBuckets(List<Map<String, Object>> callDurationBuckets) { this.callDurationBuckets = callDurationBuckets; }

    public List<Map<String, Object>> getInactivityRiskBuckets() { return inactivityRiskBuckets; }
    public void setInactivityRiskBuckets(List<Map<String, Object>> inactivityRiskBuckets) { this.inactivityRiskBuckets = inactivityRiskBuckets; }
}
