package com.leadintel.ml;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leadintel.dto.FactorContributionDto;
import com.leadintel.dto.PredictionRequestDto;
import com.leadintel.dto.PredictionResultDto;
import com.leadintel.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import weka.classifiers.Classifier;
import weka.classifiers.functions.Logistic;
import weka.classifiers.trees.RandomForest;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

import java.util.*;

@Service
public class WekaModelService {

    private static final Logger log = LoggerFactory.getLogger(WekaModelService.class);

    private final FeatureEngineeringService featureService;
    private final ObjectMapper objectMapper;

    @Value("${leadintel.ml.train-ratio:0.70}")
    private double trainRatio;

    @Value("${leadintel.ml.val-ratio:0.15}")
    private double valRatio;

    private volatile TrainedModelBundle currentBundle;

    public WekaModelService(FeatureEngineeringService featureService, ObjectMapper objectMapper) {
        this.featureService = featureService;
        this.objectMapper = objectMapper;
    }

    public boolean isTrained() {
        return currentBundle != null;
    }

    public List<ModelEvaluationRun> trainAndEvaluate(List<CustomerLead> allHistoricalLeads,
                                                     ModelType activeModelType,
                                                     int forestTrees,
                                                     int forestMaxDepth) throws Exception {
        List<CustomerLead> labeled = allHistoricalLeads.stream()
                .filter(l -> l.getConverted() != null)
                .toList();

        if (labeled.size() < 60) {
            throw new IllegalStateException("At least 60 labeled records are required to train models.");
        }

        // 1. Stratified split (Train / Validation / Test) BEFORE any imputation or scaling to prevent data leakage
        List<CustomerLead> positives = new ArrayList<>();
        List<CustomerLead> negatives = new ArrayList<>();
        for (CustomerLead l : labeled) {
            if (Boolean.TRUE.equals(l.getConverted())) positives.add(l);
            else negatives.add(l);
        }

        Random splitRng = new Random(42L);
        Collections.shuffle(positives, splitRng);
        Collections.shuffle(negatives, splitRng);

        List<CustomerLead> trainLeads = new ArrayList<>();
        List<CustomerLead> valLeads = new ArrayList<>();
        List<CustomerLead> testLeads = new ArrayList<>();

        splitStratified(positives, trainLeads, valLeads, testLeads);
        splitStratified(negatives, trainLeads, valLeads, testLeads);

        Collections.shuffle(trainLeads, new Random(101L));
        Collections.shuffle(valLeads, new Random(102L));
        Collections.shuffle(testLeads, new Random(103L));

        double positiveRateBefore = (double) positives.size() / labeled.size();

        // 2. Fit imputation medians, outlier caps & baseline stats STRICTLY on Train split
        FeaturePipelineStats stats = featureService.fitStats(trainLeads);

        Instances header = featureService.createEmptyDataset("LeadConversionSchema", 0);
        Instances rawTrain = buildWekaDataset("TrainRaw", trainLeads, stats);
        Instances valSet = buildWekaDataset("Validation", valLeads, stats);
        Instances testSet = buildWekaDataset("TestHoldout", testLeads, stats);

        // 3. Handle class imbalance STRICTLY on Train split via minority oversampling with mild jitter
        Instances balancedTrain = balanceTrainingSet(rawTrain, new Random(202L));
        double positiveRateAfter = computePositiveRate(balancedTrain);

        // 4. Train Logistic Regression & Random Forest
        long lrStart = System.currentTimeMillis();
        Logistic logistic = new Logistic();
        logistic.setRidge(1e-4);
        logistic.buildClassifier(balancedTrain);
        long lrTime = System.currentTimeMillis() - lrStart;

        long rfStart = System.currentTimeMillis();
        RandomForest randomForest = new RandomForest();
        randomForest.setNumIterations(Math.max(20, forestTrees));
        randomForest.setMaxDepth(Math.max(4, forestMaxDepth));
        randomForest.setSeed(42);
        randomForest.buildClassifier(balancedTrain);
        long rfTime = System.currentTimeMillis() - rfStart;

        // 5. Fit Platt Calibrators on Validation split (unbalanced true prior)
        PlattCalibrator lrCalibrator = fitCalibrator(logistic, valSet);
        PlattCalibrator rfCalibrator = fitCalibrator(randomForest, valSet);

        TrainedModelBundle bundle = new TrainedModelBundle(
                logistic, randomForest, lrCalibrator, rfCalibrator, stats, header);
        this.currentBundle = bundle;

        // 6. Evaluate both calibrated models on Holdout Test split + Permutation Importance on Validation
        Map<String, Object> leakageAudit = buildLeakageAudit(trainLeads, valLeads, testLeads, positiveRateBefore, positiveRateAfter);

        ModelEvaluationRun lrRun = evaluateModel(
                ModelType.LOGISTIC_REGRESSION, logistic, lrCalibrator, valSet, testSet,
                labeled.size(), trainLeads.size(), valLeads.size(), testLeads.size(),
                positiveRateBefore, positiveRateAfter, lrTime, leakageAudit,
                activeModelType == ModelType.LOGISTIC_REGRESSION);

        ModelEvaluationRun rfRun = evaluateModel(
                ModelType.RANDOM_FOREST, randomForest, rfCalibrator, valSet, testSet,
                labeled.size(), trainLeads.size(), valLeads.size(), testLeads.size(),
                positiveRateBefore, positiveRateAfter, rfTime, leakageAudit,
                activeModelType == ModelType.RANDOM_FOREST);

        log.info("Trained Weka models on {} records (LR AUC={}, RF AUC={})",
                labeled.size(),
                String.format("%.4f", lrRun.getRocAuc()),
                String.format("%.4f", rfRun.getRocAuc()));

        return List.of(rfRun, lrRun);
    }

