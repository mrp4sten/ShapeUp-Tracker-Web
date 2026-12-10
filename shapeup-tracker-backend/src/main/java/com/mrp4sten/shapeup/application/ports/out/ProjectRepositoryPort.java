package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.Project;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProjectRepositoryPort {

    Project save(Project project);

    Optional<Project> findById(Integer id);

    /** The projects with these ids, ordered by id. Unknown ids are skipped. */
    List<Project> findAllByIds(Collection<Integer> ids);

    /** Returns true if a project was deleted, false if the id does not exist. */
    boolean deleteById(Integer id);
}
