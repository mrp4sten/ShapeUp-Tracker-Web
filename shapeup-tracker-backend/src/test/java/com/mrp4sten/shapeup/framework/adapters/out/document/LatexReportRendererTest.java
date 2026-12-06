package com.mrp4sten.shapeup.framework.adapters.out.document;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mrp4sten.shapeup.domain.model.Project;
import com.mrp4sten.shapeup.domain.model.ProjectReport;
import com.mrp4sten.shapeup.domain.model.Task;
import com.mrp4sten.shapeup.domain.model.UseCase;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class LatexReportRendererTest {

    private final LatexReportRenderer renderer = new LatexReportRenderer();

    private static Project project(String name) {
        return Project.restore(1, "alice", name, 6, Instant.EPOCH, Instant.EPOCH);
    }

    @Test
    void escapesEverySpecialCharacter() {
        assertEquals("\\textbackslash{}input\\{x\\} 100\\% \\$ \\& \\# a\\_b \\textasciitilde{}\\textasciicircum{}",
                LatexReportRenderer.escape("\\input{x} 100% $ & # a_b ~^"));
    }

    @Test
    void keepsDoubleHyphens() {
        assertEquals("-{}-{}help", LatexReportRenderer.escape("--help"));
    }

    @Test
    void userTextCannotInjectCommands() {
        var details = UseCase.Details.of("\\input{/etc/passwd}", "a", "s", "l", "pre", "post", "line one\n\nline two", 4);
        var useCase = UseCase.restore(1, 1, details, Instant.EPOCH, Instant.EPOCH);

        String latex = renderer.render(new ProjectReport(project("P"),
                List.of(new ProjectReport.Section(useCase, List.of()))));

        assertFalse(latex.contains("\\input{"));
        assertTrue(latex.contains("{}line one\n\n{}line two"));
        assertTrue(latex.contains("No tasks yet."));
    }

    @Test
    void listsTasksWithTheirProgress() {
        var details = UseCase.Details.of("Pay", "a", "s", "l", "pre", "post", "flow", 4);
        var useCase = UseCase.restore(1, 1, details, Instant.EPOCH, Instant.EPOCH);
        var task = Task.restore(1, 1, "Build form", "Fields", "Ana", 40, "#3987e5", Instant.EPOCH, Instant.EPOCH);

        String latex = renderer.render(new ProjectReport(project("Billing"),
                List.of(new ProjectReport.Section(useCase, List.of(task)))));

        assertTrue(latex.contains("\\section{Pay}"));
        assertTrue(latex.contains("{}Build form\\newline{\\small Fields} & Ana & 40\\% \\\\"));
        assertTrue(latex.contains("\\textbf{Estimated effort:} 4 h"));
    }

    @Test
    void handlesAProjectWithoutUseCases() {
        String latex = renderer.render(new ProjectReport(project("Empty"), List.of()));

        assertTrue(latex.contains("no use cases yet"));
        assertTrue(latex.endsWith("\\end{document}\n"));
    }
}
