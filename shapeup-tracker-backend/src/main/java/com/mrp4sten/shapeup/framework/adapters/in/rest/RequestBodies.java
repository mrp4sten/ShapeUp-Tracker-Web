package com.mrp4sten.shapeup.framework.adapters.in.rest;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import lombok.experimental.UtilityClass;

@UtilityClass
public class RequestBodies {

    /** An absent body arrives as null, so it is rejected here instead of failing later. */
    public static <T> T require(T request) {
        if (request == null) {
            throw new InvalidDataException("Request body is required");
        }
        return request;
    }
}
