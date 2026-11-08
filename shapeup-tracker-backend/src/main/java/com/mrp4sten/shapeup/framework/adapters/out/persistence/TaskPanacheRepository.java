package com.mrp4sten.shapeup.framework.adapters.out.persistence;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TaskPanacheRepository implements PanacheRepositoryBase<TaskEntity, Integer> {
}
