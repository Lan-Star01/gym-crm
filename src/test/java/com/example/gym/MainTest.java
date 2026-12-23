package com.example.gym;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MainTest {

    @Test
    void mainRunsWithoutErrors() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
