package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.application.ports.out.UseCaseRepositoryPort;
import com.mrp4sten.shapeup.domain.exception.UseCaseNotFoundException;
import com.mrp4sten.shapeup.domain.model.UseCase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class UseCasePersistenceAdapter implements UseCaseRepositoryPort {

    private final UseCasePanacheRepository repository;

    @Override
    public UseCase save(UseCase useCase) {
        UseCaseEntity entity = useCase.getId() == null
                ? new UseCaseEntity()
                : repository.findByIdOptional(useCase.getId())
                        .orElseThrow(() -> new UseCaseNotFoundException(useCase.getId()));

        UseCase.Details details = useCase.getDetails();
        entity.setName(details.name());
        entity.setActors(details.actors());
        entity.setScope(details.scope());
        entity.setLevel(details.level());
        entity.setFlowPreconditions(details.flowPreconditions());
        entity.setFlowPostconditions(details.flowPostconditions());
        entity.setFlowBriefCourseAction(details.flowBriefCourseAction());
        entity.setEffortTimeHours(details.effortTimeHours());
        entity.setTags(details.tags().toArray(String[]::new));

        if (useCase.getId() == null) {
            entity.setProjectId(useCase.getProjectId());
            repository.persist(entity);
        }
        // Flushing fills in the generated id and timestamps before they are mapped back
        repository.flush();
        return toDomain(entity);
    }

    @Override
    public Optional<UseCase> findById(Integer id) {
        return repository.findByIdOptional(id).map(UseCasePersistenceAdapter::toDomain);
    }

    @Override
    public List<UseCase> findAllByProjectId(Integer projectId) {
        return repository.list("projectId", Sort.by("id"), projectId).stream()
                .map(UseCasePersistenceAdapter::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return repository.deleteById(id);
    }

    private static UseCase toDomain(UseCaseEntity entity) {
        return UseCase.restore(
                entity.getId(),
                entity.getProjectId(),
                new UseCase.Details(
                        entity.getName(),
                        entity.getActors(),
                        entity.getScope(),
                        entity.getLevel(),
                        entity.getFlowPreconditions(),
                        entity.getFlowPostconditions(),
                        entity.getFlowBriefCourseAction(),
                        entity.getEffortTimeHours(),
                        List.of(entity.getTags())),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
