package com.mrp4sten.shapeup.framework.adapters.in.rest.mapper;

import com.mrp4sten.shapeup.domain.model.Project;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.ErrorResponse;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.ProjectResponse;
import lombok.experimental.UtilityClass;

/** Maps the domain to the DTOs generated from the OpenAPI contract. */
@UtilityClass
public class ProjectRestMapper {

    public static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getAppetiteWeeks(),
                project.getCreatedAt(),
                project.getUpdatedAt());
    }

    public static ErrorResponse toError(String message) {
        return new ErrorResponse(message);
    }
}
