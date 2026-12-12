package com.leadintel.ml;

import com.leadintel.model.CustomerLead;
import com.leadintel.model.EnquiryCategory;
import org.springframework.stereotype.Service;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

import java.util.*;

@Service
public class FeatureEngineeringService {

    public static final List<String> ENQUIRY_VALUES = Arrays.stream(EnquiryCategory.values()).map(Enum::name).toList();
    public static final List<String> COMPANY_SIZE_VALUES = List.of("STARTUP", "SMB", "MID_MARKET", "ENTERPRISE", "UNKNOWN");
    public static final List<String> SOURCE_VALUES = List.of("ORGANIC_SEARCH", "PAID_ADS", "WEBINAR", "REFERRAL", "OUTBOUND", "PARTNER", "UNKNOWN");
    public static final List<String> CLASS_VALUES = List.of("NO", "YES");

    public static final List<String> FEATURE_NAMES = List.of(
        "enquiryCategory", "companySize", "leadSource",
        "callCount", "avgCallDurationSeconds", "callDurationSeconds",
        "responseSpeedScore", "responseTimeHours", "messageEngagementRate",
        "followUpCount", "unansweredFollowUpRatio", "daysSinceLastActivity",
        "digitalTouchScore", "demoAttended", "budgetFitScore", "engagementMomentum"
    );

    public ArrayList<Attribute> createAttributes() {
        ArrayList<Attribute> attrs = new ArrayList<>();
        attrs.add(new Attribute("enquiryCategory", new ArrayList<>(ENQUIRY_VALUES)));
        attrs.add(new Attribute("companySize", new ArrayList<>(COMPANY_SIZE_VALUES)));
        attrs.add(new Attribute("leadSource", new ArrayList<>(SOURCE_VALUES)));
        attrs.add(new Attribute("callCount"));
        attrs.add(new Attribute("avgCallDurationSeconds"));
        attrs.add(new Attribute("callDurationSeconds"));
        attrs.add(new Attribute("responseSpeedScore"));
        attrs.add(new Attribute("responseTimeHours"));
        attrs.add(new Attribute("messageEngagementRate"));
        attrs.add(new Attribute("followUpCount"));
        attrs.add(new Attribute("unansweredFollowUpRatio"));
        attrs.add(new Attribute("daysSinceLastActivity"));
        attrs.add(new Attribute("digitalTouchScore"));
        attrs.add(new Attribute("demoAttended"));
        attrs.add(new Attribute("budgetFitScore"));
        attrs.add(new Attribute("engagementMomentum"));
        attrs.add(new Attribute("converted", new ArrayList<>(CLASS_VALUES)));
        return attrs;
    }

    public Instances createEmptyDataset(String name, int capacity) {
        Instances ds = new Instances(name, createAttributes(), capacity);
        ds.setClassIndex(ds.numAttributes() - 1);
        return ds;
    }

    /**
     * Fits medians, 99th-percentile outlier caps, and feature means/stds ONLY on the training split.
     */
    public FeaturePipelineStats fitStats(List<CustomerLead> trainLeads) {
        FeaturePipelineStats stats = new FeaturePipelineStats();
        if (trainLeads.isEmpty()) return stats;

        Map<String, List<Double>> rawBuckets = new HashMap<>();
        String[] keys = {"callCount", "callDurationSeconds", "responseTimeHours", "messagesSent",
                "messagesReplied", "followUpCount", "unansweredFollowUps", "daysSinceLastActivity",
                "websiteVisits", "emailOpens", "emailClicks", "budgetFitScore"};
        for (String k : keys) rawBuckets.put(k, new ArrayList<>());

        long positives = 0;
        for (CustomerLead l : trainLeads) {
            if (Boolean.TRUE.equals(l.getConverted())) positives++;
            addIfValid(rawBuckets.get("callCount"), l.getCallCount());
            addIfValid(rawBuckets.get("callDurationSeconds"), l.getCallDurationSeconds());
            addIfValid(rawBuckets.get("responseTimeHours"), l.getResponseTimeHours());
            addIfValid(rawBuckets.get("messagesSent"), l.getMessagesSent());
            addIfValid(rawBuckets.get("messagesReplied"), l.getMessagesReplied());
            addIfValid(rawBuckets.get("followUpCount"), l.getFollowUpCount());
            addIfValid(rawBuckets.get("unansweredFollowUps"), l.getUnansweredFollowUps());
            addIfValid(rawBuckets.get("daysSinceLastActivity"), l.getDaysSinceLastActivity());
            addIfValid(rawBuckets.get("websiteVisits"), l.getWebsiteVisits());
            addIfValid(rawBuckets.get("emailOpens"), l.getEmailOpens());
            addIfValid(rawBuckets.get("emailClicks"), l.getEmailClicks());
            addIfValid(rawBuckets.get("budgetFitScore"), l.getBudgetFitScore());
        }

        stats.setPriorConversionRate((double) positives / trainLeads.size());

        for (String k : keys) {
            List<Double> vals = rawBuckets.get(k);
            if (!vals.isEmpty()) {
                Collections.sort(vals);
                stats.getMedians().put(k, percentile(vals, 0.50));
                stats.getUpperCaps().put(k, percentile(vals, 0.99));
            }
        }

        // Compute engineered feature means & stds on train set for baseline explanations
        Map<String, List<Double>> engBuckets = new HashMap<>();
        for (int i = 3; i < FEATURE_NAMES.size(); i++) {
            engBuckets.put(FEATURE_NAMES.get(i), new ArrayList<>(trainLeads.size()));
        }

        for (CustomerLead l : trainLeads) {
            EngineeredFeatures ef = transform(l, stats);
            engBuckets.get("callCount").add(ef.getCallCount());
            engBuckets.get("avgCallDurationSeconds").add(ef.getAvgCallDurationSeconds());
            engBuckets.get("callDurationSeconds").add(ef.getCallDurationSeconds());
            engBuckets.get("responseSpeedScore").add(ef.getResponseSpeedScore());
            engBuckets.get("responseTimeHours").add(ef.getResponseTimeHours());
            engBuckets.get("messageEngagementRate").add(ef.getMessageEngagementRate());
            engBuckets.get("followUpCount").add(ef.getFollowUpCount());
            engBuckets.get("unansweredFollowUpRatio").add(ef.getUnansweredFollowUpRatio());
            engBuckets.get("daysSinceLastActivity").add(ef.getDaysSinceLastActivity());
            engBuckets.get("digitalTouchScore").add(ef.getDigitalTouchScore());
            engBuckets.get("demoAttended").add(ef.getDemoAttended());
            engBuckets.get("budgetFitScore").add(ef.getBudgetFitScore());
            engBuckets.get("engagementMomentum").add(ef.getEngagementMomentum());
        }

        for (Map.Entry<String, List<Double>> e : engBuckets.entrySet()) {
            List<Double> vals = e.getValue();
            double mean = vals.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double var = vals.stream().mapToDouble(v -> (v - mean) * (v - mean)).average().orElse(1.0);
            stats.getMeans().put(e.getKey(), mean);
            stats.getStdDevs().put(e.getKey(), Math.sqrt(var));
        }

        return stats;
    }

