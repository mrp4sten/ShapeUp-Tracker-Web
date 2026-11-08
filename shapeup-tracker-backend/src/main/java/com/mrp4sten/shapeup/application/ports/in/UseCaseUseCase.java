package com.mrp4sten.shapeup.application.ports.in;

import com.mrp4sten.shapeup.domain.model.UseCase;
import java.util.List;

public interface UseCaseUseCase {

    UseCase create(Integer projectId, UseCase.Details details);

    UseCase getById(Integer id);

    List<UseCase> getAllByProject(Integer projectId);

    UseCase update(Integer id, UseCase.Details details);

    void delete(Integer id);
}
