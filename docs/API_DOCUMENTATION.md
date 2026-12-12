# REST API Documentation

Base URL: `http://localhost:8080/api`  
Interactive OpenAPI / Swagger UI: `http://localhost:8080/swagger-ui.html`  
OpenAPI JSON Spec: `http://localhost:8080/api-docs`

---

## 1. Leads & Dynamic Intelligence (`/api/leads`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/leads` | Search, filter (`priority`, `engagementStatus`, `enquiryCategory`, `dormant`, `confidenceLevel`), sort, and paginate leads |
| `GET` | `/api/leads/{id}` | Retrieve full lead profile, AI probability breakdown, top local factor explanations, and safeguard flags |
| `POST` | `/api/leads` | Create a new lead and immediately score it with the active calibrated Weka model |
| `PUT` | `/api/leads/{id}` | Update lead attributes and recalculate conversion probability |
| `DELETE` | `/api/leads/{id}` | Delete a lead |
| `POST` | `/api/leads/{id}/score` | Re-score a specific lead (optional `?modelType=LOGISTIC_REGRESSION\|RANDOM_FOREST`) |
| `POST` | `/api/leads/score-all` | Batch score all leads in the database |
| `GET` | `/api/leads/{id}/activities` | Fetch chronological customer activity & probability shift timeline |
| `POST` | `/api/leads/{id}/activities` | Log a new interaction (`CALL`, `EMAIL_REPLY`, `DEMO`, `FOLLOW_UP`, `NO_RESPONSE_ALERT`) and trigger dynamic re-scoring |
| `POST` | `/api/leads/{id}/simulate-inactivity` | Simulate a previously active/hot lead becoming unresponsive (`?inactiveDays=21&unansweredFollowUps=3`) |

---

## 2. AI Predictions (`/api/predictions`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/predictions/simulate` | What-if conversion prediction returning both Random Forest and Logistic Regression probabilities, uncertainty margin, safeguard audit, and top 6 factor contributions |
| `POST` | `/api/predictions/batch-score` | Re-score entire lead database using active model |

---

## 3. ML Models & Evaluation (`/api/models`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/models/comparison` | Latest holdout evaluation metrics for Random Forest vs Logistic Regression (Precision, Recall, F1, ROC-AUC, Brier, ECE, Confusion Matrix, Calibration Bins, Feature Importance, Leakage Audit) |
| `GET` | `/api/models/history` | List all historical training runs |
| `POST` | `/api/models/train` | Retrain models (`?trees=80&maxDepth=12&rescoreLeads=true`) |

---

## 4. Dormant Customers (`/api/dormant`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/dormant` | Paginated list of dormant, disengaged, and cooling leads |
| `POST` | `/api/dormant/detect` | Scan all leads, flag dormant accounts, and auto-generate reactivation recommendations for previously high-probability leads |

---

## 5. Reactivation Campaigns (`/api/campaigns`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/campaigns` | List reactivation recommendations (optional `?status=RECOMMENDED\|APPROVED\|SENT\|CONVERTED\|DISMISSED`) |
| `GET` | `/api/campaigns/lead/{leadId}` | Get reactivation recommendations for a single lead |
| `POST` | `/api/campaigns/generate/{leadId}` | Generate personalized campaign via LLM API or behavioral fallback |
| `PATCH` | `/api/campaigns/{id}/status` | Update workflow status (`?status=...`) |

---

## 6. Dashboard & Behavioral Analytics (`/api/analytics`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/analytics/dashboard` | Executive KPIs, probability histogram, priority/engagement segmentation, model comparison, top recommendations, and recent timeline events |
| `GET` | `/api/analytics/detailed` | Conversion funnel, enquiry category metrics, lead source metrics, regional breakdown, response-time & call-duration buckets, and inactivity decay |

---

## 7. System Settings (`/api/settings`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/settings` | Retrieve current active model, priority thresholds, dormancy rules, safeguard threshold, and masked LLM settings |
| `PUT` | `/api/settings` | Persist updated thresholds, active model, or LLM API credentials |