    /**
     * Cleans, imputes missing values using train-set medians, caps outliers, and computes engineered features.
     */
    public EngineeredFeatures transform(CustomerLead lead, FeaturePipelineStats stats) {
        EngineeredFeatures ef = new EngineeredFeatures();

        int presentCount = 0;
        int totalCoreFields = 8;
        if (lead.getCallCount() != null) presentCount++;
        if (lead.getCallDurationSeconds() != null) presentCount++;
        if (lead.getResponseTimeHours() != null) presentCount++;
        if (lead.getMessagesSent() != null) presentCount++;
        if (lead.getMessagesReplied() != null) presentCount++;
        if (lead.getFollowUpCount() != null) presentCount++;
        if (lead.getDaysSinceLastActivity() != null) presentCount++;
        if (lead.getBudgetFitScore() != null) presentCount++;

        double completeness = (double) presentCount / totalCoreFields;
        ef.setDataCompletenessScore(Math.round(completeness * 100.0) / 100.0);

        boolean zeroDirect = (lead.getCallCount() == null || lead.getCallCount() == 0)
                && (lead.getMessagesSent() == null || lead.getMessagesSent() == 0);
        ef.setZeroDirectInteraction(zeroDirect);

        String cat = lead.getEnquiryCategory() != null ? lead.getEnquiryCategory().name() : EnquiryCategory.CONSULTATION.name();
        ef.setEnquiryCategory(ENQUIRY_VALUES.contains(cat) ? cat : EnquiryCategory.CONSULTATION.name());

        String size = normalizeCategory(lead.getCompanySize(), COMPANY_SIZE_VALUES);
        ef.setCompanySize(size);

        String source = normalizeCategory(lead.getLeadSource(), SOURCE_VALUES);
        ef.setLeadSource(source);

        double callCount = cleanNonNegative(lead.getCallCount(), stats.getMedianOrDefault("callCount", 2.0),
                stats.getUpperCapOrDefault("callCount", 10.0));
        double callDuration = cleanNonNegative(lead.getCallDurationSeconds(), stats.getMedianOrDefault("callDurationSeconds", 220.0),
                stats.getUpperCapOrDefault("callDurationSeconds", 2000.0));
        double responseTime = cleanNonNegative(lead.getResponseTimeHours(), stats.getMedianOrDefault("responseTimeHours", 8.0),
                stats.getUpperCapOrDefault("responseTimeHours", 96.0));
        if (responseTime < 0.1) responseTime = 0.1;

        double msgSent = cleanNonNegative(lead.getMessagesSent(), stats.getMedianOrDefault("messagesSent", 4.0), 50.0);
        double msgReplied = cleanNonNegative(lead.getMessagesReplied(), stats.getMedianOrDefault("messagesReplied", 2.0), 50.0);
        msgReplied = Math.min(msgReplied, Math.max(msgSent, msgReplied));
        double msgRate = msgSent > 0 ? Math.min(1.0, msgReplied / msgSent) : 0.0;

        double followUps = cleanNonNegative(lead.getFollowUpCount(), stats.getMedianOrDefault("followUpCount", 2.0), 20.0);
        double unanswered = cleanNonNegative(lead.getUnansweredFollowUps(), stats.getMedianOrDefault("unansweredFollowUps", 1.0), 20.0);
        unanswered = Math.min(unanswered, Math.max(followUps, unanswered));
        double unansweredRatio = followUps > 0 ? Math.min(1.0, unanswered / followUps) : 0.0;

        double daysInactive = cleanNonNegative(lead.getDaysSinceLastActivity(), stats.getMedianOrDefault("daysSinceLastActivity", 7.0), 120.0);
        double webVisits = cleanNonNegative(lead.getWebsiteVisits(), stats.getMedianOrDefault("websiteVisits", 4.0),
                stats.getUpperCapOrDefault("websiteVisits", 30.0));
        double emailOpens = cleanNonNegative(lead.getEmailOpens(), stats.getMedianOrDefault("emailOpens", 3.0), 30.0);
        double emailClicks = cleanNonNegative(lead.getEmailClicks(), stats.getMedianOrDefault("emailClicks", 1.0), 20.0);
        double demo = Boolean.TRUE.equals(lead.getDemoAttended()) ? 1.0 : 0.0;
        double budgetFit = clamp(lead.getBudgetFitScore() != null ? lead.getBudgetFitScore()
                : stats.getMedianOrDefault("budgetFitScore", 0.5), 0.0, 1.0);

        double avgCall = callDuration / Math.max(1.0, callCount);
        double responseSpeed = 1.0 / (1.0 + responseTime);
        double digitalTouch = webVisits * 0.40 + emailOpens * 0.30 + emailClicks * 0.80;
        double recencyDecay = Math.exp(-daysInactive / 14.0);
        double momentum = (0.35 * msgRate + 0.25 * responseSpeed + 0.25 * demo + 0.15 * budgetFit) * recencyDecay;

        ef.setCallCount(callCount);
        ef.setAvgCallDurationSeconds(avgCall);
        ef.setCallDurationSeconds(callDuration);
        ef.setResponseSpeedScore(responseSpeed);
        ef.setResponseTimeHours(responseTime);
        ef.setMessageEngagementRate(msgRate);
        ef.setFollowUpCount(followUps);
        ef.setUnansweredFollowUpRatio(unansweredRatio);
        ef.setDaysSinceLastActivity(daysInactive);
        ef.setDigitalTouchScore(digitalTouch);
        ef.setDemoAttended(demo);
        ef.setBudgetFitScore(budgetFit);
        ef.setEngagementMomentum(momentum);
        ef.setConverted(lead.getConverted());

        return ef;
    }

