package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestSecurity(user = "alice")
class AdrControllerTest {

    @Test
    void numbersAdrsInsideEachProject() {
        int project = createProject();
        int other = createProject();

        create(project, body("First", "ACCEPTED", null)).statusCode(201)
                .header("Location", containsString("/adrs/"))
                .body("number", equalTo(1), "status", equalTo("ACCEPTED"), "decidedOn", equalTo("2026-01-15"));
        create(project, body("Second", "PROPOSED", null)).statusCode(201).body("number", equalTo(2));
        create(other, body("Elsewhere", "PROPOSED", null)).statusCode(201).body("number", equalTo(1));

        given().when().get("/projects/" + project + "/adrs").then().statusCode(200)
                .body("title", contains("First", "Second"));
    }

    @Test
    void supersedesAnAdrAndForgetsTheLinkWhenTheReplacementIsDeleted() {
        int project = createProject();
        int old = id(create(project, body("Old", "ACCEPTED", null)));
        int replacement = id(create(project, body("New", "ACCEPTED", null)));

        given().contentType(ContentType.JSON).body(body("Old", "SUPERSEDED", replacement))
                .when().put("/adrs/" + old).then().statusCode(200)
                .body("number", equalTo(1), "supersededById", equalTo(replacement));

        given().when().delete("/adrs/" + replacement).then().statusCode(204);
        given().when().get("/adrs/" + old).then().statusCode(200).body("supersededById", nullValue());
    }

    @Test
    void rejectsInvalidData() {
        int project = createProject();
        int id = id(create(project, body("A", "ACCEPTED", null)));
        int foreign = id(create(createProject(), body("B", "ACCEPTED", null)));

        create(project, body(" ", "ACCEPTED", null)).statusCode(400).body("message", equalTo("title is required"));
        create(project, body("A", "MAYBE", null)).statusCode(400);
        create(project, body("A", "ACCEPTED", id)).statusCode(400).body("message", endsWith("SUPERSEDED"));
        create(project, body("A", "SUPERSEDED", foreign)).statusCode(400).body("message", endsWith("same project"));
        given().contentType(ContentType.JSON).body(body("A", "SUPERSEDED", id))
                .when().put("/adrs/" + id).then().statusCode(400).body("message", endsWith("itself"));
    }

    @Test
    void deletingTheProjectDeletesItsAdrs() {
        int project = createProject();
        int old = id(create(project, body("Old", "ACCEPTED", null)));
        int replacement = id(create(project, body("New", "ACCEPTED", null)));
        given().contentType(ContentType.JSON).body(body("Old", "SUPERSEDED", replacement))
                .when().put("/adrs/" + old).then().statusCode(200);

        given().when().delete("/projects/" + project).then().statusCode(204);
        given().when().get("/adrs/" + old).then().statusCode(404);
    }

    private static int createProject() {
        return given().contentType(ContentType.JSON).body("{\"name\":\"P\"}")
                .when().post("/projects").then().statusCode(201).extract().path("id");
    }

    private static ValidatableResponse create(int project, String body) {
        return given().contentType(ContentType.JSON).body(body)
                .when().post("/projects/" + project + "/adrs").then();
    }

    private static int id(ValidatableResponse response) {
        return response.statusCode(201).extract().path("id");
    }

    private static String body(String title, String status, Integer supersededById) {
        return """
                {"title":"%s","status":"%s","decidedOn":"2026-01-15","context":"c","decision":"d",
                 "consequences":"q","supersededById":%s}""".formatted(title, status, supersededById);
    }
}
