package com.mrp4sten.shapeup.application.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mrp4sten.shapeup.application.ports.out.ProjectRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.ProjectNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.Project;
import com.mrp4sten.shapeup.domain.model.UseCase;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UseCaseServiceTest {

    private final UseCaseRepositoryPort repository = mock(UseCaseRepositoryPort.class);
    private final ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
    private final UseCaseService service = new UseCaseService(repository, projects);

    private static UseCase.Details details(String name) {
        return UseCase.Details.of(name, "actors", "scope", "level", "pre", "post", "flow", 4);
    }

    private static UseCase stored(int id, int projectId) {
        return UseCase.restore(id, projectId, details("Stored"), Instant.EPOCH, Instant.EPOCH);
    }

    private void projectExists(int id) {
        when(projects.findById(id)).thenReturn(Optional.of(Project.restore(id, "P", 1, Instant.EPOCH, Instant.EPOCH)));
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
        when(projects.findById(1)).thenReturn(Optional.empty());

        assertThrows(ProjectNotFoundException.class, () -> service.create(1, details("Pay")));
        verify(repository, never()).save(any());
    }

    @Test
    void getAllByProjectFailsWhenTheProjectIsMissing() {
        when(projects.findById(1)).thenReturn(Optional.empty());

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
    void getByIdFailsWhenMissing() {
        when(repository.findById(3)).thenReturn(Optional.empty());

        assertThrows(UseCaseNotFoundException.class, () -> service.getById(3));
    }

    @Test
    void updateReplacesTheDetails() {
        when(repository.findById(2)).thenReturn(Optional.of(stored(2, 1)));
        when(repository.save(any(UseCase.class))).thenAnswer(call -> call.getArgument(0));

        UseCase updated = service.update(2, details("Renamed"));

        assertEquals("Renamed", updated.getDetails().name());
    }

    @Test
    void deleteFailsWhenNothingWasDeleted() {
        when(repository.deleteById(2)).thenReturn(false);

        assertThrows(UseCaseNotFoundException.class, () -> service.delete(2));
    }
}
