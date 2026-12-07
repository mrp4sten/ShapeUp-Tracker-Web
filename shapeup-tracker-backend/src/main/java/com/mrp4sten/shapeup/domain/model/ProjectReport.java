package com.mrp4sten.shapeup.domain.model;

import java.util.List;

/** Everything needed to document a project: its use cases, each with its tasks. */
public record ProjectReport(Project project, List<Section> sections) {

    public record Section(UseCase useCase, List<Task> tasks) {}
}
