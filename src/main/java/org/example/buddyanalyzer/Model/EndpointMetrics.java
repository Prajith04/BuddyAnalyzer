package org.example.buddyanalyzer.Model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EndpointMetrics {

    private String endpoint;
    private long requestCount;
    private double avgLatency;
    private double errorRate;
}

