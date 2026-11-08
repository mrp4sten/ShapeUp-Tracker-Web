package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.UseCase;
import java.util.List;
import java.util.Optional;

public interface UseCaseRepositoryPort {

    UseCase save(UseCase useCase);

    Optional<UseCase> findById(Integer id);

    List<UseCase> findAllByProjectId(Integer projectId);

    /** Returns true if a use case was deleted, false if the id does not exist. */
    boolean deleteById(Integer id);
}
