package com.mrp4sten.shapeup.framework.adapters.in.rest.mapper;

import com.mrp4sten.shapeup.domain.model.UseCase;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.UseCaseRequest;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.UseCaseResponse;
import lombok.experimental.UtilityClass;

/** Maps the domain to the DTOs generated from the OpenAPI contract. */
@UtilityClass
public class UseCaseRestMapper {

    public static UseCase.Details toDetails(UseCaseRequest request) {
        return UseCase.Details.of(
                request.getName(),
                request.getActors(),
                request.getScope(),
                request.getLevel(),
                request.getFlowPreconditions(),
                request.getFlowPostconditions(),
                request.getFlowBriefCourseAction(),
                request.getEffortTimeHours())
                .withTags(request.getTags());
    }

    public static UseCaseResponse toResponse(UseCase useCase) {
        UseCase.Details details = useCase.getDetails();
        return new UseCaseResponse(
                useCase.getId(),
                useCase.getProjectId(),
                details.name(),
                details.actors(),
                details.scope(),
                details.level(),
                details.flowPreconditions(),
                details.flowPostconditions(),
                details.flowBriefCourseAction(),
                details.effortTimeHours(),
                details.tags(),
                useCase.getCreatedAt(),
                useCase.getUpdatedAt());
    }
}
