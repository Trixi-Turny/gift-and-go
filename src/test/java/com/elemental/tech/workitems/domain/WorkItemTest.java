package com.elemental.tech.workitems.domain;

import com.elemental.tech.workitems.api.exception.ForbiddenStateTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkItemTest {

    private WorkItem workItem;

    @BeforeEach
    void setUp() {
        //create new workitem with OPEN status
        workItem = new WorkItem("some title", "some description", WorkItem.Priority.HIGH);
    }

    @Test
    public void statusTransitionShouldBeAllowedFromOpen() {
        //Then
        assertTrue(workItem.isAllowedTransitionTo(WorkItem.Status.CANCELLED));
        assertTrue(workItem.isAllowedTransitionTo(WorkItem.Status.DONE));
        assertTrue(workItem.isAllowedTransitionTo(WorkItem.Status.IN_PROGRESS));

    }

    @Test
    public void statusTransitionShouldBeAllowedFromInProgress() {

        //When
        workItem.transitionTo(WorkItem.Status.IN_PROGRESS);

        //Then
        assertTrue(workItem.isAllowedTransitionTo(WorkItem.Status.CANCELLED));
        assertTrue(workItem.isAllowedTransitionTo(WorkItem.Status.DONE));


    }

    @Test
    public void statusTransitionShouldThrowExceptionWhenOpenToOpen() {
        //When

        ForbiddenStateTransitionException thrown = assertThrows(
                ForbiddenStateTransitionException.class,
                () -> workItem.transitionTo(WorkItem.Status.OPEN),
                "Expected Exception was not thrown"
        );

        assertTrue(thrown.getMessage().contains("Cannot transition status from OPEN to OPEN"));

    }

    @Test
    public void statusTransitionShouldThrowExceptionWhenCancelledToOpen() {
        //Given
        //When
        workItem.transitionTo(WorkItem.Status.CANCELLED);

        //Then
        ForbiddenStateTransitionException thrown = assertThrows(
                ForbiddenStateTransitionException.class,
                () -> workItem.transitionTo(WorkItem.Status.OPEN),
                "Expected Exception was not thrown"
        );

        assertTrue(thrown.getMessage().contains("Cannot transition status from CANCELLED to OPEN"));

    }

    @Test
    public void statusTransitionShouldThrowExceptionWhenDoneToOpen() {
        //Given
        //When
        workItem.transitionTo(WorkItem.Status.DONE);

        //Then
        ForbiddenStateTransitionException thrown = assertThrows(
                ForbiddenStateTransitionException.class,
                () -> workItem.transitionTo(WorkItem.Status.OPEN),
                "Expected Exception was not thrown"
        );

        assertTrue(thrown.getMessage().contains("Cannot transition status from DONE to OPEN"));

    }

    @Test
    public void statusTransitionShouldThrowExceptionWhenInProgressToOpen() {
        //Given
        //When
        workItem.transitionTo(WorkItem.Status.IN_PROGRESS);

        //Then
        ForbiddenStateTransitionException thrown = assertThrows(
                ForbiddenStateTransitionException.class,
                () -> workItem.transitionTo(WorkItem.Status.OPEN),
                "Expected Exception was not thrown"
        );

        assertTrue(thrown.getMessage().contains("Cannot transition status from IN_PROGRESS to OPEN"));

    }

}