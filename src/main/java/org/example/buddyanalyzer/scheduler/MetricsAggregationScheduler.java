package org.example.buddyanalyzer.scheduler;

import org.example.buddyanalyzer.Service.MetricsAggregatorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MetricsAggregationScheduler {

    private final MetricsAggregatorService metricsAggregatorService;

    public MetricsAggregationScheduler(MetricsAggregatorService metricsAggregatorService) {
        this.metricsAggregatorService = metricsAggregatorService;
    }

    @Scheduled(fixedRate = 5000)
    public void aggregateMetrics() {
        metricsAggregatorService.aggregate();
    }
}