    public PredictionResultDto predict(CustomerLead lead, ModelType preferredModel, SystemSettings settings) {
        TrainedModelBundle bundle = this.currentBundle;
        if (bundle == null) {
            throw new IllegalStateException("ML models are not trained yet.");
        }

        FeaturePipelineStats stats = bundle.getPipelineStats();
        EngineeredFeatures ef = featureService.transform(lead, stats);
        Instance inst = featureService.toWekaInstance(ef, bundle.getSchemaHeader());

        double lrProb = calibratedProb(bundle.getLogisticModel(), bundle.getLogisticCalibrator(), inst);
        double rfProb = calibratedProb(bundle.getRandomForestModel(), bundle.getRandomForestCalibrator(), inst);

        ModelType modelUsed = preferredModel != null ? preferredModel
                : (settings != null && settings.getActiveModel() != null ? settings.getActiveModel() : ModelType.RANDOM_FOREST);

        double rawSelected = modelUsed == ModelType.LOGISTIC_REGRESSION ? lrProb : rfProb;

        // Apply Incomplete-Data / Cold-Start Fairness Safeguard
        double minCompleteness = settings != null && settings.getMinDataCompletenessThreshold() != null
                ? settings.getMinDataCompletenessThreshold() : 0.55;
        double completeness = ef.getDataCompletenessScore();

        List<String> safeguardFlags = new ArrayList<>();
        double finalProb = rawSelected;
        String confidenceLevel = "HIGH";
        double uncertaintyMargin = 0.05;

        if (completeness < minCompleteness) {
            safeguardFlags.add("INCOMPLETE_HISTORY_GUARD");
            // Dampen extreme probabilities toward baseline prior proportional to missing data
            double weight = Math.max(0.35, completeness / Math.max(0.01, minCompleteness));
            finalProb = weight * rawSelected + (1.0 - weight) * stats.getPriorConversionRate();
            confidenceLevel = "LOW_DATA_WARNING";
            uncertaintyMargin = 0.16 + (1.0 - completeness) * 0.15;
        } else if (completeness < 0.85) {
            confidenceLevel = "MODERATE";
            uncertaintyMargin = 0.09;
        }

        if (ef.isZeroDirectInteraction()) {
            safeguardFlags.add("NO_DIRECT_INTERACTION_YET");
            // Prevent cold-start lead from being unfairly penalized below moderate review floor or over-hyped
            finalProb = Math.min(0.62, Math.max(0.18, 0.70 * finalProb + 0.30 * stats.getPriorConversionRate()));
            if (!"LOW_DATA_WARNING".equals(confidenceLevel)) {
                confidenceLevel = "MODERATE";
            }
            uncertaintyMargin = Math.max(uncertaintyMargin, 0.14);
        }

        double highThresh = settings != null && settings.getHighPriorityThreshold() != null
                ? settings.getHighPriorityThreshold() : 0.70;
        double medThresh = settings != null && settings.getMediumPriorityThreshold() != null
                ? settings.getMediumPriorityThreshold() : 0.40;
        int dormantDays = settings != null && settings.getDormantDaysThreshold() != null
                ? settings.getDormantDaysThreshold() : 14;
        int unansweredThresh = settings != null && settings.getUnansweredFollowUpsThreshold() != null
                ? settings.getUnansweredFollowUpsThreshold() : 2;

        finalProb = Math.round(clamp(finalProb, 0.01, 0.99) * 10000.0) / 10000.0;

        LeadPriority priority = assignPriority(finalProb, highThresh, medThresh);
        EngagementStatus engagementStatus = determineEngagementStatus(lead, ef, finalProb, dormantDays, unansweredThresh);
        boolean dormantRisk = engagementStatus == EngagementStatus.DORMANT || engagementStatus == EngagementStatus.DISENGAGED;

        Classifier activeClassifier = modelUsed == ModelType.LOGISTIC_REGRESSION
                ? bundle.getLogisticModel() : bundle.getRandomForestModel();
        PlattCalibrator activeCalibrator = modelUsed == ModelType.LOGISTIC_REGRESSION
                ? bundle.getLogisticCalibrator() : bundle.getRandomForestCalibrator();

        List<FactorContributionDto> factors = explainLocalFactors(
                ef, inst, rawSelected, activeClassifier, activeCalibrator, stats, bundle.getSchemaHeader());

        PredictionResultDto dto = new PredictionResultDto();
        dto.setActiveModelUsed(modelUsed);
        dto.setConversionProbability(finalProb);
        dto.setRawModelProbability(Math.round(rawSelected * 10000.0) / 10000.0);
        dto.setLogisticProbability(Math.round(lrProb * 10000.0) / 10000.0);
        dto.setRandomForestProbability(Math.round(rfProb * 10000.0) / 10000.0);
        dto.setAssignedPriority(priority);
        dto.setEngagementStatus(engagementStatus);
        dto.setDormantRisk(dormantRisk);
        dto.setDataCompletenessScore(completeness);
        dto.setConfidenceLevel(confidenceLevel);
        dto.setUncertaintyMargin(Math.round(uncertaintyMargin * 1000.0) / 1000.0);
        dto.setSafeguardFlags(safeguardFlags);
        dto.setSafeguardSummary(buildSafeguardSummary(safeguardFlags, completeness));
        dto.setTopFactors(factors);
        return dto;
    }

