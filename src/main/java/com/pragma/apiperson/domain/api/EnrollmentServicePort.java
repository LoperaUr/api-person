package com.pragma.apiperson.domain.api;

import com.pragma.apiperson.domain.model.Enrollment;
import reactor.core.publisher.Mono;

public interface EnrollmentServicePort {
    Mono<Enrollment> enroll(Enrollment enrollment);
}
