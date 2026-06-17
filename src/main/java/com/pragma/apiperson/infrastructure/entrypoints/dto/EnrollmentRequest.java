package com.pragma.apiperson.infrastructure.entrypoints.dto;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class EnrollmentRequest {

    private Long personId;
    private Set<Long> bootcampIds;

}
