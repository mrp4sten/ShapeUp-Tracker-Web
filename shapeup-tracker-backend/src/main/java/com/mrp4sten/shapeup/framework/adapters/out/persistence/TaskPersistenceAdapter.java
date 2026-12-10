package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.TaskNotFoundException;
import com.mrp4sten.shapeup.domain.model.Task;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class TaskPersistenceAdapter implements TaskRepositoryPort {

    private final TaskPanacheRepository repository;

    @Override
    public Task save(Task task) {
        TaskEntity entity = task.getId() == null
                ? new TaskEntity()
                : repository.findByIdOptional(task.getId())
                        .orElseThrow(() -> new TaskNotFoundException(task.getId()));

        entity.setName(task.getName());
        entity.setDescription(task.getDescription());
        entity.setAssignedTo(task.getAssignedTo());
        entity.setProgress(task.getProgress());
        entity.setTags(task.getTags().toArray(String[]::new));

        if (task.getId() == null) {
            entity.setUseCaseId(task.getUseCaseId());
            entity.setColor(task.getColor());
            repository.persist(entity);
        }
        // Flushing fills in the generated id and timestamps before they are mapped back
        repository.flush();
        return toDomain(entity);
    }

    @Override
    public Optional<Task> findById(Integer id) {
        return repository.findByIdOptional(id).map(TaskPersistenceAdapter::toDomain);
    }

    @Override
    public List<Task> findAllByUseCaseId(Integer useCaseId) {
        return repository.list("useCaseId", Sort.by("id"), useCaseId).stream()
                .map(TaskPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return repository.deleteById(id);
    }

    private static Task toDomain(TaskEntity entity) {
        return Task.restore(
                entity.getId(),
                entity.getUseCaseId(),
                entity.getName(),
                entity.getDescription(),
                entity.getAssignedTo(),
                entity.getProgress(),
                entity.getColor(),
                List.of(entity.getTags()),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
