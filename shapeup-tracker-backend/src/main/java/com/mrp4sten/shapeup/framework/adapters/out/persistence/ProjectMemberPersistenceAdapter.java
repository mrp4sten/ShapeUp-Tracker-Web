package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.application.ports.out.ProjectMemberRepositoryPort;
import com.mrp4sten.shapeup.domain.model.ProjectMember;
import com.mrp4sten.shapeup.domain.model.ProjectRole;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

@ApplicationScoped
@RequiredArgsConstructor
public class ProjectMemberPersistenceAdapter implements ProjectMemberRepositoryPort {

    private final ProjectMemberPanacheRepository repository;

    @Override
    public Optional<ProjectRole> findRole(Integer projectId, String userId) {
        return repository.findByIdOptional(new ProjectMemberEntity.Key(projectId, userId))
                .map(ProjectMemberEntity::getRole);
    }

    @Override
    public Map<Integer, ProjectRole> findRolesOfUser(String userId) {
        return repository.list("userId", userId).stream()
                .collect(Collectors.toMap(ProjectMemberEntity::getProjectId, ProjectMemberEntity::getRole));
    }

    @Override
    public List<ProjectMember> findAllByProjectId(Integer projectId) {
        // "join fetch" loads the users in the same query instead of one query per member (the N+1 problem)
        return repository.list("from ProjectMemberEntity m join fetch m.user where m.projectId = ?1", projectId)
                .stream()
                .map(entity -> new ProjectMember(
                        entity.getProjectId(), UserPersistenceAdapter.toDomain(entity.getUser()), entity.getRole()))
                .sorted(Comparator.comparing(ProjectMember::role)
                        .thenComparing(member -> member.user().name(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public void save(Integer projectId, String userId, ProjectRole role) {
        ProjectMemberEntity entity = repository.findByIdOptional(new ProjectMemberEntity.Key(projectId, userId))
                .orElseGet(() -> {
                    ProjectMemberEntity created = new ProjectMemberEntity();
                    created.setProjectId(projectId);
                    created.setUserId(userId);
                    return created;
                });
        entity.setRole(role);
        if (!repository.isPersistent(entity)) {
            repository.persist(entity);
        }
        repository.flush();
    }

    @Override
    public boolean delete(Integer projectId, String userId) {
        return repository.deleteById(new ProjectMemberEntity.Key(projectId, userId));
    }

    @Override
    public long countWithRole(Integer projectId, ProjectRole role) {
        return repository.count("projectId = ?1 and role = ?2", projectId, role);
    }
}
