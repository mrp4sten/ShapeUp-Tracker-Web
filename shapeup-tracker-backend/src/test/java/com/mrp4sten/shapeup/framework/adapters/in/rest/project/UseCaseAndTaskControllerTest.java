package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@QuarkusTest
@TestSecurity(user = "alice")
class UseCaseAndTaskControllerTest {

    private static String useCaseBody(String name, int hours) {
        return """
                {"name":"%s","actors":"Customer","scope":"Billing","level":"User goal",
                 "flowPreconditions":"pre","flowPostconditions":"post","flowBriefCourseAction":"course",
                 "effortTimeHours":%d}""".formatted(name, hours);
    }

    @Test
    void createsUseCaseInProject() {
        int projectId = createProject();

        given().contentType(ContentType.JSON).body(useCaseBody("  Pay invoice  ", 16))
                .when().post("/projects/" + projectId + "/use-cases")
                .then().statusCode(201)
                .header("Location", matchesPattern(".*/use-cases/\\d+$"))
                .body("id", notNullValue())
                .body("projectId", equalTo(projectId))
                .body("name", equalTo("Pay invoice"))
                .body("effortTimeHours", equalTo(16))
                .body("createdAt", notNullValue());
    }

    @Test
    void listsUseCasesOfProjectOnly() {
        int projectId = createProject();
        int other = createProject();
        createUseCase(projectId, "First");
        createUseCase(projectId, "Second");
        createUseCase(other, "Elsewhere");

        given().when().get("/projects/" + projectId + "/use-cases")
                .then().statusCode(200)
                .body("name", contains("First", "Second"));
    }

    @Test
    void getsUpdatesAndDeletesUseCase() {
        int id = createUseCase(createProject(), "Before");

        given().when().get("/use-cases/" + id).then().statusCode(200).body("name", equalTo("Before"));

        given().contentType(ContentType.JSON).body(useCaseBody("After", 3))
                .when().put("/use-cases/" + id)
                .then().statusCode(200)
                .body("name", equalTo("After"))
                .body("effortTimeHours", equalTo(3));

        given().when().delete("/use-cases/" + id).then().statusCode(204);
        given().when().get("/use-cases/" + id).then().statusCode(404);
    }

    @Test
    void storesTagsOfUseCasesAndTasks() {
        int useCaseId = createUseCase(createProject(), "Tagged");
        String tagged = useCaseBody("Tagged", 2).replace("}", ",\"tags\":[\" API \",\"api\",\"UI\"]}");

        given().contentType(ContentType.JSON).body(tagged).when().put("/use-cases/" + useCaseId)
                .then().statusCode(200).body("tags", contains("api", "ui"));
        given().when().get("/use-cases/" + useCaseId).then().body("tags", contains("api", "ui"));

        int taskId = given().contentType(ContentType.JSON).body("{\"name\":\"T\",\"tags\":[\"Bug\"]}")
                .when().post("/use-cases/" + useCaseId + "/tasks")
                .then().statusCode(201).extract().path("id");
        given().when().get("/tasks/" + taskId).then().body("tags", contains("bug"));
    }

