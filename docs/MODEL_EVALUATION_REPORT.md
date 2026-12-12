# ML Model Methodology & Evaluation Report

## 1. Pipeline Architecture (Weka 3.8.6 + Pure Java Calibration)

The machine learning pipeline in `com.leadintel.ml.WekaModelService` is designed for **zero data leakage**, **class-imbalance resilience**, **calibrated probabilities**, and **local + global explainability**:

1. **Stratified 3-Way Split (Before Any Fitting)**
   - **70% Training** (~3,850 records)
   - **15% Validation / Calibration** (~825 records)
   - **15% Holdout Test** (~825 records, untouched until final metric evaluation)
2. **Leak-Free Cleaning & Feature Engineering**
   - Imputation medians, 99th-percentile winsorization bounds, and feature means/standard deviations are fitted **strictly on the Training split** via `FeaturePipelineStats`.
   - Engineered features include: `avgCallDurationSeconds`, `responseSpeedScore`, `messageEngagementRate`, `unansweredFollowUpRatio`, `digitalTouchScore`, `engagementMomentum` (combining engagement signals with exponential recency decay), plus `enquiryCategory`, `companySize`, `leadSource`, `demoAttended`, and `budgetFitScore`.
   - Post-outcome columns (`converted`, `conversionProbability`, `leadPriority`, `dormant`, `engagementStatus`) are strictly excluded from feature vectors.
3. **Class Imbalance Handling**
   - Synthetic lead conversion exhibits natural ~22–28% positive class imbalance.
   - Controlled minority-class oversampling with mild Gaussian numeric jitter is applied **only to the Training split**, raising positive class representation to ~46% so neither Logistic Regression nor Random Forest collapses toward the majority class.
4. **Probability Calibration (Platt Scaling)**
   - Because training-set oversampling shifts raw log-odds, a `PlattCalibrator` ($\sigma(a \cdot \text{logit}(p_{\text{raw}}) + b)$) is fitted on the **unbalanced Validation split** (true conversion prior) for each model.
   - Calibration quality is continuously audited via **Brier Score**, **Expected Calibration Error (ECE)**, and a **10-bin Reliability Diagram** visible on the **Model Performance** dashboard page.
5. **Explainability & Fairness Safeguards**
   - **Global Importance**: Permutation ROC-AUC drop measured on the Validation split.
   - **Local Per-Lead Factors**: Perturbation sensitivity $\Delta P = P(x) - P(x_i \leftarrow \mu_{\text{train}, i})$ surfaces the top 6 drivers for every lead and every what-if simulation.
   - **Incomplete-Data Safeguard**: When fewer than 55% of core behavioral signals are recorded (or zero direct interactions exist), extreme probabilities are dampened toward the training prior, uncertainty margins widen, and `LOW_DATA_WARNING` is flagged.

---

## 2. Viewing Live Evaluation Metrics

Live evaluation metrics computed on your running dataset are persisted in `model_evaluation_runs` and displayed interactively on:
- **UI**: `http://localhost:5173/models` (Model Performance page)
- **API**: `GET http://localhost:8080/api/models/comparison`
