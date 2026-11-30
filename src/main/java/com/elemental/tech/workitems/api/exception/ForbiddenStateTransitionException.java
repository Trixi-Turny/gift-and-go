package com.elemental.tech.workitems.api.exception;

public class ForbiddenStateTransitionException extends RuntimeException {

    public ForbiddenStateTransitionException(String message) {
        super(message);
    }


}