    @Test
    void returns404ForUnknownParents() {
        given().contentType(ContentType.JSON).body(useCaseBody("X", 1))
                .when().post("/projects/999999/use-cases")
                .then().statusCode(404).body("message", equalTo("Project 999999 not found"));
        given().when().get("/projects/999999/use-cases").then().statusCode(404);
        given().when().get("/use-cases/999999").then().statusCode(404)
                .body("message", equalTo("Use case 999999 not found"));
        given().when().delete("/use-cases/999999").then().statusCode(404);
        given().contentType(ContentType.JSON).body("{\"name\":\"T\"}")
                .when().post("/use-cases/999999/tasks")
                .then().statusCode(404).body("message", equalTo("Use case 999999 not found"));
        given().when().get("/tasks/999999").then().statusCode(404)
                .body("message", equalTo("Task 999999 not found"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\":\"n\"}",
            "{\"name\":\" \",\"actors\":\"a\",\"scope\":\"s\",\"level\":\"l\",\"flowPreconditions\":\"p\","
                    + "\"flowPostconditions\":\"q\",\"flowBriefCourseAction\":\"c\",\"effortTimeHours\":1}",
            "{\"name\":\"n\",\"actors\":\"a\",\"scope\":\"s\",\"level\":\"l\",\"flowPreconditions\":\"p\","
                    + "\"flowPostconditions\":\"q\",\"flowBriefCourseAction\":\"c\",\"effortTimeHours\":0}"
    })
    void rejectsInvalidUseCase(String body) {
        int projectId = createProject();

        given().contentType(ContentType.JSON).body(body)
                .when().post("/projects/" + projectId + "/use-cases")
                .then().statusCode(400).body("message", notNullValue());
    }

    @Test
    void rejectsMissingBodies() {
        int useCaseId = createUseCase(createProject(), "UC");

        given().contentType(ContentType.JSON).when().post("/use-cases/" + useCaseId + "/tasks").then().statusCode(400);
        given().contentType(ContentType.JSON).when().put("/use-cases/" + useCaseId).then().statusCode(400);
    }

    @Test
    void createsAndReadsTask() {
        int useCaseId = createUseCase(createProject(), "UC");

        given().contentType(ContentType.JSON)
                .body("{\"name\":\" Build form \",\"description\":\"Fields\",\"assigneeId\":\"alice\"}")
                .when().post("/use-cases/" + useCaseId + "/tasks")
                .then().statusCode(201)
                .header("Location", matchesPattern(".*/tasks/\\d+$"))
                .body("useCaseId", equalTo(useCaseId))
                .body("name", equalTo("Build form"))
                .body("assignee.id", equalTo("alice"))
                .body("progress", equalTo(0))
                .body("color", matchesPattern("^#[0-9a-f]{6}$"));

        given().when().get("/use-cases/" + useCaseId + "/tasks")
                .then().statusCode(200).body("name", contains("Build form"));
    }

    @Test
    void taskOptionalFieldsCanBeCleared() {
        int id = createTask(createUseCase(createProject(), "UC"), "Before");

        given().contentType(ContentType.JSON).body("{\"name\":\"After\"}")
                .when().put("/tasks/" + id)
                .then().statusCode(200)
                .body("name", equalTo("After"))
                .body("description", nullValue())
                .body("assignee", nullValue());

        given().when().delete("/tasks/" + id).then().statusCode(204);
        given().when().get("/tasks/" + id).then().statusCode(404);
    }

    @Test
    void progressIsStoredAndSurvivesEditing() {
        int id = createTask(createUseCase(createProject(), "UC"), "Before");
        String color = given().when().get("/tasks/" + id).then().extract().path("color");

        given().contentType(ContentType.JSON).body("{\"progress\":100}")
                .when().put("/tasks/" + id + "/progress")
                .then().statusCode(200).body("progress", equalTo(100));

        given().contentType(ContentType.JSON).body("{\"name\":\"After\"}")
                .when().put("/tasks/" + id)
                .then().statusCode(200)
                .body("progress", equalTo(100))
                .body("color", equalTo(color));

        given().when().get("/tasks/" + id).then().body("progress", equalTo(100));
    }

    @Test
    void rejectsInvalidProgress() {
        int id = createTask(createUseCase(createProject(), "UC"), "T");

        for (String body : new String[] {"{\"progress\":101}", "{\"progress\":-1}", "{}"}) {
            given().contentType(ContentType.JSON).body(body)
                    .when().put("/tasks/" + id + "/progress").then().statusCode(400);
        }
        given().contentType(ContentType.JSON).when().put("/tasks/" + id + "/progress").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{\"progress\":10}")
                .when().put("/tasks/999999/progress").then().statusCode(404);
    }

    @Test
    void rejectsInvalidTask() {
        int useCaseId = createUseCase(createProject(), "UC");

        given().contentType(ContentType.JSON).body("{\"description\":\"no name\"}")
                .when().post("/use-cases/" + useCaseId + "/tasks").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{\"name\":\"" + "a".repeat(101) + "\"}")
                .when().post("/use-cases/" + useCaseId + "/tasks").then().statusCode(400);
    }

    @Test
    void deletingProjectCascadesToUseCasesAndTasks() {
        int projectId = createProject();
        int useCaseId = createUseCase(projectId, "UC");
        int taskId = createTask(useCaseId, "T");

        given().when().delete("/projects/" + projectId).then().statusCode(204);

        given().when().get("/use-cases/" + useCaseId).then().statusCode(404);
        given().when().get("/tasks/" + taskId).then().statusCode(404);
    }

    @Test
    void deletingUseCaseCascadesToTasks() {
        int useCaseId = createUseCase(createProject(), "UC");
        int taskId = createTask(useCaseId, "T");

        given().when().delete("/use-cases/" + useCaseId).then().statusCode(204);

        given().when().get("/tasks/" + taskId).then().statusCode(404);
    }

    private int createProject() {
        return given().contentType(ContentType.JSON).body("{\"name\":\"P\"}")
                .when().post("/projects").then().statusCode(201).extract().path("id");
    }

    private int createUseCase(int projectId, String name) {
        return given().contentType(ContentType.JSON).body(useCaseBody(name, 8))
                .when().post("/projects/" + projectId + "/use-cases")
                .then().statusCode(201).extract().path("id");
    }

    private int createTask(int useCaseId, String name) {
        return given().contentType(ContentType.JSON)
                .body("{\"name\":\"" + name + "\",\"description\":\"d\",\"assigneeId\":\"alice\"}")
                .when().post("/use-cases/" + useCaseId + "/tasks")
                .then().statusCode(201).extract().path("id");
    }
}
