package com.pragma.apiperson.application.config;

import com.pragma.apiperson.domain.spi.BootcampPersonPersistencePort;
import com.pragma.apiperson.domain.spi.BootcampServicePort;
import com.pragma.apiperson.domain.spi.PersonPersistencePort;
import com.pragma.apiperson.domain.spi.ReportServicePort;
import com.pragma.apiperson.domain.usecase.EnrollmentUseCase;
import com.pragma.apiperson.domain.usecase.PersonUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class UseCaseConfig {

    private final PersonPersistencePort personPersistencePort;
    private final BootcampServicePort bootcampServicePort;
    private final BootcampPersonPersistencePort bootcampPersonPersistencePort;
    private final ReportServicePort reportServicePort;

    @Bean
    public PersonUseCase personUseCase() {
        return new PersonUseCase(personPersistencePort);
    }

    @Bean
    public EnrollmentUseCase enrollmentUseCase() {
        return new EnrollmentUseCase(personUseCase(), bootcampServicePort, bootcampPersonPersistencePort, reportServicePort);
    }
}