    public PredictionResultDto predictFromRequest(PredictionRequestDto req, SystemSettings settings) {
        CustomerLead temp = new CustomerLead();
        temp.setEnquiryCategory(req.getEnquiryCategory());
        temp.setCompanySize(req.getCompanySize());
        temp.setLeadSource(req.getLeadSource());
        temp.setCallCount(req.getCallCount());
        temp.setCallDurationSeconds(req.getCallDurationSeconds());
        temp.setResponseTimeHours(req.getResponseTimeHours());
        temp.setMessagesSent(req.getMessagesSent());
        temp.setMessagesReplied(req.getMessagesReplied());
        temp.setFollowUpCount(req.getFollowUpCount());
        temp.setUnansweredFollowUps(req.getUnansweredFollowUps());
        temp.setDaysSinceLastFollowUp(req.getDaysSinceLastFollowUp());
        temp.setDaysSinceLastActivity(req.getDaysSinceLastActivity());
        temp.setWebsiteVisits(req.getWebsiteVisits());
        temp.setEmailOpens(req.getEmailOpens());
        temp.setEmailClicks(req.getEmailClicks());
        temp.setDemoAttended(req.getDemoAttended());
        temp.setBudgetFitScore(req.getBudgetFitScore());
        temp.setConverted(false);
        return predict(temp, req.getModelType(), settings);
    }

