package com.durmishd.gymcrm.util;

public final class Validation {

    private Validation() {} // no instantiation

    public static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
