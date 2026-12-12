package com.leadintel.repository;

import com.leadintel.model.ModelEvaluationRun;
import com.leadintel.model.ModelType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModelEvaluationRunRepository extends JpaRepository<ModelEvaluationRun, Long> {
    List<ModelEvaluationRun> findAllByOrderByTrainedAtDesc();
    Optional<ModelEvaluationRun> findTopByModelTypeOrderByTrainedAtDesc(ModelType modelType);
}
