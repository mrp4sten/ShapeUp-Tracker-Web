package com.mrp4sten.shapeup.application.ports.in;

import com.mrp4sten.shapeup.domain.model.Adr;
import java.util.List;

public interface AdrUseCase {

    Adr create(Integer projectId, Adr.Details details);

    Adr getById(Integer id);

    List<Adr> getAllByProject(Integer projectId);

    Adr update(Integer id, Adr.Details details);

    void delete(Integer id);
}
