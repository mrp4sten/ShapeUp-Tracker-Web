package com.mrp4sten.shapeup.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class UseCaseTest {

    private static UseCase.Details details(String name, String level, Integer hours) {
        return UseCase.Details.of(name, "actors", "scope", level, "pre", "post", "course", hours);
    }

    @Test
    void trimsTextAndKeepsProject() {
        UseCase useCase = UseCase.create(7, details("  Pay  ", " User goal ", 8));

        assertEquals("Pay", useCase.getDetails().name());
        assertEquals("User goal", useCase.getDetails().level());
        assertEquals(7, useCase.getProjectId());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsMissingText(String value) {
        assertThrows(InvalidDataException.class, () -> details(value, "level", 1));
        assertThrows(InvalidDataException.class, () -> details("name", value, 1));
        assertThrows(InvalidDataException.class,
                () -> UseCase.Details.of("n", value, "s", "l", "p", "q", "c", 1));
        assertThrows(InvalidDataException.class,
                () -> UseCase.Details.of("n", "a", "s", "l", "p", "q", value, 1));
    }

    @Test
    void enforcesLengthLimits() {
        assertEquals(100, details("a".repeat(100), "l", 1).name().length());
        assertThrows(InvalidDataException.class, () -> details("a".repeat(101), "l", 1));
        assertThrows(InvalidDataException.class, () -> details("n", "a".repeat(51), 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void rejectsNonPositiveEffort(int hours) {
        assertThrows(InvalidDataException.class, () -> details("n", "l", hours));
    }

    @Test
    void requiresEffort() {
        assertThrows(InvalidDataException.class, () -> details("n", "l", null));
    }
}
