package com.pragma.apiperson.infrastructure.entrypoints.mapper;

import com.pragma.apiperson.domain.model.Enrollment;
import com.pragma.apiperson.infrastructure.entrypoints.dto.EnrollmentRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.springframework.web.reactive.function.server.ServerResponse;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EnrollMapper {
    Enrollment toDomain(EnrollmentRequest enrollmentRequest);
}