    public Instance toWekaInstance(EngineeredFeatures ef, Instances header) {
        DenseInstance inst = new DenseInstance(header.numAttributes());
        inst.setDataset(header);
        inst.setValue(0, ef.getEnquiryCategory());
        inst.setValue(1, ef.getCompanySize());
        inst.setValue(2, ef.getLeadSource());
        inst.setValue(3, ef.getCallCount());
        inst.setValue(4, ef.getAvgCallDurationSeconds());
        inst.setValue(5, ef.getCallDurationSeconds());
        inst.setValue(6, ef.getResponseSpeedScore());
        inst.setValue(7, ef.getResponseTimeHours());
        inst.setValue(8, ef.getMessageEngagementRate());
        inst.setValue(9, ef.getFollowUpCount());
        inst.setValue(10, ef.getUnansweredFollowUpRatio());
        inst.setValue(11, ef.getDaysSinceLastActivity());
        inst.setValue(12, ef.getDigitalTouchScore());
        inst.setValue(13, ef.getDemoAttended());
        inst.setValue(14, ef.getBudgetFitScore());
        inst.setValue(15, ef.getEngagementMomentum());

        if (ef.getConverted() != null) {
            inst.setValue(16, Boolean.TRUE.equals(ef.getConverted()) ? "YES" : "NO");
        } else {
            inst.setMissing(16);
        }
        return inst;
    }

    private void addIfValid(List<Double> list, Number n) {
        if (n != null && n.doubleValue() >= 0 && !Double.isNaN(n.doubleValue())) {
            list.add(n.doubleValue());
        }
    }

    private double cleanNonNegative(Number raw, double medianFallback, double upperCap) {
        if (raw == null || Double.isNaN(raw.doubleValue()) || raw.doubleValue() < 0) {
            return medianFallback;
        }
        return Math.min(raw.doubleValue(), upperCap);
    }

    private String normalizeCategory(String raw, List<String> allowed) {
        if (raw == null || raw.isBlank()) return "UNKNOWN";
        String cleaned = raw.trim().toUpperCase().replace(" ", "_");
        return allowed.contains(cleaned) ? cleaned : "UNKNOWN";
    }

    private double percentile(List<Double> sorted, double p) {
        if (sorted.isEmpty()) return 0.0;
        int idx = (int) Math.min(sorted.size() - 1, Math.max(0, Math.round(p * (sorted.size() - 1))));
        return sorted.get(idx);
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
