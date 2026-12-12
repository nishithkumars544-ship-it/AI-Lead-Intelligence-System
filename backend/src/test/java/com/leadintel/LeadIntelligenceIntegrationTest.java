package com.leadintel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leadintel.dto.LeadRequestDto;
import com.leadintel.model.EnquiryCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:leadinteltest;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "leadintel.dataset.seed-size=5000"
})
class LeadIntelligenceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testDashboardCreateLeadAndDynamicInactivityRescoring() throws Exception {
        // 1. Verify Dashboard KPIs & Model Comparison
        mockMvc.perform(get("/api/analytics/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalLeads", greaterThanOrEqualTo(5000)))
                .andExpect(jsonPath("$.modelComparison", hasSize(2)));

        // 2. Create a strong high-intent lead
        LeadRequestDto req = new LeadRequestDto();
        req.setFullName("Jordan Vance");
        req.setEmail("jordan.vance@acmetech.io");
        req.setCompanyName("Acme Technologies");
        req.setCompanySize("ENTERPRISE");
        req.setLeadSource("REFERRAL");
        req.setEnquiryCategory(EnquiryCategory.ENTERPRISE_LICENSE);
        req.setCallCount(5);
        req.setCallDurationSeconds(1100.0);
        req.setResponseTimeHours(1.0);
        req.setMessagesSent(8);
        req.setMessagesReplied(7);
        req.setFollowUpCount(3);
        req.setUnansweredFollowUps(0);
        req.setDaysSinceLastActivity(1);
        req.setWebsiteVisits(14);
        req.setEmailOpens(7);
        req.setEmailClicks(4);
        req.setDemoAttended(true);
        req.setBudgetFitScore(0.92);

        MvcResult created = mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.conversionProbability", greaterThan(0.65)))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(created.getResponse().getContentAsString());
        long leadId = createdNode.get("id").asLong();
        double initialProb = createdNode.get("conversionProbability").asDouble();

        // 3. Simulate lead going unresponsive -> Dynamic Intelligence should drop probability & trigger campaign
        MvcResult simResult = mockMvc.perform(post("/api/leads/" + leadId + "/simulate-inactivity")
                        .param("inactiveDays", "25")
                        .param("unansweredFollowUps", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reactivationTriggered", is(true)))
                .andReturn();

        JsonNode simNode = objectMapper.readTree(simResult.getResponse().getContentAsString());
        assertTrue(simNode.get("probabilityAfter").asDouble() < initialProb);
    }
}
