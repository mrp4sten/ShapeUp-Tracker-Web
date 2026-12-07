package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestSecurity(user = "alice")
class ExportControllerTest {

    @Test
    void downloadsTheProjectAsLatex() {
        int project = createProject("Facturación 2.0");
        given().contentType(ContentType.JSON).body("""
                {"name":"Pay invoice","actors":"Customer","scope":"s","level":"l","flowPreconditions":"p",
                 "flowPostconditions":"q","flowBriefCourseAction":"c","effortTimeHours":3}""")
                .when().post("/projects/" + project + "/use-cases").then().statusCode(201);

        given().when().get("/projects/" + project + "/export/latex")
                .then().statusCode(200)
                .contentType(containsString("application/x-tex"))
                .header("Content-Disposition", equalTo("attachment; filename=\"facturacion-2-0.tex\""))
                .body(containsString("Facturación 2.0"))
                .body(containsString("\\section{Pay invoice}"));
    }

    @Test
    void reportsWhenPdfCannotBeGenerated() {
        int project = createProject("P");

        given().when().get("/projects/" + project + "/export/pdf")
                .then().statusCode(503)
                .body("message", containsString("XeLaTeX"));
    }

    @Test
    void unknownProjectIs404() {
        given().when().get("/projects/999999/export/latex").then().statusCode(404);
        given().when().get("/projects/999999/export/pdf").then().statusCode(404);
    }

    private int createProject(String name) {
        return given().contentType(ContentType.JSON).body("{\"name\":\"" + name + "\"}")
                .when().post("/projects").then().statusCode(201).extract().path("id");
    }
}
