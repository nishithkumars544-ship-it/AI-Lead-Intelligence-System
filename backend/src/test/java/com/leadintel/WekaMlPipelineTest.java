package com.leadintel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leadintel.dto.PredictionRequestDto;
import com.leadintel.dto.PredictionResultDto;
import com.leadintel.ml.FeatureEngineeringService;
import com.leadintel.ml.SyntheticDatasetGenerator;
import com.leadintel.ml.WekaModelService;
import com.leadintel.model.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WekaMlPipelineTest {

    @Test
    void testSyntheticDatasetTrainingCalibrationAndSafeguards() throws Exception {
        SyntheticDatasetGenerator generator = new SyntheticDatasetGenerator();
        List<CustomerLead> leads = generator.generate(5500, 42L);
        assertEquals(5500, leads.size());

        FeatureEngineeringService feService = new FeatureEngineeringService();
        WekaModelService modelService = new WekaModelService(feService, new ObjectMapper());
        List<ModelEvaluationRun> runs = modelService.trainAndEvaluate(leads, ModelType.RANDOM_FOREST, 50, 10);

        assertEquals(2, runs.size());
        for (ModelEvaluationRun run : runs) {
            assertTrue(run.getRocAuc() > 0.72, "ROC-AUC should exceed 0.72 for " + run.getModelType());
            assertTrue(run.getF1Score() > 0.45, "F1 should be meaningful for " + run.getModelType());
            assertTrue(run.getBrierScore() < 0.25, "Calibrated Brier score should be < 0.25");
            assertTrue(run.getPositiveRateAfterBalancing() > run.getPositiveRateBefore());
        }

        // Test sparse / incomplete lead fairness safeguard
        PredictionRequestDto sparseReq = new PredictionRequestDto();
        sparseReq.setEnquiryCategory(EnquiryCategory.PRICING_INQUIRY);
        sparseReq.setCallCount(0);
        sparseReq.setMessagesSent(0);
        sparseReq.setCallDurationSeconds(null);
        sparseReq.setResponseTimeHours(null);
        sparseReq.setBudgetFitScore(null);

        SystemSettings settings = new SystemSettings();
        PredictionResultDto sparseRes = modelService.predictFromRequest(sparseReq, settings);
        assertEquals("LOW_DATA_WARNING", sparseRes.getConfidenceLevel());
        assertTrue(sparseRes.getSafeguardFlags().contains("INCOMPLETE_HISTORY_GUARD"));
        assertFalse(sparseRes.getTopFactors().isEmpty());
    }
}
