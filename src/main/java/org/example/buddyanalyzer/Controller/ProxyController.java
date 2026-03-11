package org.example.buddyanalyzer.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.buddyanalyzer.Service.ProxyService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/proxy")
public class ProxyController {

    private final ProxyService proxyService;

    public ProxyController(ProxyService proxyService) {
        this.proxyService = proxyService;
    }

    @GetMapping("/**")
    public ResponseEntity<String> handleGet(HttpServletRequest request) {
        String path = extractPath(request);
        String queryString = request.getQueryString();
        return proxyService.forward(path, HttpMethod.GET, null, new HttpHeaders(), queryString);
    }

    @PostMapping("/**")
    public ResponseEntity<String> handlePost(HttpServletRequest request) throws IOException {
        String path = extractPath(request);
        String queryString = request.getQueryString();
        String body = null;
        if (request.getContentLength() > 0) {
            body = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }

        HttpHeaders headers = new HttpHeaders();
        if (request.getContentType() != null) {
            headers.set(HttpHeaders.CONTENT_TYPE, request.getContentType());
        }
        return proxyService.forward(path, HttpMethod.POST, body, headers, queryString);
    }

    private String extractPath(HttpServletRequest request) {
        String fullPath = request.getRequestURI();
        return fullPath.substring("/proxy/".length());
    }
}

