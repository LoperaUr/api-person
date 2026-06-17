package com.pragma.apiperson.infrastructure.adapters.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@Table("bootcamp_person")
@AllArgsConstructor
public class BootcampPersonEntity {

    @Id
    private Long id;
    private Long bootcampId;
    private Long personId;

}
