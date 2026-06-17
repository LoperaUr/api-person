package com.pragma.apiperson.domain.spi;

import com.pragma.apiperson.domain.model.Bootcamp;
import reactor.core.publisher.Flux;

import java.util.Set;

public interface BootcampServicePort {
    Flux<Bootcamp> findByIds(Set<Long> ids);
}
