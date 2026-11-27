package com.elemental.tech.workitems.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "work_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Priority priority;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;


    public WorkItem(String title, String description, Priority priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = Status.OPEN;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }


    public void transitionTo(Status newStatus) {
        if (isAllowedTransitionTo(newStatus)) {
            this.status = newStatus;
            touch();
        } else {
            throw new IllegalStateException("Cannot transition to status " + newStatus);
        }
    }


    private void touch() {
        this.updatedAt = Instant.now();
    }


    public enum Status {
        OPEN,
        IN_PROGRESS,
        DONE,
        CANCELLED;


        private static final Map<Status, Set<Status>> allowedTransitions;

        static {
            Map<Status, Set<Status>> transitions = new EnumMap<>(Status.class);

            transitions.put(OPEN, EnumSet.of(IN_PROGRESS, DONE));
            transitions.put(IN_PROGRESS, EnumSet.of(DONE));

            allowedTransitions = Collections.unmodifiableMap(transitions);
        }
    }

    /**
     * Returns whether this status can transition to the requested target status or not.
     *
     * @param targetStatus the target status that we'd like to move to next.
     * @return whether this status can transition to the requested target status or not.
     */
    public boolean isAllowedTransitionTo(final Status targetStatus) {
        Set<Status> allowed = Status.allowedTransitions.get(this.status);
        return allowed != null && allowed.contains(targetStatus);
    }


    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }
}
