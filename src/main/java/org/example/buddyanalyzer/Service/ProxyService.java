package org.example.buddyanalyzer.Service;

import org.example.buddyanalyzer.Model.RequestEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.LocalDateTime;

@Service
public class ProxyService {

    private static final Logger log = LoggerFactory.getLogger(ProxyService.class);

    private final RestTemplate restTemplate;
    private final EventProducerService eventProducerService;

    @Value("${target.base-url}")
    private String targetBaseUrl;

    public ProxyService(RestTemplate restTemplate, EventProducerService eventProducerService) {
        this.restTemplate = restTemplate;
        this.eventProducerService = eventProducerService;
    }

    public ResponseEntity<String> forward(String path, HttpMethod method, String body, HttpHeaders incomingHeaders, String queryString) {
        String targetUrl = targetBaseUrl + "/" + path;
        if (queryString != null && !queryString.isEmpty()) {
            targetUrl += "?" + queryString;
        }

        HttpHeaders headers = new HttpHeaders();
        if (incomingHeaders.getContentType() != null) {
            headers.setContentType(incomingHeaders.getContentType());
        }
        if (!incomingHeaders.getAccept().isEmpty()) {
            headers.setAccept(incomingHeaders.getAccept());
        }

        // For POST/PUT/PATCH with no body, use empty string instead of null
        // JdkClientHttpRequestFactory requires a non-null body for write methods
        if (body == null && (method == HttpMethod.POST || method == HttpMethod.PUT || method == HttpMethod.PATCH)) {
            body = "";
        }

        HttpEntity<String> requestEntity = new HttpEntity<>(body, headers);

        long startTime = System.currentTimeMillis();
        ResponseEntity<String> response;
        int statusCode;

        try {
            // Use URI to prevent RestTemplate from double-encoding query params (%40 → %2540)
            URI targetUri = URI.create(targetUrl);
            response = restTemplate.exchange(targetUri, method, requestEntity, String.class);
            statusCode = response.getStatusCode().value();
        } catch (HttpStatusCodeException ex) {
            statusCode = ex.getStatusCode().value();
            response = ResponseEntity.status(ex.getStatusCode())
                    .headers(ex.getResponseHeaders())
                    .body(ex.getResponseBodyAsString());
        } catch (Exception ex) {
            log.error("Error forwarding request to {}: {}", targetUrl, ex.getMessage());
            statusCode = 502;
            response = ResponseEntity.status(502).body("Bad Gateway: " + ex.getMessage());
        }

        long endTime = System.currentTimeMillis();
        long latency = endTime - startTime;

        // Build event and push to queue asynchronously (non-blocking)
        RequestEvent event = new RequestEvent();
        event.setEndpoint("/" + path);
        event.setMethod(method.name());
        event.setStatus(statusCode);
        event.setLatency(latency);
        event.setTimestamp(LocalDateTime.now());

        eventProducerService.produce(event);

        log.info("Proxied {} /{} → {} ({}ms)", method, path, statusCode, latency);

        return response;
    }
}

