package com.mrp4sten.shapeup.framework.adapters.in.rest.adr;

import com.mrp4sten.shapeup.application.ports.in.AdrUseCase;
import com.mrp4sten.shapeup.domain.model.Adr;
import com.mrp4sten.shapeup.framework.adapters.in.rest.RequestBodies;
import com.mrp4sten.shapeup.framework.adapters.in.rest.api.AdrsApi;
import com.mrp4sten.shapeup.framework.adapters.in.rest.mapper.AdrRestMapper;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.AdrRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import lombok.RequiredArgsConstructor;

/** Implements the contract generated from src/main/openapi/openapi.yaml. */
@RequiredArgsConstructor
public class AdrController implements AdrsApi {

    private final AdrUseCase adrs;

    @Context
    UriInfo uriInfo;

    @Override
    public Response createAdr(Integer projectId, AdrRequest request) {
        Adr created = adrs.create(projectId, AdrRestMapper.toDetails(RequestBodies.require(request)));
        URI location = uriInfo.getBaseUriBuilder().path("adrs").path(created.getId().toString()).build();
        return Response.created(location).entity(AdrRestMapper.toResponse(created)).build();
    }

    @Override
    public Response listAdrs(Integer projectId) {
        return Response.ok(adrs.getAllByProject(projectId).stream()
                .map(AdrRestMapper::toResponse)
                .toList()).build();
    }

    @Override
    public Response getAdr(Integer id) {
        return Response.ok(AdrRestMapper.toResponse(adrs.getById(id))).build();
    }

    @Override
    public Response updateAdr(Integer id, AdrRequest request) {
        Adr updated = adrs.update(id, AdrRestMapper.toDetails(RequestBodies.require(request)));
        return Response.ok(AdrRestMapper.toResponse(updated)).build();
    }

    @Override
    public Response deleteAdr(Integer id) {
        adrs.delete(id);
        return Response.noContent().build();
    }
}
