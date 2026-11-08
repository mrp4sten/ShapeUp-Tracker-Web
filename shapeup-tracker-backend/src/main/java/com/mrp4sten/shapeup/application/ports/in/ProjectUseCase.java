package com.mrp4sten.shapeup.application.ports.in;

import java.util.List;

import com.mrp4sten.shapeup.domain.model.Project;

public interface ProjectUseCase {

    Project create(String name, Integer appetiteWeeks);

    Project getById(Integer id);

    List<Project> getAll();

    Project update(Integer id, String name, Integer appetiteWeeks);

    void delete(Integer id);
}
