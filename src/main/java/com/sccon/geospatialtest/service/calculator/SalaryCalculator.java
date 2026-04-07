package com.sccon.geospatialtest.service.calculator;

import com.sccon.geospatialtest.config.SalaryProperties;
import com.sccon.geospatialtest.constants.ErrorMessages;
import com.sccon.geospatialtest.utils.MessageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

@Log4j2
@RequiredArgsConstructor
@Component
public class SalaryCalculator {

    private final SalaryProperties salaryProperties;

    public BigDecimal calculate(final LocalDate admissionDate) {
        if (admissionDate == null) {
            throw new IllegalArgumentException(MessageUtils
                    .format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, "admissionDate"));
        }

        int years = Period.between(admissionDate, LocalDate.now()).getYears();
        if (years < 0) {
            throw new IllegalArgumentException(MessageUtils.format(ErrorMessages.PERSON_ADMISSION_DATE_FUTURE));
        }

        BigDecimal salary = salaryProperties.getBase();
        for (int i = 0; i < years; i++) {
            salary = salary
                    .add(salary.multiply(salaryProperties.getAnnualIncreasePercent()))
                    .add(salaryProperties.getAnnualBonus());
        }
        return salary.setScale(2, RoundingMode.UP);
    }
}
