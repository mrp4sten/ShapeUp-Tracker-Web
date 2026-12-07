package com.mrp4sten.shapeup.framework.adapters.in.rest.mapper;

import com.mrp4sten.shapeup.domain.model.Adr;
import com.mrp4sten.shapeup.domain.model.AdrStatus;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.AdrRequest;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.AdrResponse;
import lombok.experimental.UtilityClass;

/** Maps the domain to the DTOs generated from the OpenAPI contract. */
@UtilityClass
public class AdrRestMapper {

    public static Adr.Details toDetails(AdrRequest request) {
        return Adr.Details.of(
                request.getTitle(),
                request.getStatus() == null ? null : AdrStatus.valueOf(request.getStatus().name()),
                request.getDecidedOn(),
                request.getContext(),
                request.getDecision(),
                request.getConsequences(),
                request.getSupersededById());
    }

    public static AdrResponse toResponse(Adr adr) {
        Adr.Details details = adr.getDetails();
        var response = new AdrResponse(
                adr.getId(),
                adr.getProjectId(),
                adr.getNumber(),
                details.title(),
                com.mrp4sten.shapeup.framework.adapters.in.rest.model.AdrStatus.valueOf(details.status().name()),
                details.decidedOn(),
                details.context(),
                details.decision(),
                details.consequences(),
                adr.getCreatedAt(),
                adr.getUpdatedAt());
        response.setSupersededById(details.supersededById());
        return response;
    }
}
