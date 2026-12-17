package com.durmishd.gymcrm.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PasswordGeneratorImpl implements PasswordGenerator {
    private static final int PASSWORD_LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String UPPER   = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER   = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS  = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{}";
    private static final String ALL     = UPPER + LOWER + DIGITS + SPECIAL;

    @Override
    public String generatePassword() {
        List<Character> chars = new ArrayList<>(PASSWORD_LENGTH);
        chars.add(randomChar(UPPER));
        chars.add(randomChar(LOWER));
        chars.add(randomChar(DIGITS));
        chars.add(randomChar(SPECIAL));

        while (chars.size() < PASSWORD_LENGTH) {
            chars.add(randomChar(ALL));
        }

        Collections.shuffle(chars, RANDOM);

        StringBuilder result = new StringBuilder(PASSWORD_LENGTH);
        chars.forEach(result::append);
        return result.toString();
    }

    private char randomChar(String source) {
        return source.charAt(RANDOM.nextInt(source.length()));
    }
}
