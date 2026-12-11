package com.mrp4sten.shapeup.framework.adapters.in.rest.mapper;

import com.mrp4sten.shapeup.domain.model.Task;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.TaskResponse;
import lombok.experimental.UtilityClass;

/** Maps the domain to the DTOs generated from the OpenAPI contract. */
@UtilityClass
public class TaskRestMapper {

    public static TaskResponse toResponse(Task task) {
        return new TaskResponse(
                        task.getId(),
                        task.getUseCaseId(),
                        task.getName(),
                        task.getProgress(),
                        task.getColor(),
                        task.getTags(),
                        task.getCreatedAt(),
                        task.getUpdatedAt())
                .description(task.getDescription())
                .assignee(task.getAssignee() == null ? null : MemberRestMapper.toResponse(task.getAssignee()));
    }
}
