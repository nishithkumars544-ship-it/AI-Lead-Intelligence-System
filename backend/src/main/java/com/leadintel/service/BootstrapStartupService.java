package com.leadintel.service;

import com.leadintel.ml.SyntheticDatasetGenerator;
import com.leadintel.ml.WekaModelService;
import com.leadintel.model.*;
import com.leadintel.repository.CustomerLeadRepository;
import com.leadintel.repository.LeadActivityRepository;
import com.leadintel.repository.ModelEvaluationRunRepository;
import com.leadintel.repository.ReactivationRecommendationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
public class BootstrapStartupService implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapStartupService.class);

    private final CustomerLeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final ReactivationRecommendationRepository reactivationRepository;
    private final ModelEvaluationRunRepository evaluationRunRepository;
    private final SyntheticDatasetGenerator datasetGenerator;
    private final WekaModelService wekaModelService;
    private final ModelManagementService modelManagementService;
    private final ReactivationAiService reactivationAiService;
    private final SettingsService settingsService;

    @Value("${leadintel.dataset.seed-size:5500}")
    private int seedSize;

    public BootstrapStartupService(CustomerLeadRepository leadRepository,
                                   LeadActivityRepository activityRepository,
                                   ReactivationRecommendationRepository reactivationRepository,
                                   ModelEvaluationRunRepository evaluationRunRepository,
                                   SyntheticDatasetGenerator datasetGenerator,
                                   WekaModelService wekaModelService,
                                   ModelManagementService modelManagementService,
                                   ReactivationAiService reactivationAiService,
                                   SettingsService settingsService) {
        this.leadRepository = leadRepository;
        this.activityRepository = activityRepository;
        this.reactivationRepository = reactivationRepository;
        this.evaluationRunRepository = evaluationRunRepository;
        this.datasetGenerator = datasetGenerator;
        this.wekaModelService = wekaModelService;
        this.modelManagementService = modelManagementService;
        this.reactivationAiService = reactivationAiService;
        this.settingsService = settingsService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        settingsService.getSettingsEntity();

        long existingCount = leadRepository.count();
        if (existingCount == 0) {
            log.info("Database empty. Generating {} synthetic customer interaction records...", seedSize);
            List<CustomerLead> generated = datasetGenerator.generate(Math.max(5000, seedSize), 42L);
            for (int i = 0; i < generated.size(); i += 500) {
                int end = Math.min(generated.size(), i + 500);
                leadRepository.saveAll(generated.subList(i, end));
            }
            log.info("Seeded {} synthetic leads. Training Logistic Regression & Random Forest models...", generated.size());
            modelManagementService.retrainAndEvaluate(80, 12, true);
            seedSampleTimelinesAndCampaigns();
            log.info("AI Lead Intelligence System initialization complete.");
        } else {
            log.info("Found {} existing leads in database. Ensuring Weka models are loaded in memory...", existingCount);
            if (!wekaModelService.isTrained()) {
                List<CustomerLead> historical = leadRepository.findByHistoricalRecordTrue();
                if (historical.size() < 60) historical = leadRepository.findAll();
                if (evaluationRunRepository.count() == 0) {
                    modelManagementService.retrainAndEvaluate(80, 12, true);
                } else {
                    wekaModelService.trainAndEvaluate(historical, settingsService.getSettingsEntity().getActiveModel(), 80, 12);
                }
            }
        }
    }

    @Transactional
    protected void seedSampleTimelinesAndCampaigns() {
        List<CustomerLead> leads = leadRepository.findAll();
        List<CustomerLead> dormantHotLeads = leads.stream()
                .filter(l -> Boolean.TRUE.equals(l.getPreviouslyHighProbability()) && Boolean.TRUE.equals(l.getDormant()))
                .limit(18)
                .toList();

        List<LeadActivity> activities = new ArrayList<>();
        for (CustomerLead lead : dormantHotLeads) {
            LeadActivity a1 = new LeadActivity();
            a1.setLead(lead);
            a1.setActivityType("CALL");
            a1.setTitle("Initial Discovery & Technical Qualification Call");
            a1.setDescription("Strong interest expressed; budget and deployment scope discussed.");
            a1.setDurationSeconds(lead.getCallDurationSeconds());
            a1.setProbabilityBefore(0.48);
            a1.setProbabilityAfter(lead.getPreviousConversionProbability() != null ? lead.getPreviousConversionProbability() : 0.78);
            a1.setPriorityBefore(LeadPriority.MEDIUM);
            a1.setPriorityAfter(LeadPriority.HIGH);
            activities.add(a1);

            LeadActivity a2 = new LeadActivity();
            a2.setLead(lead);
            a2.setActivityType("NO_RESPONSE_ALERT");
            a2.setTitle("Engagement Drop Detected (" + lead.getDaysSinceLastActivity() + "d inactivity)");
            a2.setDescription("Previously high-probability lead stopped responding to follow-ups. Probability & priority downgraded.");
            a2.setProbabilityBefore(lead.getPreviousConversionProbability() != null ? lead.getPreviousConversionProbability() : 0.78);
            a2.setProbabilityAfter(lead.getConversionProbability());
            a2.setPriorityBefore(LeadPriority.HIGH);
            a2.setPriorityAfter(lead.getLeadPriority());
            activities.add(a2);

            reactivationAiService.generateAndSave(lead);
        }

        // Also seed a few active high-priority lead activities
        leads.stream()
                .filter(l -> l.getLeadPriority() == LeadPriority.HIGH && !Boolean.TRUE.equals(l.getDormant()))
                .limit(6)
                .forEach(lead -> {
                    LeadActivity a = new LeadActivity();
                    a.setLead(lead);
                    a.setActivityType("DEMO");
                    a.setTitle("Live Product Demo Completed");
                    a.setDescription("Key stakeholders attended live walkthrough; follow-up proposal requested.");
                    a.setProbabilityBefore(0.54);
                    a.setProbabilityAfter(lead.getConversionProbability());
                    a.setPriorityBefore(LeadPriority.MEDIUM);
                    a.setPriorityAfter(lead.getLeadPriority());
                    activities.add(a);
                });

        activityRepository.saveAll(activities);
        log.info("Seeded {} timeline activities and {} reactivation recommendations.",
                activities.size(), reactivationRepository.count());
    }
}
