package com.pragma.apiperson.domain.spi;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface BootcampPersonPersistencePort {
    Flux<Long> findBootcampIdsByPersonId(Long personId);
    Mono<Void> saveAll(Long personId, Set<Long> bootcampIds);
}
