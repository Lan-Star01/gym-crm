package com.example.gym.service;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void requireNotBlankReturnsTrimmedValue() {
        assertEquals("John", Validation.requireNotBlank("  John ", "First name"));
    }

    @Test
    void requireNotBlankRejectsNullAndBlank() {
        assertThrows(IllegalArgumentException.class, () -> Validation.requireNotBlank(null, "First name"));
        assertThrows(IllegalArgumentException.class, () -> Validation.requireNotBlank("   ", "First name"));
    }

    @Test
    void requireNotNullRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> Validation.requireNotNull(null, "Date"));
        assertEquals("x", Validation.requireNotNull("x", "Date"));
    }

    @Test
    void requirePositiveRejectsZeroAndNegative() {
        assertThrows(IllegalArgumentException.class, () -> Validation.requirePositive(0, "Duration"));
        assertThrows(IllegalArgumentException.class, () -> Validation.requirePositive(-5, "Duration"));
        assertDoesNotThrow(() -> Validation.requirePositive(30, "Duration"));
    }

    @Test
    void requireValidPeriodRejectsStartAfterEnd() {
        LocalDate early = LocalDate.of(2026, 12, 1);
        LocalDate late = LocalDate.of(2026, 12, 10);
        assertThrows(IllegalArgumentException.class, () -> Validation.requireValidPeriod(late, early));
        assertDoesNotThrow(() -> Validation.requireValidPeriod(early, late));
        assertDoesNotThrow(() -> Validation.requireValidPeriod(null, early));
    }

    @Test
    void blankToNullConvertsBlankValues() {
        assertNull(Validation.blankToNull(null));
        assertNull(Validation.blankToNull("  "));
        assertEquals("yoga", Validation.blankToNull(" yoga "));
    }
}
