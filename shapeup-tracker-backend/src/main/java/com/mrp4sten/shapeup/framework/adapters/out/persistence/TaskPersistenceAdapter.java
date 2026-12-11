package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.TaskNotFoundException;
import com.mrp4sten.shapeup.domain.model.Task;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class TaskPersistenceAdapter implements TaskRepositoryPort {

    private final TaskPanacheRepository repository;
    private final UserPanacheRepository users;

    @Override
    public Task save(Task task) {
        TaskEntity entity = task.getId() == null
                ? new TaskEntity()
                : repository.findByIdOptional(task.getId())
                        .orElseThrow(() -> new TaskNotFoundException(task.getId()));

        entity.setName(task.getName());
        entity.setDescription(task.getDescription());
        String assigneeId = task.getAssignee() == null ? null : task.getAssignee().id();
        entity.setAssigneeId(assigneeId);
        // Keep the read-only association in step, so the saved task maps back with the right name
        entity.setAssignee(assigneeId == null ? null : users.findById(assigneeId));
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
        // "left join fetch" loads the assignees in the same query (no N+1); unassigned tasks stay in the list
        return repository.list("from TaskEntity t left join fetch t.assignee where t.useCaseId = ?1 order by t.id", useCaseId)
                .stream()
                .map(TaskPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public void unassignInProject(Integer projectId, String userId) {
        repository.update(
                "assigneeId = null where assigneeId = ?1"
                        + " and useCaseId in (select u.id from UseCaseEntity u where u.projectId = ?2)",
                userId, projectId);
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
                entity.getAssignee() == null ? null : UserPersistenceAdapter.toDomain(entity.getAssignee()),
                entity.getProgress(),
                entity.getColor(),
                List.of(entity.getTags()),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
