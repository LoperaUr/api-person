package com.pragma.apiperson.infrastructure.adapters.webclient;

import com.pragma.apiperson.domain.spi.ReportServicePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Component
public class ReportWebClientAdapter implements ReportServicePort {

    private final WebClient webClient;

    public ReportWebClientAdapter(@Value("${report.service.base-url}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public void publishPersonEnrolled(Long bootcampId, String personName, String personEmail) {
        webClient.patch()
                .uri("/api/reports/{bootcampId}/enroll", bootcampId)
                .bodyValue(Map.of("personName", personName, "personEmail", personEmail))
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(e -> log.error("Failed to publish enrollment for bootcamp {}: {}", bootcampId, e.getMessage()))
                .subscribe();
    }
}
