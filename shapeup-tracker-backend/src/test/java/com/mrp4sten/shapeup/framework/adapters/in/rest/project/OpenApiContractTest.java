package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mrp4sten.shapeup.domain.model.Project;
import com.mrp4sten.shapeup.framework.adapters.in.rest.model.CreateProjectRequest;
import org.junit.jupiter.api.Test;

/** The contract and the domain both state the validation limits. This keeps them from drifting apart. */
class OpenApiContractTest {

    @Test
    void contractLimitsMatchDomainRules() throws Exception {
        String yaml;
        try (var in = getClass().getResourceAsStream("/META-INF/openapi.yaml")) {
            yaml = new String(in.readAllBytes());
        }

        assertTrue(yaml.contains("maxLength: " + Project.MAX_NAME_LENGTH));
        assertTrue(yaml.contains("minimum: " + Project.MIN_APPETITE_WEEKS));
        assertTrue(yaml.contains("maximum: " + Project.MAX_APPETITE_WEEKS));
        assertTrue(yaml.contains("Defaults to " + Project.DEFAULT_APPETITE_WEEKS));
    }

    @Test
    void generatedModelIsAvailable() throws Exception {
        assertEquals(Integer.class, CreateProjectRequest.class.getMethod("getAppetiteWeeks").getReturnType());
    }
}
