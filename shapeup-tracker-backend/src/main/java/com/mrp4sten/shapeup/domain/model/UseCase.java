package com.mrp4sten.shapeup.domain.model;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import java.time.Instant;
import java.util.List;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UseCase {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_LEVEL_LENGTH = 50;
    public static final int MIN_EFFORT_HOURS = 1;

    private final Integer id;
    private final Integer projectId;
    private Details details;
    private final Instant createdAt;
    private final Instant updatedAt;

    /** The editable fields of a use case. Build one with {@link #of}, which validates and trims. */
    public record Details(
            String name,
            String actors,
            String scope,
            String level,
            String flowPreconditions,
            String flowPostconditions,
            String flowBriefCourseAction,
            int effortTimeHours,
            List<String> tags) {

        /** The same use case labelled with these tags. */
        public Details withTags(List<String> tags) {
            return new Details(name, actors, scope, level, flowPreconditions, flowPostconditions,
                    flowBriefCourseAction, effortTimeHours, Tags.normalize(tags));
        }

        public static Details of(
                String name,
                String actors,
                String scope,
                String level,
                String flowPreconditions,
                String flowPostconditions,
                String flowBriefCourseAction,
                Integer effortTimeHours) {
            if (effortTimeHours == null) {
                throw new InvalidDataException("effortTimeHours is required");
            }
            if (effortTimeHours < MIN_EFFORT_HOURS) {
                throw new InvalidDataException("effortTimeHours must be at least " + MIN_EFFORT_HOURS);
            }
            return new Details(
                    Fields.required("name", name, MAX_NAME_LENGTH),
                    Fields.required("actors", actors),
                    Fields.required("scope", scope),
                    Fields.required("level", level, MAX_LEVEL_LENGTH),
                    Fields.required("flowPreconditions", flowPreconditions),
                    Fields.required("flowPostconditions", flowPostconditions),
                    Fields.required("flowBriefCourseAction", flowBriefCourseAction),
                    effortTimeHours,
                    List.of());
        }
    }

    public static UseCase create(Integer projectId, Details details) {
        return new UseCase(null, projectId, details, null, null);
    }

    /** Rebuilds a use case that is already stored, so the rules are not applied again. */
    public static UseCase restore(Integer id, Integer projectId, Details details, Instant createdAt, Instant updatedAt) {
        return new UseCase(id, projectId, details, createdAt, updatedAt);
    }

    public void update(Details details) {
        this.details = details;
    }
}
