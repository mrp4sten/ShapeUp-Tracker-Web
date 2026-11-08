package com.mrp4sten.shapeup.framework.adapters.in.rest.usecase;

import com.mrp4sten.shapeup.application.ports.in.UseCaseUseCase;
import com.mrp4sten.shapeup.domain.model.UseCase;
import com.mrp4sten.shapeup.framework.adapters.in.rest.RequestBodies;
import com.mrp4sten.shapeup.framework.adapters.in.rest.api.UseCasesApi;
import com.mrp4sten.shapeup.framework.adapters.in.rest.mapper.UseCaseRestMapper;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.UseCaseRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import lombok.RequiredArgsConstructor;

/** Implements the contract generated from src/main/openapi/openapi.yaml. */
@RequiredArgsConstructor
public class UseCaseController implements UseCasesApi {

    private final UseCaseUseCase useCases;

    @Context
    UriInfo uriInfo;

    @Override
    public Response createUseCase(Integer projectId, UseCaseRequest request) {
        UseCase created = useCases.create(projectId, UseCaseRestMapper.toDetails(RequestBodies.require(request)));
        URI location = uriInfo.getBaseUriBuilder().path("use-cases").path(created.getId().toString()).build();
        return Response.created(location).entity(UseCaseRestMapper.toResponse(created)).build();
    }

    @Override
    public Response listUseCases(Integer projectId) {
        return Response.ok(useCases.getAllByProject(projectId).stream()
                .map(UseCaseRestMapper::toResponse)
                .toList()).build();
    }

    @Override
    public Response getUseCase(Integer id) {
        return Response.ok(UseCaseRestMapper.toResponse(useCases.getById(id))).build();
    }

    @Override
    public Response updateUseCase(Integer id, UseCaseRequest request) {
        UseCase updated = useCases.update(id, UseCaseRestMapper.toDetails(RequestBodies.require(request)));
        return Response.ok(UseCaseRestMapper.toResponse(updated)).build();
    }

    @Override
    public Response deleteUseCase(Integer id) {
        useCases.delete(id);
        return Response.noContent().build();
    }
}
