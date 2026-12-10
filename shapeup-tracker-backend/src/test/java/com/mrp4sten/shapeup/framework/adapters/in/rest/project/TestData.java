package com.mrp4sten.shapeup.framework.adapters.in.rest.project;

import io.agroal.api.AgroalDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Writes rows straight into the test database. The user of a test is fixed per method (@TestSecurity), so data
 * that belongs to someone else is inserted here instead of through the API.
 */
final class TestData {

    private final AgroalDataSource dataSource;

    TestData(AgroalDataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Runs an INSERT ... RETURNING id and returns the id. */
    int insert(String sql) {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    void execute(String sql) {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Makes sure the user exists (with email {@code <id>@example.com}). */
    void user(String id) {
        execute("INSERT INTO objects.users (id, email, name) VALUES ('%s', '%s@example.com', '%s') ON CONFLICT DO NOTHING"
                .formatted(id, id, id));
    }

    /** Gives the user a role in the project, creating the user if needed. Returns the project id. */
    int member(int projectId, String userId, String role) {
        user(userId);
        execute("INSERT INTO objects.project_members (project_id, user_id, role) VALUES (%d, '%s', '%s')"
                .formatted(projectId, userId, role));
        return projectId;
    }

    int project(String name) {
        return insert("INSERT INTO objects.projects (name) VALUES ('%s') RETURNING id".formatted(name));
    }

    int useCase(int projectId) {
        return insert("""
                INSERT INTO objects.use_cases (name, actors, scope, level, flow_preconditions,
                    flow_postconditions, flow_brief_course_action, effort_time_hours, project_id)
                VALUES ('UC', 'a', 's', 'l', 'p', 'q', 'c', 1, %d) RETURNING id""".formatted(projectId));
    }
}
