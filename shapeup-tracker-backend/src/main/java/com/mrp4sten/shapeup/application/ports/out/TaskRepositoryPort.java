package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepositoryPort {

    Task save(Task task);

    Optional<Task> findById(Integer id);

    List<Task> findAllByUseCaseId(Integer useCaseId);

    /** Returns true if a task was deleted, false if the id does not exist. */
    boolean deleteById(Integer id);
}
