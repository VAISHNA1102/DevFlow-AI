package com.devflow.aireview.exception;

public class ReviewAlreadyInProgressException extends RuntimeException {

    public ReviewAlreadyInProgressException(String message) {
        super(message);
    }
}
