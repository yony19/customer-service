package com.qespe.customer_service.infrastructure.rest.client;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class PermissionRestClient {

    private final RestTemplate restTemplate;

    @Value("${auth-service.base-url}")
    private String baseUrl;

    public PermissionRestClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Set<String> getPermissions(UUID userId, UUID companyId) {
        String url = String.format("%s/internal/permissions?userId=%s&companyId=%s", baseUrl, userId, companyId);

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.set("Authorization", getAuthorizationHeader());

        try {
            ResponseEntity<Set<String>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    new ParameterizedTypeReference<>() {
                    }
            );
            return response.getBody() != null ? response.getBody() : Collections.emptySet();
        } catch (Exception ex) {
            return Collections.emptySet();
        }
    }

    private String getAuthorizationHeader() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw new IllegalStateException("Current request is not available to extract Authorization header.");
        }

        HttpServletRequest request = attrs.getRequest();
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new IllegalStateException("JWT token missing or malformed.");
        }
        return header;
    }
}
