package com.pragma.apiperson.domain.model;

import lombok.Data;

import java.time.LocalDate;

@Data
public class Bootcamp {
    private Long id;
    private LocalDate launchDate;
    private Integer duration;
}