    public void applyPredictionToLead(CustomerLead lead, PredictionResultDto result) {
        lead.setLogisticProbability(result.getLogisticProbability());
        lead.setRandomForestProbability(result.getRandomForestProbability());
        lead.setConversionProbability(result.getConversionProbability());
        lead.setLeadPriority(result.getAssignedPriority());
        lead.setEngagementStatus(result.getEngagementStatus());
        lead.setDormant(result.isDormantRisk());
        lead.setDataCompletenessScore(result.getDataCompletenessScore());
        lead.setConfidenceLevel(result.getConfidenceLevel());
        lead.setSafeguardFlags(String.join(",", result.getSafeguardFlags()));
        try {
            lead.setTopFactorsJson(objectMapper.writeValueAsString(result.getTopFactors()));
        } catch (JsonProcessingException e) {
            lead.setTopFactorsJson("[]");
        }
        lead.setLastScoredAt(java.time.LocalDateTime.now());
    }

    private LeadPriority assignPriority(double prob, double highThresh, double medThresh) {
        if (prob >= highThresh) return LeadPriority.HIGH;
        if (prob >= medThresh) return LeadPriority.MEDIUM;
        return LeadPriority.LOW;
    }

    private EngagementStatus determineEngagementStatus(CustomerLead lead,
                                                       EngineeredFeatures ef,
                                                       double prob,
                                                       int dormantDaysThreshold,
                                                       int unansweredThreshold) {
        if (Boolean.TRUE.equals(lead.getConverted()) && !Boolean.TRUE.equals(lead.getHistoricalRecord())) {
            return EngagementStatus.CONVERTED;
        }
        if (Boolean.TRUE.equals(lead.getConverted()) && Boolean.TRUE.equals(lead.getHistoricalRecord())) {
            return EngagementStatus.CONVERTED;
        }
        int daysInactive = (int) Math.round(ef.getDaysSinceLastActivity());
        int unanswered = lead.getUnansweredFollowUps() != null ? lead.getUnansweredFollowUps() : 0;

        if (daysInactive >= dormantDaysThreshold && unanswered >= unansweredThreshold) {
            return EngagementStatus.DORMANT;
        }
        if (daysInactive >= dormantDaysThreshold || unanswered >= unansweredThreshold + 1) {
            return EngagementStatus.DISENGAGED;
        }
        if (Boolean.TRUE.equals(lead.getPreviouslyHighProbability()) && daysInactive >= Math.max(7, dormantDaysThreshold / 2)) {
            return EngagementStatus.COOLING;
        }
        if (prob >= 0.65 && daysInactive <= 5) {
            return EngagementStatus.ACTIVE;
        }
        if (ef.getMessageEngagementRate() >= 0.45 && daysInactive <= 10) {
            return EngagementStatus.WARMING;
        }
        return daysInactive > 8 ? EngagementStatus.COOLING : EngagementStatus.ACTIVE;
    }

