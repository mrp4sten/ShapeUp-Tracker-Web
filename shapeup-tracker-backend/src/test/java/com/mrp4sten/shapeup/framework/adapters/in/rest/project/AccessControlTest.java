package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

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

/** Every call needs a user, and a user only ever sees their own projects, use cases and tasks. */
@QuarkusTest
class AccessControlTest {

    @Inject
    AgroalDataSource dataSource;

    @Test
    void requiresAuthentication() {
        given().when().get("/projects").then().statusCode(401);
        given().contentType(ContentType.JSON).body("{\"name\":\"P\"}").when().post("/projects").then().statusCode(401);
        given().when().get("/tasks/1").then().statusCode(401);
    }

    @Test
    void apiDocumentationStaysPublic() {
        given().when().get("/q/openapi").then().statusCode(200);
    }

    @Test
    @TestSecurity(user = "alice")
    void ownerSeesTheirProject() {
        int id = createAsAlice();

        given().when().get("/projects").then().statusCode(200).body("id", hasItem(id));
        given().when().get("/projects/" + id).then().statusCode(200);
    }

    @Test
    @TestSecurity(user = "bob")
    void otherUsersGet404ForEverythingBelowAProject() {
        int[] ids = createChainAsAlice();

        given().when().get("/projects").then().statusCode(200).body("id", not(hasItem(ids[0])));
        given().when().get("/projects/" + ids[0]).then().statusCode(404);
        given().contentType(ContentType.JSON).body("{\"name\":\"Mine\",\"appetiteWeeks\":1}")
                .when().put("/projects/" + ids[0]).then().statusCode(404);
        given().when().delete("/projects/" + ids[0]).then().statusCode(404);

        given().when().get("/projects/" + ids[0] + "/export/latex").then().statusCode(404);
        given().when().get("/projects/" + ids[0] + "/export/pdf").then().statusCode(404);

        given().when().get("/projects/" + ids[0] + "/use-cases").then().statusCode(404);
        given().when().get("/use-cases/" + ids[1]).then().statusCode(404);
        given().when().delete("/use-cases/" + ids[1]).then().statusCode(404);
        given().when().get("/use-cases/" + ids[1] + "/tasks").then().statusCode(404);

        given().when().get("/tasks/" + ids[2]).then().statusCode(404);
        given().contentType(ContentType.JSON).body("{\"progress\":50}")
                .when().put("/tasks/" + ids[2] + "/progress").then().statusCode(404);
        given().when().delete("/tasks/" + ids[2]).then().statusCode(404);

        given().when().get("/projects/" + ids[0] + "/adrs").then().statusCode(404);
        given().when().get("/adrs/" + ids[3]).then().statusCode(404);
        given().when().delete("/adrs/" + ids[3]).then().statusCode(404);
    }

    private int createAsAlice() {
        return given().contentType(ContentType.JSON).body("{\"name\":\"Alice's\"}")
                .when().post("/projects").then().statusCode(201).extract().path("id");
    }

    /** The test user is fixed per method, so alice's data is inserted with SQL while bob is the caller. */
    private int[] createChainAsAlice() {
        try {
            int project = insert("INSERT INTO objects.projects (owner_id, name) VALUES ('alice', 'Alice''s') RETURNING id");
            int useCase = insert("""
                    INSERT INTO objects.use_cases (name, actors, scope, level, flow_preconditions,
                        flow_postconditions, flow_brief_course_action, effort_time_hours, project_id)
                    VALUES ('UC', 'a', 's', 'l', 'p', 'q', 'c', 1, %d) RETURNING id""".formatted(project));
            int task = insert("INSERT INTO objects.tasks (name, color, use_case_id) VALUES ('T', '#3987e5', "
                    + useCase + ") RETURNING id");
            int adr = insert("""
                    INSERT INTO objects.adrs (project_id, number, title, status, decided_on, context, decision,
                        consequences)
                    VALUES (%d, 1, 'A', 'ACCEPTED', CURRENT_DATE, 'c', 'd', 'q') RETURNING id""".formatted(project));
            return new int[] {project, useCase, task, adr};
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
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
