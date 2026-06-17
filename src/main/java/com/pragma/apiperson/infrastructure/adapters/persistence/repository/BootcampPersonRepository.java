package com.pragma.apiperson.infrastructure.adapters.persistence.repository;

import com.pragma.apiperson.infrastructure.adapters.persistence.entity.BootcampPersonEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

public interface BootcampPersonRepository extends R2dbcRepository<BootcampPersonEntity, Long> {
    Flux<BootcampPersonEntity> findByPersonId(Long personId);
}
