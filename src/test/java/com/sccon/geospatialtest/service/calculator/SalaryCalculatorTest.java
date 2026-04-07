package com.sccon.geospatialtest.service.calculator;

import com.sccon.geospatialtest.config.SalaryProperties;
import com.sccon.geospatialtest.constants.ErrorMessages;
import com.sccon.geospatialtest.utils.MessageUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SalaryCalculatorTest {

    private SalaryCalculator salaryCalculator;

    private static final String PARAMETER_ADMISSION_DATE = "admissionDate";
    private static final BigDecimal BASE_SALARY = BigDecimal.valueOf(1558).setScale(2, RoundingMode.UP);
    private static final BigDecimal ANNUAL_INCREASE_PERCENT = BigDecimal.valueOf(0.18);
    private static final BigDecimal ANNUAL_BONUS = BigDecimal.valueOf(500);

    @BeforeEach
    void setup() {
        final SalaryProperties salaryProperties = mock(SalaryProperties.class);

        when(salaryProperties.getBase()).thenReturn(BASE_SALARY);
        when(salaryProperties.getAnnualIncreasePercent()).thenReturn(ANNUAL_INCREASE_PERCENT);
        when(salaryProperties.getAnnualBonus()).thenReturn(ANNUAL_BONUS);

        salaryCalculator = new SalaryCalculator(salaryProperties);
    }

    @Test
    void shouldCalculateSalaryForZeroYears() {
        final LocalDate admissionDate = LocalDate.now();

        final BigDecimal result = salaryCalculator.calculate(admissionDate);

        assertEquals(BASE_SALARY, result);
    }

    @Test
    void shouldCalculateSalaryForMultipleYears() {
        final LocalDate admissionDate = LocalDate.now().minusYears(2);

        final BigDecimal expected = BigDecimal.valueOf(3259.36);

        final BigDecimal result = salaryCalculator.calculate(admissionDate);

        assertEquals(expected, result);
    }

    @Test
    void shouldThrowExceptionWhenAdmissionDateIsNull() {
        final IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> salaryCalculator.calculate(null));

        assertEquals(MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL, PARAMETER_ADMISSION_DATE),
                ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenAdmissionDateIsInFuture() {
        final LocalDate futureDate = LocalDate.now().plusYears(1);

        final IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> salaryCalculator.calculate(futureDate));

        assertEquals(MessageUtils.format(ErrorMessages.PERSON_ADMISSION_DATE_FUTURE),
                ex.getMessage());
    }
}
