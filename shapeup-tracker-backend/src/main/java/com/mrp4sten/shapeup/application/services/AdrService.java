package com.mrp4sten.shapeup.application.services;

import com.mrp4sten.shapeup.application.ports.in.AdrUseCase;
import com.mrp4sten.shapeup.application.ports.out.AdrRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.AdrNotFoundException;
import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import com.mrp4sten.shapeup.domain.model.Adr;
import com.mrp4sten.shapeup.domain.model.Permission;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class AdrService implements AdrUseCase {

    private final AdrRepositoryPort repository;
    private final ProjectAccess access;

    @Override
    @Transactional
    public Adr create(Integer projectId, Adr.Details details) {
        access.require(projectId, Permission.EDIT);
        requireReplacementInProject(projectId, details.supersededById());
        int number = repository.findAllByProjectId(projectId).stream().mapToInt(Adr::getNumber).max().orElse(0) + 1;
        return repository.save(Adr.create(projectId, number, details));
    }

    @Override
    public Adr getById(Integer id) {
        return find(id, Permission.READ);
    }

    @Override
    public List<Adr> getAllByProject(Integer projectId) {
        access.require(projectId, Permission.READ);
        return repository.findAllByProjectId(projectId);
    }

    @Override
    @Transactional
    public Adr update(Integer id, Adr.Details details) {
        Adr adr = find(id, Permission.EDIT);
        requireReplacementInProject(adr.getProjectId(), details.supersededById());
        adr.update(details);
        return repository.save(adr);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        find(id, Permission.EDIT);
        repository.deleteById(id);
    }

    private Adr find(Integer id, Permission permission) {
        Adr adr = repository.findById(id).orElseThrow(() -> new AdrNotFoundException(id));
        access.require(adr.getProjectId(), permission, () -> new AdrNotFoundException(id));
        return adr;
    }

    private void requireReplacementInProject(Integer projectId, Integer replacementId) {
        if (replacementId != null && repository.findById(replacementId)
                .filter(adr -> adr.getProjectId().equals(projectId))
                .isEmpty()) {
            throw new InvalidDataException("supersededById must be an ADR of the same project");
        }
    }
}
