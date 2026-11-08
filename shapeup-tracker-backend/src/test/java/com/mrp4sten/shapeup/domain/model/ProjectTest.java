package com.mrp4sten.shapeup.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mrp4sten.shapeup.domain.exception.InvalidProjectException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProjectTest {

    @Test
    void createTrimsNameAndDefaultsAppetite() {
        Project project = Project.create("  Billing  ", null);

        assertEquals("Billing", project.getName());
        assertEquals(6, project.getAppetiteWeeks());
    }

    @Test
    void createAcceptsAppetiteLimitsAndLongestName() {
        assertEquals(1, Project.create("a", 1).getAppetiteWeeks());
        assertEquals(52, Project.create("a", 52).getAppetiteWeeks());
        assertEquals(100, Project.create("a".repeat(100), 6).getName().length());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void createRejectsMissingName(String name) {
        assertThrows(InvalidProjectException.class, () -> Project.create(name, 6));
    }

    @Test
    void createRejectsTooLongName() {
        assertThrows(InvalidProjectException.class, () -> Project.create("a".repeat(101), 6));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 53})
    void createRejectsAppetiteOutOfRange(int weeks) {
        assertThrows(InvalidProjectException.class, () -> Project.create("Billing", weeks));
    }

    @Test
    void updateRequiresAppetite() {
        Project project = Project.create("Billing", 6);

        assertThrows(InvalidProjectException.class, () -> project.update("Billing", null));
    }

    @Test
    void failedUpdateLeavesProjectUnchanged() {
        Project project = Project.create("Billing", 6);

        assertThrows(InvalidProjectException.class, () -> project.update("Other", 53));

        assertEquals("Billing", project.getName());
        assertEquals(6, project.getAppetiteWeeks());
    }
}
