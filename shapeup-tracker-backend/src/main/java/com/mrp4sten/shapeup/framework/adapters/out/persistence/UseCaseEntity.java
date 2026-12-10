package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(schema = "objects", name = "use_cases")
@Getter
@Setter
public class UseCaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, columnDefinition = "text")
    private String actors;

    @Column(nullable = false, columnDefinition = "text")
    private String scope;

    @Column(nullable = false, length = 50)
    private String level;

    @Column(name = "flow_preconditions", nullable = false, columnDefinition = "text")
    private String flowPreconditions;

    @Column(name = "flow_postconditions", nullable = false, columnDefinition = "text")
    private String flowPostconditions;

    @Column(name = "flow_brief_course_action", nullable = false, columnDefinition = "text")
    private String flowBriefCourseAction;

    @Column(name = "effort_time_hours", nullable = false)
    private Integer effortTimeHours;

    @Column(nullable = false, columnDefinition = "text[]")
    private String[] tags;

    @Column(name = "project_id", nullable = false, updatable = false)
    private Integer projectId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
