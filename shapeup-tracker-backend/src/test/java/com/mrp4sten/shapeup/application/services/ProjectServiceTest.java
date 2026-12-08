package com.mrp4sten.shapeup.application.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mrp4sten.shapeup.domain.model.Pitch;
import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.InvalidProjectException;
import com.mrp4sten.shapeup.domain.exception.ProjectNotFoundException;
import com.mrp4sten.shapeup.domain.model.Project;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Plain unit tests: the service is exercised through its port, with no framework and no database. */
class ProjectServiceTest {

    private final ProjectRepositoryPort repository = mock(ProjectRepositoryPort.class);
    private final CurrentUserPort currentUser = mock(CurrentUserPort.class);
    private final ProjectService service = new ProjectService(repository, currentUser);

    ProjectServiceTest() {
        when(currentUser.id()).thenReturn("alice");
    }

    private static Project stored(int id, String name, int weeks) {
        return Project.restore(id, "alice", name, weeks, Pitch.EMPTY, Instant.EPOCH, Instant.EPOCH);
    }

    @Test
    void createSavesTheValidatedProject() {
        when(repository.save(any(Project.class))).thenAnswer(call -> call.getArgument(0));

        Project created = service.create("  Billing ", null);

        assertEquals("alice", created.getOwnerId());
        assertEquals("Billing", created.getName());
        assertEquals(Project.DEFAULT_APPETITE_WEEKS, created.getAppetiteWeeks());
    }

    @Test
    void createDoesNotSaveAnInvalidProject() {
        assertThrows(InvalidProjectException.class, () -> service.create(" ", 4));

        verify(repository, never()).save(any());
    }

    @Test
    void getByIdFailsWhenMissing() {
        when(repository.findById(7)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () -> service.getById(7));
    }

    @Test
    void getByIdHidesProjectsOfOtherUsers() {
        when(repository.findById(7)).thenReturn(Optional.of(Project.restore(7, "bob", "B", 2, Pitch.EMPTY, Instant.EPOCH, Instant.EPOCH)));

        assertThrows(ProjectNotFoundException.class, () -> service.getById(7));
    }

    @Test
    void getAllReturnsOnlyTheCurrentUsersProjects() {
        List<Project> all = List.of(stored(1, "A", 2), stored(2, "B", 3));
        when(repository.findAllByOwnerId("alice")).thenReturn(all);

        assertEquals(all, service.getAll());
    }

    @Test
    void updateChangesTheStoredProject() {
        when(repository.findById(1)).thenReturn(Optional.of(stored(1, "Old", 2)));
        when(repository.save(any(Project.class))).thenAnswer(call -> call.getArgument(0));

        Project updated = service.update(1, "New", 8);

        assertEquals("New", updated.getName());
        assertEquals(8, updated.getAppetiteWeeks());
    }

    @Test
    void updateFailsWhenMissing() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () -> service.update(1, "New", 8));
        verify(repository, never()).save(any());
    }

    @Test
    void updateAndDeleteRefuseProjectsOfOtherUsers() {
        when(repository.findById(7)).thenReturn(Optional.of(Project.restore(7, "bob", "B", 2, Pitch.EMPTY, Instant.EPOCH, Instant.EPOCH)));

        assertThrows(ProjectNotFoundException.class, () -> service.update(7, "Mine now", 4));
        assertThrows(ProjectNotFoundException.class, () -> service.delete(7));
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteFailsWhenMissing() {
        when(repository.findById(9)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () -> service.delete(9));
    }

    @Test
    void deleteRemovesTheCurrentUsersProject() {
        when(repository.findById(9)).thenReturn(Optional.of(stored(9, "Mine", 2)));

        service.delete(9);

        verify(repository).deleteById(9);
    }

    @Test
    void writingThePitchKeepsTheRestOfTheProject() {
        when(repository.findById(1)).thenReturn(Optional.of(stored(1, "A", 2)));
        when(repository.save(any(Project.class))).thenAnswer(call -> call.getArgument(0));

        Project updated = service.updatePitch(1, new Pitch("Slow", null, " ", "  - none  "));

        assertEquals(new Pitch("Slow", "", "", "  - none"), updated.getPitch());
        assertEquals("A", updated.getName());
    }
}
