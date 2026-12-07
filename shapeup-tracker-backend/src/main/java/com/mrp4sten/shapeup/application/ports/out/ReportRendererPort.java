package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.ProjectReport;

public interface ReportRendererPort {

    /** Returns the report as LaTeX source. */
    String render(ProjectReport report);
}
