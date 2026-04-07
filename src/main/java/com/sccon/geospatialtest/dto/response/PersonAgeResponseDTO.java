package com.sccon.geospatialtest.dto.response;

import com.sccon.geospatialtest.enums.AgeOutputType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class PersonAgeResponseDTO {

    private Long id;
    private String name;
    private Integer age;
    private AgeOutputType unit;
}
