package com.leadintel.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "model_evaluation_runs")
public class ModelEvaluationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ModelType modelType;

    private Integer datasetSize;
    private Integer trainSize;
    private Integer validationSize;
    private Integer testSize;

    private Double positiveRateBefore;
    private Double positiveRateAfterBalancing;

    private Double precisionScore;
    private Double recallScore;
    private Double f1Score;
    private Double rocAuc;
    private Double accuracy;
    private Double brierScore;
    private Double expectedCalibrationError;

    private Integer truePositives;
    private Integer falsePositives;
    private Integer trueNegatives;
    private Integer falseNegatives;

    @Column(length = 4000)
    private String calibrationBinsJson;

    @Column(length = 4000)
    private String featureImportanceJson;

    @Column(length = 4000)
    private String leakageAuditJson;

    private Boolean activeModel = false;
    private Long trainingDurationMs;
    private LocalDateTime trainedAt;

    @PrePersist
    protected void onCreate() {
        if (trainedAt == null) trainedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ModelType getModelType() { return modelType; }
    public void setModelType(ModelType modelType) { this.modelType = modelType; }

    public Integer getDatasetSize() { return datasetSize; }
    public void setDatasetSize(Integer datasetSize) { this.datasetSize = datasetSize; }

    public Integer getTrainSize() { return trainSize; }
    public void setTrainSize(Integer trainSize) { this.trainSize = trainSize; }

    public Integer getValidationSize() { return validationSize; }
    public void setValidationSize(Integer validationSize) { this.validationSize = validationSize; }

    public Integer getTestSize() { return testSize; }
    public void setTestSize(Integer testSize) { this.testSize = testSize; }

    public Double getPositiveRateBefore() { return positiveRateBefore; }
    public void setPositiveRateBefore(Double positiveRateBefore) { this.positiveRateBefore = positiveRateBefore; }

    public Double getPositiveRateAfterBalancing() { return positiveRateAfterBalancing; }
    public void setPositiveRateAfterBalancing(Double positiveRateAfterBalancing) { this.positiveRateAfterBalancing = positiveRateAfterBalancing; }

    public Double getPrecisionScore() { return precisionScore; }
    public void setPrecisionScore(Double precisionScore) { this.precisionScore = precisionScore; }

    public Double getRecallScore() { return recallScore; }
    public void setRecallScore(Double recallScore) { this.recallScore = recallScore; }

    public Double getF1Score() { return f1Score; }
    public void setF1Score(Double f1Score) { this.f1Score = f1Score; }

    public Double getRocAuc() { return rocAuc; }
    public void setRocAuc(Double rocAuc) { this.rocAuc = rocAuc; }

    public Double getAccuracy() { return accuracy; }
    public void setAccuracy(Double accuracy) { this.accuracy = accuracy; }

    public Double getBrierScore() { return brierScore; }
    public void setBrierScore(Double brierScore) { this.brierScore = brierScore; }

    public Double getExpectedCalibrationError() { return expectedCalibrationError; }
    public void setExpectedCalibrationError(Double expectedCalibrationError) { this.expectedCalibrationError = expectedCalibrationError; }

    public Integer getTruePositives() { return truePositives; }
    public void setTruePositives(Integer truePositives) { this.truePositives = truePositives; }

    public Integer getFalsePositives() { return falsePositives; }
    public void setFalsePositives(Integer falsePositives) { this.falsePositives = falsePositives; }

    public Integer getTrueNegatives() { return trueNegatives; }
    public void setTrueNegatives(Integer trueNegatives) { this.trueNegatives = trueNegatives; }

    public Integer getFalseNegatives() { return falseNegatives; }
    public void setFalseNegatives(Integer falseNegatives) { this.falseNegatives = falseNegatives; }

    public String getCalibrationBinsJson() { return calibrationBinsJson; }
    public void setCalibrationBinsJson(String calibrationBinsJson) { this.calibrationBinsJson = calibrationBinsJson; }

    public String getFeatureImportanceJson() { return featureImportanceJson; }
    public void setFeatureImportanceJson(String featureImportanceJson) { this.featureImportanceJson = featureImportanceJson; }

    public String getLeakageAuditJson() { return leakageAuditJson; }
    public void setLeakageAuditJson(String leakageAuditJson) { this.leakageAuditJson = leakageAuditJson; }

    public Boolean getActiveModel() { return activeModel; }
    public void setActiveModel(Boolean activeModel) { this.activeModel = activeModel; }

    public Long getTrainingDurationMs() { return trainingDurationMs; }
    public void setTrainingDurationMs(Long trainingDurationMs) { this.trainingDurationMs = trainingDurationMs; }

    public LocalDateTime getTrainedAt() { return trainedAt; }
    public void setTrainedAt(LocalDateTime trainedAt) { this.trainedAt = trainedAt; }
}
