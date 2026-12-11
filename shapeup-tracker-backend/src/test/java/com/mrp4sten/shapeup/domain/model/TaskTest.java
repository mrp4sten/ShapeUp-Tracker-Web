package com.mrp4sten.shapeup.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class TaskTest {

    @Test
    void trimsNameAndKeepsOptionalFields() {
        Task task = Task.create(3, "  Build form  ", " Fields ");

        assertEquals("Build form", task.getName());
        assertEquals("Fields", task.getDescription());
        assertNull(task.getAssignee());
        assertEquals(3, task.getUseCaseId());
    }

    @Test
    void blankOptionalFieldsBecomeNull() {
        Task task = Task.create(3, "Build", "   ");

        assertNull(task.getDescription());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void rejectsMissingName(String name) {
        assertThrows(InvalidDataException.class, () -> Task.create(3, name, null));
    }

    @Test
    void enforcesLengthLimits() {
        assertThrows(InvalidDataException.class, () -> Task.create(3, "a".repeat(101), null));
    }

    @Test
    void failedUpdateLeavesTaskUnchanged() {
        Task task = Task.create(3, "Build", "Desc");

        assertThrows(InvalidDataException.class, () -> task.update(" ", "New"));

        assertEquals("Build", task.getName());
        assertEquals("Desc", task.getDescription());
    }

    @Test
    void canBeAssignedAndUnassigned() {
        Task task = Task.create(3, "Build", null);
        User ana = new User("ana-id", "ana@example.com", "Ana");

        task.assign(ana);
        assertEquals(ana, task.getAssignee());

        task.assign(null);
        assertNull(task.getAssignee());
    }

    @Test
    void newTaskStartsAtZeroWithAColourFromThePalette() {
        Task task = Task.create(3, "Build", null);

        assertEquals(0, task.getProgress());
        assertFalse(task.isCompleted());
        assertTrue(Task.COLOR_PALETTE.contains(task.getColor()));
    }

    @Test
    void colourIsRandomAcrossTasks() {
        long distinct = java.util.stream.IntStream.range(0, 200)
                .mapToObj(i -> Task.create(3, "Build", null).getColor())
                .distinct()
                .count();

        assertTrue(distinct > 1);
    }

    @Test
    void acceptsAChosenColourAndRejectsABadOne() {
        assertEquals("#aabbcc", Task.create(3, "Build", null, "#AABBCC").getColor());
        assertThrows(InvalidDataException.class, () -> Task.create(3, "Build", null, "red"));
        assertThrows(InvalidDataException.class, () -> Task.create(3, "Build", null, null));
    }

    @Test
    void paletteColoursAreAllValid() {
        Task.COLOR_PALETTE.forEach(color -> Task.create(3, "Build", null, color));
    }

    @Test
    void progressReaching100CompletesTheTask() {
        Task task = Task.create(3, "Build", null);

        task.updateProgress(60);
        assertEquals(60, task.getProgress());
        assertFalse(task.isCompleted());

        task.updateProgress(100);
        assertTrue(task.isCompleted());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101, 1000})
    void rejectsProgressOutsideZeroToHundred(int progress) {
        Task task = Task.create(3, "Build", null);
        task.updateProgress(30);

        assertThrows(InvalidDataException.class, () -> task.updateProgress(progress));
        assertEquals(30, task.getProgress());
    }

    @Test
    void editingTheTaskKeepsItsProgressAndColour() {
        Task task = Task.create(3, "Build", null, "#3987e5");
        task.updateProgress(70);

        task.update("Renamed", null);

        assertEquals(70, task.getProgress());
        assertEquals("#3987e5", task.getColor());
    }
}
