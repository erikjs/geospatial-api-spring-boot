package com.sccon.geospatialtest.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "salary")
public class SalaryProperties {

    private BigDecimal base;
    private BigDecimal annualIncreasePercent;
    private BigDecimal annualBonus;
    private BigDecimal minimumWage;
}