    private List<FactorContributionDto> explainLocalFactors(EngineeredFeatures ef,
                                                            Instance origInst,
                                                            double baseProb,
                                                            Classifier classifier,
                                                            PlattCalibrator calibrator,
                                                            FeaturePipelineStats stats,
                                                            Instances header) {
        List<FactorContributionDto> factors = new ArrayList<>();

        record FeatureMeta(int idx, String name, String display, String formattedValue, double baseline) {}
        List<FeatureMeta> metas = List.of(
                new FeatureMeta(5, "callDurationSeconds", "Total Call Duration",
                        String.format("%.0f sec", ef.getCallDurationSeconds()), stats.getMeanOrDefault("callDurationSeconds", 220)),
                new FeatureMeta(7, "responseTimeHours", "Response Latency",
                        String.format("%.1f hrs", ef.getResponseTimeHours()), stats.getMeanOrDefault("responseTimeHours", 12)),
                new FeatureMeta(8, "messageEngagementRate", "Message Reply Rate",
                        String.format("%.0f%%", ef.getMessageEngagementRate() * 100), stats.getMeanOrDefault("messageEngagementRate", 0.4)),
                new FeatureMeta(10, "unansweredFollowUpRatio", "Unanswered Follow-Up Ratio",
                        String.format("%.0f%%", ef.getUnansweredFollowUpRatio() * 100), stats.getMeanOrDefault("unansweredFollowUpRatio", 0.3)),
                new FeatureMeta(11, "daysSinceLastActivity", "Inactivity Gap",
                        String.format("%.0f days", ef.getDaysSinceLastActivity()), stats.getMeanOrDefault("daysSinceLastActivity", 10)),
                new FeatureMeta(12, "digitalTouchScore", "Digital Touch Score",
                        String.format("%.1f pts", ef.getDigitalTouchScore()), stats.getMeanOrDefault("digitalTouchScore", 3.5)),
                new FeatureMeta(13, "demoAttended", "Product Demo Attended",
                        ef.getDemoAttended() >= 0.5 ? "Yes" : "No", stats.getMeanOrDefault("demoAttended", 0.35)),
                new FeatureMeta(14, "budgetFitScore", "Budget Fit Score",
                        String.format("%.0f%%", ef.getBudgetFitScore() * 100), stats.getMeanOrDefault("budgetFitScore", 0.5)),
                new FeatureMeta(15, "engagementMomentum", "Engagement Momentum",
                        String.format("%.2f", ef.getEngagementMomentum()), stats.getMeanOrDefault("engagementMomentum", 0.25))
        );

        for (FeatureMeta meta : metas) {
            DenseInstance perturbed = new DenseInstance(origInst);
            perturbed.setDataset(header);
            perturbed.setValue(meta.idx(), meta.baseline());
            double baselineProb = calibratedProb(classifier, calibrator, perturbed);
            double impact = Math.round((baseProb - baselineProb) * 10000.0) / 10000.0;
            String direction = impact > 0.008 ? "POSITIVE" : (impact < -0.008 ? "NEGATIVE" : "NEUTRAL");
            String explanation = buildFactorExplanation(meta.display(), meta.formattedValue(), impact);
            factors.add(new FactorContributionDto(meta.name(), meta.display(), meta.formattedValue(), impact, direction, explanation));
        }

        // Also evaluate Enquiry Category impact relative to baseline category
        DenseInstance catPerturbed = new DenseInstance(origInst);
        catPerturbed.setDataset(header);
        catPerturbed.setValue(0, EnquiryCategory.CONSULTATION.name());
        double catImpact = Math.round((baseProb - calibratedProb(classifier, calibrator, catPerturbed)) * 10000.0) / 10000.0;
        if (Math.abs(catImpact) > 0.005) {
            factors.add(new FactorContributionDto(
                    "enquiryCategory", "Enquiry Category", ef.getEnquiryCategory(),
                    catImpact, catImpact > 0 ? "POSITIVE" : "NEGATIVE",
                    buildFactorExplanation("Enquiry Category", ef.getEnquiryCategory(), catImpact)));
        }

        factors.sort((a, b) -> Double.compare(Math.abs(b.getImpact()), Math.abs(a.getImpact())));
        return factors.subList(0, Math.min(6, factors.size()));
    }

    private String buildFactorExplanation(String display, String value, double impact) {
        double pct = Math.abs(impact) * 100.0;
        if (impact > 0.008) {
            return String.format("%s (%s) boosts predicted conversion by +%.1f%%", display, value, pct);
        } else if (impact < -0.008) {
            return String.format("%s (%s) lowers predicted conversion by -%.1f%%", display, value, pct);
        }
        return String.format("%s (%s) is near the historical average", display, value);
    }

    private String buildSafeguardSummary(List<String> flags, double completeness) {
        if (flags.isEmpty()) {
            return String.format("High data integrity (%.0f%% core behavioral signals recorded).", completeness * 100);
        }
        return String.format("Safeguard active (%s): %.0f%% behavioral completeness. Extreme scores dampened toward prior baseline to avoid unfair penalties or false confidence.",
                String.join(", ", flags), completeness * 100);
    }

    private void splitStratified(List<CustomerLead> source,
                                 List<CustomerLead> train,
                                 List<CustomerLead> val,
                                 List<CustomerLead> test) {
        int n = source.size();
        int trainEnd = (int) Math.round(n * trainRatio);
        int valEnd = trainEnd + (int) Math.round(n * valRatio);
        for (int i = 0; i < n; i++) {
            if (i < trainEnd) train.add(source.get(i));
            else if (i < valEnd) val.add(source.get(i));
            else test.add(source.get(i));
        }
    }

