package com.sccon.geospatialtest.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonPatchDTO {
    private String name;
    private LocalDate birthDate;
    private LocalDate admissionDate;
}
