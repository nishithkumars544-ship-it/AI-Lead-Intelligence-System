package com.leadintel.ml;

import weka.classifiers.functions.Logistic;
import weka.classifiers.trees.RandomForest;
import weka.core.Instances;

public class TrainedModelBundle {
    private final Logistic logisticModel;
    private final RandomForest randomForestModel;
    private final PlattCalibrator logisticCalibrator;
    private final PlattCalibrator randomForestCalibrator;
    private final FeaturePipelineStats pipelineStats;
    private final Instances schemaHeader;

    public TrainedModelBundle(Logistic logisticModel,
                              RandomForest randomForestModel,
                              PlattCalibrator logisticCalibrator,
                              PlattCalibrator randomForestCalibrator,
                              FeaturePipelineStats pipelineStats,
                              Instances schemaHeader) {
        this.logisticModel = logisticModel;
        this.randomForestModel = randomForestModel;
        this.logisticCalibrator = logisticCalibrator;
        this.randomForestCalibrator = randomForestCalibrator;
        this.pipelineStats = pipelineStats;
        this.schemaHeader = schemaHeader;
    }

    public Logistic getLogisticModel() { return logisticModel; }
    public RandomForest getRandomForestModel() { return randomForestModel; }
    public PlattCalibrator getLogisticCalibrator() { return logisticCalibrator; }
    public PlattCalibrator getRandomForestCalibrator() { return randomForestCalibrator; }
    public FeaturePipelineStats getPipelineStats() { return pipelineStats; }
    public Instances getSchemaHeader() { return schemaHeader; }
}