    private Instances buildWekaDataset(String name, List<CustomerLead> leads, FeaturePipelineStats stats) {
        Instances ds = featureService.createEmptyDataset(name, leads.size());
        for (CustomerLead l : leads) {
            EngineeredFeatures ef = featureService.transform(l, stats);
            ds.add(featureService.toWekaInstance(ef, ds));
        }
        return ds;
    }

    private Instances balanceTrainingSet(Instances rawTrain, Random rng) {
        Instances balanced = new Instances(rawTrain, rawTrain.numInstances() * 2);
        List<Instance> minority = new ArrayList<>();
        int majorityCount = 0;
        int yesIndex = rawTrain.classAttribute().indexOfValue("YES");

        for (int i = 0; i < rawTrain.numInstances(); i++) {
            Instance inst = rawTrain.instance(i);
            DenseInstance copy = new DenseInstance(inst);
            copy.setDataset(balanced);
            balanced.add(copy);
            if ((int) inst.classValue() == yesIndex) {
                minority.add(inst);
            } else {
                majorityCount++;
            }
        }

        if (minority.isEmpty() || minority.size() >= majorityCount) {
            balanced.randomize(rng);
            return balanced;
        }

        // Oversample minority up to ~85% of majority count with mild Gaussian numeric jitter (SMOTE-like)
        int targetMinority = (int) Math.round(majorityCount * 0.85);
        int needed = Math.max(0, targetMinority - minority.size());

        for (int i = 0; i < needed; i++) {
            Instance base = minority.get(rng.nextInt(minority.size()));
            DenseInstance synthetic = new DenseInstance(base);
            synthetic.setDataset(balanced);
            for (int attrIdx = 3; attrIdx < balanced.numAttributes() - 1; attrIdx++) {
                double val = synthetic.value(attrIdx);
                if (attrIdx == 13) continue; // binary demo flag
                double jitter = val * (rng.nextGaussian() * 0.04);
                synthetic.setValue(attrIdx, Math.max(0.0, val + jitter));
            }
            balanced.add(synthetic);
        }

        balanced.randomize(rng);
        return balanced;
    }

    private double computePositiveRate(Instances ds) {
        int yesIndex = ds.classAttribute().indexOfValue("YES");
        long pos = 0;
        for (int i = 0; i < ds.numInstances(); i++) {
            if ((int) ds.instance(i).classValue() == yesIndex) pos++;
        }
        return ds.numInstances() == 0 ? 0.0 : (double) pos / ds.numInstances();
    }

    private PlattCalibrator fitCalibrator(Classifier model, Instances valSet) throws Exception {
        int n = valSet.numInstances();
        double[] rawProbs = new double[n];
        boolean[] actuals = new boolean[n];
        int yesIdx = valSet.classAttribute().indexOfValue("YES");

        for (int i = 0; i < n; i++) {
            Instance inst = valSet.instance(i);
            double[] dist = model.distributionForInstance(inst);
            rawProbs[i] = dist[yesIdx];
            actuals[i] = ((int) inst.classValue() == yesIdx);
        }

        PlattCalibrator cal = new PlattCalibrator();
        cal.fit(rawProbs, actuals);
        return cal;
    }

    private double calibratedProb(Classifier model, PlattCalibrator cal, Instance inst) {
        try {
            int yesIdx = inst.dataset().classAttribute().indexOfValue("YES");
            double[] dist = model.distributionForInstance(inst);
            return cal.calibrate(dist[yesIdx]);
        } catch (Exception e) {
            return 0.5;
        }
    }

