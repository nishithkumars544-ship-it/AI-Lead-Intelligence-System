# AI-Based Lead Scoring, Conversion Prediction & Reactivation System

A full-stack enterprise Java + React SaaS platform for predictive lead scoring, dynamic engagement monitoring, and AI-personalized customer reactivation using **Java 17**, **Spring Boot 3**, **Weka Machine Learning**, **MySQL / H2**, and **React + Vite + Recharts**.

---

## Key Capabilities

1. **Synthetic Customer Interaction Dataset (5,500+ Records)**
   - Generates 5,500 realistic multi-channel B2B lead records with call duration, response latency, message engagement, enquiry categories, follow-up cadence, digital touchpoints, and ~4% realistic missing/incomplete records.
2. **Leak-Free Data Cleaning, Feature Engineering & Imbalance Handling**
   - Stratified **70% Train / 15% Validation / 15% Holdout Test** split performed *before* fitting imputation medians, 99th-percentile outlier caps, or scaling statistics.
   - Minority-class jittered oversampling applied **strictly to the training split**.
   - Excludes all post-outcome columns (`converted`, `leadPriority`, `dormant`, `engagementStatus`).
3. **Dual Weka ML Models + Platt Probability Calibration**
   - Trains and compares **Random Forest** (`weka.classifiers.trees.RandomForest`) and **Logistic Regression** (`weka.classifiers.functions.Logistic`).
   - Fits **Platt Scaling** on the held-out validation split so predicted probabilities are well-calibrated even after class balancing.
   - Evaluates Precision, Recall, F1-Score, ROC-AUC, Accuracy, Confusion Matrix, Brier Score, Expected Calibration Error (ECE), and 10-bin Reliability Curves.
4. **Dynamic Lead Intelligence Engine**
   - Monitors customer interactions and inactivity gaps in real time.
   - When a previously high-probability lead stops responding, automatically updates engagement status (`COOLING` / `DISENGAGED` / `DORMANT`), recalculates conversion probability, reconsiders lead priority, logs a transition on the Customer Activity Timeline, and triggers a personalized Reactivation Campaign.
5. **Fairness & Incomplete-Data Safeguards**
   - Calculates behavioral `dataCompletenessScore` and flags sparse/cold-start leads (`LOW_DATA_WARNING`, `INCOMPLETE_HISTORY_GUARD`, `NO_DIRECT_INTERACTION_YET`), dampening extreme scores toward the prior baseline and reporting uncertainty margins.
6. **LLM API Reactivation + Deterministic Behavioral Fallback**
   - Integrates with any OpenAI-compatible Chat Completions endpoint when configured in Settings or `OPENAI_API_KEY`, and seamlessly falls back to an intelligent multi-template behavioral personalization engine when no API key is configured.

---

## Project Structure

```text
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/leadintel/
│       │   ├── config/          # CORS & web config
│       │   ├── controller/      # 7 REST controllers (/api/leads, /predictions, /models, /dormant, /campaigns, /analytics, /settings)
│       │   ├── dto/             # Request/Response DTOs with Bean Validation
│       │   ├── exception/       # GlobalExceptionHandler & ResourceNotFoundException
│       │   ├── ml/              # SyntheticDatasetGenerator, FeatureEngineeringService, PlattCalibrator, WekaModelService
│       │   ├── model/           # JPA Entities & Enums
│       │   ├── repository/      # Spring Data JPA Repositories + Specifications
│       │   └── service/         # LeadService, DynamicIntelligenceService, ReactivationAiService, AnalyticsService, etc.
│       └── test/java/com/leadintel/
│           ├── WekaMlPipelineTest.java
│           └── LeadIntelligenceIntegrationTest.java
├── frontend/
│   ├── package.json
│   ├── vite.config.js           # Proxies /api -> http://localhost:8080
│   └── src/
│       ├── api/client.js
│       ├── components/          # Layout, UiPrimitives, LeadFormModal
│       └── pages/               # All 9 required enterprise SaaS pages
└── docs/
    ├── API_DOCUMENTATION.md
    └── MODEL_EVALUATION_REPORT.md
```

---

## Prerequisites

- **Java 17+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- **Node.js 18+** & **npm** (`node -v`, `npm -v`)
- *(Optional)* **MySQL 8+** (H2 file-backed database in MySQL compatibility mode is enabled by default for zero-setup local runs)

---

## Running Locally (Zero-Setup H2 Mode)

### 1. Start the Backend (Spring Boot + Weka ML)

```powershell
cd backend
mvn spring-boot:run
```

On first startup, the backend automatically:
1. Seeds **5,500** synthetic customer interaction leads into `./data/leadintel`.
2. Trains **Random Forest** and **Logistic Regression** on a leak-free 70/15/15 split.
3. Calibrates probabilities via Platt Scaling and evaluates all metrics.
4. Scores all 5,500 leads and populates initial timelines & reactivation campaigns.

Backend runs at: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`  
H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/leadintel`)

### 2. Start the Frontend (React + Vite)

Open a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Frontend runs at: `http://localhost:5173`

---

## Running with MySQL (Optional Production Profile)

1. Create a MySQL database:
   ```sql
   CREATE DATABASE lead_intelligence;
   ```
2. Run the backend with the `mysql` profile:
   ```powershell
   cd backend
   mvn spring-boot:run "-Dspring-boot.run.profiles=mysql" "-DMYSQL_USER=root" "-DMYSQL_PASSWORD=yourpassword"
   ```

---

## Running Backend Tests

```powershell
cd backend
mvn test
```

---

## Enabling External LLM API (Optional)

By default, reactivation copy uses the built-in behavioral NLP engine (`RULE_ENGINE_FALLBACK`). To enable an external OpenAI-compatible LLM:
- Navigate to **Settings** in the UI (`http://localhost:5173/settings`), enable **External LLM API**, and enter your endpoint, model name, and API key — OR set `OPENAI_API_KEY` in your environment.
