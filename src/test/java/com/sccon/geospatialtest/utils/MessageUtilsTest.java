package com.sccon.geospatialtest.utils;

import com.sccon.geospatialtest.constants.ErrorMessages;
import org.junit.jupiter.api.Test;

import java.util.IllegalFormatException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MessageUtilsTest {

    @Test
    void shouldFormatParameterMustNotBeNullMessage() {
        assertFormatted("Parameter 'birthDate' must not be null",
                ErrorMessages.PARAMETER_MUST_NOT_BE_NULL,
                "birthDate");
    }

    @Test
    void shouldFormatInvalidParameterMessage() {
        assertFormatted("Invalid parameter 'age'",
                ErrorMessages.INVALID_PARAMETER,
                "age");
    }

    @Test
    void shouldFormatInvalidOutputTypeMessage() {
        assertFormatted("Invalid output type: xxxx",
                ErrorMessages.INVALID_OUTPUT_TYPE,
                "xxxx");
    }

    @Test
    void shouldReturnMessageWithoutFormattingWhenNoArgumentsRequired() {
        assertFormatted("Person not found",
                ErrorMessages.PERSON_NOT_FOUND);
    }

    @Test
    void shouldFormatPersonFieldMissingMessage() {
        assertFormatted("Person 'name' is missing",
                ErrorMessages.PERSON_FIELD_MISSING,
                "name");
    }

    @Test
    void shouldFormatPersonAlreadyExists() {
        assertFormatted("Person with id '10' already exists",
                ErrorMessages.PERSON_ALREADY_EXISTS,
                10L);
    }

    @Test
    void shouldFormatAdmissionDateFutureMessage() {
        assertFormatted( "Admission date cannot be in the future",
                ErrorMessages.PERSON_ADMISSION_DATE_FUTURE);
    }

    @Test
    void shouldThrowIllegalFormatExceptionWhenArgumentsAreMissing() {
        assertThrows(IllegalFormatException.class, () ->
                MessageUtils.format(ErrorMessages.PARAMETER_MUST_NOT_BE_NULL) );
    }

    private void assertFormatted(final String expected, final String message, final Object... args) {
        final String result = MessageUtils.format(message, args);
        assertEquals(expected, result);
    }
}