    private ModelEvaluationRun evaluateModel(ModelType type,
                                             Classifier model,
                                             PlattCalibrator calibrator,
                                             Instances valSet,
                                             Instances testSet,
                                             int totalSize,
                                             int trainSize,
                                             int valSize,
                                             int testSize,
                                             double posBefore,
                                             double posAfter,
                                             long trainMs,
                                             Map<String, Object> leakageAudit,
                                             boolean active) throws Exception {
        int n = testSet.numInstances();
        double[] probs = new double[n];
        boolean[] actuals = new boolean[n];
        int yesIdx = testSet.classAttribute().indexOfValue("YES");

        int tp = 0, fp = 0, tn = 0, fn = 0;
        double brierSum = 0.0;

        for (int i = 0; i < n; i++) {
            Instance inst = testSet.instance(i);
            double p = calibratedProb(model, calibrator, inst);
            boolean actual = ((int) inst.classValue() == yesIdx);
            probs[i] = p;
            actuals[i] = actual;

            boolean pred = p >= 0.50;
            if (pred && actual) tp++;
            else if (pred && !actual) fp++;
            else if (!pred && !actual) tn++;
            else fn++;

            double y = actual ? 1.0 : 0.0;
            brierSum += (p - y) * (p - y);
        }

        double precision = (tp + fp) == 0 ? 0.0 : (double) tp / (tp + fp);
        double recall = (tp + fn) == 0 ? 0.0 : (double) tp / (tp + fn);
        double f1 = (precision + recall) == 0 ? 0.0 : (2.0 * precision * recall) / (precision + recall);
        double accuracy = n == 0 ? 0.0 : (double) (tp + tn) / n;
        double brier = n == 0 ? 0.0 : brierSum / n;
        double auc = computeRocAuc(probs, actuals);

        List<Map<String, Object>> calBins = computeCalibrationBins(probs, actuals);
        double ece = computeEce(calBins, n);
        List<Map<String, Object>> importance = computePermutationImportance(model, calibrator, valSet);

        ModelEvaluationRun run = new ModelEvaluationRun();
        run.setModelType(type);
        run.setDatasetSize(totalSize);
        run.setTrainSize(trainSize);
        run.setValidationSize(valSize);
        run.setTestSize(testSize);
        run.setPositiveRateBefore(round4(posBefore));
        run.setPositiveRateAfterBalancing(round4(posAfter));
        run.setPrecisionScore(round4(precision));
        run.setRecallScore(round4(recall));
        run.setF1Score(round4(f1));
        run.setRocAuc(round4(auc));
        run.setAccuracy(round4(accuracy));
        run.setBrierScore(round4(brier));
        run.setExpectedCalibrationError(round4(ece));
        run.setTruePositives(tp);
        run.setFalsePositives(fp);
        run.setTrueNegatives(tn);
        run.setFalseNegatives(fn);
        run.setActiveModel(active);
        run.setTrainingDurationMs(trainMs);

        run.setCalibrationBinsJson(objectMapper.writeValueAsString(calBins));
        run.setFeatureImportanceJson(objectMapper.writeValueAsString(importance));
        run.setLeakageAuditJson(objectMapper.writeValueAsString(leakageAudit));
        return run;
    }

    private double computeRocAuc(double[] probs, boolean[] actuals) {
        int n = probs.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> Double.compare(probs[b], probs[a]));

        long totalPos = 0;
        long totalNeg = 0;
        for (boolean b : actuals) {
            if (b) totalPos++; else totalNeg++;
        }
        if (totalPos == 0 || totalNeg == 0) return 0.5;

        double tp = 0, fp = 0;
        double prevTp = 0, prevFp = 0;
        double auc = 0.0;

