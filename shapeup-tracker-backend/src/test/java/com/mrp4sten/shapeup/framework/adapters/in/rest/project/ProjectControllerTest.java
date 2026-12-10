package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@QuarkusTest
@TestSecurity(user = "alice")
class ProjectControllerTest {

    @Inject
    AgroalDataSource dataSource;

    @Test
    void createsProject() {
        given().contentType(ContentType.JSON).body("{\"name\":\"  Billing  \",\"appetiteWeeks\":4}")
                .when().post("/projects")
                .then().statusCode(201)
                .header("Location", matchesPattern(".*/projects/\\d+$"))
                .body("id", notNullValue())
                .body("name", equalTo("Billing"))
                .body("appetiteWeeks", equalTo(4))
                .body("createdAt", notNullValue())
                .body("updatedAt", notNullValue());
    }

    @Test
    void createsWithDefaultAppetite() {
        given().contentType(ContentType.JSON).body("{\"name\":\"Default\"}")
                .when().post("/projects")
                .then().statusCode(201)
                .body("appetiteWeeks", equalTo(6));
    }

    @Test
    void getsAndListsProject() {
        int id = create("Readable", 2);

        given().when().get("/projects/" + id)
                .then().statusCode(200)
                .body("name", equalTo("Readable"))
                .body("appetiteWeeks", equalTo(2));

        given().when().get("/projects")
                .then().statusCode(200)
                .body("id", hasItem(id));
    }

    @Test
    void updatesProject() {
        int id = create("Before", 2);

        given().contentType(ContentType.JSON).body("{\"name\":\"After\",\"appetiteWeeks\":3}")
                .when().put("/projects/" + id)
                .then().statusCode(200)
                .body("name", equalTo("After"))
                .body("appetiteWeeks", equalTo(3));

        given().when().get("/projects/" + id)
                .then().statusCode(200)
                .body("name", equalTo("After"))
                .body("appetiteWeeks", equalTo(3));
    }

    @Test
    void deletesProject() {
        int id = create("Doomed", 1);

        given().when().delete("/projects/" + id).then().statusCode(204);
        given().when().get("/projects/" + id).then().statusCode(404);
    }

    @Test
    void returns404ForUnknownProject() {
        String body = "{\"name\":\"Ghost\",\"appetiteWeeks\":1}";

        given().when().get("/projects/999999")
                .then().statusCode(404)
                .body("message", equalTo("Project 999999 not found"));
        given().contentType(ContentType.JSON).body(body).when().put("/projects/999999").then().statusCode(404);
        given().when().delete("/projects/999999").then().statusCode(404);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"appetiteWeeks\":6}",
            "{\"name\":\"   \",\"appetiteWeeks\":6}",
            "{\"name\":\"ok\",\"appetiteWeeks\":0}",
            "{\"name\":\"ok\",\"appetiteWeeks\":53}"
    })
    void rejectsInvalidCreate(String body) {
        given().contentType(ContentType.JSON).body(body)
                .when().post("/projects")
                .then().statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    void rejectsTooLongName() {
        given().contentType(ContentType.JSON).body("{\"name\":\"" + "a".repeat(101) + "\"}")
                .when().post("/projects")
                .then().statusCode(400);
    }

    @Test
    void rejectsMissingBody() {
        given().contentType(ContentType.JSON)
                .when().post("/projects")
                .then().statusCode(400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"name\":\"ok\"}", "{\"appetiteWeeks\":6}"})
    void updateRequiresBothFields(String body) {
        int id = create("Complete", 2);

        given().contentType(ContentType.JSON).body(body)
                .when().put("/projects/" + id)
                .then().statusCode(400);
    }

    @Test
    void readsDatabaseDefaultAppetite() throws SQLException {
        int id = ownedByAlice(insert("INSERT INTO objects.projects (name) VALUES ('From SQL') RETURNING id"));

        given().when().get("/projects/" + id)
                .then().statusCode(200)
                .body("appetiteWeeks", equalTo(6));
    }

    @Test
    void roundsPartialWeeksUp() throws SQLException {
        int id = ownedByAlice(insert("INSERT INTO objects.projects (name, appetite) VALUES ('Partial', INTERVAL '10 days') RETURNING id"));

        given().when().get("/projects/" + id)
                .then().statusCode(200)
                .body("appetiteWeeks", equalTo(2));
    }

    @Test
    void publishesApiDocumentation() {
        given().accept(ContentType.JSON).when().get("/q/openapi")
                .then().statusCode(200)
                .body("info.title", equalTo("Shape Up Tracker API"))
                .body("paths.'/projects'.post.responses.'201'.description", equalTo("Project created"))
                .body("paths.'/projects/{id}'.delete.responses.'404'.'$ref'", equalTo("#/components/responses/ProjectNotFound"))
                .body("components.responses.ProjectNotFound.description", equalTo("Project not found"));

        given().when().get("/q/swagger-ui/").then().statusCode(200);
    }

    private int create(String name, int weeks) {
        return given().contentType(ContentType.JSON)
                .body("{\"name\":\"" + name + "\",\"appetiteWeeks\":" + weeks + "}")
                .when().post("/projects")
                .then().statusCode(201)
                .extract().path("id");
    }

    private int ownedByAlice(int projectId) {
        return new TestData(dataSource).member(projectId, "alice", "OWNER");
    }

    private int insert(String sql) throws SQLException {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }
}
