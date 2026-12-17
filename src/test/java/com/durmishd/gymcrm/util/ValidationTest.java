package com.durmishd.gymcrm.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationTest {

    @Test
    void should_throwIllegalArgument_when_valueIsNull() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validation.requireText(null, "First name"));

        assertEquals("First name must not be blank", e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t\n"})
    void should_throwIllegalArgument_when_valueIsBlank(String value) {
        assertThrows(IllegalArgumentException.class, () -> Validation.requireText(value, "Last name"));
    }

    @Test
    void should_returnValueUnchanged_when_valueHasText() {
        assertEquals(" John ", Validation.requireText(" John ", "First name"));
    }
}
