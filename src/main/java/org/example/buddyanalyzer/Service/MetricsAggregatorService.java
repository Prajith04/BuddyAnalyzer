package org.example.buddyanalyzer.Service;

import org.example.buddyanalyzer.Model.EndpointMetrics;
import org.example.buddyanalyzer.Model.RequestEvent;
import org.example.buddyanalyzer.Repository.RequestEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class MetricsAggregatorService {

    private static final Logger log = LoggerFactory.getLogger(MetricsAggregatorService.class);

    private final RequestEventRepository requestEventRepository;
    private final ConcurrentHashMap<String, EndpointMetrics> metricsMap = new ConcurrentHashMap<>();

    public MetricsAggregatorService(RequestEventRepository requestEventRepository) {
        this.requestEventRepository = requestEventRepository;
    }

    public void aggregate() {
        List<RequestEvent> events = requestEventRepository.findAll();

        Map<String, List<RequestEvent>> grouped = events.stream()
                .collect(Collectors.groupingBy(RequestEvent::getEndpoint));

        ConcurrentHashMap<String, EndpointMetrics> updatedMetrics = new ConcurrentHashMap<>();

        grouped.forEach((endpoint, eventList) -> {
            long requestCount = eventList.size();

            double avgLatency = eventList.stream()
                    .mapToLong(RequestEvent::getLatency)
                    .average()
                    .orElse(0.0);

            long errorCount = eventList.stream()
                    .filter(e -> e.getStatus() >= 400)
                    .count();

            double errorRate = requestCount > 0 ? (double) errorCount / requestCount : 0.0;

            updatedMetrics.put(endpoint, new EndpointMetrics(endpoint, requestCount, avgLatency, errorRate));
        });

        metricsMap.clear();
        metricsMap.putAll(updatedMetrics);

        log.info("Aggregated metrics for {} endpoints", metricsMap.size());
    }

    public List<EndpointMetrics> getMetrics() {
        return new ArrayList<>(metricsMap.values());
    }
}

