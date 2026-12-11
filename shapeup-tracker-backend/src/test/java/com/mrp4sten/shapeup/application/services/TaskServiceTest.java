package com.mrp4sten.shapeup.application.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectMemberRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UserRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import com.mrp4sten.shapeup.domain.exception.TaskNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import com.mrp4sten.shapeup.domain.model.Task;
import com.mrp4sten.shapeup.domain.model.UseCase;
import com.mrp4sten.shapeup.domain.model.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TaskServiceTest {

    private final TaskRepositoryPort repository = mock(TaskRepositoryPort.class);
    private final UseCaseRepositoryPort useCases = mock(UseCaseRepositoryPort.class);
    private final ProjectMemberRepositoryPort members = mock(ProjectMemberRepositoryPort.class);
    private final CurrentUserPort currentUser = mock(CurrentUserPort.class);
    private final UserRepositoryPort users = mock(UserRepositoryPort.class);
    private final TaskService service =
            new TaskService(repository, new ProjectAccess(members, useCases, currentUser), useCases, members, users);
    private static final User ANA = new User("ana", "ana@example.com", "Ana");

    TaskServiceTest() {
        when(currentUser.id()).thenReturn("alice");
        projectOf("alice");
        when(members.findRole(1, "ana")).thenReturn(Optional.of(ProjectRole.EDITOR));
        when(users.findById("ana")).thenReturn(Optional.of(ANA));
    }

    /** Project 1 belongs to {@code owner}; the current user (alice) is only a member if she is that owner. */
    private void projectOf(String owner) {
        when(members.findRole(1, "alice"))
                .thenReturn(owner.equals("alice") ? Optional.of(ProjectRole.OWNER) : Optional.empty());
    }

    private void useCaseExists(int id) {
        UseCase.Details details = UseCase.Details.of("n", "a", "s", "l", "pre", "post", "flow", 1);
        when(useCases.findById(id)).thenReturn(Optional.of(UseCase.restore(id, 1, details, Instant.EPOCH, Instant.EPOCH)));
    }

    private static Task stored(int id) {
        return Task.restore(id, 1, "Stored", null, null, 0, "#3987e5", java.util.List.of(), Instant.EPOCH, Instant.EPOCH);
    }

    @Test
    void createSavesTheTaskUnderTheUseCase() {
        useCaseExists(1);
        when(repository.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));

        Task created = service.create(1, " Build form ", "  ", "ana", null);

        assertEquals(1, created.getUseCaseId());
        assertEquals("Build form", created.getName());
        assertNull(created.getDescription());
        assertEquals(ANA, created.getAssignee());
    }

    @Test
    void refusesToAssignSomeoneOutsideTheProject() {
        useCaseExists(1);

        assertThrows(InvalidDataException.class, () -> service.create(1, "Task", null, "stranger", null));
        verify(repository, never()).save(any());
    }

    @Test
    void createFailsWhenTheUseCaseIsMissing() {
        when(useCases.findById(1)).thenReturn(Optional.empty());

        assertThrows(UseCaseNotFoundException.class, () -> service.create(1, "Task", null, null, null));
        verify(repository, never()).save(any());
    }

    @Test
    void createDoesNotSaveAnInvalidTask() {
        useCaseExists(1);

        assertThrows(InvalidDataException.class, () -> service.create(1, " ", null, null, null));
        verify(repository, never()).save(any());
    }

    @Test
    void getAllByUseCaseFailsWhenTheUseCaseIsMissing() {
        when(useCases.findById(1)).thenReturn(Optional.empty());

        assertThrows(UseCaseNotFoundException.class, () -> service.getAllByUseCase(1));
    }

    @Test
    void getAllByUseCaseReturnsItsTasks() {
        useCaseExists(1);
        List<Task> all = List.of(stored(1), stored(2));
        when(repository.findAllByUseCaseId(1)).thenReturn(all);

        assertEquals(all, service.getAllByUseCase(1));
    }

    @Test
    void updateChangesTheStoredTask() {
        useCaseExists(1);
        when(repository.findById(5)).thenReturn(Optional.of(stored(5)));
        when(repository.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));

        Task updated = service.update(5, "Renamed", "More", "ana", null);
        assertEquals("Renamed", updated.getName());
        assertEquals(ANA, updated.getAssignee());

        assertNull(service.update(5, "Renamed", "More", " ", null).getAssignee());
    }

    @Test
    void updateFailsWhenMissing() {
        when(repository.findById(5)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.update(5, "x", null, null, null));
    }

    @Test
    void refusesTasksAndUseCasesOfOtherUsers() {
        projectOf("bob");
        useCaseExists(1);
        when(repository.findById(5)).thenReturn(Optional.of(stored(5)));

        assertThrows(UseCaseNotFoundException.class, () -> service.create(1, "Task", null, null, null));
        assertThrows(UseCaseNotFoundException.class, () -> service.getAllByUseCase(1));
        assertThrows(TaskNotFoundException.class, () -> service.getById(5));
        assertThrows(TaskNotFoundException.class, () -> service.update(5, "x", null, null, null));
        assertThrows(TaskNotFoundException.class, () -> service.updateProgress(5, 10));
        assertThrows(TaskNotFoundException.class, () -> service.delete(5));
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteFailsWhenMissing() {
        when(repository.findById(5)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.delete(5));
    }

    @Test
    void deleteRemovesTheTask() {
        useCaseExists(1);
        when(repository.findById(5)).thenReturn(Optional.of(stored(5)));

        service.delete(5);

        verify(repository).deleteById(5);
    }

    @Test
    void updateProgressSavesTheNewValue() {
        useCaseExists(1);
        when(repository.findById(5)).thenReturn(Optional.of(stored(5)));
        when(repository.save(any(Task.class))).thenAnswer(call -> call.getArgument(0));

        Task updated = service.updateProgress(5, 100);

        assertEquals(100, updated.getProgress());
        assertEquals(true, updated.isCompleted());
    }

    @Test
    void updateProgressRejectsOutOfRangeValuesWithoutSaving() {
        useCaseExists(1);
        when(repository.findById(5)).thenReturn(Optional.of(stored(5)));

        assertThrows(InvalidDataException.class, () -> service.updateProgress(5, 101));
        verify(repository, never()).save(any());
    }

    @Test
    void updateProgressFailsWhenMissing() {
        when(repository.findById(5)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.updateProgress(5, 10));
    }
}
