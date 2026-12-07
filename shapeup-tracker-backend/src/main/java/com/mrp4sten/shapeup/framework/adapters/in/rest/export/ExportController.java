package com.mrp4sten.shapeup.framework.adapters.in.rest.export;

import com.mrp4sten.shapeup.application.ports.in.ProjectExportUseCase;
import com.mrp4sten.shapeup.framework.adapters.in.rest.api.ExportApi;
import jakarta.ws.rs.core.Response;
import java.text.Normalizer;
import java.util.Locale;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ExportController implements ExportApi {

    private final ProjectExportUseCase exports;

    @Override
    public Response exportProjectLatex(Integer id) {
        return download(exports.latex(id), "application/x-tex; charset=utf-8", "tex");
    }

    @Override
    public Response exportProjectPdf(Integer id) {
        return download(exports.pdf(id), "application/pdf", "pdf");
    }

    private static Response download(ProjectExportUseCase.Export export, String type, String extension) {
        return Response.ok(export.content(), type)
                .header("Content-Disposition", "attachment; filename=\"" + fileName(export.projectName()) + "." + extension + "\"")
                .build();
    }

    /** Only ASCII letters, digits and dashes, so the name is safe in a header and on any file system. */
    static String fileName(String projectName) {
        String slug = Normalizer.normalize(projectName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return slug.isEmpty() ? "project" : slug;
    }
}
