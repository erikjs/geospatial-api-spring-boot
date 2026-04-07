package com.sccon.geospatialtest.utils;

public class MessageUtils {

    private MessageUtils() {}

    public static String format(final String message, final Object... args) {
        return String.format(message, args);
    }
}
