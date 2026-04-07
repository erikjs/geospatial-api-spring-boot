package com.sccon.geospatialtest.dto.response;

import com.sccon.geospatialtest.enums.SalaryOutputType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class PersonSalaryResponseDTO {
    private Long personId;
    private String personName;
    private LocalDate admissionDate;
    private BigDecimal salary;
    private SalaryOutputType outputType;
}
