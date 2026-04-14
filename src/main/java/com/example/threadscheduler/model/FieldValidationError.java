package com.example.threadscheduler.model;

public record FieldValidationError(
        String field,
        String message
) {
}
