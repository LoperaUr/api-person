package com.pragma.apiperson.infrastructure.adapters.persistence;

import com.pragma.apiperson.domain.spi.BootcampPersonPersistencePort;
import com.pragma.apiperson.infrastructure.adapters.persistence.entity.BootcampPersonEntity;
import com.pragma.apiperson.infrastructure.adapters.persistence.repository.BootcampPersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class BootcampPersonPersistenceAdapter implements BootcampPersonPersistencePort {

    private final BootcampPersonRepository bootcampPersonRepository;

    @Override
    public Flux<Long> findBootcampIdsByPersonId(Long personId) {
        return bootcampPersonRepository.findByPersonId(personId)
                .map(BootcampPersonEntity::getBootcampId);
    }

    @Override
    public Mono<Void> saveAll(Long personId, Set<Long> bootcampIds) {
        return Flux.fromIterable(bootcampIds)
                .map(bootcampId -> new BootcampPersonEntity(null, bootcampId, personId))
                .flatMap(bootcampPersonRepository::save)
                .then();
    }
}
