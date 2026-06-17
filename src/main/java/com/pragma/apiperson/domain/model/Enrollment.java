package com.pragma.apiperson.domain.model;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class Enrollment {

    private Long personId;
    private Set<Long> bootcampIds;

}
