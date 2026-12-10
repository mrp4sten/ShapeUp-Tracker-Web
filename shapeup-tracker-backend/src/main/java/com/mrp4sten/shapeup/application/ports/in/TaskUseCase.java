package com.mrp4sten.shapeup.application.ports.in;

import com.mrp4sten.shapeup.domain.model.Task;
import java.util.List;

public interface TaskUseCase {

    Task create(Integer useCaseId, String name, String description, String assignedTo, List<String> tags);

    Task getById(Integer id);

    List<Task> getAllByUseCase(Integer useCaseId);

    Task update(Integer id, String name, String description, String assignedTo, List<String> tags);

    /** Sets the task's progress (0–100). Reaching 100 completes it. */
    Task updateProgress(Integer id, int progress);

    void delete(Integer id);
}
