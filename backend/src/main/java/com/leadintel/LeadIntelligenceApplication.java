package com.leadintel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LeadIntelligenceApplication {

    public static void main(String[] args) {
        System.setProperty("weka.packageManager.offline", "true");
        SpringApplication.run(LeadIntelligenceApplication.class, args);
    }
}
