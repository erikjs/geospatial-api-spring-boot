package com.sccon.geospatialtest.enums;

public enum SalaryOutputType {
    MIN,
    FULL;

    public static SalaryOutputType from(final String value) {
        if (value == null) {
            throw new IllegalArgumentException("Output type cannot be null");
        }
        try {
            return SalaryOutputType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid output type. Use one of: min or full.");
        }
    }
}
