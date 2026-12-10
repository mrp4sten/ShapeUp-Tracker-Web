package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.TaskUseCase;
import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.TaskNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.Permission;
import com.mrp4sten.shapeup.domain.model.Task;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class TaskService implements TaskUseCase {

    private final TaskRepositoryPort repository;
    private final ProjectAccess access;

    @Override
    @Transactional
    public Task create(Integer useCaseId, String name, String description, String assignedTo, List<String> tags) {
        access.requireForUseCase(useCaseId, Permission.EDIT);
        Task task = Task.create(useCaseId, name, description, assignedTo);
        task.tag(tags);
        return repository.save(task);
    }

    @Override
    public Task getById(Integer id) {
        return find(id, Permission.READ);
    }

    @Override
    public List<Task> getAllByUseCase(Integer useCaseId) {
        access.requireForUseCase(useCaseId, Permission.READ);
        return repository.findAllByUseCaseId(useCaseId);
    }

    @Override
    @Transactional
    public Task update(Integer id, String name, String description, String assignedTo, List<String> tags) {
        Task task = find(id, Permission.EDIT);
        task.update(name, description, assignedTo);
        task.tag(tags);
        return repository.save(task);
    }

    @Override
    @Transactional
    public Task updateProgress(Integer id, int progress) {
        Task task = find(id, Permission.EDIT);
        task.updateProgress(progress);
        return repository.save(task);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        find(id, Permission.EDIT);
        repository.deleteById(id);
    }

    /** A task of a project the user cannot see answers "task not found", like a task that does not exist. */
    private Task find(Integer id, Permission permission) {
        Task task = repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
        try {
            access.requireForUseCase(task.getUseCaseId(), permission);
        } catch (UseCaseNotFoundException hidden) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }
}
