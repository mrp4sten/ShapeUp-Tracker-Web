package com.mrp4sten.shapeup.domain.model;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** An architecture decision record. Its number identifies it inside the project (ADR-001, ADR-002...). */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Adr {

    public static final int MAX_TITLE_LENGTH = 150;

    private final Integer id;
    private final Integer projectId;
    private final int number;
    private Details details;
    private final Instant createdAt;
    private final Instant updatedAt;

    /** The editable fields of an ADR. Build one with {@link #of}, which validates and trims. */
    public record Details(
            String title,
            AdrStatus status,
            LocalDate decidedOn,
            String context,
            String decision,
            String consequences,
            Integer supersededById) {

        public static Details of(
                String title,
                AdrStatus status,
                LocalDate decidedOn,
                String context,
                String decision,
                String consequences,
                Integer supersededById) {
            if (status == null) {
                throw new InvalidDataException("status is required");
            }
            if (decidedOn == null) {
                throw new InvalidDataException("decidedOn is required");
            }
            if (supersededById != null && status != AdrStatus.SUPERSEDED) {
                throw new InvalidDataException("supersededById is only allowed when status is SUPERSEDED");
            }
            return new Details(
                    Fields.required("title", title, MAX_TITLE_LENGTH),
                    status,
                    decidedOn,
                    Fields.required("context", context),
                    Fields.required("decision", decision),
                    Fields.required("consequences", consequences),
                    supersededById);
        }
    }

    public static Adr create(Integer projectId, int number, Details details) {
        return new Adr(null, projectId, number, details, null, null);
    }

    /** Rebuilds an ADR that is already stored, so the rules are not applied again. */
    public static Adr restore(
            Integer id, Integer projectId, int number, Details details, Instant createdAt, Instant updatedAt) {
        return new Adr(id, projectId, number, details, createdAt, updatedAt);
    }

    public void update(Details details) {
        if (id != null && id.equals(details.supersededById())) {
            throw new InvalidDataException("An ADR cannot supersede itself");
        }
        this.details = details;
    }
}
