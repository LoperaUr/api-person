package com.pragma.apiperson.infrastructure.adapters.webclient;

import com.pragma.apiperson.domain.model.Bootcamp;
import com.pragma.apiperson.domain.spi.BootcampServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class BootcampWebClientAdapter implements BootcampServicePort {

    private final WebClient bootcampWebClient;

    @Override
    public Flux<Bootcamp> findByIds(Set<Long> ids) {
        return bootcampWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/bootcamps/by-ids")
                        .queryParam("ids", ids.toArray())
                        .build())
                .retrieve()
                .bodyToFlux(Bootcamp.class);
    }
}
