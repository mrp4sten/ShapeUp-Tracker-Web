package com.mrp4sten.shapeup.application.ports.out;

import com.mrp4sten.shapeup.domain.model.Adr;
import java.util.List;
import java.util.Optional;

public interface AdrRepositoryPort {

    Adr save(Adr adr);

    Optional<Adr> findById(Integer id);

    /** The project's ADRs, ordered by number. */
    List<Adr> findAllByProjectId(Integer projectId);

    /** Returns true if an ADR was deleted, false if the id does not exist. */
    boolean deleteById(Integer id);
}
