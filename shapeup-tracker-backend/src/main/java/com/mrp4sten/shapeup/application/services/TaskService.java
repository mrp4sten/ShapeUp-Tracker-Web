package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.TaskUseCase;
import com.mrp4sten.shapeup.application.ports.out.TaskRepositoryPort;
import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.TaskNotFoundException;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.Task;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class TaskService implements TaskUseCase {

    private final TaskRepositoryPort repository;
    private final UseCaseRepositoryPort useCases;

    @Override
    @Transactional
    public Task create(Integer useCaseId, String name, String description, String assignedTo) {
        requireUseCase(useCaseId);
        return repository.save(Task.create(useCaseId, name, description, assignedTo));
    }

    @Override
    public Task getById(Integer id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    public List<Task> getAllByUseCase(Integer useCaseId) {
        requireUseCase(useCaseId);
        return repository.findAllByUseCaseId(useCaseId);
    }

    @Override
    @Transactional
    public Task update(Integer id, String name, String description, String assignedTo) {
        Task task = getById(id);
        task.update(name, description, assignedTo);
        return repository.save(task);
    }

    @Override
    @Transactional
    public Task updateProgress(Integer id, int progress) {
        Task task = getById(id);
        task.updateProgress(progress);
        return repository.save(task);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }

    private void requireUseCase(Integer useCaseId) {
        if (useCases.findById(useCaseId).isEmpty()) {
            throw new UseCaseNotFoundException(useCaseId);
        }
    }
}
