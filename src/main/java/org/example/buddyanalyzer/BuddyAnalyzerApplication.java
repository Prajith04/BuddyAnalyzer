package org.example.buddyanalyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BuddyAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuddyAnalyzerApplication.class, args);
    }

}
