package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.AdrUseCase;
import com.mrp4sten.shapeup.application.ports.in.ProjectExportUseCase;
import com.mrp4sten.shapeup.application.ports.in.ProjectUseCase;
import com.mrp4sten.shapeup.application.ports.in.TaskUseCase;
import com.mrp4sten.shapeup.application.ports.in.UseCaseUseCase;
import com.mrp4sten.shapeup.application.ports.out.PdfCompilerPort;
import com.mrp4sten.shapeup.application.ports.out.ReportRendererPort;
import com.mrp4sten.shapeup.domain.model.Project;
import com.mrp4sten.shapeup.domain.model.ProjectReport;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;

/** Reads through the other use cases, so their access rules apply to exports too: any member may export. */
@ApplicationScoped
@RequiredArgsConstructor
public class ProjectExportService implements ProjectExportUseCase {

    private final ProjectUseCase projects;
    private final UseCaseUseCase useCases;
    private final TaskUseCase tasks;
    private final AdrUseCase adrs;
    private final ReportRendererPort renderer;
    private final PdfCompilerPort compiler;

    @Override
    public Export latex(Integer projectId) {
        ProjectReport report = report(projectId);
        return new Export(report.project().getName(), renderer.render(report).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Export pdf(Integer projectId) {
        ProjectReport report = report(projectId);
        return new Export(report.project().getName(), compiler.compile(renderer.render(report)));
    }

    private ProjectReport report(Integer projectId) {
        Project project = projects.getById(projectId).project();
        var sections = useCases.getAllByProject(projectId).stream()
                .map(useCase -> new ProjectReport.Section(useCase, tasks.getAllByUseCase(useCase.getId())))
                .toList();
        return new ProjectReport(project, sections, adrs.getAllByProject(projectId));
    }
}
