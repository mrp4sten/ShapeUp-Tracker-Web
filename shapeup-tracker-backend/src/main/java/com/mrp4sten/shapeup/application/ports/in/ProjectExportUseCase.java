package com.mrp4sten.shapeup.application.ports.in;

public interface ProjectExportUseCase {

    /** A generated document and the name of the project it describes. */
    record Export(String projectName, byte[] content) {}

    /** The project's use cases as LaTeX source (UTF-8). */
    Export latex(Integer projectId);

    /** The same document compiled to PDF. */
    Export pdf(Integer projectId);
}
