package com.mrp4sten.shapeup.application.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mrp4sten.shapeup.application.ports.out.CurrentUserPort;
import com.mrp4sten.shapeup.application.ports.out.ProjectMemberRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.ProjectNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.exception.AccessDeniedException;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import com.mrp4sten.shapeup.domain.model.UseCase;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UseCaseServiceTest {

    private final UseCaseRepositoryPort repository = mock(UseCaseRepositoryPort.class);
    private final ProjectMemberRepositoryPort members = mock(ProjectMemberRepositoryPort.class);
    private final CurrentUserPort currentUser = mock(CurrentUserPort.class);
    private final UseCaseService service =
            new UseCaseService(repository, new ProjectAccess(members, repository, currentUser));

    UseCaseServiceTest() {
        when(currentUser.id()).thenReturn("alice");
    }

    private static UseCase.Details details(String name) {
        return UseCase.Details.of(name, "actors", "scope", "level", "pre", "post", "flow", 4);
    }

    private static UseCase stored(int id, int projectId) {
        return UseCase.restore(id, projectId, details("Stored"), Instant.EPOCH, Instant.EPOCH);
    }

    private void projectExists(int id) {
        projectOf(id, "alice");
    }

    /** The project belongs to {@code owner}; the current user (alice) is only a member if she is that owner. */
    private void projectOf(int id, String owner) {
        when(members.findRole(id, "alice"))
                .thenReturn(owner.equals("alice") ? Optional.of(ProjectRole.OWNER) : Optional.empty());
    }

    @Test
    void createSavesTheUseCaseUnderTheProject() {
        projectExists(1);
        when(repository.save(any(UseCase.class))).thenAnswer(call -> call.getArgument(0));

        UseCase created = service.create(1, details("Pay"));

        assertEquals(1, created.getProjectId());
        assertEquals("Pay", created.getDetails().name());
    }

    @Test
    void createFailsWhenTheProjectIsMissing() {
        assertThrows(ProjectNotFoundException.class, () -> service.create(1, details("Pay")));
        verify(repository, never()).save(any());
    }

    @Test
    void getAllByProjectFailsWhenTheProjectIsMissing() {
        assertThrows(ProjectNotFoundException.class, () -> service.getAllByProject(1));
    }

    @Test
    void getAllByProjectReturnsTheProjectsUseCases() {
        projectExists(1);
        List<UseCase> all = List.of(stored(1, 1));
        when(repository.findAllByProjectId(1)).thenReturn(all);

        assertEquals(all, service.getAllByProject(1));
    }

    @Test
    void refusesProjectsAndUseCasesOfOtherUsers() {
        projectOf(1, "bob");
        when(repository.findById(2)).thenReturn(Optional.of(stored(2, 1)));

        assertThrows(ProjectNotFoundException.class, () -> service.create(1, details("Pay")));
        assertThrows(ProjectNotFoundException.class, () -> service.getAllByProject(1));
        assertThrows(UseCaseNotFoundException.class, () -> service.getById(2));
        assertThrows(UseCaseNotFoundException.class, () -> service.update(2, details("Mine")));
        assertThrows(UseCaseNotFoundException.class, () -> service.delete(2));
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void getByIdFailsWhenMissing() {
        when(repository.findById(3)).thenReturn(Optional.empty());

        assertThrows(UseCaseNotFoundException.class, () -> service.getById(3));
    }

    @Test
    void updateReplacesTheDetails() {
        projectExists(1);
        when(repository.findById(2)).thenReturn(Optional.of(stored(2, 1)));
        when(repository.save(any(UseCase.class))).thenAnswer(call -> call.getArgument(0));

        UseCase updated = service.update(2, details("Renamed"));

        assertEquals("Renamed", updated.getDetails().name());
    }

    @Test
    void deleteFailsWhenMissing() {
        when(repository.findById(2)).thenReturn(Optional.empty());

        assertThrows(UseCaseNotFoundException.class, () -> service.delete(2));
    }

    @Test
    void deleteRemovesTheUseCase() {
        projectExists(1);
        when(repository.findById(2)).thenReturn(Optional.of(stored(2, 1)));

        service.delete(2);

        verify(repository).deleteById(2);
    }

    @Test
    void viewersReadButCannotChangeAnything() {
        when(members.findRole(1, "alice")).thenReturn(Optional.of(ProjectRole.VIEWER));
        when(repository.findById(2)).thenReturn(Optional.of(stored(2, 1)));

        assertEquals(2, service.getById(2).getId());
        assertThrows(AccessDeniedException.class, () -> service.create(1, details("Pay")));
        assertThrows(AccessDeniedException.class, () -> service.update(2, details("Mine")));
        assertThrows(AccessDeniedException.class, () -> service.delete(2));
        verify(repository, never()).save(any());
        verify(repository, never()).deleteById(any());
    }
}
