package com.backend.smart_queue_system.exception;

public class MaxCountExceededException extends RuntimeException{
    public MaxCountExceededException(String message) {
        super(message);
    }
}
