package com.leadintel.ml;

import com.leadintel.model.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class SyntheticDatasetGenerator {

    private static final String[] FIRST_NAMES = {
        "Aarav", "Sophia", "Liam", "Olivia", "Noah", "Emma", "Ethan", "Ava", "Mason", "Isabella",
        "Lucas", "Mia", "Elijah", "Amelia", "James", "Harper", "Benjamin", "Evelyn", "Alexander", "Charlotte",
        "Daniel", "Priya", "Rohan", "Ananya", "Vikram", "Elena", "Marcus", "Hannah", "Julian", "Nadia",
        "David", "Clara", "Samuel", "Zoe", "Gabriel", "Maya", "Caleb", "Aria", "Nathan", "Leah"
    };

    private static final String[] LAST_NAMES = {
        "Patel", "Reynolds", "Chen", "Martinez", "Williams", "Anderson", "Taylor", "Sharma", "Kim", "OConnor",
        "Singh", "Bennett", "Wright", "Lopez", "Walker", "Mitchell", "Carter", "Gupta", "Brooks", "Foster",
        "Hughes", "Ross", "Morgan", "Reed", "Cook", "Bailey", "Rivera", "Cooper", "Howard", "Ward"
    };

    private static final String[] COMPANY_PREFIXES = {
        "Apex", "Nova", "Vertex", "Stratos", "Quantum", "Cobalt", "Aegis", "Meridian", "Vanguard", "Horizon",
        "Pulse", "Nimbus", "Catalyst", "Summit", "Zenith", "Orbit", "Lumen", "Kinetic", "Vector", "Atlas"
    };

    private static final String[] COMPANY_SUFFIXES = {
        "Systems", "Analytics", "Cloud", "Technologies", "Labs", "Dynamics", "Solutions", "Ventures", "Digital", "Software"
    };

    private static final String[] COMPANY_SIZES = {"STARTUP", "SMB", "MID_MARKET", "ENTERPRISE"};
    private static final String[] REGIONS = {"NORTH_AMERICA", "EUROPE", "APAC", "LATAM", "MEA"};
    private static final String[] SOURCES = {"ORGANIC_SEARCH", "PAID_ADS", "WEBINAR", "REFERRAL", "OUTBOUND", "PARTNER"};

    public List<CustomerLead> generate(int count, long seed) {
        Random rng = new Random(seed);
        List<CustomerLead> leads = new ArrayList<>(count);
        EnquiryCategory[] categories = EnquiryCategory.values();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i <= count; i++) {
            CustomerLead lead = new CustomerLead();
            lead.setLeadCode(String.format("LD-%05d", i));

            String first = FIRST_NAMES[rng.nextInt(FIRST_NAMES.length)];
            String last = LAST_NAMES[rng.nextInt(LAST_NAMES.length)];
            String company = COMPANY_PREFIXES[rng.nextInt(COMPANY_PREFIXES.length)] + " "
                    + COMPANY_SUFFIXES[rng.nextInt(COMPANY_SUFFIXES.length)];

            lead.setFullName(first + " " + last);
            lead.setEmail((first + "." + last + i + "@" + company.toLowerCase().replace(" ", "") + ".com"));
            lead.setPhone(String.format("+1-%03d-555-%04d", 200 + rng.nextInt(700), rng.nextInt(10000)));
            lead.setCompanyName(company);
            lead.setCompanySize(COMPANY_SIZES[rng.nextInt(COMPANY_SIZES.length)]);
            lead.setRegion(REGIONS[rng.nextInt(REGIONS.length)]);
            lead.setLeadSource(SOURCES[rng.nextInt(SOURCES.length)]);
            EnquiryCategory category = categories[rng.nextInt(categories.length)];
            lead.setEnquiryCategory(category);

            // Archetypes:
            // ~22% Strong high-intent leads, ~12% Previously hot but now dormant/disengaged, ~66% typical mixed funnel
            double archetypeRoll = rng.nextDouble();
            boolean isDormantArchetype = archetypeRoll < 0.10;
            boolean isHotArchetype = archetypeRoll >= 0.10 && archetypeRoll < 0.30;

            int callCount;
            double callDuration;
            double responseTime;
            int messagesSent;
            int messagesReplied;
            int followUpCount;
            int unansweredFollowUps;
            int daysSinceFollowUp;
            int daysSinceActivity;
            int webVisits;
            int emailOpens;
            int emailClicks;
            boolean demoAttended;
            double budgetFit;

            if (isHotArchetype) {
                callCount = 2 + rng.nextInt(6);
                callDuration = 380 + rng.nextGaussian() * 140 + callCount * 75;
                responseTime = Math.max(0.25, 0.5 + rng.nextDouble() * 5.0);
                messagesSent = 4 + rng.nextInt(7);
                messagesReplied = Math.max(1, (int) Math.round(messagesSent * (0.60 + rng.nextDouble() * 0.35)));
                followUpCount = 2 + rng.nextInt(4);
                unansweredFollowUps = rng.nextDouble() < 0.8 ? 0 : 1;
                daysSinceActivity = rng.nextInt(6);
                daysSinceFollowUp = Math.min(daysSinceActivity + 1, 5);
                webVisits = 6 + rng.nextInt(15);
                emailOpens = 4 + rng.nextInt(8);
                emailClicks = 2 + rng.nextInt(6);
                demoAttended = rng.nextDouble() < 0.78;
                budgetFit = clamp(0.62 + rng.nextDouble() * 0.36, 0.0, 1.0);
            } else if (isDormantArchetype) {
                // Previously engaged / high-potential leads that stopped responding
                callCount = 2 + rng.nextInt(4);
                callDuration = 320 + rng.nextDouble() * 480;
                responseTime = 1.5 + rng.nextDouble() * 10.0;
                messagesSent = 6 + rng.nextInt(6);
                messagesReplied = 2 + rng.nextInt(3);
                followUpCount = 4 + rng.nextInt(4);
                unansweredFollowUps = 2 + rng.nextInt(4);
                daysSinceActivity = 15 + rng.nextInt(35);
                daysSinceFollowUp = 3 + rng.nextInt(10);
                webVisits = 4 + rng.nextInt(8);
                emailOpens = 3 + rng.nextInt(5);
                emailClicks = 1 + rng.nextInt(3);
                demoAttended = rng.nextDouble() < 0.65;
                budgetFit = clamp(0.55 + rng.nextDouble() * 0.35, 0.0, 1.0);
            } else {
                callCount = rng.nextInt(4);
                callDuration = callCount == 0 ? rng.nextDouble() * 40 : 60 + rng.nextDouble() * 340;
                responseTime = 2.0 + Math.pow(rng.nextDouble(), 1.6) * 68.0;
                messagesSent = 1 + rng.nextInt(8);
                messagesReplied = rng.nextInt(Math.max(1, messagesSent / 2 + 1));
                followUpCount = rng.nextInt(6);
                unansweredFollowUps = Math.min(followUpCount, rng.nextInt(4));
                daysSinceActivity = rng.nextInt(32);
                daysSinceFollowUp = rng.nextInt(15);
                webVisits = rng.nextInt(10);
                emailOpens = rng.nextInt(7);
                emailClicks = rng.nextInt(4);
                demoAttended = rng.nextDouble() < 0.22;
                budgetFit = clamp(0.18 + rng.nextDouble() * 0.70, 0.0, 1.0);
            }

            callDuration = Math.max(0.0, Math.round(callDuration * 10.0) / 10.0);
            responseTime = Math.max(0.1, Math.round(responseTime * 10.0) / 10.0);
            budgetFit = Math.round(budgetFit * 100.0) / 100.0;
            messagesReplied = Math.min(messagesSent, messagesReplied);

            // Compute realistic latent log-odds for conversion ground truth
            double msgRate = messagesSent > 0 ? (double) messagesReplied / messagesSent : 0.0;
            double unansweredRatio = followUpCount > 0 ? (double) unansweredFollowUps / followUpCount : 0.0;

            double catBoost = switch (category) {
                case ENTERPRISE_LICENSE -> 0.55;
                case DEMO_REQUEST -> 0.45;
                case SAAS_UPGRADE -> 0.35;
                case CONSULTATION -> 0.15;
                case PRICING_INQUIRY -> 0.05;
                case SUPPORT_TO_SALES -> -0.15;
            };

            double sizeBoost = "ENTERPRISE".equals(lead.getCompanySize()) ? 0.30
                    : ("MID_MARKET".equals(lead.getCompanySize()) ? 0.18 : 0.0);
            double sourceBoost = ("REFERRAL".equals(lead.getLeadSource()) || "PARTNER".equals(lead.getLeadSource())) ? 0.35 : 0.0;

            double logit = -2.35
                    + 0.0022 * Math.min(callDuration, 1500.0)
                    + 0.18 * Math.min(callCount, 8)
                    - 0.042 * Math.min(responseTime, 72.0)
                    + 1.65 * msgRate
                    + 0.10 * Math.min(followUpCount, 6)
                    - 1.35 * unansweredRatio
                    - 0.085 * Math.min(daysSinceActivity, 45)
                    + 0.07 * Math.min(webVisits, 20)
                    + 0.16 * Math.min(emailClicks, 8)
                    + (demoAttended ? 0.95 : 0.0)
                    + 1.45 * budgetFit
                    + catBoost
                    + sizeBoost
                    + sourceBoost
                    + rng.nextGaussian() * 0.45;

            double trueProb = 1.0 / (1.0 + Math.exp(-logit));
            boolean converted = rng.nextDouble() < trueProb;

            // Inject ~4% realistic missing/dirty fields for DataCleaningService & Safeguard verification
            boolean injectIncomplete = rng.nextDouble() < 0.04;
            lead.setCallCount(injectIncomplete && rng.nextDouble() < 0.5 ? null : callCount);
            lead.setCallDurationSeconds(injectIncomplete && rng.nextDouble() < 0.6 ? null : callDuration);
            lead.setResponseTimeHours(injectIncomplete && rng.nextDouble() < 0.6 ? null : responseTime);
            lead.setMessagesSent(messagesSent);
            lead.setMessagesReplied(injectIncomplete && rng.nextDouble() < 0.4 ? null : messagesReplied);
            lead.setFollowUpCount(followUpCount);
            lead.setUnansweredFollowUps(unansweredFollowUps);
            lead.setDaysSinceLastFollowUp(daysSinceFollowUp);
            lead.setDaysSinceLastActivity(injectIncomplete && rng.nextDouble() < 0.35 ? null : daysSinceActivity);
            lead.setWebsiteVisits(webVisits);
            lead.setEmailOpens(emailOpens);
            lead.setEmailClicks(emailClicks);
            lead.setDemoAttended(demoAttended);
            lead.setBudgetFitScore(injectIncomplete && rng.nextDouble() < 0.7 ? null : budgetFit);

            lead.setConverted(converted);
            lead.setHistoricalRecord(true);
            lead.setPreviouslyHighProbability(isDormantArchetype && !converted);
            if (isDormantArchetype && !converted) {
                lead.setPreviousConversionProbability(0.72 + rng.nextDouble() * 0.18);
                lead.setPreviousPriority(LeadPriority.HIGH);
            }

            lead.setLastActivityAt(now.minusDays(Math.max(0, daysSinceActivity)));
            lead.setCreatedAt(now.minusDays(daysSinceActivity + 5 + rng.nextInt(40)));
            leads.add(lead);
        }

        return leads;
    }

    private double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }
}
