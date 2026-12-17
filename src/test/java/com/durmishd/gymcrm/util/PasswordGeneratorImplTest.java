package com.durmishd.gymcrm.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordGeneratorImplTest {

    private static final String SPECIAL = "!@#$%^&*()-_=+[]{}";

    private PasswordGeneratorImpl generator;

    @BeforeEach
    void setUp() {
        generator = new PasswordGeneratorImpl();
    }

    @Test
    void should_haveLength10_when_generated() {
        assertEquals(10, generator.generatePassword().length());
    }

    // Repeated because the characters are random: each run must hold every rule.
    @RepeatedTest(20)
    void should_containUpperLowerDigitAndSpecial_when_generated() {
        String password = generator.generatePassword();

        assertTrue(password.chars().anyMatch(c -> c >= 'A' && c <= 'Z'), "no upper case in " + password);
        assertTrue(password.chars().anyMatch(c -> c >= 'a' && c <= 'z'), "no lower case in " + password);
        assertTrue(password.chars().anyMatch(Character::isDigit), "no digit in " + password);
        assertTrue(password.chars().anyMatch(c -> SPECIAL.indexOf(c) >= 0), "no special char in " + password);
    }

    @Test
    void should_produceDifferentPasswords_when_calledTwice() {
        // 10 chars from an 80-char alphabet: a collision is astronomically unlikely.
        assertNotEquals(generator.generatePassword(), generator.generatePassword());
    }
}
