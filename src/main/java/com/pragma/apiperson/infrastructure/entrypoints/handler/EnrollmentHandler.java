package com.pragma.apiperson.infrastructure.entrypoints.handler;

import com.pragma.apiperson.domain.api.EnrollmentServicePort;
import com.pragma.apiperson.infrastructure.entrypoints.dto.EnrollmentRequest;
import com.pragma.apiperson.infrastructure.entrypoints.mapper.EnrollMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class EnrollmentHandler {

    private final EnrollMapper enrollMapper;
    private final EnrollmentServicePort enrollmentServicePort;

    public Mono<ServerResponse> enroll(ServerRequest request) {
        return request.bodyToMono(EnrollmentRequest.class)
                .map(enrollMapper::toDomain)
                .flatMap(enrollmentServicePort::enroll)
                .flatMap(enrollment -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(enrollment));
    }
}
