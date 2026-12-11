package com.mrp4sten.shapeup.framework.adapters.in.rest.task;

import com.mrp4sten.shapeup.application.ports.in.TaskUseCase;
import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import com.mrp4sten.shapeup.domain.model.Task;
import com.mrp4sten.shapeup.framework.adapters.in.rest.RequestBodies;
import com.mrp4sten.shapeup.framework.adapters.in.rest.api.TasksApi;
import com.mrp4sten.shapeup.framework.adapters.in.rest.mapper.TaskRestMapper;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.TaskProgressRequest;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.TaskRequest;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import lombok.RequiredArgsConstructor;

/** Implements the contract generated from src/main/openapi/openapi.yaml. */
@RequiredArgsConstructor
public class TaskController implements TasksApi {

    private final TaskUseCase tasks;

    @Context
    UriInfo uriInfo;

    @Override
    public Response createTask(Integer useCaseId, TaskRequest request) {
        RequestBodies.require(request);
        Task created = tasks.create(useCaseId, request.getName(), request.getDescription(), request.getAssigneeId(),
                request.getTags());
        URI location = uriInfo.getBaseUriBuilder().path("tasks").path(created.getId().toString()).build();
        return Response.created(location).entity(TaskRestMapper.toResponse(created)).build();
    }

    @Override
    public Response listTasks(Integer useCaseId) {
        return Response.ok(tasks.getAllByUseCase(useCaseId).stream().map(TaskRestMapper::toResponse).toList()).build();
    }

    @Override
    public Response getTask(Integer id) {
        return Response.ok(TaskRestMapper.toResponse(tasks.getById(id))).build();
    }

    @Override
    public Response updateTask(Integer id, TaskRequest request) {
        RequestBodies.require(request);
        Task updated = tasks.update(id, request.getName(), request.getDescription(), request.getAssigneeId(),
                request.getTags());
        return Response.ok(TaskRestMapper.toResponse(updated)).build();
    }

    @Override
    public Response updateTaskProgress(Integer id, TaskProgressRequest request) {
        RequestBodies.require(request);
        if (request.getProgress() == null) {
            throw new InvalidDataException("progress is required");
        }
        Task updated = tasks.updateProgress(id, request.getProgress());
        return Response.ok(TaskRestMapper.toResponse(updated)).build();
    }

    @Override
    public Response deleteTask(Integer id) {
        tasks.delete(id);
        return Response.noContent().build();
    }
}
