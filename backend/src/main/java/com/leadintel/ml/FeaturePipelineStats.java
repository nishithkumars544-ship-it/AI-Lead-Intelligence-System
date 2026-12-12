package com.leadintel.ml;

import java.util.HashMap;
import java.util.Map;

/**
 * Holds imputation medians, outlier winsorization caps, and feature means/stds
 * computed strictly on the training split to prevent data leakage.
 */
public class FeaturePipelineStats {
    private final Map<String, Double> medians = new HashMap<>();
    private final Map<String, Double> upperCaps = new HashMap<>();
    private final Map<String, Double> means = new HashMap<>();
    private final Map<String, Double> stdDevs = new HashMap<>();
    private double priorConversionRate = 0.25;

    public Map<String, Double> getMedians() { return medians; }
    public Map<String, Double> getUpperCaps() { return upperCaps; }
    public Map<String, Double> getMeans() { return means; }
    public Map<String, Double> getStdDevs() { return stdDevs; }

    public double getPriorConversionRate() { return priorConversionRate; }
    public void setPriorConversionRate(double priorConversionRate) { this.priorConversionRate = priorConversionRate; }

    public double getMedianOrDefault(String key, double fallback) {
        return medians.getOrDefault(key, fallback);
    }

    public double getUpperCapOrDefault(String key, double fallback) {
        return upperCaps.getOrDefault(key, fallback);
    }

    public double getMeanOrDefault(String key, double fallback) {
        return means.getOrDefault(key, fallback);
    }

    public double getStdOrDefault(String key, double fallback) {
        double v = stdDevs.getOrDefault(key, fallback);
        return v <= 1e-9 ? fallback : v;
    }
}
