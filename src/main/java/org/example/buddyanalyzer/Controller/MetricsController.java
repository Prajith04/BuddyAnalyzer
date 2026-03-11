package org.example.buddyanalyzer.Controller;

import org.example.buddyanalyzer.Model.EndpointMetrics;
import org.example.buddyanalyzer.Service.MetricsAggregatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MetricsController {

    private final MetricsAggregatorService metricsAggregatorService;

    public MetricsController(MetricsAggregatorService metricsAggregatorService) {
        this.metricsAggregatorService = metricsAggregatorService;
    }

    @GetMapping("/metrics")
    public ResponseEntity<List<EndpointMetrics>> getMetrics() {
        return ResponseEntity.ok(metricsAggregatorService.getMetrics());
    }
}

