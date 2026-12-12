package com.leadintel.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leadintel.dto.ModelEvaluationResponseDto;
import com.leadintel.ml.WekaModelService;
import com.leadintel.model.CustomerLead;
import com.leadintel.model.ModelEvaluationRun;
import com.leadintel.model.ModelType;
import com.leadintel.model.SystemSettings;
import com.leadintel.repository.CustomerLeadRepository;
import com.leadintel.repository.ModelEvaluationRunRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ModelManagementService {

    private final WekaModelService wekaModelService;
    private final CustomerLeadRepository leadRepository;
    private final ModelEvaluationRunRepository evaluationRunRepository;
    private final SettingsService settingsService;
    private final LeadService leadService;
    private final ObjectMapper objectMapper;

    public ModelManagementService(WekaModelService wekaModelService,
                                  CustomerLeadRepository leadRepository,
                                  ModelEvaluationRunRepository evaluationRunRepository,
                                  SettingsService settingsService,
                                  LeadService leadService,
                                  ObjectMapper objectMapper) {
        this.wekaModelService = wekaModelService;
        this.leadRepository = leadRepository;
        this.evaluationRunRepository = evaluationRunRepository;
        this.settingsService = settingsService;
        this.leadService = leadService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<ModelEvaluationResponseDto> retrainAndEvaluate(int forestTrees, int forestMaxDepth, boolean rescoreLeads) throws Exception {
        SystemSettings settings = settingsService.getSettingsEntity();
        List<CustomerLead> historical = leadRepository.findByHistoricalRecordTrue();
        if (historical.size() < 60) {
            historical = leadRepository.findAll();
        }

        List<ModelEvaluationRun> runs = wekaModelService.trainAndEvaluate(
                historical, settings.getActiveModel(), forestTrees, forestMaxDepth);

        // Mark older runs inactive
        List<ModelEvaluationRun> previous = evaluationRunRepository.findAll();
        for (ModelEvaluationRun prev : previous) {
            prev.setActiveModel(false);
        }
        evaluationRunRepository.saveAll(previous);

        List<ModelEvaluationRun> saved = evaluationRunRepository.saveAll(runs);
        if (rescoreLeads) {
            leadService.scoreAllLeads();
        }
        return saved.stream().map(this::toDto).toList();
    }

    public List<ModelEvaluationResponseDto> getLatestComparison() {
        List<ModelEvaluationResponseDto> result = new ArrayList<>();
        evaluationRunRepository.findTopByModelTypeOrderByTrainedAtDesc(ModelType.RANDOM_FOREST)
                .map(this::toDto).ifPresent(result::add);
        evaluationRunRepository.findTopByModelTypeOrderByTrainedAtDesc(ModelType.LOGISTIC_REGRESSION)
                .map(this::toDto).ifPresent(result::add);
        return result;
    }

    public List<ModelEvaluationResponseDto> getEvaluationHistory() {
        return evaluationRunRepository.findAllByOrderByTrainedAtDesc().stream().map(this::toDto).toList();
    }

    public ModelEvaluationResponseDto toDto(ModelEvaluationRun run) {
        ModelEvaluationResponseDto dto = new ModelEvaluationResponseDto();
        dto.setId(run.getId());
        dto.setModelType(run.getModelType());
        dto.setDatasetSize(run.getDatasetSize());
        dto.setTrainSize(run.getTrainSize());
        dto.setValidationSize(run.getValidationSize());
        dto.setTestSize(run.getTestSize());
        dto.setPositiveRateBefore(run.getPositiveRateBefore());
        dto.setPositiveRateAfterBalancing(run.getPositiveRateAfterBalancing());
        dto.setPrecisionScore(run.getPrecisionScore());
        dto.setRecallScore(run.getRecallScore());
        dto.setF1Score(run.getF1Score());
        dto.setRocAuc(run.getRocAuc());
        dto.setAccuracy(run.getAccuracy());
        dto.setBrierScore(run.getBrierScore());
        dto.setExpectedCalibrationError(run.getExpectedCalibrationError());
        dto.setTruePositives(run.getTruePositives());
        dto.setFalsePositives(run.getFalsePositives());
        dto.setTrueNegatives(run.getTrueNegatives());
        dto.setFalseNegatives(run.getFalseNegatives());
        dto.setActiveModel(run.getActiveModel());
        dto.setTrainingDurationMs(run.getTrainingDurationMs());
        dto.setTrainedAt(run.getTrainedAt());
        dto.setCalibrationBins(parseList(run.getCalibrationBinsJson()));
        dto.setFeatureImportance(parseList(run.getFeatureImportanceJson()));
        dto.setLeakageAudit(parseMap(run.getLeakageAuditJson()));
        return dto;
    }

    private List<Map<String, Object>> parseList(String json) {
        if (json == null || json.isBlank()) return List.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    private Map<String, Object> parseMap(String json) {
        if (json == null || json.isBlank()) return Map.of();
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }
}
