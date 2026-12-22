package com.example.gym.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

public final class Validation {
    private static final Logger log = LoggerFactory.getLogger(Validation.class);

    private Validation() {
    }

    public static String requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            log.warn("Validation failed: {} is required", field);
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

    public static <T> T requireNotNull(T value, String field) {
        if (value == null) {
            log.warn("Validation failed: {} is required", field);
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    public static void requirePositive(int value, String field) {
        if (value <= 0) {
            log.warn("Validation failed: {} must be greater than 0", field);
            throw new IllegalArgumentException(field + " must be greater than 0");
        }
    }

    public static void requireValidPeriod(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            log.warn("Validation failed: period start {} is after period end {}", from, to);
            throw new IllegalArgumentException("Period start must not be after period end");
        }
    }

    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
