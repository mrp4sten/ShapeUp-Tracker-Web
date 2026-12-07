package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.application.ports.out.AdrRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.AdrNotFoundException;
import com.mrp4sten.shapeup.domain.model.Adr;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class AdrPersistenceAdapter implements AdrRepositoryPort {

    private final AdrPanacheRepository repository;

    @Override
    public Adr save(Adr adr) {
        AdrEntity entity = adr.getId() == null
                ? new AdrEntity()
                : repository.findByIdOptional(adr.getId())
                        .orElseThrow(() -> new AdrNotFoundException(adr.getId()));

        Adr.Details details = adr.getDetails();
        entity.setTitle(details.title());
        entity.setStatus(details.status());
        entity.setDecidedOn(details.decidedOn());
        entity.setContext(details.context());
        entity.setDecision(details.decision());
        entity.setConsequences(details.consequences());
        entity.setSupersededById(details.supersededById());

        if (adr.getId() == null) {
            entity.setProjectId(adr.getProjectId());
            entity.setNumber(adr.getNumber());
            repository.persist(entity);
        }
        // Flushing fills in the generated id and timestamps before they are mapped back
        repository.flush();
        return toDomain(entity);
    }

    @Override
    public Optional<Adr> findById(Integer id) {
        return repository.findByIdOptional(id).map(AdrPersistenceAdapter::toDomain);
    }

    @Override
    public List<Adr> findAllByProjectId(Integer projectId) {
        return repository.list("projectId", Sort.by("number"), projectId).stream()
                .map(AdrPersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return repository.deleteById(id);
    }

    private static Adr toDomain(AdrEntity entity) {
        return Adr.restore(
                entity.getId(),
                entity.getProjectId(),
                entity.getNumber(),
                new Adr.Details(
                        entity.getTitle(),
                        entity.getStatus(),
                        entity.getDecidedOn(),
                        entity.getContext(),
                        entity.getDecision(),
                        entity.getConsequences(),
                        entity.getSupersededById()),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
