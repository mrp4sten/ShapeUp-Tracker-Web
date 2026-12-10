package com.mrp4sten.shapeup.domain.model;

import com.mrp4sten.shapeup.domain.exception.InvalidDataException;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Task {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_ASSIGNED_TO_LENGTH = 100;

    public static final int MIN_PROGRESS = 0;
    public static final int MAX_PROGRESS = 100;

    /** Colours that read well on a dark background. A new task gets one of them at random. */
    public static final List<String> COLOR_PALETTE = List.of(
            "#3987e5", "#e8743b", "#1fb58a", "#d9a21b", "#e06c9f", "#9a8cf0",
            "#ef6f6c", "#4cb8e0", "#8cc152", "#b66dd9", "#5fd3b0", "#f0903c");

    private static final Pattern COLOR_FORMAT = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private final Integer id;
    private final Integer useCaseId;
    private String name;
    private String description;
    private String assignedTo;
    private int progress;
    private final String color;
    private List<String> tags;
    private final Instant createdAt;
    private final Instant updatedAt;

    /** Creates a new task with no progress and a random colour. A blank description or assignee is stored as null. */
    public static Task create(Integer useCaseId, String name, String description, String assignedTo) {
        return create(useCaseId, name, description, assignedTo, randomColor());
    }

    /** Creates a new task with a chosen colour (a {@code #rrggbb} value). */
    public static Task create(Integer useCaseId, String name, String description, String assignedTo, String color) {
        return new Task(
                null,
                useCaseId,
                Fields.required("name", name, MAX_NAME_LENGTH),
                Fields.optional("description", description, Integer.MAX_VALUE),
                Fields.optional("assignedTo", assignedTo, MAX_ASSIGNED_TO_LENGTH),
                MIN_PROGRESS,
                validColor(color),
                List.of(),
                null,
                null);
    }

    /** Rebuilds a task that is already stored, so the rules are not applied again. */
    public static Task restore(
            Integer id,
            Integer useCaseId,
            String name,
            String description,
            String assignedTo,
            int progress,
            String color,
            List<String> tags,
            Instant createdAt,
            Instant updatedAt) {
        return new Task(id, useCaseId, name, description, assignedTo, progress, color, tags, createdAt, updatedAt);
    }

    /** Replaces the editable fields. Nothing changes if any value is invalid. */
    public void update(String name, String description, String assignedTo) {
        String validName = Fields.required("name", name, MAX_NAME_LENGTH);
        String validDescription = Fields.optional("description", description, Integer.MAX_VALUE);
        String validAssignedTo = Fields.optional("assignedTo", assignedTo, MAX_ASSIGNED_TO_LENGTH);
        this.name = validName;
        this.description = validDescription;
        this.assignedTo = validAssignedTo;
    }

    /** Replaces the tags of the task. */
    public void tag(List<String> tags) {
        this.tags = Tags.normalize(tags);
    }

    /** Sets how far along the task is, from 0 (not started) to 100 (completed). */
    public void updateProgress(int progress) {
        if (progress < MIN_PROGRESS || progress > MAX_PROGRESS) {
            throw new InvalidDataException(
                    "progress must be between " + MIN_PROGRESS + " and " + MAX_PROGRESS);
        }
        this.progress = progress;
    }

    /** A task is completed once it reaches 100%. */
    public boolean isCompleted() {
        return progress == MAX_PROGRESS;
    }

    private static String randomColor() {
        return COLOR_PALETTE.get(ThreadLocalRandom.current().nextInt(COLOR_PALETTE.size()));
    }

    private static String validColor(String color) {
        if (color == null || !COLOR_FORMAT.matcher(color).matches()) {
            throw new InvalidDataException("color must look like #rrggbb");
        }
        return color.toLowerCase();
    }
}