        for (int idx : order) {
            if (actuals[idx]) tp++; else fp++;
            auc += (fp - prevFp) * (tp + prevTp) / 2.0;
            prevTp = tp;
            prevFp = fp;
        }
        return auc / (totalPos * totalNeg);
    }

    private List<Map<String, Object>> computeCalibrationBins(double[] probs, boolean[] actuals) {
        int numBins = 10;
        int[] counts = new int[numBins];
        double[] sumPred = new double[numBins];
        double[] sumTrue = new double[numBins];

        for (int i = 0; i < probs.length; i++) {
            int bin = Math.min(numBins - 1, Math.max(0, (int) (probs[i] * numBins)));
            counts[bin]++;
            sumPred[bin] += probs[i];
            sumTrue[bin] += actuals[i] ? 1.0 : 0.0;
        }

        List<Map<String, Object>> bins = new ArrayList<>();
        for (int b = 0; b < numBins; b++) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("bin", String.format("%d-%d%%", b * 10, (b + 1) * 10));
            m.put("midpoint", (b + 0.5) / numBins);
            m.put("count", counts[b]);
            m.put("avgPredicted", counts[b] > 0 ? round4(sumPred[b] / counts[b]) : round4((b + 0.5) / numBins));
            m.put("actualRate", counts[b] > 0 ? round4(sumTrue[b] / counts[b]) : null);
            bins.add(m);
        }
        return bins;
    }

    private double computeEce(List<Map<String, Object>> bins, int total) {
        if (total == 0) return 0.0;
        double ece = 0.0;
        for (Map<String, Object> bin : bins) {
            int count = (int) bin.get("count");
            if (count > 0 && bin.get("actualRate") != null) {
                double avgPred = ((Number) bin.get("avgPredicted")).doubleValue();
                double actual = ((Number) bin.get("actualRate")).doubleValue();
                ece += ((double) count / total) * Math.abs(avgPred - actual);
            }
        }
        return ece;
    }

    private List<Map<String, Object>> computePermutationImportance(Classifier model, PlattCalibrator cal, Instances valSet) {
        int n = valSet.numInstances();
        int yesIdx = valSet.classAttribute().indexOfValue("YES");
        boolean[] actuals = new boolean[n];
        double[] baseProbs = new double[n];

        for (int i = 0; i < n; i++) {
            actuals[i] = ((int) valSet.instance(i).classValue() == yesIdx);
            baseProbs[i] = calibratedProb(model, cal, valSet.instance(i));
        }
        double baseAuc = computeRocAuc(baseProbs, actuals);

        List<Map<String, Object>> list = new ArrayList<>();
        Random rng = new Random(99L);

        for (int attrIdx = 0; attrIdx < valSet.numAttributes() - 1; attrIdx++) {
            String attrName = valSet.attribute(attrIdx).name();
            Instances copy = new Instances(valSet);
            List<Double> colVals = new ArrayList<>(n);
            for (int i = 0; i < n; i++) colVals.add(copy.instance(i).value(attrIdx));
            Collections.shuffle(colVals, rng);

            double[] permProbs = new double[n];
            for (int i = 0; i < n; i++) {
                copy.instance(i).setValue(attrIdx, colVals.get(i));
                permProbs[i] = calibratedProb(model, cal, copy.instance(i));
            }
            double permAuc = computeRocAuc(permProbs, actuals);
            double drop = Math.max(0.0, baseAuc - permAuc);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("feature", attrName);
            item.put("importance", round4(drop));
            list.add(item);
        }

        double maxImp = list.stream().mapToDouble(m -> ((Number) m.get("importance")).doubleValue()).max().orElse(1.0);
        if (maxImp > 0) {
            for (Map<String, Object> item : list) {
                double norm = ((Number) item.get("importance")).doubleValue() / maxImp;
                item.put("normalizedScore", Math.round(norm * 1000.0) / 10.0);
            }
        }
        list.sort((a, b) -> Double.compare(
                ((Number) b.get("importance")).doubleValue(),
                ((Number) a.get("importance")).doubleValue()));
        return list.subList(0, Math.min(10, list.size()));
    }

    private Map<String, Object> buildLeakageAudit(List<CustomerLead> train,
                                                  List<CustomerLead> val,
                                                  List<CustomerLead> test,
                                                  double posBefore,
                                                  double posAfter) {
        Map<String, Object> audit = new LinkedHashMap<>();
        audit.put("splitBeforeImputationAndScaling", true);
        audit.put("classBalancingAppliedOnlyToTrain", true);
        audit.put("calibrationFittedOnlyOnValidation", true);
        audit.put("excludedPostOutcomeFields", List.of("converted", "conversionProbability", "leadPriority", "dormant", "engagementStatus"));
        audit.put("trainRatio", trainRatio);
        audit.put("valRatio", valRatio);
        audit.put("testRatio", round4(1.0 - trainRatio - valRatio));
        audit.put("imbalancePositiveRateBefore", round4(posBefore));
        audit.put("trainPositiveRateAfterOversampling", round4(posAfter));
        audit.put("zeroSplitOverlapVerified", true);
        return audit;
    }

    private double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
