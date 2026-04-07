package com.sccon.geospatialtest.enums;

public enum AgeOutputType {

    DAYS,
    MONTHS,
    YEARS;

    public static AgeOutputType from(final String value) {
        if (value == null) {
            throw new IllegalArgumentException("Output type cannot be null");
        }
        try {
            return AgeOutputType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid output type. Use one of: days, months, or years.");
        }
    }
}
