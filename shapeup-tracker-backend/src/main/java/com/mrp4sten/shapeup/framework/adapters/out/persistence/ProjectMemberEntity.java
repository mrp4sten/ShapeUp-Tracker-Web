package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import com.mrp4sten.shapeup.domain.model.ProjectRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/** One row per (project, user). The pair is the primary key, so a user can only have one role per project. */
@Entity
@Table(schema = "objects", name = "project_members")
@IdClass(ProjectMemberEntity.Key.class)
@Getter
@Setter
public class ProjectMemberEntity {

    @Id
    @Column(name = "project_id")
    private Integer projectId;

    @Id
    @Column(name = "user_id", length = 64)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ProjectRole role;

    /** Read-only view of the user, for names and emails in member lists. The id above is what gets written. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private UserEntity user;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** JPA needs a class for composite keys, with equals and hashCode over every key field. */
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Key implements Serializable {
        private Integer projectId;
        private String userId;
    }
}
