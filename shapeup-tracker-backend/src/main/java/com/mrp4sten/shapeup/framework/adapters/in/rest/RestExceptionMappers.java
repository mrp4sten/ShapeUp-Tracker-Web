package com.mrp4sten.shapeup.framework.adapters.in.rest;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import com.mrp4sten.shapeup.domain.exception.AccessDeniedException;
import com.mrp4sten.shapeup.domain.exception.ConflictException;
import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import com.mrp4sten.shapeup.domain.exception.NotFoundException;
import com.mrp4sten.shapeup.domain.exception.PdfGenerationException;
import com.mrp4sten.shapeup.framework.adapters.in.rest.mapper.ProjectRestMapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class RestExceptionMappers {

    private static final Pattern MISSING_PROPERTY = Pattern.compile("Missing required creator property '([^']+)'");

    @ServerExceptionMapper
    public Response notFound(NotFoundException exception) {
        return error(Response.Status.NOT_FOUND, exception);
    }

    @ServerExceptionMapper
    public Response forbidden(AccessDeniedException exception) {
        return error(Response.Status.FORBIDDEN, exception);
    }

    @ServerExceptionMapper
    public Response conflict(ConflictException exception) {
        return error(Response.Status.CONFLICT, exception);
    }

    @ServerExceptionMapper
    public Response invalid(InvalidDataException exception) {
        return error(Response.Status.BAD_REQUEST, exception);
    }

    @ServerExceptionMapper
    public Response pdfUnavailable(PdfGenerationException exception) {
        return error(Response.Status.SERVICE_UNAVAILABLE, exception);
    }

    /** Generated DTOs declare required fields, so Jackson rejects a missing one before the domain runs. */
    @ServerExceptionMapper
    public Response unreadableBody(MismatchedInputException exception) {
        Matcher missing = MISSING_PROPERTY.matcher(String.valueOf(exception.getOriginalMessage()));
        String message = missing.find() ? missing.group(1) + " is required" : "Request body is malformed";
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(ProjectRestMapper.toError(message))
                .build();
    }

    private static Response error(Response.Status status, RuntimeException exception) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(ProjectRestMapper.toError(exception.getMessage()))
                .build();
    }
}
