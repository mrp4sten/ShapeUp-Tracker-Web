package com.mrp4sten.shapeup.application.ports.in;

import java.util.List;

import com.mrp4sten.shapeup.domain.model.Pitch;
import com.mrp4sten.shapeup.domain.model.Project;

public interface ProjectUseCase {

    Project create(String name, Integer appetiteWeeks);

    Project getById(Integer id);

    /** The projects of the current user. */
    List<Project> getAll();

    Project update(Integer id, String name, Integer appetiteWeeks);

    Project updatePitch(Integer id, Pitch pitch);

    void delete(Integer id);
}
